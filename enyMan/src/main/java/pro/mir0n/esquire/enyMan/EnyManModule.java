/*
 *  Esquire frameworks (tm)
 *  enyMan service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: the IMicromodule of enyMan
 */
package pro.mir0n.esquire.enyMan;

import pro.mir0n.esquire.backend.module.IMicromodule;
import pro.mir0n.esquire.common.EsqConstants;

/** enyMan as a part of a process. */
public class EnyManModule implements IMicromodule {

    @Override
    public String name() {
        return "enyman";
    }

    @Override
    public Class<?> configuration() {
        return EnyManConfig.class;
    }

    @Override
    public String[] busKeys() {
        return new String[]{EsqConstants.BUS_KEY_ENTITY, EsqConstants.BUS_KEY_AUDIT, EsqConstants.BUS_KEY_CLAIMS};
    }

    @Override
    public String[] ownBusKeys() {
        return new String[]{EsqConstants.BUS_KEY_ENTITY};
    }

    @Override
    public String[] meterPrefixes() {
        return new String[]{"esq.biz.entity.", "esq.biz.dict.", "esq.biz.move.", "esq.svc.create", "esq.svc.read",
                "esq.svc.save", "esq.svc.delete", "esq.svc.move", "esq.svc.tree"};
    }

    @Override
    public String[] routes() {
        return new String[]{"/esq-dict", "/esq-cmd", "/esq-cmd-save", "/esq-cmd-new", "/esq-cmd-del", "/esq-cmd-tree",
                "/esq-move", "/esq-kinds", "/test/slow-query", "/test/slow-query-optout"};
    }
}
