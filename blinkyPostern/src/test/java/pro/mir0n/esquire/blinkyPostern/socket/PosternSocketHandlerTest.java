package pro.mir0n.esquire.blinkyPostern.socket;

import io.micrometer.tracing.Span;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.reactivestreams.Publisher;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.HandshakeInfo;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.pacMan.PacManConstants;
import pro.mir0n.esquire.backend.messaging.biz.BizBusClient;
import pro.mir0n.esquire.backend.security.claims.ClaimsCache;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.netty.channel.AbortedException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PosternSocketHandlerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String UID = "5";

    private final AtomicInteger fetches = new AtomicInteger();
    private volatile List<String> rolesNow = List.of("SUPERVIZOR", "TREE", "BLINKY");
    private ClaimsCache claims;
    private BizBusClient bus;
    private PosternSocketHandler handler;
    private SimpleMeterRegistry registry;

    private final AtomicReference<CloseStatus> closedWith = new AtomicReference<>();
    private final List<String> sent = new CopyOnWriteArrayList<>();

    @BeforeEach
    void setUp() {
        claims = new ClaimsCache((loginId, span) -> {
            fetches.incrementAndGet();
            return Mono.just(new EsqUserClaims(loginId, UID, "1.5.", rolesNow, fetches.get()));
        }, 60000, "esq.biz.postern.oauth.total");
        bus = mock(BizBusClient.class);
        ReactiveJwtDecoder decoder = token -> decode(token);
        registry = new SimpleMeterRegistry();
        handler = new PosternSocketHandler(decoder, claims, bus, new PosternFrames(MAPPER), "BLINKY",
                new PosternMeters(registry, null), true, 0, 0);
    }

    private static Mono<Jwt> decode(String token) {
        Mono<Jwt> ret;
        if (token.startsWith("good:")) {
            ret = Mono.just(Jwt.withTokenValue(token).header("alg", "none").subject("s")
                    .claim(EsqConstants.JWT_CLAIM_PREFERRED_USERNAME, token.substring(5)).build());
        } else if (token.equals("nologin")) {
            ret = Mono.just(Jwt.withTokenValue(token).header("alg", "none").subject("s").build());
        } else {
            ret = Mono.error(new BadJwtException("bad"));
        }
        return ret;
    }

    private static WebSocketMessage text(String payload) {
        return new WebSocketMessage(WebSocketMessage.Type.TEXT,
                DefaultDataBufferFactory.sharedInstance.wrap(payload.getBytes(StandardCharsets.UTF_8)));
    }

    @SuppressWarnings("unchecked")
    private WebSocketSession socket(String authorization, Flux<WebSocketMessage> inbound) {
        HttpHeaders headers = new HttpHeaders();
        if (authorization != null) {
            headers.set(HttpHeaders.AUTHORIZATION, authorization);
        }
        WebSocketSession ret = mock(WebSocketSession.class);
        when(ret.getId()).thenReturn("s1");
        when(ret.getHandshakeInfo()).thenReturn(
                new HandshakeInfo(URI.create("ws://localhost/socket"), headers, Mono.empty(), null));
        when(ret.close(any(CloseStatus.class))).thenAnswer(inv -> {
            closedWith.set(inv.getArgument(0));
            return Mono.empty();
        });
        when(ret.receive()).thenReturn(inbound);
        when(ret.textMessage(any(String.class))).thenAnswer(inv -> text(inv.getArgument(0)));
        when(ret.send(any())).thenAnswer(inv -> {
            Publisher<WebSocketMessage> frames = inv.getArgument(0);
            return Flux.from(frames).doOnNext(m -> sent.add(m.getPayloadAsText())).then();
        });
        return ret;
    }

    private static String command(String correlationId) {
        return "{\"correlationId\":\"" + correlationId + "\",\"op\":\"esq-acct\",\"kind\":52,\"id\":\"11\","
                + "\"fields\":{\"typeId\":1,\"amount\":5}}";
    }

    private static RodEvent answer(RodEvent command) {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_STATUS, 200);
        body.put(EsqConstants.BIZ_KEY_RESULT, Map.of("id", "t-1"));
        return new RodEvent(null, command.kind(), command.entityId(), null, null, 0L, command.correlationId(),
                command.requestId(), null, "paacman.0", BusConstants.MSG_TYPE_RESPONSE, body);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> frame(String text) {
        Map<String, Object> ret;
        try {
            ret = MAPPER.readValue(text, Map.class);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return ret;
    }

    private double commands(String op, int status) {
        double ret = 0;
        io.micrometer.core.instrument.Counter counter = registry.find("esq.postern.commands.total")
                .tag("op", op).tag("status", String.valueOf(status)).counter();
        if (counter != null) {
            ret = counter.count();
        }
        return ret;
    }

    private long timed(String name) {
        long ret = 0;
        io.micrometer.core.instrument.Timer timer = registry.find(name).tag("op", PacManConstants.BIZ_OP_ACCT).timer();
        if (timer != null) {
            ret = timer.count();
        }
        return ret;
    }

    private double openSockets() {
        return registry.get("esq.postern.sockets").gauge().value();
    }

    private void refusedWith(String authorization, String reasonPart) {
        handler.handle(socket(authorization, Flux.empty())).block(Duration.ofSeconds(5));
        CloseStatus status = closedWith.get();
        assertNotNull(status, "the socket must be closed");
        assertEquals(CloseStatus.POLICY_VIOLATION.getCode(), status.getCode());
        assertTrue(status.getReason().contains(reasonPart), status.getReason());
        verifyNoInteractions(bus);
    }

    @Test
    @DisplayName("no token: refused, closed 1008")
    void noToken() {
        refusedWith(null, "no token");
    }

    @Test
    @DisplayName("a token that does not check out: refused, closed 1008")
    void badToken() {
        refusedWith("Bearer junk", "not valid");
    }

    @Test
    @DisplayName("a token with no login id: refused, closed 1008")
    void noLogin() {
        refusedWith("Bearer nologin", "no login id");
    }

    @Test
    @DisplayName("a caller without the app role: refused, closed 1008, naming the role")
    void noAppRole() {
        rolesNow = List.of("SUPERVIZOR", "TREE");
        refusedWith("Bearer good:mainadmin", "no BLINKY role");
    }

    @Test
    @DisplayName("keySmith failing at sign-in is the server's fault: closed 1011")
    void claimsDown() {
        ClaimsCache down = new ClaimsCache((loginId, span) -> Mono.error(new IllegalStateException("keySmith down")), 60000,
                "esq.biz.postern.oauth.total");
        PosternSocketHandler h = new PosternSocketHandler(token -> decode(token), down, bus,
                new PosternFrames(MAPPER), "BLINKY", PosternMeters.off(), true, 0, 0);
        h.handle(socket("Bearer good:mainadmin", Flux.empty())).block(Duration.ofSeconds(5));
        assertEquals(CloseStatus.SERVER_ERROR.getCode(), closedWith.get().getCode());
    }

    @Test
    @DisplayName("a command goes on the bus with a fresh 32-character correlation id and the caller's claims; the "
            + "answer comes back with the client's id")
    void command() {
        AtomicReference<RodEvent> onBus = new AtomicReference<>();
        when(bus.send(any(), any())).thenAnswer(inv -> {
            RodEvent command = inv.getArgument(0);
            onBus.set(command);
            return Mono.just(answer(command));
        });
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")))))
                .block(Duration.ofSeconds(5));

        RodEvent command = onBus.get();
        assertNotNull(command);
        assertEquals(32, command.correlationId().length());
        assertEquals(52, command.kind());
        assertEquals("11", command.entityId());
        assertEquals(UID, command.uid());
        assertEquals(PacManConstants.BIZ_OP_ACCT, command.body().get(EsqConstants.BIZ_KEY_OPERATION));
        assertEquals("1.5.", command.body().get(EsqConstants.BIZ_KEY_ROOT_PATH));
        assertEquals(rolesNow, command.body().get(EsqConstants.BIZ_KEY_ROLES));

        assertEquals(1, sent.size());
        Map<String, Object> answer = frame(sent.get(0));
        assertEquals("c-1", answer.get("correlationId"));
        assertEquals(200, answer.get("status"));
        assertNull(closedWith.get(), "a served socket is not closed by the postern");
    }

    @Test
    @DisplayName("the same correlation id twice in flight: the second answers 409, the first still waits")
    void duplicate() {
        when(bus.send(any(), any())).thenReturn(Mono.never());
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")), text(command("c-1")))))
                .block(Duration.ofSeconds(5));
        verify(bus, times(1)).send(any(), any());
        assertEquals(1, sent.size());
        Map<String, Object> refused = frame(sent.get(0));
        assertEquals("c-1", refused.get("correlationId"));
        assertEquals(409, refused.get("status"));
    }

    @Test
    @DisplayName("a bad frame answers an error frame and the next command is still served")
    void badFrameThenCommand() {
        when(bus.send(any(), any())).thenAnswer(inv -> Mono.just(answer(inv.getArgument(0))));
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text("nope"), text(command("c-2")))))
                .block(Duration.ofSeconds(5));
        assertEquals(2, sent.size());
        assertEquals(400, frame(sent.get(0)).get("status"));
        assertEquals("c-2", frame(sent.get(1)).get("correlationId"));
        assertEquals(200, frame(sent.get(1)).get("status"));
    }

    @Test
    @DisplayName("the app role taken away after sign-in: the next command answers 403 and does not reach the bus")
    void roleTakenAway() {
        Flux<WebSocketMessage> inbound = Flux.defer(() -> {
            rolesNow = List.of("SUPERVIZOR", "TREE");
            claims.evict(UID);
            return Flux.just(text(command("c-3")));
        });
        handler.handle(socket("Bearer good:mainadmin", inbound)).block(Duration.ofSeconds(5));
        verifyNoInteractions(bus);
        assertEquals(1, sent.size());
        Map<String, Object> refused = frame(sent.get(0));
        assertEquals("c-3", refused.get("correlationId"));
        assertEquals(403, refused.get("status"));
    }

    @Test
    @DisplayName("a served socket the client drops is not a sign-in failure: no 1011, the handler ends quietly")
    void droppedWhileServed() {
        WebSocketSession dropped = socket("Bearer good:mainadmin",
                Flux.error(new AbortedException("Connection has been closed")));
        doReturn(Mono.error(new AbortedException("Connection has been closed"))).when(dropped).send(any());
        handler.handle(dropped).block(Duration.ofSeconds(5));
        assertNull(closedWith.get(), "a dropped socket is not closed by the refusal path");
        verifyNoInteractions(bus);
    }

    @Test
    @DisplayName("meters: an answered command counts under its status and records the outer and the bus times; "
            + "the socket gauge is back to 0 once the socket ends")
    void metersOnCommand() {
        when(bus.send(any(), any())).thenAnswer(inv -> Mono.just(answer(inv.getArgument(0))));
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")))))
                .block(Duration.ofSeconds(5));
        assertEquals(1.0, commands(PacManConstants.BIZ_OP_ACCT, 200));
        assertEquals(1, timed("esq.postern.outer"));
        assertEquals(1, timed("esq.postern.inner"));
        assertEquals(0.0, openSockets());
    }

    @Test
    @DisplayName("service times: the bus command asks paacMan for them (capture on)")
    void serviceTimesAsked() {
        AtomicReference<RodEvent> onBus = new AtomicReference<>();
        when(bus.send(any(), any())).thenAnswer(inv -> {
            onBus.set(inv.getArgument(0));
            return Mono.just(answer(inv.getArgument(0)));
        });
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")))))
                .block(Duration.ofSeconds(5));
        assertEquals(Boolean.TRUE, onBus.get().body().get(EsqConstants.BIZ_KEY_CAPTURE));
    }

    @Test
    @DisplayName("meters: a bad frame counts under op bad-frame, never under the op the client sent")
    void metersOnBadFrame() {
        String notMoney = "{\"correlationId\":\"c-9\",\"op\":\"anything-at-all\",\"kind\":52,\"id\":\"11\"}";
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text("nope"), text(notMoney))))
                .block(Duration.ofSeconds(5));
        assertEquals(1.0, commands("bad-frame", 400));
        assertEquals(1.0, commands("bad-frame", 403));
        assertNull(registry.find("esq.postern.commands.total").tag("op", "anything-at-all").counter());
        verifyNoInteractions(bus);
    }

    @Test
    @DisplayName("meters: a refused command and a duplicate count under their status; no bus time for either")
    void metersOnRefused() {
        when(bus.send(any(), any())).thenReturn(Mono.never());
        handler.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")), text(command("c-1")))))
                .block(Duration.ofSeconds(5));
        assertEquals(1.0, commands(PacManConstants.BIZ_OP_ACCT, 409));
        assertEquals(0, timed("esq.postern.inner"));
    }

    @Test
    @DisplayName("tracing: the bus correlation id is the command span's trace id, so paacMan's spans join its trace; "
            + "the span goes to the bus client and ends with the answer's status")
    void busCorrelationIdIsTheTraceId() {
        String traceId = "4bf92f3577b34da6a3ce929d0e0e4736";
        io.micrometer.tracing.TraceContext context = mock(io.micrometer.tracing.TraceContext.class);
        when(context.traceId()).thenReturn(traceId);
        io.micrometer.tracing.Span span = mock(io.micrometer.tracing.Span.class, RETURNS_SELF);
        when(span.context()).thenReturn(context);
        io.micrometer.tracing.Tracer tracer = mock(io.micrometer.tracing.Tracer.class);
        when(tracer.nextSpan()).thenReturn(span);
        PosternSocketHandler traced = new PosternSocketHandler(token -> decode(token), claims, bus,
                new PosternFrames(MAPPER), "BLINKY", new PosternMeters(null, tracer), true, 0, 0);
        AtomicReference<RodEvent> onBus = new AtomicReference<>();
        when(bus.send(any(), any())).thenAnswer(inv -> {
            onBus.set(inv.getArgument(0));
            return Mono.just(answer(inv.getArgument(0)));
        });

        traced.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")))))
                .block(Duration.ofSeconds(5));

        assertEquals(traceId, onBus.get().correlationId());
        verify(bus).send(any(), eq(span));
        verify(span).tag("esq.status", "200");
        verify(span).end();
    }

    @Test
    @DisplayName("tracing: a command still waiting when its socket closes ends its span as cancelled, and is not counted")
    void cancelledCommandEndsItsSpan() {
        io.micrometer.tracing.TraceContext context = mock(io.micrometer.tracing.TraceContext.class);
        when(context.traceId()).thenReturn("4bf92f3577b34da6a3ce929d0e0e4736");
        io.micrometer.tracing.Span span = mock(io.micrometer.tracing.Span.class, RETURNS_SELF);
        when(span.context()).thenReturn(context);
        io.micrometer.tracing.Tracer tracer = mock(io.micrometer.tracing.Tracer.class);
        when(tracer.nextSpan()).thenReturn(span);
        PosternSocketHandler traced = new PosternSocketHandler(token -> decode(token), claims, bus,
                new PosternFrames(MAPPER), "BLINKY", new PosternMeters(registry, tracer), true, 0, 0);
        when(bus.send(any(), any())).thenReturn(Mono.never());

        traced.handle(socket("Bearer good:mainadmin", Flux.just(text(command("c-1")))))
                .block(Duration.ofSeconds(5));

        verify(span).tag("esq.status", "cancelled");
        verify(span).end();
        assertEquals(0.0, commands(PacManConstants.BIZ_OP_ACCT, 200));
        assertTrue(sent.isEmpty(), "no answer frame for a cancelled command");
    }

    private PosternSocketHandler limited(int maxInFlight, long overLimitWaitMs) {
        return new PosternSocketHandler(token -> decode(token), claims, bus, new PosternFrames(MAPPER), "BLINKY",
                new PosternMeters(registry, null), true, maxInFlight, overLimitWaitMs);
    }

    //xxx: the inbound stays open after the frames -- a completed inbound closes the socket and drops what is held
    private static Flux<WebSocketMessage> openWith(String... correlationIds) {
        List<WebSocketMessage> messages = new ArrayList<>();
        for (String id : correlationIds) {
            messages.add(text(command(id)));
        }
        return Flux.fromIterable(messages).concatWith(Mono.never());
    }

    @Test
    @DisplayName("limit: a command over the socket's limit is held, and goes on the bus when the first one's answer comes")
    void heldUntilAPlaceFrees() {
        Sinks.One<RodEvent> first = Sinks.one();
        AtomicInteger calls = new AtomicInteger();
        when(bus.send(any(), any())).thenAnswer(inv -> {
            RodEvent command = inv.getArgument(0);
            return calls.incrementAndGet() == 1 ? first.asMono() : Mono.just(answer(command));
        });
        reactor.core.Disposable running = limited(1, 0)
                .handle(socket("Bearer good:mainadmin", openWith("c-1", "c-2"))).subscribe();
        try {
            verify(bus, timeout(2000).times(1)).send(any(), any());
            assertEquals(0, sent.size(), "c-2 is held while c-1 is on the bus");

            first.tryEmitValue(answer(new RodEvent(null, 52, "11", null, null, 0L, "x", "r", null, null,
                    BusConstants.MSG_TYPE_REQUEST, Map.of())));

            verify(bus, timeout(2000).times(2)).send(any(), any());
            assertTimeout(Duration.ofSeconds(2), () -> {
                while (sent.size() < 2) {
                    Thread.sleep(10);
                }
            });
            assertEquals(200, frame(sent.get(0)).get("status"));
            assertEquals(200, frame(sent.get(1)).get("status"));
        } finally {
            running.dispose();
        }
    }

    @Test
    @DisplayName("limit: with a wait, a command still held when it runs out is answered 429 and never reaches the bus")
    void heldTooLongIs429() {
        when(bus.send(any(), any())).thenReturn(Mono.never());
        reactor.core.Disposable running = limited(1, 100)
                .handle(socket("Bearer good:mainadmin", openWith("c-1", "c-2"))).subscribe();
        try {
            assertTimeout(Duration.ofSeconds(3), () -> {
                while (sent.isEmpty()) {
                    Thread.sleep(10);
                }
            });
            Map<String, Object> refused = frame(sent.get(0));
            assertEquals("c-2", refused.get("correlationId"));
            assertEquals(429, refused.get("status"));
            verify(bus, times(1)).send(any(), any());
            assertEquals(1.0, commands(PacManConstants.BIZ_OP_ACCT, 429));
        } finally {
            running.dispose();
        }
    }
}
