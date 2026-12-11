/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- created: BIZ_OP_ACCT, BIZ_OP_CMD, BIZ_OP_CMD_SAVE, BIZ_OP_CMD_DEL (from EsqConstants)
 */

package pro.mir0n.esquire.pacMan;

/**
 * The pac domain's names shared by the domain services: the operations on the biz slot of the request-response
 * bus (each one the REST path it stands for).
 */
public final class PacManConstants {

    public static final String BIZ_OP_ACCT     = "esq-acct";
    public static final String BIZ_OP_CMD      = "esq-cmd";
    public static final String BIZ_OP_CMD_SAVE = "esq-cmd-save";
    public static final String BIZ_OP_CMD_DEL  = "esq-cmd-del";

    private PacManConstants() {
    }
}
