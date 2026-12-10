/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the WebSocketHandler -- the Bearer token on the upgrade checked on the
 *                   Keycloak keys, the claims from the cache, the app role required; a refusal closes with 1008 and
 *                   the reason. Each command frame goes to paacMan over the biz bus with a fresh 32-character bus
 *                   correlation id and the user's claims; the answer goes back as a frame with the client's
 *                   correlation id; a repeated in-flight correlation id answers 409. A client gone with no close
 *                   frame logs as dropped (INFO), any other end of the socket as socket failed (ERROR)
 * 11/29/2026 mir0n  v2.0.4 -- PosternMeters and the service-times flag in the constructor: a socket counts open and
 *                   closed, every answered frame counts by status with its outer time, a bus answer records the
 *                   inner time; a span per command goes to the bus client, and with a span the bus correlation id
 *                   is its trace id; capture follows service-times; a bad frame counts under op bad-frame;
 *                   statusOf() / detailOf() in place of errorFrame()
 * 11/29/2026 mir0n  v2.0.4 -- maxInFlight and overLimitWaitMs in the constructor: a command over the socket's limit
 *                   is held until a place frees up, or with a wait answered 429 once it runs out (counted under its
 *                   op); doOnCancel ends the span of a command its socket closed under; BizBusClient and ClaimsCache
 *                   from common, SocketCommand from blinkyPostern.dto
 * 12/09/2026 mir0n  v2.0.5 -- the sign-in hands the request span from the Reactor context (EsqReactiveTrace.spanOf) to
 *                   claimsOf, a command its command span; the WebClientRequestException -> 503 branch out
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import pro.mir0n.esquire.blinkyPostern.dto.SocketCommand;
import io.micrometer.tracing.Span;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.o11y.EsqReactiveTrace;
import pro.mir0n.esquire.backend.messaging.biz.BizBusClient;
import pro.mir0n.esquire.backend.security.claims.ClaimsCache;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.Exceptions;
import reactor.core.publisher.Mono;
import reactor.netty.channel.AbortedException;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

/**
 * The socket: the upgrade request carries the caller's token; the token is checked on the Keycloak keys, the
 * claims come from keySmith, and a caller without the app role is refused. Then each command frame goes to
 * paacMan over the biz bus, and its answer comes back as a frame with the client's correlation id. Many
 * commands may be in flight; the answers come back in any order.
 */
