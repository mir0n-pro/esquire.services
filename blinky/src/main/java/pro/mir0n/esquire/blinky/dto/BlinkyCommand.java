/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: one command -- op, kind, id, cmd, fields; money() for an op esq-acct command
 * 11/29/2026 mir0n  v2.0.4 -- moved from blinky to blinky.dto
 */

package pro.mir0n.esquire.blinky.dto;

import java.util.Map;

/**
 * One command, as the REST call would carry it: the operation, the account's kind and id, the optional cmd,
 * and the fields. The money commands are op {@code esq-acct}.
 */
public record BlinkyCommand(String op, int kind, String id, String cmd, Map<String, Object> fields) {

    public static final String OP_ACCT = "esq-acct";

    public static BlinkyCommand money(int kind, String id, Map<String, Object> fields) {
        return new BlinkyCommand(OP_ACCT, kind, id, null, fields);
    }
}
