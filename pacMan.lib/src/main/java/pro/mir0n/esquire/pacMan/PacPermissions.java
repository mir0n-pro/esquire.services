/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- created: ACCT_FLAG (4) and ACCT_CMD; isAcctPermitted(permission) on
 *                   EsqRolesStorage.isFlagPermitted()
 */

package pro.mir0n.esquire.pacMan;

import pro.mir0n.esquire.backend.dto.access.EsqPermission;
import pro.mir0n.esquire.backend.storage.EsqRolesStorage;

/**
 * The account's permission: its flag comes after the framework's (create, update, delete, auth).
 */
public final class PacPermissions {

    //xxx: the position right after common's four AdminCmd flags, fixed by the seeded roles: it never moves,
    // and common must not add a fifth command at position 4
    public static final int    ACCT_FLAG = 4;
    public static final String ACCT_CMD  = "ACCT";

    private PacPermissions() {
    }

    public static boolean isAcctPermitted(EsqPermission permission) {
        return EsqRolesStorage.isFlagPermitted(permission, ACCT_FLAG, ACCT_CMD);
    }
}
