/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: copied from the gateway's -- fetch(loginId) of the user claims
 */

package pro.mir0n.esquire.blinkyPostern.oauth;

import pro.mir0n.esquire.backend.dto.access.EsqUserClaims;
import reactor.core.publisher.Mono;

public interface IUserClaimsClient {

    Mono<EsqUserClaims> fetch(String loginId);
}
