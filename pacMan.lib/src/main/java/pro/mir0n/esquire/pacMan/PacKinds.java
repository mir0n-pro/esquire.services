/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- created: ACCT (the biz family name), KIND_CL_ACCT, KIND_MR_ACCT, KIND_P_ACCT;
 *                   isAcct(kind)
 */

package pro.mir0n.esquire.pacMan;

import pro.mir0n.esquire.backend.dto.EsqObjectKind;

/**
 * The account as a kind: the biz family a kind is in, in the kinds file, and the account kinds the domain names.
 */
public final class  PacKinds {

    public static final String ACCT      = "acct";

    public static final int    KIND_CL_ACCT = 50; // client account
    public static final int    KIND_MR_ACCT = 52; // merchant account
    public static final int    KIND_P_ACCT  = 54; // paper/demo account

    private PacKinds() {
    }

    public static boolean isAcct(EsqObjectKind kind) {
        return kind != null && kind.inFamily(ACCT);
    }
}
