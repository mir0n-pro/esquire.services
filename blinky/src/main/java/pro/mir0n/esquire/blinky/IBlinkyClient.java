/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: a signed-in socket to blinkyPostern -- send(), closed(), close()
 */

package pro.mir0n.esquire.blinky;

import java.util.concurrent.CompletableFuture;

/**
 * A signed-in socket to blinkyPostern. Commands may be sent while others wait; each answer comes back on the
 * future of its own command, in any order.
 */
public interface IBlinkyClient extends AutoCloseable {

    /**
     * Sends one command; the correlation id is set here.
     *
     * @return completes with the answer frame -- a refused command too, with its status and problem; fails with
     *         a {@link BlinkyException} when the socket closes first or no answer comes within the answer timeout
     */
    CompletableFuture<BlinkyAnswer> send(BlinkyCommand command);

    /**
     * @return completes when the socket closes, with the close code and reason. A refused sign-in shows here:
     *         the postern accepts the socket, then closes it with 1008 and the reason
     */
    CompletableFuture<BlinkyClosed> closed();

    /**
     * Closes the socket; commands still waiting fail.
     */
    @Override
    void close();
}
