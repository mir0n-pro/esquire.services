/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: one signed-in socket -- the login id, the outbound frames on a unicast sink,
 *                   the commands in flight by client correlation id; close() cancels them
 * 11/29/2026 mir0n  v2.0.4 -- the per-socket limit: maxInFlight in the constructor (0 = no limit); admit(), hold(),
 *                   unhold(), heldCount(), release() -- a command over the limit is held, and each command leaving
 *                   the bus starts the oldest held one; close() drops the held ones
 * 12/11/2026 mir0n  v2.0.5 -- expireWith(at, timer): one expiry timer per socket, only a later expiry replaces it,
 *                   returns the expiry that holds; getExpiresAt(); close() disposes the timer
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Instant;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * One signed-in socket: the caller's login id, the frames waiting to go out, and the commands in flight.
 * Answers come back on bus threads in any order; the frames leave one at a time. At most {@code maxInFlight}
 * commands are on the bus at once (0 = no limit); the ones over it are held, and each answer starts the next.
 * One timer ends the socket when its sign-in expires; a renewed token with a later expiry replaces it.
 */
public class PosternSession {

    private final String socketId;
    private final String loginId;
    private final Sinks.Many<String> outbound = Sinks.many().unicast().onBackpressureBuffer();
    private final Map<String, Disposable> inFlight = new ConcurrentHashMap<>();
    private final int maxInFlight;
    private final Deque<Runnable> held = new ArrayDeque<>();
    private final Disposable.Swap expiry = Disposables.swap();
    private Instant expiresAt;
    private int onBus;
    private boolean closed;

    public PosternSession(String socketId, String loginId, int maxInFlight) {
        this.socketId = socketId;
        this.loginId = loginId;
        this.maxInFlight = maxInFlight;
    }

    public String getSocketId() {
        return socketId;
    }

    public String getLoginId() {
        return loginId;
    }

    public Flux<String> frames() {
        return outbound.asFlux();
    }

    //xxx: synchronized -- a unicast sink refuses two emitters at once, and answers arrive on several threads
    public synchronized void emit(String frame) {
        if (!closed) {
            outbound.tryEmitNext(frame);
        }
    }

    //xxx: false when a command with this client correlation id is already in flight on the socket
    public boolean track(String correlationId, Disposable command) {
        return inFlight.putIfAbsent(correlationId, command) == null;
    }

    public void untrack(String correlationId, Disposable command) {
        inFlight.remove(correlationId, command);
    }

    public int inFlightCount() {
        return inFlight.size();
    }

    //xxx: true takes a place on the bus at once; false means the socket is at its limit -- hold() the command
    public synchronized boolean admit() {
        boolean ret = false;
        if (!closed && (maxInFlight == 0 || onBus < maxInFlight)) {
            onBus++;
            ret = true;
        }
        return ret;
    }

    public synchronized void hold(Runnable start) {
        held.addLast(start);
    }

    //xxx: false when the command already left the queue -- it was started, or the socket closed
    public synchronized boolean unhold(Runnable start) {
        return held.remove(start);
    }

    public synchronized int heldCount() {
        return held.size();
    }

    //xxx: a command left the bus -- its place goes to the oldest held one, started outside the lock
    public void release() {
        Runnable next = null;
        synchronized (this) {
            onBus--;
            if (!closed && !held.isEmpty()) {
                next = held.pollFirst();
                onBus++;
            }
        }
        if (next != null) {
            next.run();
        }
    }

    //xxx: only a later expiry replaces the timer (the old one is disposed) -- two renewals checked out of order
    // must not pull it back; an earlier one, or any on a closed socket, is disposed at once
    public synchronized Instant expireWith(Instant at, Disposable timer) {
        if (closed || (expiresAt != null && !at.isAfter(expiresAt))) {
            timer.dispose();
        } else {
            expiresAt = at;
            expiry.update(timer);
        }
        return expiresAt;
    }

    public synchronized Instant getExpiresAt() {
        return expiresAt;
    }

    //xxx: a closed socket drops its commands: the waits are cancelled, which frees their place in the bus client
    public void close() {
        List<Disposable> commands;
        synchronized (this) {
            closed = true;
            expiry.dispose();
            held.clear();
            outbound.tryEmitComplete();
            commands = new ArrayList<>(inFlight.values());
            inFlight.clear();
        }
        for (Disposable command : commands) {
            command.dispose();
        }
    }
}
