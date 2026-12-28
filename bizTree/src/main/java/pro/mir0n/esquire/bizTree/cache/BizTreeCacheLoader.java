/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/20/2026 mir0n  created: loads ORG/USR/ACCT entities from DB into H2 in-memory cache on ApplicationReadyEvent;
 *                   builds folder nodes; computes tree paths and levels via BFS
 * 03/21/2026 mir0n  devLog added; log.debug->devLog.debug
 * 03/26/2026 mir0n  magic constants replaced with BizTreeConstants.*;
 *                   folder routing: folderKindForUsr(etPk) replaces hardcoded KIND_USR_* comparisons
 * 03/31/2026 mir0n  devLog debug line added in user-building loop
 * 05/20/2026 mir0n  Taijitu refactor (v1.2.5): no longer an ApplicationReadyEvent
 *                   listener -- exposes load() invoked by the active director's
 *                   bootstrap; consumes precomposed CacheSqlSet (was BizTreeCacheSql)
 * 06/29/2026 mir0n  the whole-tree entity read runs in one read-only TransactionTemplate (readTx) built over the
 *                   JPA tx manager; its timeout opts out of the request-path cap via QueryTimeouts.resolveOptOut
 *                   (biztree.cache-load.tx-timeout-s, 0 = uncapped, pre-HA default) (R6)
 * 07/11/2026 mir0n  v1.2.11 O1/T8 -- load() counts esq.biz.tree.rebuild.total (tag outcome) in a finally; it
 *                   still throws so the caller can transition its monad to FAILED. Rebuilds should be RARE, so a
 *                   rising rate is itself the finding
 * 08/11/2026 mir0n  v1.2.12 -- the loaded node rows carry the entity and path change numbers read from the
 *                   database; folder rows get null for both
 * 12/10/2026 mir0n  v2.0.5 -- EsqAcctJpa from pacMan.lib (pro.mir0n.esquire.pacMan.jpa.entity)
 * 12/13/2026 mir0n  v2.0.5 -- buildBizRows() in place of buildAccountRows(): the rows come from the biz module's
 *                   treeNodes(), the folders and the shortcuts from BizTreeFolders
 * 12/23/2026 mir0n  v2.0.6 -- buildOrgRows(): the folders of an org, their names and descriptions come from
 *                   BizTreeFolders.foldersOf()
 * 12/27/2026 mir0n  v2.0.7 -- buildUserRows() and buildBizRows(): the status comes from the biz module's
 *                   encodeStatus()
 * 12/27/2026 mir0n  v2.0.7 -- buildBizRows(): a shortcut of the biz module is a node parent~id with the link kind; an
 *                   entity of an organization goes to the folder that lists its kind, or right under the
 *                   organization; buildOrgRows() returns the keys of the folders
 */
package pro.mir0n.esquire.bizTree.cache;

import pro.mir0n.o11y.BizMeters;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.jpa.entity.EsqOrgJpa;
import pro.mir0n.esquire.backend.jpa.entity.EsqUsrJpa;
import pro.mir0n.esquire.bizTree.BizTreeConstants;
import pro.mir0n.esquire.common.QueryTimeouts;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.biz.IEsqBizNode;
import pro.mir0n.esquire.bizTree.jpa.EsqOrgRepository;
import pro.mir0n.esquire.bizTree.jpa.EsqUsrRepository;

import java.util.*;

/**
 * Bulk-loads the org, user and biz entities from esq2025 into the in-memory H2 tree
 * cache. Invoked explicitly via {@link #load()} -- no longer an
 * ApplicationReadyEvent listener. The active director's bootstrap() decides
 * when to call it (legacy: directly; Yang/Taijitu: from the INIT command).
 * This is the {@code CacheLoad} seam the taijitu monads delegate to.
 */
