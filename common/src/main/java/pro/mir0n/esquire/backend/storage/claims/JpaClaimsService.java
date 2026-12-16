/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/08/2026 mir0n  v2.0.5 -- created: IClaimsService on JpaClaimsRepository: the profile by login id, then its role
 *                   names, as EsqUserClaims
 */

package pro.mir0n.esquire.backend.storage.claims;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import pro.mir0n.esquire.backend.jpa.access.EsqAccessProfileJpa;
import pro.mir0n.esquire.backend.jpa.access.EsqRoleJpa;

import java.util.ArrayList;
import java.util.List;

/**
 * The claims read on the access profile tables: the profile by login id, then its role names.
 */
public class JpaClaimsService implements IClaimsService {

    private static final Logger devLog = LoggerFactory.getLogger("develop." + JpaClaimsService.class.getName());

    private final JpaClaimsRepository claimsRepository;

    public JpaClaimsService(JpaClaimsRepository claimsRepository) {
        this.claimsRepository = claimsRepository;
    }

    @Override
    public EsqUserClaims claimsOf(String loginId) {
        EsqUserClaims ret = null;
        EsqAccessProfileJpa jpa = claimsRepository.claims(loginId);
        if (jpa != null) {
            List<EsqRoleJpa> roleRows = claimsRepository.claimRoles(jpa.getId());
            List<String> roles = new ArrayList<>(roleRows.size());
            for (EsqRoleJpa r : roleRows) {
                roles.add(r.getName());
            }
            long changeNo = 0L;
            if (jpa.getChangeNo() != null) {
                changeNo = jpa.getChangeNo();
            }
            ret = new EsqUserClaims(jpa.getLoginId(), jpa.getId(), jpa.getPath(), roles, changeNo);
        }
        devLog.debug("claimsOf: loginId:{}, claims:{}", loginId, ret);
        return ret;
    }
}
