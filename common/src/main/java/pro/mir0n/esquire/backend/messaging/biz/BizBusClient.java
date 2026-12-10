/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 10/19/2026 mir0n  created: the CLIENT end of the biz bus: send() posts a command and returns a Mono that
 *                   completes with the answer of the same correlation id; 503 when the leg is DOWN or max-pending
 *                   commands wait, 409 for a correlation id already waiting, a timeout past timeout-seconds (a
 *                   sweep every sweep-ms)
 * 11/29/2026 mir0n  v2.0.4 -- moved from gateway.bus to common backend.messaging.biz: a plain class built by each
 *                   service's @Bean -- constructor (timeoutSeconds, maxPending, sweepMs, ObjectProvider<Tracer>),
 *                   start() / stop() in place of @PostConstruct / @PreDestroy
 * 12/09/2026 mir0n  v2.0.5 -- the constructor takes the bus key (busKey, timeoutSeconds, maxPending, sweepMs,
 *                   ObjectProvider<Tracer>); the sweep thread and the error texts name the bus key
 */

package pro.mir0n.esquire.backend.messaging.biz;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pro.mir0n.esquire.backend.service.EsqContextHolder;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.IXRod;
import pro.mir0n.messaging.MessagingBus;
import pro.mir0n.messaging.RodEvent;
import pro.mir0n.messaging.transport.TransportHealth;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * The CLIENT end of a request-response bus, on the bus key it is given: posts a command and hands back a Mono that completes with the answer. No thread waits -- the command's correlation id sits in a map until the
 * answer with that correlation id arrives or its deadline passes.
 */
public class BizBusClient {

    private static final Logger log = LoggerFactory.getLogger(BizBusClient.class);
    private static final Logger devLog = LoggerFactory.getLogger("develop." + BizBusClient.class.getName());

    private record Pending(Sinks.One<RodEvent> sink, long deadline) {}

    private final String busKey;
    private final long timeoutMs;
    private final int maxPending;
    private final long sweepMs;
    private final Map<String, Pending> pending = new ConcurrentHashMap<>();
    private final ScheduledExecutorService sweeper;
    private final ObjectProvider<Tracer> tracerProvider;
    private IXRod rod;

    public BizBusClient(String busKey, long timeoutSeconds, int maxPending, long sweepMs,
                        ObjectProvider<Tracer> tracerProvider) {
        this.busKey = busKey;
        this.sweeper = Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, busKey + "-sweep"));
        this.timeoutMs = TimeUnit.SECONDS.toMillis(timeoutSeconds);
        this.maxPending = maxPending;
        this.sweepMs = sweepMs;
        this.tracerProvider = tracerProvider;
    }

    public void start() {
        attach(MessagingBus.getInstance().getXRod(busKey));
        sweeper.scheduleWithFixedDelay(this::sweep, sweepMs, sweepMs, TimeUnit.MILLISECONDS);
    }

    void attach(IXRod biz) {
        this.rod = biz;
        this.rod.setWorker(this::onAnswer);   // role-support: throws if the rod has no receive leg
        this.rod.transmit(null);              // role-support: probe -- throws if the rod has no transmit leg
    }

    public void stop() {
        sweeper.shutdownNow();
    }

    public Mono<RodEvent> send(RodEvent command, Span span) {
        Mono<RodEvent> ret;
        String key = command.correlationId();
        if (rod.health() == TransportHealth.DOWN) {
            ret = Mono.error(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, busKey + " is down"));
        } else if (pending.size() >= maxPending) {
            ret = Mono.error(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    busKey + ": too many commands waiting for an answer"));
        } else {
            Pending entry = new Pending(Sinks.one(), System.currentTimeMillis() + timeoutMs);
            //xxx: into the map BEFORE the send -- a fast answer must find its correlation id
            if (pending.putIfAbsent(key, entry) != null) {
                ret = Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
                        busKey + ": a command with this correlation id is already waiting: " + key));
            } else {
                try {
                    transmit(command, span);
                    devLog.debug("BIZ | URQ | {} | {}", command.body().get(EsqConstants.BIZ_KEY_OPERATION), key);
                    //xxx: doFinally also covers a cancel (a deadline, a caller gone); publishOn lets the bus
                    // receive thread go before the answer is written
                    ret = entry.sink().asMono()
                            .publishOn(Schedulers.parallel())
                            .doFinally(s -> pending.remove(key, entry));
                } catch (Exception e) {
                    pending.remove(key, entry);
                    ret = Mono.error(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                            busKey + ": the command was not sent", e));
                }
            }
        }
        return ret;
    }

    //xxx: the span is current only here, around the send: Herald stamps the traceparent from the CURRENT span
    private void transmit(RodEvent command, Span span) {
        Tracer tracer = tracerProvider.getIfAvailable();
        if (span != null && tracer != null) {
            try (Tracer.SpanInScope scope = tracer.withSpan(span)) {
                rod.transmit(command);
            }
        } else {
            rod.transmit(command);
        }
    }

    void onAnswer(RodEvent answer) {
        Pending p = answer.correlationId() != null ? pending.remove(answer.correlationId()) : null;
        if (p != null) {
            p.sink().tryEmitValue(answer);
        } else {
            EsqContextHolder.applyMessage(answer);
            try {
                log.warn("BIZ | {} | no command waits for this answer (deadline passed or caller gone), dropped: "
                        + "correlationId={}", answer.msgType(), answer.correlationId());
            } finally {
                EsqContextHolder.clear();
            }
        }
    }

    void sweep() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Pending> en : pending.entrySet()) {
            Pending p = en.getValue();
            if (p.deadline() < now && pending.remove(en.getKey(), p)) {
                p.sink().tryEmitError(new TimeoutException(busKey + ": no answer within " + timeoutMs + "ms"));
            }
        }
    }

    int pendingCount() {
        return pending.size();
    }
}
