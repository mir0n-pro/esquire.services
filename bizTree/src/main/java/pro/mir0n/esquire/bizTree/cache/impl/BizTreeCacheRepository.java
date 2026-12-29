/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/20/2026 mir0n  created: H2 implementation of IBizTreeCacheRepository
 *                   updateNode(): single CASE-based SQL UPDATE; WHERE tree_entity_pk only (entity_pk unique)
 * 03/21/2026 mir0n  devLog added; log.debug->devLog.debug
 * 03/26/2026 mir0n  insertOrgNodes/insertUsrNode/insertAcctNode: insert cache nodes for ORG/USR/ACCT CREATE events;
 *                   insertAcctNode inserts main node (under user) + shortcut node (under org FOLDER_ACCOUNT);
 *                   deleteNodes(entityPk): DELETE FROM ESQ_TREE WHERE tree_entity_pk = ?;
 *                   insertUsrNode: folder routing via BizTreeConstants.folderKindForUsr() -- data-driven from kind metadata
 * 03/28/2026 mir0n  deleteNodes(String entityId): WHERE ? IN (tree_pk, tree_tree_pk_link, tree_tree_pk_parent)
 * 04/02/2026 mir0n  added moveOrgNode()
 *                   added moveUsrNode();
 *                   added moveAcctNode();
 * 04/06/2026 mir0n  moveUsrNode(): admin-aware orgPk extraction using isPathParentOnly()
 * 04/07/2026 mir0n  moveUsrNode(): param renamed kind; EsqObjectKindStorage.get() receives raw kind
 * 04/16/2026 mir0n  insertAcctNode, moveOrgNode, moveUsrNode, moveAcctNode: null-guard replaces early returns
 * 05/14/2026 mir0n  findSubtree(seedId, rootLevel, rootPath) implementation: SELECT_SUBTREE_SQL
 *                   recursive walk by tree_path LIKE seed.tree_path || '%' (rootPath-scoped)
 * 05/20/2026 mir0n  Taijitu refactor (v1.2.5): consume precomposed CacheSqlSet -- reads
 *                   run ready statements (no per-call selectCols()+where concatenation)
 * 05/23/2026 mir0n  clear() = TRUNCATE via sql.clearAll(); prepareCancelable(CHECKSUM) opens a
 *                   connection + prepares sql.checksum(), returned as a CancelableStatement
 *                   (closeQuietly the connection if prepare throws -- no leak).
 * 08/11/2026 mir0n  v1.2.12 -- findChangeNumbers, stampEntityChangeNo and stampPathChangeNo implemented;
 *                   the node mapper reads the two new columns
 * 08/26/2026 mir0n  findPathScoped implemented: the path is returned only when the row sits under rootPath
 * 12/13/2026 mir0n  v2.0.5 -- insertBizNode() and moveBizNode(): the shortcut's folder comes from BizTreeFolders,
 *                   no shortcut when no folder lists its kind; a new org gets the folders of BizTreeFolders
 * 12/23/2026 mir0n  v2.0.6 -- a new org gets the folders of BizTreeFolders.foldersOf(); insertBizNode() and
 *                   moveBizNode(): an entity of an org goes to the org's folder for its kind, with no shortcut
 * 12/24/2026 mir0n  v2.0.6 -- the node mapper reads the entity id as a String
 * 12/25/2026 mir0n  v2.0.6 -- row(): a folder is inserted with no change numbers
 * 12/27/2026 mir0n  v2.0.7 -- STATUS_OK from IEsqBiz
 * 12/27/2026 mir0n  v2.0.7 -- moveUsrNode(): the shortcuts to the user under the entities of an organization the user
 *                   has left are deleted, the others take the new entity path; moveBizNode(): an entity right under
 *                   an organization moves with it, and the shortcuts under an entity follow it
 * 12/28/2026 mir0n  v2.0.7 -- insertLinkNode(): the shortcut is a copy of the node of its entity under another
 *                   parent, not added twice
 */
