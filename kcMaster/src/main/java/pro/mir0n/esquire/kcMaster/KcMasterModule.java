/*
 *  Esquire frameworks (tm)
 *  kcMaster service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: the IMicromodule of kcMaster
 */
package pro.mir0n.esquire.kcMaster;

import pro.mir0n.esquire.backend.module.IMicromodule;
import pro.mir0n.esquire.common.EsqConstants;

/** kcMaster as a part of a process. It is the SERVER of the kc bus. */
public class KcMasterModule implements IMicromodule {

    @Override
    public String name() {
        return "kcmaster";
    }

    @Override
    public Class<?> configuration() {
        return KcMasterConfig.class;
    }

    @Override
    public String[] busKeys() {
        return new String[]{EsqConstants.BUS_KEY_KC};
    }

    @Override
    public String[] meterPrefixes() {
        return new String[]{"esq.biz.kc."};
    }
}
