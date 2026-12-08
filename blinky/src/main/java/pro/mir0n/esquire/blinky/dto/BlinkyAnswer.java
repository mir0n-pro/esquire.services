/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: one answer frame -- correlationId, status, result or problem, innerMs,
 *                   outerMs and the frame text; isOk() for a 2xx
 * 11/29/2026 mir0n  v2.0.4 -- moved from blinky to blinky.dto
 */

package pro.mir0n.esquire.blinky.dto;

import java.util.Map;

/**
 * One answer frame: the status, and the result or the problem. {@code text} is the frame as it came.
 */
public record BlinkyAnswer(String correlationId, int status, Map<String, Object> result,
                           Map<String, Object> problem, Long innerMs, Long outerMs, String text) {

    public boolean isOk() {
        return status >= 200 && status < 300;
    }
}