public class PosternSocketHandler implements WebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(PosternSocketHandler.class);
    private static final Logger devLog = LoggerFactory.getLogger("develop." + PosternSocketHandler.class.getName());

    private static final String BEARER = "Bearer ";
    private static final int REASON_MAX = 120;
    private static final String OP_BAD_FRAME = "bad-frame";

    private final ReactiveJwtDecoder decoder;
    private final ClaimsCache claims;
    private final BizBusClient bus;
    private final PosternFrames frames;
    private final String appRole;
    private final PosternMeters meters;
    private final boolean serviceTimes;
    private final int maxInFlight;
    private final long overLimitWaitMs;

    public PosternSocketHandler(ReactiveJwtDecoder decoder, ClaimsCache claims, BizBusClient bus,
                                PosternFrames frames, String appRole, PosternMeters meters, boolean serviceTimes,
                                int maxInFlight, long overLimitWaitMs) {
        this.decoder = decoder;
        this.claims = claims;
        this.bus = bus;
        this.frames = frames;
        this.appRole = appRole;
        this.meters = meters;
        this.serviceTimes = serviceTimes;
        this.maxInFlight = maxInFlight;
        this.overLimitWaitMs = overLimitWaitMs;
    }

    @Override
    public Mono<Void> handle(WebSocketSession socket) {
        String token = bearerOf(socket.getHandshakeInfo().getHeaders());
        //xxx: refuse() covers the sign-in only -- an error while serving is the socket's end, not a refusal
        return signIn(token)
                .onErrorResume(error -> refuse(socket, error).then(Mono.<String>empty()))
                .flatMap(loginId -> serve(socket, loginId));
    }

    private Mono<String> signIn(String token) {
        Mono<String> ret;
        if (token == null) {
            ret = Mono.error(new SignInRefusedException("no token: the upgrade request needs Authorization: Bearer"));
        } else {
            ret = decoder.decode(token)
                    .onErrorMap(JwtException.class, e -> new SignInRefusedException("the token is not valid", e))
                    .flatMap(this::admitted);
        }
        return ret;
    }

    private Mono<String> admitted(Jwt jwt) {
        Mono<String> ret;
        String loginId = jwt.getClaimAsString(EsqConstants.JWT_CLAIM_PREFERRED_USERNAME);
        if (loginId == null || loginId.isBlank()) {
            ret = Mono.error(new SignInRefusedException("the token carries no login id"));
        } else {
            ret = Mono.deferContextual(context -> claims.claimsOf(loginId, EsqReactiveTrace.spanOf(context)))
                    .map(this::withAppRole);
        }
        return ret;
    }

    private String withAppRole(EsqUserClaims userClaims) {
        if (!userClaims.roles().contains(appRole)) {
            throw new SignInRefusedException(userClaims.loginId() + " has no " + appRole + " role");
        }
        return userClaims.loginId();
    }

    private Mono<Void> serve(WebSocketSession socket, String loginId) {
        PosternSession session = new PosternSession(socket.getId(), loginId, maxInFlight);
        meters.socketOpened();
        log.info("POSTERN | open | {} | {}", session.getSocketId(), loginId);
        Mono<Void> inbound = socket.receive()
                .doOnNext(message -> onFrame(session, message))
                .then();
        Mono<Void> outbound = socket.send(session.frames().map(socket::textMessage));
        //xxx: the inbound ends when the client closes -- the session drops its commands and ends the outbound.
        // whenDelayError: when the connection is gone both sides fail, and both errors reach ended()
        return Mono.whenDelayError(inbound.doFinally(signal -> close(session)), outbound)
                .onErrorResume(error -> ended(session, error));
    }

    private Mono<Void> ended(PosternSession session, Throwable error) {
        if (isDropped(error)) {
            log.info("POSTERN | dropped | {} | {} | {}", session.getSocketId(), session.getLoginId(),
                    error.getMessage());
        } else {
            log.error("POSTERN | socket failed | {} | {} | {}", session.getSocketId(), session.getLoginId(),
                    error.toString());
        }
        return Mono.empty();
    }

    //xxx: a client that goes away without a close frame -- the connection is aborted or reset
    private static boolean isDropped(Throwable error) {
        boolean ret = true;
        for (Throwable one : Exceptions.unwrapMultiple(error)) {
            if (!(one instanceof AbortedException) && !(one instanceof IOException)) {
                ret = false;
            }
        }
        return ret;
    }

    private void close(PosternSession session) {
        int dropped = session.inFlightCount();
        session.close();
        meters.socketClosed();
        log.info("POSTERN | close | {} | {} | dropped={}", session.getSocketId(), session.getLoginId(), dropped);
    }

    //xxx: a bad frame is counted under op bad-frame, never under the op it named -- that text is the client's,
    // and a tag value per client string would have no end
    private void onFrame(PosternSession session, WebSocketMessage message) {
        long frameInMs = System.currentTimeMillis();
        try {
            SocketCommand command = frames.commandOf(message.getPayloadAsText());
            send(session, command, frameInMs);
        } catch (BadFrameException e) {
            devLog.debug("POSTERN | bad frame | {} | {}", session.getSocketId(), e.getMessage());
            session.emit(frames.error(e.getCorrelationId(), e.getStatus(), "Bad frame", e.getMessage()));
            meters.answered(OP_BAD_FRAME, e.getStatus(), frameInMs, null);
        }
    }

    //xxx: the claims are read again for every command -- a user the claims bus evicted gets the new ones here.
    // The bus correlation id is a fresh one of 32 characters: it is stored with the posting (64 at most), so
    // the client's own id, of any length, never goes on the bus
    private void send(PosternSession session, SocketCommand command, long frameInMs) {
        Disposable.Swap slot = Disposables.swap();
        if (!session.track(command.correlationId(), slot)) {
            session.emit(frames.error(command.correlationId(), 409, "Command failed",
                    "a command with this correlationId is already waiting on this socket"));
            meters.answered(command.op(), 409, frameInMs, null);
        } else {
            Runnable start = () -> start(session, command, frameInMs, slot);
            if (session.admit()) {
                start.run();
            } else {
                hold(session, command, frameInMs, slot, start);
            }
        }
    }

    //xxx: over the socket's limit -- held until a place frees up; with a wait, answered 429 once it runs out
    private void hold(PosternSession session, SocketCommand command, long frameInMs, Disposable.Swap slot,
                      Runnable start) {
        session.hold(start);
        devLog.debug("POSTERN | held | {} | {} | held={}", session.getSocketId(), command.correlationId(),
                session.heldCount());
        if (overLimitWaitMs > 0) {
            Mono.delay(Duration.ofMillis(overLimitWaitMs))
                    .subscribe(tick -> expired(session, command, frameInMs, slot, start));
        }
    }

    private void expired(PosternSession session, SocketCommand command, long frameInMs, Disposable.Swap slot,
                         Runnable start) {
        if (session.unhold(start)) {
            session.untrack(command.correlationId(), slot);
            session.emit(frames.error(command.correlationId(), 429, "Command failed",
                    "too many commands in flight on this socket: none finished within " + overLimitWaitMs + " ms"));
            meters.answered(command.op(), 429, frameInMs, null);
        }
    }

    private void start(PosternSession session, SocketCommand command, long frameInMs, Disposable.Swap slot) {
        Span span = meters.commandSpan(command);
        String busCorrelationId = busCorrelationIdOf(span);
        Disposable subscription = claims.claimsOf(session.getLoginId(), span)
                .flatMap(userClaims -> sendTimed(commandOf(command, busCorrelationId, userClaims), command, span))
                .doOnCancel(() -> meters.cancelled(span))
                .doFinally(signal -> finished(session, command, slot))
                .subscribe(
                        answer -> answered(session, command, answer, frameInMs, span),
                        error -> failed(session, command, error, frameInMs, span));
        slot.update(subscription);
    }

    private void finished(PosternSession session, SocketCommand command, Disposable.Swap slot) {
        session.untrack(command.correlationId(), slot);
        session.release();
    }

    //xxx: with a span, the bus correlation id IS its trace id -- Herald writes the correlation id as the trace id
    // of the traceparent it puts on the message, so any other id would start paacMan's spans in a trace of their own
    private static String busCorrelationIdOf(Span span) {
        String ret;
        if (span != null) {
            ret = span.context().traceId();
        } else {
            ret = UUID.randomUUID().toString().replace("-", "");
        }
        return ret;
    }

    //xxx: the span goes to the bus client, which makes it current around the send -- Herald stamps the
    // traceparent from it, so paacMan's work joins this trace
    private Mono<RodEvent> sendTimed(RodEvent busCommand, SocketCommand command, Span span) {
        long sentMs = System.currentTimeMillis();
        return bus.send(busCommand, span).doOnNext(answer -> meters.busAnswered(command.op(), sentMs));
    }

    private void answered(PosternSession session, SocketCommand command, RodEvent answer, long frameInMs,
                          Span span) {
        Map<String, Object> body = bodyOf(answer);
        session.emit(frames.answer(command.correlationId(), body));
        meters.answered(command.op(), frames.statusOf(body), frameInMs, span);
    }

    private void failed(PosternSession session, SocketCommand command, Throwable error, long frameInMs,
                        Span span) {
        int status = statusOf(error);
        if (status == 500) {
            log.error("POSTERN | command failed | {} | {}", command.correlationId(), error.toString());
        }
        if (span != null) {
            span.error(error);
        }
        session.emit(frames.error(command.correlationId(), status, "Command failed", detailOf(error)));
        meters.answered(command.op(), status, frameInMs, span);
    }

    private RodEvent commandOf(SocketCommand command, String busCorrelationId, EsqUserClaims userClaims) {
        if (!userClaims.roles().contains(appRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    userClaims.loginId() + " has no " + appRole + " role");
        }
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_OPERATION, command.op());
        if (command.cmd() != null) {
            body.put(EsqConstants.BIZ_KEY_CMD, command.cmd());
        }
        body.put(EsqConstants.BIZ_KEY_FIELDS, command.fields());
        body.put(EsqConstants.BIZ_KEY_ROOT_PATH, userClaims.rootPath());
        body.put(EsqConstants.BIZ_KEY_ROLES, userClaims.roles());
        body.put(EsqConstants.BIZ_KEY_CAPTURE, serviceTimes);
        return new RodEvent(null, command.kind(), command.id(), null, null, System.currentTimeMillis(),
                busCorrelationId, UUID.randomUUID().toString(), userClaims.uid(), null,
                BusConstants.MSG_TYPE_REQUEST, body);
    }

    private static Map<String, Object> bodyOf(RodEvent answer) {
        Map<String, Object> ret = answer.body();
        if (ret == null) {
            ret = Map.of();
        }
        return ret;
    }

    private static int statusOf(Throwable error) {
        int ret;
        if (error instanceof ResponseStatusException rse) {
            ret = rse.getStatusCode().value();
        } else if (error instanceof TimeoutException) {
            ret = 504;
        } else if (error instanceof AuthenticationException) {
            ret = 403;
        } else {
            ret = 500;
        }
        return ret;
    }

    private static String detailOf(Throwable error) {
        String ret = error.getMessage();
        if (error instanceof ResponseStatusException rse) {
            ret = rse.getReason();
        }
        return ret;
    }

    //xxx: a refused sign-in closes with POLICY_VIOLATION and the reason; anything else (keySmith down, the keys
    // unreachable) is the server's fault
    private Mono<Void> refuse(WebSocketSession socket, Throwable error) {
        CloseStatus status;
        if (error instanceof SignInRefusedException || error instanceof AuthenticationException) {
            status = CloseStatus.POLICY_VIOLATION.withReason(reasonOf("sign-in refused: " + error.getMessage()));
            log.info("POSTERN | refused | {} | {}", socket.getId(), error.getMessage());
        } else {
            status = CloseStatus.SERVER_ERROR.withReason(reasonOf("sign-in failed: " + error.getMessage()));
            log.error("POSTERN | sign-in failed | {} | {}", socket.getId(), error.toString());
        }
        return socket.close(status);
    }

    private static String reasonOf(String text) {
        String ret = text;
        if (ret != null && ret.length() > REASON_MAX) {
            ret = ret.substring(0, REASON_MAX);
        }
        return ret;
    }

    private static String bearerOf(HttpHeaders headers) {
        String ret = null;
        String authorization = headers.getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith(BEARER)) {
            ret = authorization.substring(BEARER.length()).trim();
        }
        return ret;
    }
}
