/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- created: install(): PacEntityFactory as the entity factory; fails when the kinds file
 *                   does not declare acct
 */

package pro.mir0n.esquire.pacMan;

import pro.mir0n.esquire.backend.dto.EsqEntityFactory;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;

/**
 * The library's one startup call for a service that works with the account: the entity factory that makes it,
 * and the check that the kinds file declares the account family.
 */
public final class PacManLib {

    private PacManLib() {
    }

    public static void install() {
        EsqEntityFactory.install(new PacEntityFactory());
        if (!EsqObjectKind.isBizFamilyDeclared(PacKinds.ACCT)) {
            throw new IllegalStateException("the kinds file does not declare the biz family " + PacKinds.ACCT);
        }
    }
}