package pro.mir0n.esquire.bizTree.cache.impl;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.jpa.EsqTreeNodeJpa;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.bizTree.BizTreeConstants;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.bizTree.cache.BizTreeFolders;
import pro.mir0n.esquire.bizTree.cache.CacheSqlSet;
import pro.mir0n.esquire.bizTree.cache.CancelableStatement;
import pro.mir0n.esquire.bizTree.cache.IBizTreeCacheRepository;
import pro.mir0n.taijitu.MonadCmd;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
public class BizTreeCacheRepository implements IBizTreeCacheRepository {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + BizTreeCacheRepository.class.getName());

    private final JdbcTemplate cache;
    private final CacheSqlSet  sql;
    private final BizTreeFolders bizFolders;

    private static final RowMapper<EsqTreeNodeJpa> NODE_MAPPER = (rs, rowNum) -> {
        EsqTreeNodeJpa n = new EsqTreeNodeJpa();
        n.setId(rs.getString(BizTreeConstants.COL_PK));
        n.setParentId(rs.getString(BizTreeConstants.COL_PARENT_PK));
        n.setLinkId(rs.getString(BizTreeConstants.COL_LINK_PK));
        n.setName(rs.getString(BizTreeConstants.COL_NAME));
        n.setKind(rs.getInt(BizTreeConstants.COL_ET_PK));
        n.setEntityId(rs.getString(BizTreeConstants.COL_ENTITY_PK));
        n.setStatusCode(rs.getInt(BizTreeConstants.COL_STATUS));
        n.setLevel(rs.getInt(BizTreeConstants.COL_LEVEL));
        n.setDesc(rs.getString(BizTreeConstants.COL_DESC));
        n.setPath(rs.getString(BizTreeConstants.COL_PATH));
        return n;
    };

    public BizTreeCacheRepository(@Qualifier("cacheJdbcTemplate") JdbcTemplate cache,
                                   CacheSqlSet sql,
                                   BizTreeFolders bizFolders) {
        this.cache = cache;
        this.sql   = sql;
        this.bizFolders = bizFolders;
    }

    @Override
    public List<EsqTreeNodeJpa> findRoot(String rootId, int rootLevel, String rootPath) {
        return cache.query(sql.findRoot(), NODE_MAPPER, rootLevel, rootId, rootPath + "%");
    }

    @Override
    public List<EsqTreeNodeJpa> findNodes(String id, int rootLevel, String rootPath) {
        return cache.query(sql.findNodes(), NODE_MAPPER, rootLevel, id, rootPath + "%");
    }

    @Override
    public String findPath(String id) {
        List<String> ret = cache.queryForList(sql.findPath(), String.class, id);
        return ret.isEmpty() ? null : ret.get(0);
    }

    @Override
    public String findPathScoped(String id, String rootPath) {
        List<String> ret = cache.queryForList(sql.findPathScoped(), String.class, id, rootPath + "%");
        return ret.isEmpty() ? null : ret.get(0);
    }

    @Override
    public EsqTreeNodeJpa findByEntityId(String id, int rootLevel, String rootPath) {
        List<EsqTreeNodeJpa> ret = cache.query(sql.findByEntityId(), NODE_MAPPER, rootLevel, Long.parseLong(id), rootPath + "%");
        return ret.isEmpty() ? null : ret.get(0);
    }

    @Override
    public EsqTreeNodeJpa findByNameKind(String name, Integer kind, int rootLevel, String rootPath) {
        List<EsqTreeNodeJpa> ret = cache.query(sql.findByNameKind(), NODE_MAPPER, rootLevel, name, kind, rootPath + "%");
        return ret.isEmpty() ? null : ret.get(0);
    }

    @Override
    public Long[] findChangeNumbers(long entityPk) {
        Long[] ret = null;
        List<Long[]> rows = cache.query(sql.findChangeNumbers(),
                (rs, i) -> new Long[]{ (Long) rs.getObject("tree_entity_change_no"),
                                       (Long) rs.getObject("tree_path_change_no") },
                entityPk);
        if (!rows.isEmpty()) {
            ret = rows.get(0);
        }
        return ret;
    }

    @Override
    public void stampEntityChangeNo(long entityPk, Long changeNo) {
        cache.update(sql.stampEntityChangeNo(), changeNo, entityPk);
    }

    @Override
    public void stampPathChangeNo(long entityPk, Long changeNo) {
        cache.update(sql.stampPathChangeNo(), changeNo, entityPk);
    }

    @Override
    public void updateNode(long entityPk, String name, String desc, Integer statusCode) {
        int ret = cache.update(sql.updateNode(),
                name, name, desc, desc, statusCode, statusCode, entityPk);
        devLog.debug("BizTreeCacheRepository: updateNode id={} name={} desc={} status={} rows={}",
                entityPk, name, desc, statusCode, ret);
    }

    @Override
    public void insertOrgNodes(long orgPk, int etPk, String name, String desc, String parentPk, String entityPath) {

        String parentTreePath = findPath(parentPk);
        if (parentTreePath == null) {
            log.error("BizTreeCacheRepository: insertOrgNodes: parent not found in cache, parentPk={}", parentPk);
            devLog.error("BizTreeCacheRepository: insertOrgNodes: parent not found in cache, parentPk={}", parentPk);
            return;
        }
        String orgTreePath    = (parentTreePath != null ? parentTreePath : "") + orgPk + ".";
        int    orgLevel       = parentTreePath != null ? countDots(parentTreePath) : 0;

        String orgPkStr     = String.valueOf(orgPk);
        int    folderLevel  = orgLevel + 1;

        List<Object[]> rows = new ArrayList<>();
        rows.add(row(orgPkStr, etPk, name, desc, parentPk, null, orgPk, orgLevel, orgTreePath, entityPath, IEsqBiz.STATUS_OK));

        for (EsqObjectKind folder : bizFolders.foldersOf(etPk)) {
            rows.add(row(orgPkStr + "~" + folder.getId(), folder.getId(), folder.getTitle(), folder.getDesc(), orgPkStr, null, null, folderLevel, orgTreePath + orgPkStr + "~" + folder.getId() + ".", entityPath, IEsqBiz.STATUS_OK));
        }

        cache.batchUpdate(sql.insertNode(), rows);
        devLog.debug("BizTreeCacheRepository: insertOrgNodes: inserted {} nodes for orgPk={}", rows.size(), orgPk);
    }

    @Override
    public void insertUsrNode(long usrPk, int etPk, String name, String desc, long orgPk, String entityPath, int statusCode) {
        int folderType = (orgPk == BizTreeConstants.ORG_ROOT_PK)
                ? BizTreeConstants.FOLDER_SYS_ADMIN
                : BizTreeConstants.folderKindForUsr(etPk);

        String folderNodePk   = orgPk + "~" + folderType;
        String parentTreePath = findPath(folderNodePk);
        if (parentTreePath == null) {
            log.error("BizTreeCacheRepository: insertUsrNode: folder not found in cache, folderNodePk={}", folderNodePk);
            devLog.error("BizTreeCacheRepository: insertUsrNode: folder not found in cache, folderNodePk={}", folderNodePk);
            return;
        }
        String usrPkStr  = String.valueOf(usrPk);
        String treePath  = parentTreePath + usrPkStr + ".";
        int    level     = countDots(parentTreePath);

        List<Object[]> usrRow = new ArrayList<>();
        usrRow.add(row(usrPkStr, etPk, name, desc, folderNodePk, null, usrPk, level, treePath, entityPath, statusCode));
        cache.batchUpdate(sql.insertNode(), usrRow);
        devLog.debug("BizTreeCacheRepository: insertUsrNode: inserted node for usrPk={}", usrPk);
    }

    @Override
    public void insertBizNode(long bizPk, int etPk, String name, String desc, long parentPk, String entityPath, int statusCode) {
        String usrPkStr     = String.valueOf(parentPk);
        String homeFolderPk = findHomeFolder(usrPkStr, etPk);
        String userTreePath = findPath(usrPkStr);
        if (homeFolderPk != null) {
            String         folderPath = findPath(homeFolderPk);
            String         bizPkStr   = String.valueOf(bizPk);
            List<Object[]> rows       = new ArrayList<>();
            rows.add(row(bizPkStr, etPk, name, desc, homeFolderPk, null, bizPk, countDots(folderPath),
                    folderPath + bizPkStr + ".", entityPath, statusCode));
            cache.batchUpdate(sql.insertNode(), rows);
            devLog.debug("BizTreeCacheRepository: insertBizNode: inserted pk={} in folder {}", bizPk, homeFolderPk);
        } else if (userTreePath != null) {
            String bizPkStr = String.valueOf(bizPk);
            int    level    = countDots(userTreePath);
            String treePath = userTreePath + bizPkStr + ".";

            List<Object[]> rows = new ArrayList<>();
            rows.add(row(bizPkStr, etPk, name, desc, usrPkStr, null, bizPk, level, treePath, entityPath, statusCode));
            boolean complete = true;
            Integer folderKind = bizFolders.folderKindFor(etPk);
            if (folderKind != null) {
                // userTreePath e.g. "1.5.5~4.42." -> strip trailing dot, split -> second-to-last = "5~4" (folder pk)
                String[] parts          = userTreePath.substring(0, userTreePath.length() - 1).split("\\.");
                String   orgPkStr       = parts[parts.length - 2].split("~")[0];
                String   shortcutParent = orgPkStr + "~" + folderKind;
                String   parentPath     = findPath(shortcutParent);
                complete = parentPath != null;
                if (complete) {
                    String shortcutPk = orgPkStr + "~" + bizPkStr;
                    rows.add(row(shortcutPk, BizTreeFolders.linkKind(etPk), name, desc, shortcutParent, bizPkStr, bizPk,
                            countDots(parentPath), parentPath + shortcutPk + ".", entityPath, statusCode));
                } else {
                    log.error("BizTreeCacheRepository: insertBizNode: the biz folder not found in cache, shortcutParent={}", shortcutParent);
                    devLog.error("BizTreeCacheRepository: insertBizNode: the biz folder not found in cache, shortcutParent={}", shortcutParent);
                }
            }
            if (complete) {
                cache.batchUpdate(sql.insertNode(), rows);
                devLog.debug("BizTreeCacheRepository: insertBizNode: inserted {} nodes for pk={}", rows.size(), bizPk);
            }
        } else {
            log.error("BizTreeCacheRepository: insertBizNode: parent not found in cache, parentPk={}", parentPk);
            devLog.error("BizTreeCacheRepository: insertBizNode: parent not found in cache, parentPk={}", parentPk);
        }
    }

    //xxx: only an org has folders, so a found folder also tells that the parent is an org and not a user
    private String findHomeFolder(String parentPk, int bizKind) {
        String  ret        = null;
        Integer folderKind = bizFolders.homeFolderFor(bizKind);
        if (folderKind != null) {
            String folderPk = parentPk + "~" + folderKind;
            if (findPath(folderPk) != null) {
                ret = folderPk;
            }
        }
        return ret;
    }

    @Override
    public void insertLinkNode(String parentPk, String entityPk, int linkKind) {
        int ret = cache.update(sql.insertLink(), linkKind, entityPk, parentPk);
        if (ret == 0 && findPath(parentPk + EsqConstants.SHORTCUT_SEPARATOR + entityPk) == null) {
            log.error("BizTreeCacheRepository: insertLinkNode: parent or entity not found in cache, parentPk={}, entityPk={}", parentPk, entityPk);
            devLog.error("BizTreeCacheRepository: insertLinkNode: parent or entity not found in cache, parentPk={}, entityPk={}", parentPk, entityPk);
        }
        devLog.debug("BizTreeCacheRepository: insertLinkNode parentPk={} entityPk={} linkKind={} rows={}", parentPk, entityPk, linkKind, ret);
    }

    @Override
    public void deleteNodes(String entityId) {
        int ret = cache.update(sql.deleteNode(), entityId);
        devLog.debug("BizTreeCacheRepository: deleteNodes entityId={} rows={}", entityId, ret);
    }

    @Override
    public List<EsqTreeNodeJpa> findSubtree(String seedId, int rootLevel, String rootPath) {
        return cache.query(sql.findSubtree(), NODE_MAPPER, rootLevel, seedId, rootPath + "%");
    }

    @Override
    public void clear() {
        cache.execute(sql.clearAll());
        devLog.debug("BizTreeCacheRepository: clear (truncate)");
    }

    @Override
    public CancelableStatement prepareCancelable(String command) {
        CancelableStatement ret;
        if (!MonadCmd.CHECKSUM.equals(command)) {
            throw new IllegalArgumentException("no cancelable query for command '" + command + "'");
        }
        Connection con = null;
        try {
            con = cache.getDataSource().getConnection();
            ret = new CancelableStatement(con, con.prepareStatement(sql.checksum()));
        } catch (SQLException e) {
            closeQuietly(con);   // prepareStatement failed after getConnection -- don't leak the connection
            throw new IllegalStateException("prepareCancelable failed for '" + command + "'", e);
        }
        return ret;
    }

    private static void closeQuietly(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ignore) {
                // best-effort
            }
        }
    }

    @Override
    public void moveOrgNode(long orgPk, String newEntityPath) {
        String   orgPkStr = String.valueOf(orgPk);
        String[] segs     = newEntityPath.substring(0, newEntityPath.length() - 1).split("\\.");
        if (segs.length >= 2) {
            String parentPk = segs[segs.length - 2];
            String newOrgPath = newEntityPath;
            int    orgLevel   = countDots(newEntityPath) - 1;
            cache.update(sql.moveNode(), newOrgPath, newEntityPath, orgLevel, parentPk, orgPkStr);

            List<String>   folderPks   = cache.queryForList(sql.findFolderPks(), String.class, orgPkStr);
            int            folderLevel = orgLevel + 1;
            List<Object[]> folderRows  = new ArrayList<>();
            for (String folderPk : folderPks) {
                folderRows.add(new Object[]{ newOrgPath + folderPk + ".", newEntityPath, folderLevel, orgPkStr, folderPk });
            }
            int[] folderUpdates = cache.batchUpdate(sql.moveNode(), folderRows);
            devLog.debug("BizTreeCacheRepository: moveOrgNode pk={} newPath={} folderCount={}",
                    orgPk, newOrgPath, folderUpdates.length);
        }
    }

    @Override
    public void moveUsrNode(long usrPk, int kind, String newEntityPath) {
        String   usrPkStr = String.valueOf(usrPk);
        String[] segs     = newEntityPath.substring(0, newEntityPath.length() - 1).split("\\.");
        if (segs.length >= 2) {
            EsqObjectKind eek = EsqObjectKindStorage.getInstance().get(kind);
            long   orgPk;
            String orgPath;
            if (eek.isPathParentOnly()) {
                orgPk   = Long.parseLong(segs[segs.length - 1]);
                orgPath = newEntityPath;
            } else {
                orgPk   = Long.parseLong(segs[segs.length - 2]);
                orgPath = newEntityPath.substring(0, newEntityPath.length() - (usrPkStr.length() + 1));
            }
            int    folderKind = (orgPk == BizTreeConstants.ORG_ROOT_PK)
                                ? BizTreeConstants.FOLDER_SYS_ADMIN
                                : BizTreeConstants.folderKindForUsr(eek.getId());
            String folderPk   = orgPk + "~" + folderKind;
            String newUsrPath = orgPath + folderPk + "." + usrPkStr + ".";
            int    usrLevel   = countDots(orgPath) + 1;
            int updated = cache.update(sql.moveNode(), newUsrPath, newEntityPath, usrLevel, folderPk, usrPkStr);
            cache.update(sql.dropUsrLinks(), usrPkStr, newEntityPath);
            cache.update(sql.moveUsrLinks(), newEntityPath, usrPkStr);
            devLog.debug("BizTreeCacheRepository: moveUsrNode pk={} newPath={} updated={}",
                    usrPk, newUsrPath, updated);
        } else {
            log.error("BizTreeCacheRepository: moveUsrNode: entity path too short to apply, path={}, pk={}",
                    newEntityPath, usrPk);
            devLog.error("BizTreeCacheRepository: moveUsrNode: entity path too short to apply, path={}, pk={}",
                    newEntityPath, usrPk);
        }
    }

    @Override
    public void moveBizNode(long bizPk, int kind, String newEntityPath) {
        String   bizPkStr = String.valueOf(bizPk);
        String[] segs     = newEntityPath.substring(0, newEntityPath.length() - 1).split("\\.");
        String   ownerPk      = segs[segs.length - 1];
        String   homeFolderPk = findHomeFolder(ownerPk, kind);
        if (homeFolderPk != null || isOrg(ownerPk)) {
            //xxx: the parent's path comes from the event: the org's own move may not be applied yet
            String parentPk   = homeFolderPk != null ? homeFolderPk : ownerPk;
            String parentPath = homeFolderPk != null ? newEntityPath + homeFolderPk + "." : newEntityPath;
            String bizPath    = parentPath + bizPkStr + ".";
            cache.update(sql.moveNode(), bizPath, newEntityPath, countDots(parentPath), parentPk, bizPkStr);
            cache.update(sql.moveLinksOf(), bizPath, countDots(bizPath), bizPkStr);
            devLog.debug("BizTreeCacheRepository: moveBizNode pk={} parent={}", bizPk, parentPk);
        } else if (segs.length >= 3) {
            String orgPkStr = segs[segs.length - 2];
            String usrPkStr = segs[segs.length - 1];
            String orgPath  = newEntityPath.substring(0, newEntityPath.length() - (usrPkStr.length() + 1));
            String usrCached = findPath(usrPkStr);
            if (usrCached != null) {
                String[] usrSegs   = usrCached.substring(0, usrCached.length() - 1).split("\\.");
                String   folderSeg = usrSegs[usrSegs.length - 2];
                int      tilde     = folderSeg.indexOf('~');
                String   folderPk  = (tilde < 0) ? folderSeg : orgPkStr + folderSeg.substring(tilde);
                String   userPath  = orgPath + folderPk + "." + usrPkStr + ".";
                String   mainPath  = userPath + bizPkStr + ".";
                int      mainLevel = countDots(userPath);
                cache.update(sql.moveNode(), mainPath, newEntityPath, mainLevel, usrPkStr, bizPkStr);

                int updated = 0;
                Integer folderKind = bizFolders.folderKindFor(kind);
                if (folderKind != null) {
                    String shortcutParent = orgPkStr + "~" + folderKind;
                    String newShortcutPk  = orgPkStr + "~" + bizPkStr;
                    String shortcutPath   = orgPath + shortcutParent + "." + newShortcutPk + ".";
                    int    shortcutLvl    = countDots(orgPath) + 1;
                    updated = cache.update(sql.moveBizLink(), newShortcutPk, shortcutPath, newEntityPath,
                            shortcutLvl, shortcutParent, bizPkStr);
                }
                devLog.debug("BizTreeCacheRepository: moveBizNode pk={} newPath={} shortcutUpdated={}",
                        bizPk, mainPath, updated);
            } else {
                log.error("BizTreeCacheRepository: moveBizNode: user not in cache, pk={}, usrPk={}", bizPk, usrPkStr);
                devLog.error("BizTreeCacheRepository: moveBizNode: user not in cache, pk={}, usrPk={}", bizPk, usrPkStr);
            }
        } else {
            log.error("BizTreeCacheRepository: moveBizNode: entity path too short to apply, path={}, pk={}",
                    newEntityPath, bizPk);
            devLog.error("BizTreeCacheRepository: moveBizNode: entity path too short to apply, path={}, pk={}",
                    newEntityPath, bizPk);
        }
    }

    //xxx: a user is always in a folder, an org never is
    private boolean isOrg(String pk) {
        String path = findPath(pk);
        return path != null && !path.contains("~");
    }

    private static int countDots(String s) {
        int ret = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '.') ret++;
        }
        return ret;
    }

    /**
     * A row for the shared {@code insert-node} statement -- the SAME statement the loader uses, so the
     * column list and this array must stay in step (v1.2.12 added the two change-number columns).
     * A folder has no entity behind it, so it has no change numbers, the same as in the loader.
     */
    private static Object[] row(String pk, int etPk, String name, String desc,
                                 String parentPk, String linkPk, Long entityPk,
                                 int level, String path, String entityPath, int status) {
        Long changeNo = null;
        if (entityPk != null) {
            changeNo = 1L;
        }
        return new Object[]{ pk, etPk, name, desc, parentPk, linkPk, entityPk, level, path, entityPath, status,
                             changeNo, changeNo };
    }
}
