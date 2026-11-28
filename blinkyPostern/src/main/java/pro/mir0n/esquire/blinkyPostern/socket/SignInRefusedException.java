/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: a sign-in the postern refuses; the message is the close reason
 */

package pro.mir0n.esquire.blinkyPostern.socket;

/**
 * A sign-in the postern refuses: no token, a token that does not check out, or a caller without the app role.
 * The socket is closed with the message as the reason.
 */
public class SignInRefusedException extends RuntimeException {

    public SignInRefusedException(String message) {
        super(message);
    }

    public SignInRefusedException(String message, Throwable cause) {
        super(message, cause);
    }
}
