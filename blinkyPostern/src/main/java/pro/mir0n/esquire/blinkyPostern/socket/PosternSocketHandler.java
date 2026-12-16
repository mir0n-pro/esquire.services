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
 * 12/11/2026 mir0n  v2.0.5 -- the sign-in out (PosternSignInFilter); the PosternSignIn comes with the WebSocket
 *                   session, none closes it with 1011 'not signed in'; an expiry timer closes the socket with 1008
 *                   'token expired'; the token frame: PosternSignInCheck.checkRenewal() under its own span, 200 with the
 *                   expiry that holds, 403 for another login id or a certificate connection, a 5xx detail kept in the
 *                   log; a claims TimeoutException answers 503, logged 'claims timed out'; a 5xx command fault other
 *                   than a ResponseStatusException answers a fixed detail with the socket id
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import pro.mir0n.esquire.blinkyPostern.dto.SocketCommand;
import pro.mir0n.esquire.blinkyPostern.dto.TokenRenewal;
import io.micrometer.tracing.Span;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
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
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

/**
 * The socket of a caller {@link PosternSignInFilter} signed in before the upgrade; the sign-in comes with the
 * WebSocket session. Each command frame goes to paacMan over the biz bus, and its answer comes back as a frame
 * with the client's correlation id. Many commands may be in flight; the answers come back in any order. The
 * socket closes with 1008 when its token expires; a token frame with a fresh token for the same login id moves
 * the expiry. A connection a client certificate signed in takes no token frame: it lives to the certificate's
 * end.
 */
