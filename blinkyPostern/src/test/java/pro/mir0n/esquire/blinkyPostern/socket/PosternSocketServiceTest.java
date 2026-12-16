package pro.mir0n.esquire.blinkyPostern.socket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.reactive.socket.server.WebSocketService;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PosternSocketServiceTest {

    private final Map<String, Object> socketAttributes = new HashMap<>();
    private final AtomicReference<Object> seenByHandler = new AtomicReference<>();

    private void upgrade(MockServerWebExchange exchange) {
        WebSocketSession socket = mock(WebSocketSession.class);
        when(socket.getAttributes()).thenReturn(socketAttributes);
        WebSocketService plain = (ex, handler) -> handler.handle(socket);
        WebSocketHandler handler = session -> {
            seenByHandler.set(session.getAttributes().get(PosternSignInFilter.SIGN_IN));
            return Mono.empty();
        };
        new PosternSocketService(plain).handleRequest(exchange, handler).block(Duration.ofSeconds(5));
    }

    @Test
    @DisplayName("the sign-in on the exchange is on the WebSocket session when the handler runs")
    void signInHandedOn() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/socket"));
        PosternSignIn signIn = new PosternSignIn("mainadmin", Instant.parse("2030-01-01T00:00:00Z"), false);
        exchange.getAttributes().put(PosternSignInFilter.SIGN_IN, signIn);
        upgrade(exchange);
        assertEquals(signIn, seenByHandler.get());
    }

    @Test
    @DisplayName("no sign-in on the exchange: none on the WebSocket session")
    void noSignIn() {
        upgrade(MockServerWebExchange.from(MockServerHttpRequest.get("/socket")));
        assertNull(seenByHandler.get());
        assertFalse(socketAttributes.containsKey(PosternSignInFilter.SIGN_IN));
    }
}
