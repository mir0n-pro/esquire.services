/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: the account domain as a biz module (IEsqBiz): the family acct, EsqAcct and
 *                   EsqAcctJpa, the audit key account; insert(), children() and treeNodes() call the service's
 *                   named queries
 */

package pro.mir0n.esquire.pacMan;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.biz.IEsqBizNode;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.pacMan.dto.entity.EsqAcct;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa;

import java.util.List;

/** The pac domain as a biz module: the account. Its queries are the service's resources, called by name. */
public class PacBiz implements IEsqBiz {

    private static final String QUERY_INSERT   = "EsqAcctJpa.insertAcct";
    private static final String QUERY_CHILDREN = "EsqAcctJpa.userChildren";
    private static final String QUERY_TREE     = "EsqAcctJpa.findAllForTree";

    private static final String AUDIT_KEY      = "account";

    private volatile EntityManager em;

    @Override
    public boolean ownsFamily(String family) {
        return PacKinds.ACCT.equals(family);
    }

    @Override
    public void attach(EntityManager em) {
        this.em = em;
    }

    @Override
    public void stop() {
        this.em = null;
    }

    @Override
    public EsqEntity createEntity(int kind) {
        EsqEntity ret = null;
        if (isMine(kind)) {
            ret = new EsqAcct();
        }
        return ret;
    }

    @Override
    public EsqEntityJpa createEntityJpa(int kind) {
        EsqEntityJpa ret = null;
        if (isMine(kind)) {
            ret = new EsqAcctJpa();
            ret.setKind(kind);
        }
        return ret;
    }

    @Override
    public void insert(EsqEntityJpa entity, String uid, String correlationId, String requestId) {
        EsqAcctJpa acct = (EsqAcctJpa) entity;
        Query query = em.createNamedQuery(QUERY_INSERT);
        query.setParameter("id", Long.parseLong(acct.getId()));
        query.setParameter("kind", acct.getKind());
        query.setParameter("name", acct.getName());
        query.setParameter("desc", acct.getDesc());
        query.setParameter("ccy", acct.getCcy());
        query.setParameter("status", acct.getStatus());
        query.setParameter("negativeAllowed", acct.getNegativeAllowed());
        query.setParameter("parentId", acct.getParentId());
        query.setParameter("uid", uid);
        query.setParameter("correlationId", correlationId);
        query.setParameter("requestId", requestId);
        query.executeUpdate();
        //xxx: the insert goes past the persistence context, so what it holds may be old now
        em.clear();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EsqEntityJpa> children(String parentId, String rootPath) {
        Query query = em.createNamedQuery(QUERY_CHILDREN);
        query.setParameter("id", parentId);
        query.setParameter("rootPath", rootPath);
        return query.getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<? extends IEsqBizNode> treeNodes() {
        return em.createNamedQuery(QUERY_TREE).getResultList();
    }

    @Override
    public String auditKey(String family) {
        String ret = null;
        if (ownsFamily(family)) {
            ret = AUDIT_KEY;
        }
        return ret;
    }

    private static boolean isMine(int kind) {
        return PacKinds.isAcct(EsqObjectKindStorage.getInstance().get(kind));
    }
}
