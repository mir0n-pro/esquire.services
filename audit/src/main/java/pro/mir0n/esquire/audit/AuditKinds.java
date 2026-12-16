/*
 *  Esquire frameworks (tm)
 *  esquire-audit
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 06/06/2026 mir0n  created: the ONE definition of the audit kind -> SQL-statement-key map, shared by every
 *                   producer (in-process keep) and the auKeep consumer (which handles all kinds). Entity kinds
 *                   (org / user / account) come from the esq-object-kinds dictionary by their semantic flags;
 *                   sub-entity / parameter / auth kinds use the named EsqConstants.
 * 06/18/2026 mir0n  self-contained: the statement-key names (the audit *_log data) live here now, not in the
 *                   (now generic) SQL store. This + the *_log SQL resources are the audit director's data.
 * 12/10/2026 mir0n  v2.0.5 -- ACCOUNT removed; all(storage, bizFamilyKeys): a kind in a biz family maps to that
 *                   family's statement key
 * 12/13/2026 mir0n  v2.0.5 -- all(storage): the statement key of a biz family comes from the biz module's
 *                   auditKey()
 */
package pro.mir0n.esquire.audit;

import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.common.EsqConstants;

import java.util.HashMap;
import java.util.Map;

/** The audit kind -> SQL-statement-key map + the statement keys themselves (matching META-INF/audit/*.xml). */
public final class AuditKinds {

    // The audit *_log statement keys -- one per *_log table; match <statement key="..."> in META-INF/audit/*.xml.
    public static final String ORG     = "org";
    public static final String ORG_PAR = "orgPar";
    public static final String USER    = "user";
    public static final String PERSON  = "person";
    public static final String ADDRESS = "address";
    public static final String USR_PAR = "usrPar";
    public static final String AUTH    = "auth";

    private AuditKinds() {
    }

    /** The complete audit kind -> statement-key map (requires the kind dictionary loaded and the biz module started). */
    public static Map<Integer, String> all(EsqObjectKindStorage storage) {
        IEsqBiz biz = BizLogic.getInstance().getBiz();
        Map<Integer, String> ret = new HashMap<>();
        for (EsqObjectKind k : storage.getAll()) {
            String familyKey = null;
            if (k.getBizFamily() != null) {
                familyKey = biz.auditKey(k.getBizFamily());
            }
            if (familyKey != null) {
                ret.put(k.getId(), familyKey);
            } else if (k.isUsr()) {
                ret.put(k.getId(), USER);
            } else if (k.isOrg()) {
                ret.put(k.getId(), ORG);
            }
        }
        ret.put(EsqConstants.KIND_ORG_PAR, ORG_PAR);
        ret.put(EsqConstants.KIND_USR_PAR, USR_PAR);
        ret.put(EsqConstants.KIND_PERSON_PRIMARY,   PERSON);
        ret.put(EsqConstants.KIND_PERSON_SECONDARY, PERSON);
        ret.put(EsqConstants.KIND_PERSON_JOINT,     PERSON);
        ret.put(EsqConstants.KIND_ADDRESS_POSTAL, ADDRESS);
        ret.put(EsqConstants.KIND_ADDRESS_BIZ,    ADDRESS);
        ret.put(EsqConstants.KIND_ACCESS_PROFILE, AUTH);
        return ret;
    }
}
