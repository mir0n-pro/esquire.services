/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: how a socket closed -- the close code and reason; NORMAL 1000, REFUSED 1008,
 *                   BROKEN -1
 * 11/29/2026 mir0n  v2.0.4 -- moved from blinky to blinky.dto
 */

package pro.mir0n.esquire.blinky.dto;

/**
 * How a socket closed: the WebSocket close code and reason. 1000 is a normal close; 1008 is a close by the
 * postern's policy; -1 is a socket that broke with no close frame.
 */
public record BlinkyClosed(int code, String reason) {

    public static final int NORMAL = 1000;
    public static final int REFUSED = 1008;
    public static final int BROKEN = -1;
}
