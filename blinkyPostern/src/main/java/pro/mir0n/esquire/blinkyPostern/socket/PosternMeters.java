/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/29/2026 mir0n  v2.0.4 -- created: the socket's meters and its span per command -- the gauge
 *                   esq.postern.sockets (through Gauges), the counter esq.postern.commands.total (op, status), the
 *                   timers esq.postern.outer (frame in to answer out) and esq.postern.inner (the bus round trip),
 *                   both by op; commandSpan() opens the span 'postern <op>' (esq.op, esq.kind) and answered() tags
 *                   esq.status and ends it. No registry or no tracer -> no-ops
 * 11/29/2026 mir0n  v2.0.4 -- cancelled(span): a command its socket closed under tags esq.status=cancelled and ends
 *                   its span, nothing counted; openSockets() out; SocketCommand from blinkyPostern.dto
 * 12/11/2026 mir0n  v2.0.5 -- tokenSpan(): the span of a token frame, 'postern token', tag esq.op=token
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import pro.mir0n.esquire.blinkyPostern.dto.SocketCommand;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import pro.mir0n.o11y.Gauges;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The socket's meters and its span per command. The registry and the tracer are there only while observability
 * is on; with either one absent, its calls do nothing.
 */
public class PosternMeters {

    private final MeterRegistry registry;
    private final Tracer tracer;
    private final AtomicInteger open = new AtomicInteger();

    public PosternMeters(MeterRegistry registry, Tracer tracer) {
        this.registry = registry;
        this.tracer = tracer;
        if (registry != null) {
            Gauges.register(registry, "esq.postern.sockets", open::get);
        }
    }

    public static PosternMeters off() {
        return new PosternMeters(null, null);
    }

    public void socketOpened() {
        open.incrementAndGet();
    }

    public void socketClosed() {
        open.decrementAndGet();
    }

    public Span commandSpan(SocketCommand command) {
        Span ret = null;
        if (tracer != null) {
            ret = tracer.nextSpan().name("postern " + command.op())
                    .tag("esq.op", command.op())
                    .tag("esq.kind", String.valueOf(command.kind()))
                    .start();
        }
        return ret;
    }

    public Span tokenSpan() {
        Span ret = null;
        if (tracer != null) {
            ret = tracer.nextSpan().name("postern " + PosternFrames.OP_TOKEN)
                    .tag("esq.op", PosternFrames.OP_TOKEN)
                    .start();
        }
        return ret;
    }

    //xxx: every frame that gets an answer is counted, a bad frame too -- the status says which it was; the
    // outer time runs from the frame in to its answer frame out
    public void answered(String op, int status, long frameInMs, Span span) {
        long elapsed = System.currentTimeMillis() - frameInMs;
        if (registry != null) {
            registry.counter("esq.postern.commands.total", "op", op, "status", String.valueOf(status)).increment();
            registry.timer("esq.postern.outer", "op", op).record(elapsed, TimeUnit.MILLISECONDS);
        }
        if (span != null) {
            span.tag("esq.status", String.valueOf(status));
            span.end();
        }
    }

    //xxx: a command its socket closed under -- no answer frame goes out, so nothing is counted; only its span ends
    public void cancelled(Span span) {
        if (span != null) {
            span.tag("esq.status", "cancelled");
            span.end();
        }
    }

    public void busAnswered(String op, long sentMs) {
        if (registry != null) {
            long elapsed = System.currentTimeMillis() - sentMs;
            registry.timer("esq.postern.inner", "op", op).record(elapsed, TimeUnit.MILLISECONDS);
        }
    }
}
