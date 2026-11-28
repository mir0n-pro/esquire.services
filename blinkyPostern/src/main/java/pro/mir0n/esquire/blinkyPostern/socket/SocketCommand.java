/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: one command frame as it came in -- correlationId, op, kind, id, cmd, fields
 */

package pro.mir0n.esquire.blinkyPostern.socket;

import java.util.Map;

/**
 * One command frame as it came in: the client's correlation id, the operation, and the kind / id / cmd and
 * fields the REST call would carry.
 */
public record SocketCommand(String correlationId, String op, int kind, String id, String cmd,
                            Map<String, Object> fields) {
}
