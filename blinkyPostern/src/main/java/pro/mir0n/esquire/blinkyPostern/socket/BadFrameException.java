/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: a frame that cannot become a command; carries the status and the client's
 *                   correlation id
 */

package pro.mir0n.esquire.blinkyPostern.socket;

/**
 * A frame that cannot become a command: not JSON, a field missing, or an operation the postern does not pass.
 * Carries the status the error frame answers with, and the client's correlation id when the frame had one.
 */
public class BadFrameException extends RuntimeException {

    private final int status;
    private final String correlationId;

    public BadFrameException(int status, String correlationId, String message) {
        super(message);
        this.status = status;
        this.correlationId = correlationId;
    }

    public int getStatus() {
        return status;
    }

    public String getCorrelationId() {
        return correlationId;
    }
}
