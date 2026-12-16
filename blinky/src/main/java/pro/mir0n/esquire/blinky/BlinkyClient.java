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
 * 12/11/2026 mir0n  v2.0.5 -- connect() renews the token on the open socket: 60 s before its exp, or halfway through
 *                   what is left when that is later; a renewal that fails on the way is tried again every 10 s while the
 *                   token lasts, a refused one is not; renew(token) sends the token frame; openWithCertificate(): a
 *                   wss:// socket with a client certificate and no token; a refused upgrade throws
 *                   BlinkyRefusedException with the status and the reason
 */

package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import pro.mir0n.esquire.blinky.dto.BlinkyClosed;
import javax.net.ssl.SSLContext;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * The client on the JDK's WebSocket: the token goes on the upgrade request, each command gets a correlation
 * id of its own, and the answers are matched back by it. The sends are put in a line, as the JDK socket takes
 * one send at a time. Connected with a sign-in, it renews the token on the open socket before it expires: 60 s
 * before, or halfway through what is left when that is later. A renewal that fails on the way (no token, no
 * answer, a 5xx) is tried again every 10 s while the token in force lasts; one the postern refuses is not.
 */
public class BlinkyClient implements IBlinkyClient, WebSocket.Listener {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final long RENEW_LEAD_MS = 60_000L;
    private static final long RENEW_RETRY_MS = 10_000L;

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
    private ScheduledExecutorService renewer;
    private long tokenExpMs;
    private long renewRetryMs = RENEW_RETRY_MS;

    private BlinkyClient(long answerTimeoutMs, Consumer<BlinkyAnswer> unmatched) {
        this.answerTimeoutMs = answerTimeoutMs;
        this.unmatched = unmatched;
    }

    //xxx: unmatched gets the frames no command waits for (an error frame for a frame the postern could not
    // read); it may be null
    public static BlinkyClient connect(URI socketUri, BlinkySignIn signIn, Duration answerTimeout,
                                       Consumer<BlinkyAnswer> unmatched) {
        HttpClient http = httpClient();
        String token = signIn.token(http);
        BlinkyClient ret = open(http, socketUri, token, answerTimeout, unmatched);
        ret.renewWith(http, signIn, token);
        return ret;
    }

    public static BlinkyClient open(URI socketUri, String token, Duration answerTimeout,
                                    Consumer<BlinkyAnswer> unmatched) {
        HttpClient http = httpClient();
        return open(http, socketUri, token, answerTimeout, unmatched);
    }

    //xxx: no token at all -- the postern takes the certificate only from a request with no Authorization;
    // a wss:// socket, and the connection lives to the certificate's end
    public static BlinkyClient openWithCertificate(URI socketUri, SSLContext certificate, Duration answerTimeout,
                                                   Consumer<BlinkyAnswer> unmatched) {
        HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(CONNECT_TIMEOUT)
                .sslContext(certificate).build();
        return open(http, socketUri, null, answerTimeout, unmatched);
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
            WebSocket.Builder builder = http.newWebSocketBuilder().connectTimeout(CONNECT_TIMEOUT);
            if (token != null) {
                builder.header("Authorization", "Bearer " + token);
            }
            WebSocket socket = builder.buildAsync(socketUri, ret)
                    .get(CONNECT_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            ret.opened(socket);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BlinkyException("interrupted while opening the socket", e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof WebSocketHandshakeException refused) {
                throw refusedOf(refused.getResponse());
            }
            throw new BlinkyException("the socket at " + socketUri + " would not open: " + e.getCause(), e);
        } catch (Exception e) {
            throw new BlinkyException("the socket at " + socketUri + " would not open: " + e, e);
        }
        return ret;
    }

    //xxx: the JDK hands the refused answer's body over as bytes, a string, or not at all
    private static BlinkyRefusedException refusedOf(HttpResponse<?> response) {
        String reason = "";
        Object body = response.body();
        if (body instanceof byte[] bytes) {
            reason = new String(bytes, StandardCharsets.UTF_8);
        } else if (body instanceof String text) {
            reason = text;
        }
        return new BlinkyRefusedException(response.statusCode(), reason.trim());
    }

    private synchronized void opened(WebSocket webSocket) {
        this.socket = webSocket;
        this.lastSend = CompletableFuture.completedFuture(webSocket);
    }

    private synchronized void renewWith(HttpClient http, BlinkySignIn signIn, String token) {
        renewer = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "blinky-renew");
            thread.setDaemon(true);
            return thread;
        });
        scheduleRenewal(http, signIn, token);
    }

    private synchronized void scheduleRenewal(HttpClient http, BlinkySignIn signIn, String token) {
        long exp = frames.expiryOf(token);
        if (exp > 0 && renewer != null && !closed.isDone()) {
            tokenExpMs = exp * 1000;
            long left = tokenExpMs - System.currentTimeMillis();
            long delay = Math.max(left / 2, left - RENEW_LEAD_MS);
            renewer.schedule(() -> renewNow(http, signIn), Math.max(0, delay), TimeUnit.MILLISECONDS);
        }
    }

    private void renewNow(HttpClient http, BlinkySignIn signIn) {
        try {
            String token = signIn.token(http);
            renew(token).whenComplete((answer, error) -> renewed(http, signIn, token, answer, error));
        } catch (BlinkyException e) {
            retryRenewal(http, signIn);
        }
    }

    //xxx: a 4xx is the postern's refusal and stays one -- no retry; the token runs out, the postern closes with
    // 1008, and closed() says so
    private void renewed(HttpClient http, BlinkySignIn signIn, String token, BlinkyAnswer answer, Throwable error) {
        if (error == null && answer.isOk()) {
            scheduleRenewal(http, signIn, token);
        } else if (error != null || answer.status() >= 500) {
            retryRenewal(http, signIn);
        }
    }

    private synchronized void retryRenewal(HttpClient http, BlinkySignIn signIn) {
        if (renewer != null && !closed.isDone() && System.currentTimeMillis() + renewRetryMs < tokenExpMs) {
            renewer.schedule(() -> renewNow(http, signIn), renewRetryMs, TimeUnit.MILLISECONDS);
        }
    }

    //xxx: a test seam -- the 10 s retry in a unit test would make it wait 10 s
    synchronized void retryRenewalAfter(long ms) {
        renewRetryMs = ms;
    }

    private synchronized void finishRenewals() {
        if (renewer != null) {
            renewer.shutdownNow();
            renewer = null;
        }
    }

    @Override
    public CompletableFuture<BlinkyAnswer> send(BlinkyCommand command) {
        String correlationId = prefix + counter.incrementAndGet();
        return sendFrame(correlationId, frames.commandFrame(correlationId, command));
    }

    @Override
    public CompletableFuture<BlinkyAnswer> renew(String token) {
        String correlationId = prefix + counter.incrementAndGet();
        return sendFrame(correlationId, frames.tokenFrame(correlationId, token));
    }

    private CompletableFuture<BlinkyAnswer> sendFrame(String correlationId, String frame) {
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
            queue(frame, correlationId);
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
        finishRenewals();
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
        finishRenewals();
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
