/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/20/2026 mir0n  created: SQL holder records (Ddl, Repo, Loader) for vendor-agnostic cache
 * 03/26/2026 mir0n  deleteNode field added to Repo record
 * 04/02/2026 mir0n  added 3 Repo queries:  moveNode, moveAcctLink, findFolderPks
 * 05/14/2026 mir0n  selectSubtree field added to Repo record (for fetchSubtree / /esq-tree endpoint)
 * 05/23/2026 mir0n  Repo record: added clearAll + checksum fields (night-watch TRUNCATE + MD5 digest).
 * 08/11/2026 mir0n  v1.2.12 -- findChangeNumbers, stampEntityChangeNo and stampPathChangeNo added to the
 *                   SQL set
 * 08/26/2026 mir0n  findPathScoped added to the repo SQL record
 * 12/13/2026 mir0n  v2.0.5 -- moveAcctLink renamed to moveBizLink
 * 12/27/2026 mir0n  v2.0.7 -- dropUsrLinks, moveUsrLinks and moveLinksOf added to the repo SQL record
 * 12/28/2026 mir0n  v2.0.7 -- insertLink added to the repo SQL record
 */
package pro.mir0n.esquire.bizTree.cache;

/**
 * All SQL for the in-memory tree cache, grouped by concern.
 * Populated from the active vendor's properties file (e.g. h2-cache-sql.properties).
 */
public class BizTreeCacheSql {

    public record Ddl(
            String createTable,
            String createIndexParent,
            String createIndexEntityPk
    ) {}

    public record Repo(
            String selectCols,
            String selectOne,
            String findRoot,
            String findNodes,
            String findPath,
            String findPathScoped,
            String findByEntityId,
            String findByNameKind,
            String updateNode,
            String deleteNode,
            String moveNode,
            String moveBizLink,
            String dropUsrLinks,
            String moveUsrLinks,
            String moveLinksOf,
            String insertLink,
            String findFolderPks,
            String findSubtree,
            String clearAll,
            String checksum,
            // v1.2.12 freshness guard: read the node's two change numbers, and stamp the applied one back.
            String findChangeNumbers,
            String stampEntityChangeNo,
            String stampPathChangeNo
    ) {}

    public record Loader(
            String insertNode,
            String updatePath,
            String selectPaths
    ) {}

    public final Ddl    ddl;
    public final Repo   repo;
    public final Loader loader;

    public BizTreeCacheSql(Ddl ddl, Repo repo, Loader loader) {
        this.ddl    = ddl;
        this.repo   = repo;
        this.loader = loader;
    }
}
