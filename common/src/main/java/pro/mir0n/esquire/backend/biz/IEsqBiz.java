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
 * 12/27/2026 mir0n  v2.0.7 -- encodeStatus(kind, status): the number the tree shows for a status letter; by default
 *                   1 for a user with Y, else 0; STATUS_OK and STATUS_DELETED added
 * 12/27/2026 mir0n  v2.0.7 -- moved(newPath): called by enyMan in the transaction of a move, after the paths are
 *                   written; nothing by default
 * 12/28/2026 mir0n  v2.0.7 -- deleteRestriction(kind, id): the reason why an organization or a user cannot be
 *                   deleted because of the rows of the module; null by default
 */

package pro.mir0n.esquire.backend.biz;

import jakarta.persistence.EntityManager;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.List;

/**
 * The domain behind the biz families of the kinds file: what an Esquire service asks of it. The service's config
 * names the implementation ({@link BizLogic}); it needs a public constructor without parameters.
 */
public interface IEsqBiz {

    /** The tree shows nothing for this status. */
    int STATUS_OK = 0;

    /** Deleted. The numbers from 2 up are the module's own. */
    int STATUS_DELETED = 1;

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

    /**
     * A user or an organization has moved: every path that starts with {@code newPath} is written already. Called in
     * the transaction of the move, for the module's own rows that depend on the place of a user. Nothing by default.
     */
    default void moved(String newPath) {
    }

    /**
     * The reason why an organization or a user cannot be deleted because of this module's own rows, or null when there
     * is none. The reason goes to the caller, after "Cannot delete organization: " or "Cannot delete user: ". Null by
     * default.
     */
    default String deleteRestriction(int kind, String id) {
        return null;
    }

    /** The entities right under {@code parentId} that {@code rootPath} lets the caller see. */
    List<EsqEntityJpa> children(String parentId, String rootPath);

    /** Every entity of this module, for the tree cache. */
    List<? extends IEsqBizNode> treeNodes();

    /**
     * The number the tree shows for the status of an entity of {@code kind}, {@link #STATUS_OK} when there is
     * nothing to show. It is asked for the users too: a module that overrides it hands every kind that is not its own
     * to this default, or a deleted user loses its mark. A number is unique across all families of the module.
     */
    default int encodeStatus(int kind, String status) {
        int ret = STATUS_OK;
        if ("Y".equals(status) && EsqObjectKindStorage.getInstance().get(kind).isUsr()) {
            ret = STATUS_DELETED;
        }
        return ret;
    }

    /** The key of the audit statement that keeps this family's rows, or null when its rows are not audited. */
    String auditKey(String family);
}
