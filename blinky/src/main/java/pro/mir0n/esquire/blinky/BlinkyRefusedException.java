/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: a sign-in refused before the upgrade -- the HTTP status and the reason
 */

package pro.mir0n.esquire.blinky;

/**
 * A sign-in the postern refused before the upgrade: the HTTP status (401, 403, or 5xx when the postern could not
 * finish the sign-in) and the reason it gave.
 */
public class BlinkyRefusedException extends BlinkyException {

    private final int status;
    private final String reason;

    public BlinkyRefusedException(int status, String reason) {
        super("the sign-in was refused: " + status + " " + reason);
        this.status = status;
        this.reason = reason;
    }

    public int getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }
}
