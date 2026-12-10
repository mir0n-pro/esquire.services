/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/08/2026 mir0n  v2.0.5 -- created: claimsOf(loginId), the user's claims from the access profile, null when none
 */

package pro.mir0n.esquire.backend.storage.claims;

import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;

/**
 * A user's claims read from the access profile: uid, root path, role names and the change number.
 */
public interface IClaimsService {

    /**
     * @return the claims of the user with this login id, or null when no access profile has that login id
     */
    EsqUserClaims claimsOf(String loginId);
}
