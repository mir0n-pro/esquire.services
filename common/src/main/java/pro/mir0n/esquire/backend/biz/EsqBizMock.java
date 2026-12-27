/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: IEsqBiz with no domain: owns no family, creates nothing, returns empty lists
 * 12/13/2026 mir0n  v2.0.5 -- queries(): biz/mock
 * 12/23/2026 mir0n  v2.0.6 -- newEntityId(): null
 */

package pro.mir0n.esquire.backend.biz;

import jakarta.persistence.EntityManager;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;

import java.util.List;

/** No domain at all: the service runs with its orgs and users only. */
public class EsqBizMock implements IEsqBiz {

    @Override
    public boolean ownsFamily(String family) {
        return false;
    }

    @Override
    public String queries() {
        return "biz/mock";
    }

    @Override
    public void attach(EntityManager em) {
    }

    @Override
    public void stop() {
    }

    @Override
    public Long newEntityId() {
        return null;
    }

    @Override
    public EsqEntity createEntity(int kind) {
        return null;
    }

    @Override
    public EsqEntityJpa createEntityJpa(int kind) {
        return null;
    }

    @Override
    public void insert(EsqEntityJpa entity, String uid, String correlationId, String requestId) {
        throw new UnsupportedOperationException("no biz module: nothing to insert");
    }

    @Override
    public List<EsqEntityJpa> children(String parentId, String rootPath) {
        return List.of();
    }

    @Override
    public List<? extends IEsqBizNode> treeNodes() {
        return List.of();
    }

    @Override
    public String auditKey(String family) {
        return null;
    }
}
