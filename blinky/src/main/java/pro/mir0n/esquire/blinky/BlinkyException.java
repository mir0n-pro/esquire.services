/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: a failure of the client itself
 */

package pro.mir0n.esquire.blinky;

/**
 * A failure of the client itself: no token from Keycloak, a socket that would not open or closed under a
 * command, a command with no answer in time, a line that is not a command.
 */
public class BlinkyException extends RuntimeException {

    public BlinkyException(String message) {
        super(message);
    }

    public BlinkyException(String message, Throwable cause) {
        super(message, cause);
    }
}
