/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: a signed-in socket to blinkyPostern -- send(), closed(), close()
 * 11/29/2026 mir0n  v2.0.4 -- closed() returns a new copy each call; BlinkyCommand, BlinkyAnswer and BlinkyClosed
 *                   from blinky.dto
 * 12/11/2026 mir0n  v2.0.5 -- renew(token): a fresh token for the open socket, answered 200 with the new expiry or the
 *                   refusal's status; a refused sign-in fails the connect with a BlinkyRefusedException
 */

package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import pro.mir0n.esquire.blinky.dto.BlinkyAnswer;
import pro.mir0n.esquire.blinky.dto.BlinkyClosed;
import java.util.concurrent.CompletableFuture;

/**
 * A signed-in socket to blinkyPostern. The sign-in is checked before the upgrade: a refused one never opens the
 * socket, and the connect fails with a {@link BlinkyRefusedException} carrying the HTTP status. Commands may be
 * sent while others wait; each answer comes back on the future of its own command, in any order.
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
     * Sends a fresh token for the open socket; it must carry the same login id.
     *
     * @return completes with the answer frame: 200 with the new expiry (result.expiresAt, epoch seconds), or the
     *         refusal's status; a refused token keeps the old expiry, and the socket closes with 1008 when it runs
     *         out
     */
    CompletableFuture<BlinkyAnswer> renew(String token);

    /**
     * @return completes when the socket closes, with the close code and reason. Each call returns a new copy;
     *         completing it, or timing it out, does not touch the socket
     */
    CompletableFuture<BlinkyClosed> closed();

    /**
     * Closes the socket; commands still waiting fail.
     */
    @Override
    void close();
}
