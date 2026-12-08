/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: IBlinkyClient on the JDK WebSocket -- the Bearer token on the upgrade, a
 *                   correlation id per command, the answers matched back by it, the sends put in a line; the
 *                   HttpClient pinned to HTTP/1.1
 * 11/29/2026 mir0n  v2.0.4 -- send(): the command waits in the map before the closed check; the deadline is
 *                   orTimeout(), and its TimeoutException becomes the BlinkyException 'no answer within N ms';
 *                   closed() returns a copy; BlinkyCommand, BlinkyAnswer and BlinkyClosed from blinky.dto
 */

package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import pro.mir0n.esquire.blinky.dto.BlinkyClosed;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * The client on the JDK's WebSocket: the token goes on the upgrade request, each command gets a correlation
 * id of its own, and the answers are matched back by it. The sends are put in a line, as the JDK socket takes
 * one send at a time.
 */
public class BlinkyClient implements IBlinkyClient, WebSocket.Listener {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);

    private final BlinkyFrames frames = new BlinkyFrames();
    private final Map<String, CompletableFuture<BlinkyAnswer>> waiting = new ConcurrentHashMap<>();
    private final CompletableFuture<BlinkyClosed> closed = new CompletableFuture<>();
    private final AtomicLong counter = new AtomicLong();
    private final String prefix = Long.toString(System.nanoTime(), 36) + "-";
    private final long answerTimeoutMs;
    private final Consumer<BlinkyAnswer> unmatched;
    private final StringBuilder partial = new StringBuilder();
    private WebSocket socket;
    private CompletableFuture<WebSocket> lastSend;

    private BlinkyClient(long answerTimeoutMs, Consumer<BlinkyAnswer> unmatched) {
        this.answerTimeoutMs = answerTimeoutMs;
        this.unmatched = unmatched;
    }

    //xxx: unmatched gets the frames no command waits for (an error frame for a frame the postern could not
    // read); it may be null
    public static BlinkyClient connect(URI socketUri, BlinkySignIn signIn, Duration answerTimeout,
                                       Consumer<BlinkyAnswer> unmatched) {
        HttpClient http = httpClient();
        return open(http, socketUri, signIn.token(http), answerTimeout, unmatched);
    }

    public static BlinkyClient open(URI socketUri, String token, Duration answerTimeout,
                                    Consumer<BlinkyAnswer> unmatched) {
        HttpClient http = httpClient();
        return open(http, socketUri, token, answerTimeout, unmatched);
    }

    //xxx: HTTP/1.1 pinned -- the JDK client's HTTP/2 upgrade breaks on ingress-nginx (the token POST comes back
    // as "chunked transfer encoding, state: READING_LENGTH"); the socket upgrade is HTTP/1.1 anyway
    private static HttpClient httpClient() {
        return HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(CONNECT_TIMEOUT).build();
    }

    private static BlinkyClient open(HttpClient http, URI socketUri, String token, Duration answerTimeout,
                                     Consumer<BlinkyAnswer> unmatched) {
        BlinkyClient ret = new BlinkyClient(answerTimeout.toMillis(), unmatched);
        try {
            WebSocket socket = http.newWebSocketBuilder()
                    .connectTimeout(CONNECT_TIMEOUT)
                    .header("Authorization", "Bearer " + token)
                    .buildAsync(socketUri, ret)
                    .get(CONNECT_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            ret.opened(socket);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BlinkyException("interrupted while opening the socket", e);
        } catch (Exception e) {
            throw new BlinkyException("the socket at " + socketUri + " would not open: " + e, e);
        }
        return ret;
    }

    private synchronized void opened(WebSocket webSocket) {
        this.socket = webSocket;
        this.lastSend = CompletableFuture.completedFuture(webSocket);
    }

    @Override
    public CompletableFuture<BlinkyAnswer> send(BlinkyCommand command) {
        String correlationId = prefix + counter.incrementAndGet();
        CompletableFuture<BlinkyAnswer> waits = new CompletableFuture<>();
        //xxx: waiting BEFORE the send -- a fast answer must find its correlation id
        waiting.put(correlationId, waits);
        waits.whenComplete((answer, error) -> waiting.remove(correlationId));
        //xxx: the closed check comes AFTER the put -- a close racing this send either finds the command in the
        // map or is seen here, so the command fails as closed, not as no answer
        if (closed.isDone()) {
            waits.completeExceptionally(new BlinkyException("the socket is closed: " + closed.join()));
        } else {
            waits.orTimeout(answerTimeoutMs, TimeUnit.MILLISECONDS);
            queue(frames.commandFrame(correlationId, command), correlationId);
        }
        return waits.exceptionallyCompose(error -> CompletableFuture.failedFuture(answerError(error, correlationId)));
    }

    private Throwable answerError(Throwable error, String correlationId) {
        Throwable ret = error;
        if (error instanceof TimeoutException) {
            ret = new BlinkyException("no answer within " + answerTimeoutMs + " ms: " + correlationId);
        }
        return ret;
    }

    //xxx: the JDK socket refuses a send while the one before is still going, so each send waits for the last
    private synchronized void queue(String frame, String correlationId) {
        lastSend = lastSend
                .thenCompose(ws -> ws.sendText(frame, true))
                .whenComplete((ws, error) -> failIfNotSent(correlationId, error));
    }

    private void failIfNotSent(String correlationId, Throwable error) {
        if (error != null) {
            CompletableFuture<BlinkyAnswer> command = waiting.remove(correlationId);
            if (command != null) {
                command.completeExceptionally(new BlinkyException("the command was not sent: " + error, error));
            }
        }
    }

    //xxx: a copy -- a caller that times it out or completes it must not mark this socket closed, or close() would
    // skip the close frame and the postern would see the connection dropped
    @Override
    public CompletableFuture<BlinkyClosed> closed() {
        return closed.copy();
    }

    @Override
    public void close() {
        WebSocket ws;
        synchronized (this) {
            ws = socket;
        }
        if (ws != null && !closed.isDone()) {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "done");
        }
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        webSocket.request(1);
    }

    //xxx: a frame may come in parts -- only the last part completes it
    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        String text = null;
        synchronized (partial) {
            partial.append(data);
            if (last) {
                text = partial.toString();
                partial.setLength(0);
            }
        }
        if (text != null) {
            onFrame(text);
        }
        webSocket.request(1);
        return null;
    }

    private void onFrame(String text) {
        BlinkyAnswer answer = frames.answerOf(text);
        CompletableFuture<BlinkyAnswer> command = null;
        if (answer.correlationId() != null) {
            command = waiting.remove(answer.correlationId());
        }
        if (command != null) {
            command.complete(answer);
        } else if (unmatched != null) {
            unmatched.accept(answer);
        }
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        finish(new BlinkyClosed(statusCode, reason));
        return null;
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        finish(new BlinkyClosed(BlinkyClosed.BROKEN, String.valueOf(error)));
    }

    //xxx: a socket gone takes its commands with it -- each waiting one fails with the close
    private void finish(BlinkyClosed how) {
        if (closed.complete(how)) {
            List<CompletableFuture<BlinkyAnswer>> commands = new ArrayList<>(waiting.values());
            waiting.clear();
            for (CompletableFuture<BlinkyAnswer> command : commands) {
                command.completeExceptionally(new BlinkyException("the socket closed: " + how.code() + " "
                        + how.reason()));
            }
        }
    }
}
