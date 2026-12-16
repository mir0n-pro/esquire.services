/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/08/2026 mir0n  v2.0.5 -- created: claims(loginId) and claimRoles(id), native queries on
 *                   EsqAccessProfileJpa / EsqRoleJpa
 */

package pro.mir0n.esquire.backend.storage.claims;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pro.mir0n.esquire.backend.jpa.access.EsqAccessProfileJpa;
import pro.mir0n.esquire.backend.jpa.access.EsqRoleJpa;

import java.util.List;

@Repository
public interface JpaClaimsRepository extends JpaRepository<EsqAccessProfileJpa, String> {
    @NativeQuery
    EsqAccessProfileJpa claims(@Param("loginId") String loginId);
    @NativeQuery
    List<EsqRoleJpa> claimRoles(@Param("id") String id);
}
