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
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * One signed-in socket: the caller's login id, the frames waiting to go out, and the commands in flight.
 * Answers come back on bus threads in any order; the frames leave one at a time.
 */
public class PosternSession {

    private final String socketId;
    private final String loginId;
    private final Sinks.Many<String> outbound = Sinks.many().unicast().onBackpressureBuffer();
    private final Map<String, Disposable> inFlight = new ConcurrentHashMap<>();
    private boolean closed;

    public PosternSession(String socketId, String loginId) {
        this.socketId = socketId;
        this.loginId = loginId;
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

    //xxx: a closed socket drops its commands: the waits are cancelled, which frees their place in the bus client
    public void close() {
        List<Disposable> commands;
        synchronized (this) {
            closed = true;
            outbound.tryEmitComplete();
            commands = new ArrayList<>(inFlight.values());
            inFlight.clear();
        }
        for (Disposable command : commands) {
            command.dispose();
        }
    }
}
