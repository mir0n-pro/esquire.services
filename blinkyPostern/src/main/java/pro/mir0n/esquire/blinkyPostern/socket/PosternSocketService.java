/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: a WebSocketService around the plain one -- the PosternSignIn from the exchange
 *                   attributes goes on to the WebSocket session attributes
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.reactive.socket.server.WebSocketService;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * The upgrade around a plain WebSocketService: the {@link PosternSignIn} that {@link PosternSignInFilter} put on
 * the exchange goes on to the WebSocket session before the handler runs.
 */
public class PosternSocketService implements WebSocketService {

    private final WebSocketService delegate;

    public PosternSocketService(WebSocketService delegate) {
        this.delegate = delegate;
    }

    //xxx: not HandshakeWebSocketService's session attribute predicate -- that copies from the WebSession, and a
    // WebSession per socket would be a server session and a cookie for nothing
    @Override
    public Mono<Void> handleRequest(ServerWebExchange exchange, WebSocketHandler handler) {
        Object signIn = exchange.getAttribute(PosternSignInFilter.SIGN_IN);
        return delegate.handleRequest(exchange, socket -> signedIn(socket, signIn, handler));
    }

    private static Mono<Void> signedIn(WebSocketSession socket, Object signIn, WebSocketHandler handler) {
        if (signIn != null) {
            socket.getAttributes().put(PosternSignInFilter.SIGN_IN, signIn);
        }
        return handler.handle(socket);
    }
}
