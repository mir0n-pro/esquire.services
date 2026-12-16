/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: a sign-in the postern refuses; the message is the close reason
 * 12/11/2026 mir0n  v2.0.5 -- carries the HttpStatus (401 or 403): the constructors take it, getStatus()
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import org.springframework.http.HttpStatus;

/**
 * A sign-in the postern refuses: no token, a token that does not check out (401), or a caller without the app
 * role (403). The upgrade request is answered with the status and the message.
 */
public class SignInRefusedException extends RuntimeException {

    private final HttpStatus status;

    public SignInRefusedException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public SignInRefusedException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
