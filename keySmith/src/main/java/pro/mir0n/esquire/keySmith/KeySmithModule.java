/*
 *  Esquire frameworks (tm)
 *  keySmith service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: the IMicromodule of keySmith; it brings the validators
 */
package pro.mir0n.esquire.keySmith;

import pro.mir0n.esquire.backend.module.IMicromodule;
import pro.mir0n.esquire.backend.validator.IValidator;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.keySmith.service.BizValidatorFactory;

import java.util.Map;

/** keySmith as a part of a process. It is the CLIENT of the kc bus. */
public class KeySmithModule implements IMicromodule {

    @Override
    public String name() {
        return "keysmith";
    }

    @Override
    public Class<?> configuration() {
        return KeySmithConfig.class;
    }

    @Override
    public String[] busKeys() {
        return new String[]{EsqConstants.BUS_KEY_KC, EsqConstants.BUS_KEY_AUDIT, EsqConstants.BUS_KEY_CLAIMS,
                EsqConstants.BUS_KEY_RR_CLAIMS};
    }

    @Override
    public String[] meterPrefixes() {
        return new String[]{"esq.biz.key.", "esq.svc.key."};
    }

    @Override
    public String[] routes() {
        return new String[]{"/esq-key", "/esq-key-save"};
    }

    @Override
    public Map<Integer, IValidator> validators() {
        return BizValidatorFactory.getBizValidators();
    }
}
