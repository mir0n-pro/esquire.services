/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- created: common's EsqEntityFactory with the account: createEntity() makes an EsqAcct
 *                   for a kind in the acct family
 */

package pro.mir0n.esquire.pacMan;

import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.dto.EsqEntityFactory;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.pacMan.dto.entity.EsqAcct;

/**
 * common's entity factory with the account added.
 */
public class PacEntityFactory extends EsqEntityFactory {

    @Override
    public EsqEntity createEntity(int kind) {
        EsqEntity ret = super.createEntity(kind);
        if (ret == null) {
            EsqObjectKind eek = EsqObjectKindStorage.getInstance().get(kind);
            if (PacKinds.isAcct(eek)) {
                ret = new EsqAcct();
            }
        }
        return ret;
    }
}
