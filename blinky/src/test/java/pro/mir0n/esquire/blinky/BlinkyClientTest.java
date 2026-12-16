package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import pro.mir0n.esquire.blinky.dto.BlinkyClosed;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;
import reactor.netty.http.websocket.WebsocketInbound;
import reactor.netty.http.websocket.WebsocketOutbound;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BlinkyClientTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private DisposableServer server;
    private final AtomicReference<String> authorization = new AtomicReference<>();

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.disposeNow();
        }
    }

    private interface Behaviour {
        Publisher<Void> run(WebsocketInbound in, WebsocketOutbound out);
    }

    private URI refusing(int status, String reason) {
        server = HttpServer.create().port(0)
                .route(routes -> routes.get("/socket", (request, response) ->
                        response.status(status).sendString(Mono.just(reason))))
                .bindNow();
        return URI.create("ws://localhost:" + server.port() + "/socket");
    }

    private URI start(Behaviour behaviour) {
        server = HttpServer.create().port(0)
                .route(routes -> routes.get("/socket", (request, response) -> {
                    authorization.set(request.requestHeaders().get("Authorization"));
                    return response.sendWebsocket(behaviour::run);
                }))
                .bindNow();
        return URI.create("ws://localhost:" + server.port() + "/socket");
    }

    @SuppressWarnings("unchecked")
    private static String idOf(String frame) {
        String ret;
        try {
            ret = String.valueOf(MAPPER.readValue(frame, Map.class).get("correlationId"));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return ret;
    }

    private static String answerFor(String correlationId, int n) {
        return "{\"correlationId\":\"" + correlationId + "\",\"status\":200,\"result\":{\"n\":" + n + "}}";
    }

    private static BlinkyCommand command(int n) {
        return BlinkyCommand.money(52, "a" + n, Map.of("amount", n));
    }

    @Test
    @DisplayName("the token goes on the upgrade request; three answers in reverse order each reach their own command")
    void answersInAnyOrder() {
        //xxx: no take() on the inbound -- cancelling it closes the connection before the answers go out
        URI uri = start((in, out) -> out.sendString(in.receive().asString().buffer(3)
                .concatMap(frames -> {
                    List<String> answers = new ArrayList<>();
                    for (int i = 0; i < frames.size(); i++) {
                        answers.add(answerFor(idOf(frames.get(i)), i));
                    }
                    Collections.reverse(answers);
                    return Flux.fromIterable(answers);
                })).then(Mono.never()));
        try (BlinkyClient client = BlinkyClient.open(uri, "tok-1", Duration.ofSeconds(5), null)) {
            List<CompletableFuture<BlinkyAnswer>> answers = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                answers.add(client.send(command(i)));
            }
            for (int i = 0; i < 3; i++) {
                BlinkyAnswer answer = answers.get(i).orTimeout(5, TimeUnit.SECONDS).join();
                assertTrue(answer.isOk());
                assertEquals(i, answer.result().get("n"));
            }
        }
        assertEquals("Bearer tok-1", authorization.get());
    }

    @Test
    @DisplayName("renew sends a token frame on the open socket, and its answer comes back on the renewal's future")
    void renew() {
        AtomicReference<String> seen = new AtomicReference<>();
        URI uri = start((in, out) -> out.sendString(in.receive().asString()
                .map(frame -> {
                    seen.set(frame);
                    return "{\"correlationId\":\"" + idOf(frame) + "\",\"status\":200,"
                            + "\"result\":{\"expiresAt\":1893456000}}";
                })).then(Mono.never()));
        try (BlinkyClient client = BlinkyClient.open(uri, "tok-1", Duration.ofSeconds(5), null)) {
            BlinkyAnswer answer = client.renew("tok-2").orTimeout(5, TimeUnit.SECONDS).join();
            assertTrue(answer.isOk());
            assertEquals(1893456000L, ((Number) answer.result().get("expiresAt")).longValue());
        }
        assertTrue(seen.get().contains("\"op\":\"token\""), seen.get());
        assertTrue(seen.get().contains("\"token\":\"tok-2\""), seen.get());
    }

    @Test
    @DisplayName("auto renewal: a renewal answered 503 is tried again after the retry wait, while the token in "
            + "force lasts")
    void renewalRetried() {
        List<Long> tokenFramesAt = new CopyOnWriteArrayList<>();
        server = HttpServer.create().port(0)
                .route(routes -> routes
                        .post("/token", (request, response) -> response.sendString(Mono.just(
                                "{\"access_token\":\"" + jwtExpiringIn(4) + "\"}")))
                        .get("/socket", (request, response) -> response.sendWebsocket((in, out) ->
                                out.sendString(in.receive().asString().map(frame -> {
                                    tokenFramesAt.add(System.currentTimeMillis());
                                    int status = 200;
                                    if (tokenFramesAt.size() == 1) {
                                        status = 503;
                                    }
                                    return "{\"correlationId\":\"" + idOf(frame) + "\",\"status\":" + status
                                            + ",\"result\":{}}";
                                })).then(Mono.never()))))
                .bindNow();
        BlinkySignIn signIn = BlinkySignIn.password("http://localhost:" + server.port() + "/token", "u", "p");
        URI uri = URI.create("ws://localhost:" + server.port() + "/socket");
        try (BlinkyClient client = BlinkyClient.connect(uri, signIn, Duration.ofSeconds(5), null)) {
            client.retryRenewalAfter(300);
            long deadline = System.currentTimeMillis() + 10_000;
            while (tokenFramesAt.size() < 2 && System.currentTimeMillis() < deadline) {
                Thread.sleep(200);
            }
            assertEquals(2, tokenFramesAt.size(), "the renewal answered 503 is tried again");
            long gap = tokenFramesAt.get(1) - tokenFramesAt.get(0);
            assertTrue(gap >= 250 && gap < 1_500, "retried after the retry wait: " + gap);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String jwtExpiringIn(long seconds) {
        java.util.Base64.Encoder encoder = java.util.Base64.getUrlEncoder().withoutPadding();
        long exp = System.currentTimeMillis() / 1000 + seconds;
        return encoder.encodeToString("{\"alg\":\"none\"}".getBytes())
                + "." + encoder.encodeToString(("{\"exp\":" + exp + "}").getBytes()) + ".sig";
    }

    @Test
    @DisplayName("a sign-in refused before the upgrade: the connect fails with the HTTP status and the reason")
    void refusedSignIn() {
        URI uri = refusing(403, "sign-in refused: mainadmin has no BLINKY role");
        BlinkyRefusedException e = assertThrows(BlinkyRefusedException.class,
                () -> BlinkyClient.open(uri, "tok-2", Duration.ofSeconds(5), null));
        assertEquals(403, e.getStatus());
        assertEquals("sign-in refused: mainadmin has no BLINKY role", e.getReason());
    }

    @Test
    @DisplayName("the postern closing the socket shows on closed() with the code and reason; a command then fails")
    void closedByPostern() {
        URI uri = start((in, out) -> out.sendClose(1008, "token expired"));
        try (BlinkyClient client = BlinkyClient.open(uri, "tok-2", Duration.ofSeconds(5), null)) {
            BlinkyClosed how = client.closed().orTimeout(5, TimeUnit.SECONDS).join();
            assertEquals(BlinkyClosed.REFUSED, how.code());
            assertEquals("token expired", how.reason());
            CompletionException e = assertThrows(CompletionException.class, () -> client.send(command(0)).join());
            assertInstanceOf(BlinkyException.class, e.getCause());
        }
    }

    @Test
    @DisplayName("a socket closed under a command fails the command with the close")
    void closedUnderCommand() {
        URI uri = start((in, out) -> in.receive().asString().concatMap(frame -> out.sendClose(1011, "gone")).then());
        try (BlinkyClient client = BlinkyClient.open(uri, "tok-3", Duration.ofSeconds(5), null)) {
            CompletableFuture<BlinkyAnswer> answer = client.send(command(0));
            CompletionException e = assertThrows(CompletionException.class,
                    () -> answer.orTimeout(5, TimeUnit.SECONDS).join());
            assertInstanceOf(BlinkyException.class, e.getCause());
            assertTrue(e.getCause().getMessage().contains("1011"), e.getCause().getMessage());
        }
    }

    @Test
    @DisplayName("no answer in time is a BlinkyException, not a bare timeout")
    void noAnswerInTime() {
        URI uri = start((in, out) -> in.receive().then(Mono.never()));
        try (BlinkyClient client = BlinkyClient.open(uri, "tok-4", Duration.ofMillis(300), null)) {
            CompletionException e = assertThrows(CompletionException.class, () -> client.send(command(0)).join());
            assertInstanceOf(BlinkyException.class, e.getCause());
            assertTrue(e.getCause().getMessage().startsWith("no answer within 300 ms"), e.getCause().getMessage());
        }
    }

    @Test
    @DisplayName("an error frame with no correlation id goes to the unmatched callback")
    void unmatchedFrame() {
        List<BlinkyAnswer> unmatched = new CopyOnWriteArrayList<>();
        URI uri = start((in, out) -> out.sendString(in.receive().asString()
                .concatMap(frame -> Flux.just("{\"status\":400,\"problem\":{\"detail\":\"bad\"}}",
                        answerFor(idOf(frame), 7)))).then(Mono.never()));
        try (BlinkyClient client = BlinkyClient.open(uri, "tok-5", Duration.ofSeconds(5), unmatched::add)) {
            BlinkyAnswer answer = client.send(command(0)).orTimeout(5, TimeUnit.SECONDS).join();
            assertEquals(7, answer.result().get("n"));
        }
        assertEquals(1, unmatched.size());
        assertEquals(400, unmatched.get(0).status());
    }

    @Test
    @DisplayName("closed() hands out a copy: a caller that completes it does not stop close() sending the close frame")
    void closedIsACopy() {
        AtomicReference<Integer> closeCode = new AtomicReference<>();
        URI uri = start((in, out) -> in.receiveCloseStatus()
                .doOnNext(status -> closeCode.set(status.code()))
                .then());
        BlinkyClient client = BlinkyClient.open(uri, "tok-1", Duration.ofSeconds(5), null);
        client.closed().complete(new BlinkyClosed(BlinkyClosed.BROKEN, "a caller's own value"));
        assertFalse(client.closed().isDone());
        client.close();
        BlinkyClosed how = client.closed().orTimeout(5, TimeUnit.SECONDS).join();
        assertEquals(BlinkyClosed.NORMAL, how.code());
        assertEquals(BlinkyClosed.NORMAL, closeCode.get());
    }
}
