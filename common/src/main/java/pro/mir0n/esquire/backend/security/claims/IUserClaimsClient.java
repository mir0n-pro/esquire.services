/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/17/2026 mir0n  created (v2.0.2): pure OAuth (lab) -- fetch(loginId): the claims of a login id
 * 11/22/2026 mir0n  v2.0.3 -- moved from lab.pureoauth to oauth
 * 11/29/2026 mir0n  v2.0.4 -- moved from gateway.oauth to common backend.security.claims; javadoc on the interface
 *                   and fetch()
 */

package pro.mir0n.esquire.backend.security.claims;

import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import reactor.core.publisher.Mono;

/**
 * Where the claims cache asks for a user's claims on a miss.
 */
public interface IUserClaimsClient {

    /**
     * @return the claims of the user with this login id; fails with a BadCredentialsException when the
     *         user has no access profile
     */
    Mono<EsqUserClaims> fetch(String loginId);
}
