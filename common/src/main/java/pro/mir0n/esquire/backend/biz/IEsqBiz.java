/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: the biz module interface: ownsFamily(), attach(), stop(), createEntity(),
 *                   createEntityJpa(), insert(), children(), treeNodes(), auditKey()
 * 12/13/2026 mir0n  v2.0.5 -- queries(): the folder under META-INF with the module's query files
 * 12/23/2026 mir0n  v2.0.6 -- newEntityId(): the id of a new entity, or null when the module has no rule of its
 *                   own; null by default
 */

package pro.mir0n.esquire.backend.biz;

import jakarta.persistence.EntityManager;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;

import java.util.List;

/**
 * The domain behind the biz families of the kinds file: what an Esquire service asks of it. The service's config
 * names the implementation ({@link BizLogic}); it needs a public constructor without parameters.
 */
public interface IEsqBiz {

    /** True when this module serves the kinds of {@code family}, a biz family the kinds file declares. */
    boolean ownsFamily(String family);

    /**
     * The folder under META-INF with this module's query files, one per service and database: {@code biz}, in the
     * module's own jar. A service that loads them names the same folder in {@code esquire.biz.queries}.
     */
    String queries();

    /** Hands over the service's database access, once, before any method that reads or writes. */
    void attach(EntityManager em);

    /** Releases what {@link #attach} gave. */
    void stop();

    /**
     * The id of a new entity (an organization, a user, or an entity of this module), or null when the module has no
     * rule of its own: the service then makes the id. An id is 20 or more, has 16 digits at most, and is unique
     * across all entities and all instances of the service. Called from many threads at once.
     */
    default Long newEntityId() {
        return null;
    }

    /** An empty entity of {@code kind}, or null when the kind is not this module's. */
    EsqEntity createEntity(int kind);

    /** An empty row object of {@code kind}, or null when the kind is not this module's. */
    EsqEntityJpa createEntityJpa(int kind);

    /**
     * Inserts the entity's own row, in the caller's transaction. The entity path row is the caller's. The
     * persistence context is cleared.
     */
    void insert(EsqEntityJpa entity, String uid, String correlationId, String requestId);

    /** The entities right under {@code parentId} that {@code rootPath} lets the caller see. */
    List<EsqEntityJpa> children(String parentId, String rootPath);

    /** Every entity of this module, for the tree cache. */
    List<? extends IEsqBizNode> treeNodes();

    /** The key of the audit statement that keeps this family's rows, or null when its rows are not audited. */
    String auditKey(String family);
}
