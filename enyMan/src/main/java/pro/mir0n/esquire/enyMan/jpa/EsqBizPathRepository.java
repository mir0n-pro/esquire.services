/*
 *  Esquire frameworks (tm)
 *  EnyMan service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 06/01/2026 mir0n  created: CREATE-only Spring Data repository for esq_account on enyMan side;
 *                   acctPath, insertAcctPath, insertAcct native queries (mirrors pacMan acct.xml,
 *                   CREATE subset). READ/UPDATE/DELETE stay on pacMan.
 * 07/23/2026 mir0n  v1.2.11 -- acctPath() gains a rootPath @Param (tenant scope, matching orgPath/usrPath)
 * 12/10/2026 mir0n  v2.0.5 -- userChildren(id, rootPath) added (in place of EsqUsrRepository.userAccts()); EsqAcctJpa
 *                   from pacMan.lib
 * 12/13/2026 mir0n  v2.0.5 -- renamed from EsqAcctRepository, on EsqOrgJpa: acctPath() and insertAcctPath() renamed
 *                   to bizPath() and insertBizPath(); userChildren() and insertAcct() removed (PacBiz)
 */

package pro.mir0n.esquire.enyMan.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pro.mir0n.esquire.backend.jpa.entity.EsqOrgJpa;

/** The path rows of a biz module's entities; the entity rows are the module's. */
@Repository
public interface EsqBizPathRepository extends JpaRepository<EsqOrgJpa, String> {

    @NativeQuery
    String bizPath(@Param("parentId") String parentId, @Param("rootPath") String rootPath);

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Transactional
    @NativeQuery
    int insertBizPath(@Param("pk") long pk, @Param("kind") int kind, @Param("path") String path);
}