@Slf4j
@Component
public class BizTreeCacheLoader {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + BizTreeCacheLoader.class.getName());

    private final EsqOrgRepository  orgRepo;
    private final EsqUsrRepository  usrRepo;
    private final BizTreeFolders  bizFolders;
    private final JdbcTemplate    cacheDb;
    private final CacheSqlSet     sql;
    private final TransactionTemplate readTx;

    public BizTreeCacheLoader(EsqOrgRepository orgRepo,
                              EsqUsrRepository usrRepo,
                              @Qualifier("cacheJdbcTemplate") JdbcTemplate cacheDb,
                              CacheSqlSet sql,
                              BizTreeFolders bizFolders,
                              PlatformTransactionManager txManager,
                              @Value("${biztree.cache-load.tx-timeout-s:0}") int cacheLoadTimeoutS) {
        this.orgRepo  = orgRepo;
        this.usrRepo  = usrRepo;
        this.bizFolders = bizFolders;
        this.cacheDb  = cacheDb;
        this.sql      = sql;
        // The entity reads run in ONE read-only transaction that opts out of the request-path cap: an explicit
        // positive biztree.cache-load.tx-timeout-s caps it; 0/negative (the default) leaves it uncapped. The
        // single transaction also gives the tree a consistent snapshot across the org/usr/biz reads.
        this.readTx = new TransactionTemplate(txManager);
        this.readTx.setReadOnly(true);
        this.readTx.setTimeout(QueryTimeouts.resolveOptOut(cacheLoadTimeoutS));
    }

    /** Build the in-memory tree cache from the entity tables. Throws on failure
     *  so the caller (a monad INIT) can transition to FAILED. */
    public void load() {
        log.info("BizTreeCacheLoader: building in-memory tree cache from entity tables");

        // esq.biz.tree.rebuild.total (O1/T8 phase C): a cache rebuild is the heaviest thing bizTree does -- it
        // reads the whole entity tree. A rebuild that FAILS leaves its monad in FAILED (this method throws so the
        // caller can transition it), so the outcome tag is what says whether the cache actually came back.
        // Rebuilds should be RARE: a rising rate is itself the finding.
        String outcome = "error";
        try {
            List<Object[]> rows = new ArrayList<>();
            // The whole-tree entity reads run together in the uncapped read-only transaction (see ctor); the H2
            // cache writes below are on the separate cache datasource and stay outside it.
            readTx.executeWithoutResult(status -> {
                Set<String> folderPks = buildOrgRows(rows);
                Map<String, Long> usrOrgMap = buildUserRows(rows);
                buildBizRows(rows, usrOrgMap, folderPks);
            });

            int[] counts = cacheDb.batchUpdate(sql.insertNode(), rows);
            log.info("BizTreeCacheLoader: inserted {} nodes; computing paths", counts.length);

            computePathsAndLevels();
            log.info("BizTreeCacheLoader: in-memory tree cache ready");
            outcome = "ok";
        } finally {
            BizMeters.count("esq.biz.tree.rebuild.total", "outcome", outcome);
        }
    }

    private Set<String> buildOrgRows(List<Object[]> rows) {
        Set<String>     ret  = new HashSet<>();
        List<EsqOrgJpa> orgs = orgRepo.findAllForTree();
        for (EsqOrgJpa o : orgs) {
            String pk         = o.getId();
            int    etPk       = o.getKind();
            String name       = o.getName();
            String desc       = o.getDesc();
            String parentPk   = o.getParentId();
            String entityPath = o.getPath();
            long   entityPk   = Long.parseLong(pk);

            rows.add(node(pk, etPk, name, desc, parentPk, null, entityPk, entityPath, IEsqBiz.STATUS_OK,
                          o.getChangeNo(), o.getPathChangeNo()));

            for (EsqObjectKind folder : bizFolders.foldersOf(etPk)) {
                String folderPk = pk + "~" + folder.getId();
                rows.add(node(folderPk, folder.getId(), folder.getTitle(), folder.getDesc(), pk, null, null, entityPath, IEsqBiz.STATUS_OK));
                ret.add(folderPk);
            }
        }
        return ret;
    }

    private Map<String, Long> buildUserRows(List<Object[]> rows) {
        Map<String, Long> ret    = new HashMap<>();
        List<EsqUsrJpa>   users  = usrRepo.findAllForTree();
        IEsqBiz           biz    = BizLogic.getInstance().getBiz();
        for (EsqUsrJpa u : users) {
            String pk         = u.getId();
            int    etPk       = u.getKind();
            String name       = u.getName();
            String desc       = u.getDesc();
            long   orgPk      = Long.parseLong(u.getParentId());
            String entityPath = u.getPath();
            long   usrPk      = Long.parseLong(pk);

            ret.put(pk, orgPk);

            int folderType = (orgPk == BizTreeConstants.ORG_ROOT_PK)
                    ? BizTreeConstants.FOLDER_SYS_ADMIN
                    : BizTreeConstants.folderKindForUsr(etPk);

            int    status   = biz.encodeStatus(etPk, u.getDeleted());
            String parentPk = orgPk + "~" + folderType;
            rows.add(node(pk, etPk, name, desc, parentPk, null, usrPk, entityPath, status,
                          u.getChangeNo(), u.getPathChangeNo()));
            devLog.debug("added user: pk={}, etPk={}, name={}, desc={}, parentPk={}, usrPk={}, entityPath={}, status={}", pk, etPk, name, desc, parentPk, usrPk, entityPath, status);
        }
        return ret;
    }

    private void buildBizRows(List<Object[]> rows, Map<String, Long> usrOrgMap, Set<String> folderPks) {
        IEsqBiz biz = BizLogic.getInstance().getBiz();
        for (IEsqBizNode b : biz.treeNodes()) {
            String pk         = b.getId();
            int    etPk       = b.getKind();
            String name       = b.getName();
            String desc       = b.getDesc();
            String parentPk   = b.getParentId();
            String entityPath = b.getPath();
            long   entityPk   = Long.parseLong(pk);
            int    status     = biz.encodeStatus(etPk, b.getStatus());

            String homeFolderPk = parentPk + "~" + bizFolders.homeFolderFor(etPk);
            if (b.isShortcut()) {
                rows.add(node(parentPk + "~" + pk, BizTreeFolders.linkKind(etPk), name, desc, parentPk, pk, entityPk, entityPath, status,
                              b.getChangeNo(), b.getPathChangeNo()));
            } else if (folderPks.contains(homeFolderPk)) {
                rows.add(node(pk, etPk, name, desc, homeFolderPk, null, entityPk, entityPath, status,
                              b.getChangeNo(), b.getPathChangeNo()));
            } else {
                rows.add(node(pk, etPk, name, desc, parentPk, null, entityPk, entityPath, status,
                              b.getChangeNo(), b.getPathChangeNo()));

                Integer folderKind = bizFolders.folderKindFor(etPk);
                if (folderKind != null) {
                    long   orgPk          = usrOrgMap.getOrDefault(parentPk, 0L);
                    String shortcutPk     = orgPk + "~" + pk;
                    String shortcutParent = orgPk + "~" + folderKind;
                    rows.add(node(shortcutPk, BizTreeFolders.linkKind(etPk), name, desc, shortcutParent, pk, entityPk, entityPath, status,
                                  b.getChangeNo(), b.getPathChangeNo()));
                }
            }
        }
    }

    private void computePathsAndLevels() {
        Map<String, String>       parents  = new HashMap<>();
        Map<String, List<String>> children = new HashMap<>();

        cacheDb.query(sql.selectPaths(), rs -> {
            String pk       = rs.getString(BizTreeConstants.COL_PK);
            String parentPk = rs.getString(BizTreeConstants.COL_PARENT_PK);
            parents.put(pk, parentPk);
            if (parentPk != null) {
                children.computeIfAbsent(parentPk, k -> new ArrayList<>()).add(pk);
            }
        });

        Map<String, Integer> levels = new HashMap<>();
        Map<String, String>  paths  = new HashMap<>();

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, String> e : parents.entrySet()) {
            if (e.getValue() == null) {
                String pk = e.getKey();
                levels.put(pk, 0);
                paths.put(pk, pk + ".");
                queue.add(pk);
            }
        }

        while (!queue.isEmpty()) {
            String pk    = queue.poll();
            int    level = levels.get(pk);
            String path  = paths.get(pk);
            for (String child : children.getOrDefault(pk, Collections.emptyList())) {
                levels.put(child, level + 1);
                paths.put(child, path + child + ".");
                queue.add(child);
            }
        }

        List<Object[]> updates = new ArrayList<>(parents.size());
        for (String pk : parents.keySet()) {
            updates.add(new Object[]{ levels.getOrDefault(pk, 0), paths.get(pk), pk });
        }
        cacheDb.batchUpdate(sql.updatePath(), updates);
        devLog.debug("BizTreeCacheLoader: path/level updated for {} nodes", updates.size());
    }

    /** Folder rows (no entity behind them) call this and get null change numbers -- nothing broadcasts
     *  against a folder, so there is nothing to guard. */
    private static Object[] node(String pk, int etPk, String name, String desc,
                                  String parentPk, String linkPk, Long entityPk,
                                  String entityPath, int status) {
        return node(pk, etPk, name, desc, parentPk, linkPk, entityPk, entityPath, status, null, null);
    }

    /** Entity rows: seed BOTH change numbers from the database read, so a freshly loaded shadow matches a
     *  serving monad that has been applying broadcasts (otherwise the night-watch sees a false mismatch). */
    private static Object[] node(String pk, int etPk, String name, String desc,
                                  String parentPk, String linkPk, Long entityPk,
                                  String entityPath, int status,
                                  Long entityChangeNo, Long pathChangeNo) {
        return new Object[]{ pk, etPk, name, desc, parentPk, linkPk, entityPk, 0, null, entityPath, status,
                             entityChangeNo, pathChangeNo };
    }
}