public class PosternSocketHandler implements WebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(PosternSocketHandler.class);
    private static final Logger devLog = LoggerFactory.getLogger("develop." + PosternSocketHandler.class.getName());

    private static final String OP_BAD_FRAME = "bad-frame";
    private static final String EXPIRED = "token expired";

    private final PosternSignInCheck check;
    private final ClaimsCache claims;
    private final BizBusClient bus;
    private final PosternFrames frames;
    private final String appRole;
    private final PosternMeters meters;
    private final boolean serviceTimes;
    private final int maxInFlight;
    private final long overLimitWaitMs;

    public PosternSocketHandler(PosternSignInCheck check, ClaimsCache claims, BizBusClient bus, PosternFrames frames,
                                String appRole, PosternMeters meters, boolean serviceTimes, int maxInFlight,
                                long overLimitWaitMs) {
        this.check = check;
        this.claims = claims;
        this.bus = bus;
        this.frames = frames;
        this.appRole = appRole;
        this.meters = meters;
        this.serviceTimes = serviceTimes;
        this.maxInFlight = maxInFlight;
        this.overLimitWaitMs = overLimitWaitMs;
    }

    //xxx: no sign-in means the socket path was upgraded without PosternSignInFilter -- a wiring fault
    @Override
    public Mono<Void> handle(WebSocketSession socket) {
        Mono<Void> ret;
        Object signIn = socket.getAttributes().get(PosternSignInFilter.SIGN_IN);
        if (signIn instanceof PosternSignIn signedIn) {
            ret = serve(socket, signedIn);
        } else {
            log.error("POSTERN | not signed in | {}", socket.getId());
            ret = socket.close(CloseStatus.SERVER_ERROR.withReason("not signed in"));
        }
        return ret;
    }

    private Mono<Void> serve(WebSocketSession socket, PosternSignIn signIn) {
        PosternSession session = new PosternSession(socket.getId(), signIn.loginId(), maxInFlight);
        meters.socketOpened();
        log.info("POSTERN | open | {} | {}", session.getSocketId(), signIn.loginId());
        expireAt(socket, session, signIn.expiresAt());
        Mono<Void> inbound = socket.receive()
                .doOnNext(message -> onFrame(socket, session, signIn, message))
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

    //xxx: no expiry (a token without exp) means no timer; returns the expiry that holds
    private Instant expireAt(WebSocketSession socket, PosternSession session, Instant expiresAt) {
        Instant ret;
        if (expiresAt != null) {
            Duration wait = Duration.between(Instant.now(), expiresAt);
            if (wait.isNegative()) {
                wait = Duration.ZERO;
            }
            ret = session.expireWith(expiresAt, Mono.delay(wait).subscribe(tick -> expired(socket, session)));
        } else {
            ret = session.getExpiresAt();
        }
        return ret;
    }

    private void expired(WebSocketSession socket, PosternSession session) {
        log.info("POSTERN | expired | {} | {}", session.getSocketId(), session.getLoginId());
        socket.close(CloseStatus.POLICY_VIOLATION.withReason(EXPIRED)).subscribe();
    }

    //xxx: a bad frame is counted under op bad-frame, never under the op it named -- that text is the client's,
    // and a tag value per client string would have no end
    private void onFrame(WebSocketSession socket, PosternSession session, PosternSignIn signIn,
                         WebSocketMessage message) {
        long frameInMs = System.currentTimeMillis();
        try {
            Map<String, Object> frame = frames.read(message.getPayloadAsText());
            if (frames.isToken(frame)) {
                TokenRenewal renewal = frames.renewalOf(frame);
                if (signIn.certificate()) {
                    certificateNoToken(session, renewal, frameInMs);
                } else {
                    renew(socket, session, renewal, frameInMs);
                }
            } else {
                send(session, frames.commandOf(frame), frameInMs);
            }
        } catch (BadFrameException e) {
            devLog.debug("POSTERN | bad frame | {} | {}", session.getSocketId(), e.getMessage());
            session.emit(frames.error(e.getCorrelationId(), e.getStatus(), "Bad frame", e.getMessage()));
            meters.answered(OP_BAD_FRAME, e.getStatus(), frameInMs, null);
        }
    }

    //xxx: a token would move the certificate's end -- shorten it, or keep the connection past it
    private void certificateNoToken(PosternSession session, TokenRenewal renewal, long frameInMs) {
        session.emit(frames.error(renewal.correlationId(), 403, "Token refused",
                "the connection signed in with a client certificate and lives to its end; it takes no token"));
        meters.answered(PosternFrames.OP_TOKEN, 403, frameInMs, null);
    }

    //xxx: a refused renewal keeps the old expiry -- the socket still closes when its first token runs out
    private void renew(WebSocketSession socket, PosternSession session, TokenRenewal renewal, long frameInMs) {
        Span span = meters.tokenSpan();
        check.checkRenewal(renewal.token(), span).subscribe(
                signIn -> renewed(socket, session, renewal, signIn, frameInMs, span),
                error -> renewRefused(session, renewal, error, frameInMs, span));
    }

    //xxx: the answer carries the expiry that holds -- an older token checked late leaves the later one in place
    private void renewed(WebSocketSession socket, PosternSession session, TokenRenewal renewal, PosternSignIn signIn,
                         long frameInMs, Span span) {
        if (signIn.loginId().equals(session.getLoginId())) {
            Instant holds = expireAt(socket, session, signIn.expiresAt());
            devLog.debug("POSTERN | renewed | {} | {} | {}", session.getSocketId(), session.getLoginId(), holds);
            session.emit(frames.renewed(renewal.correlationId(), holds));
            meters.answered(PosternFrames.OP_TOKEN, 200, frameInMs, span);
        } else {
            session.emit(frames.error(renewal.correlationId(), 403, "Token refused",
                    "the token is for " + signIn.loginId() + ", the socket for " + session.getLoginId()));
            meters.answered(PosternFrames.OP_TOKEN, 403, frameInMs, span);
        }
    }

    //xxx: a 5xx detail stays in the log -- it can name internal hosts
    private void renewRefused(PosternSession session, TokenRenewal renewal, Throwable error, long frameInMs,
                              Span span) {
        int status = PosternSignInCheck.statusOf(error).value();
        String detail;
        if (status >= 500) {
            log.error("POSTERN | renewal failed | {} | {} | {}", session.getSocketId(), status, error.toString());
            detail = "the server could not finish the check (socket " + session.getSocketId() + ")";
        } else {
            detail = error.getMessage();
        }
        session.emit(frames.error(renewal.correlationId(), status, "Token refused", detail));
        meters.answered(PosternFrames.OP_TOKEN, status, frameInMs, span);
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
        Disposable subscription = claimsOf(session, span)
                .flatMap(userClaims -> sendTimed(commandOf(command, busCorrelationId, userClaims), command, span))
                .doOnCancel(() -> meters.cancelled(span))
                .doFinally(signal -> finished(session, command, slot))
                .subscribe(
                        answer -> answered(session, command, answer, frameInMs, span),
                        error -> failed(session, command, error, frameInMs, span));
        slot.update(subscription);
    }

    //xxx: the claims and paacMan both time out as a TimeoutException from the bus client -- the claims one is
    // keySmith not answering, a 503 as at sign-in; only paacMan's late answer is a 504
    private Mono<EsqUserClaims> claimsOf(PosternSession session, Span span) {
        return claims.claimsOf(session.getLoginId(), span)
                .onErrorMap(TimeoutException.class, e -> claimsTimedOut(session, e));
    }

    private ResponseStatusException claimsTimedOut(PosternSession session, TimeoutException error) {
        log.warn("POSTERN | claims timed out | {} | {} | {}", session.getSocketId(), session.getLoginId(),
                error.toString());
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "keySmith did not answer", error);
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
        String detail = detailOf(error);
        //xxx: a ResponseStatusException's reason is Esquire's own text (a status, at most a bus channel name) and
        // goes out; any other fault's text can name internal hosts and stays in the log
        if (status >= 500 && !(error instanceof ResponseStatusException)) {
            log.error("POSTERN | command failed | {} | {} | {} | {}", session.getSocketId(), command.correlationId(),
                    status, error.toString());
            detail = "the server could not finish the command (socket " + session.getSocketId() + ")";
        }
        if (span != null) {
            span.error(error);
        }
        session.emit(frames.error(command.correlationId(), status, "Command failed", detail));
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
}
