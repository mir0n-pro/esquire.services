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
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.blinkyPostern.bus.BizBusClient;
import pro.mir0n.esquire.blinkyPostern.oauth.ClaimsCache;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.Exceptions;
import reactor.core.publisher.Mono;
import reactor.netty.channel.AbortedException;

import java.io.IOException;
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

    private final ReactiveJwtDecoder decoder;
    private final ClaimsCache claims;
    private final BizBusClient bus;
    private final PosternFrames frames;
    private final String appRole;

    public PosternSocketHandler(ReactiveJwtDecoder decoder, ClaimsCache claims, BizBusClient bus,
                                PosternFrames frames, String appRole) {
        this.decoder = decoder;
        this.claims = claims;
        this.bus = bus;
        this.frames = frames;
        this.appRole = appRole;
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
            ret = claims.claimsOf(loginId).map(this::withAppRole);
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
        PosternSession session = new PosternSession(socket.getId(), loginId);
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
        log.info("POSTERN | close | {} | {} | dropped={}", session.getSocketId(), session.getLoginId(), dropped);
    }

    private void onFrame(PosternSession session, WebSocketMessage message) {
        try {
            SocketCommand command = frames.commandOf(message.getPayloadAsText());
            send(session, command);
        } catch (BadFrameException e) {
            devLog.debug("POSTERN | bad frame | {} | {}", session.getSocketId(), e.getMessage());
            session.emit(frames.error(e.getCorrelationId(), e.getStatus(), "Bad frame", e.getMessage()));
        }
    }

    //xxx: the claims are read again for every command -- a user the claims bus evicted gets the new ones here.
    // The bus correlation id is a fresh one of 32 characters: it is stored with the posting (64 at most), so
    // the client's own id, of any length, never goes on the bus
    private void send(PosternSession session, SocketCommand command) {
        String busCorrelationId = UUID.randomUUID().toString().replace("-", "");
        Disposable.Swap slot = Disposables.swap();
        if (!session.track(command.correlationId(), slot)) {
            session.emit(frames.error(command.correlationId(), 409, "Command failed",
                    "a command with this correlationId is already waiting on this socket"));
        } else {
            Disposable subscription = claims.claimsOf(session.getLoginId())
                    .flatMap(userClaims -> bus.send(commandOf(command, busCorrelationId, userClaims), null))
                    .doFinally(signal -> session.untrack(command.correlationId(), slot))
                    .subscribe(
                            answer -> session.emit(frames.answer(command.correlationId(), bodyOf(answer))),
                            error -> session.emit(errorFrame(command.correlationId(), error)));
            slot.update(subscription);
        }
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
        body.put(EsqConstants.BIZ_KEY_CAPTURE, Boolean.FALSE);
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

    private String errorFrame(String correlationId, Throwable error) {
        int status;
        String detail = error.getMessage();
        if (error instanceof ResponseStatusException rse) {
            status = rse.getStatusCode().value();
            detail = rse.getReason();
        } else if (error instanceof TimeoutException) {
            status = 504;
        } else if (error instanceof AuthenticationException) {
            status = 403;
        } else if (error instanceof WebClientRequestException) {
            status = 503;
        } else {
            status = 500;
            log.error("POSTERN | command failed | {} | {}", correlationId, error.toString());
        }
        return frames.error(correlationId, status, "Command failed", detail);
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
