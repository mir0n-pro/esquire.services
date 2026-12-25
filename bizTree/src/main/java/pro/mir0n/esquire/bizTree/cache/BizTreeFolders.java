/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: the org folders that list biz shortcut kinds, read from childKinds in the
 *                   kinds file: all(), folderKindFor(kind), linkKind(kind); a kind with no folder is logged as a
 *                   warning
 * 12/23/2026 mir0n  v2.0.6 -- the folders that list user kinds come from the kinds file too; foldersOf(orgKind)
 *                   in place of all(): the root org has the system admins folder only; homeFolderFor(kind): the
 *                   folder that lists the entity kind itself; no warning for a kind whose parent is an org
 */
package pro.mir0n.esquire.bizTree.cache;

import lombok.extern.slf4j.Slf4j;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.bizTree.BizTreeConstants;
import pro.mir0n.esquire.common.EsqConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The folders of an org, read once from the kinds file: a folder is a kind below the org kinds, and its childKinds name
 * the user kinds, the biz kinds, or the biz shortcut kinds it lists. Its title and description are the node's.
 */
@Slf4j
public class BizTreeFolders {

    private final List<EsqObjectKind>   folders      = new ArrayList<>();
    private final List<EsqObjectKind>   rootFolders  = new ArrayList<>();
    private final Map<Integer, Integer> folderByLink = new HashMap<>();

    public BizTreeFolders(IEsqBiz biz) {
        EsqObjectKindStorage kinds = EsqObjectKindStorage.getInstance();
        for (int id = BizTreeConstants.KIND_ORG_MIN; id < BizTreeConstants.KIND_ORG_MAX; id++) {
            EsqObjectKind folder = kinds.get(id);
            if (folder.getChildKinds() != null) {
                boolean listed = false;
                for (Integer childId : folder.getChildKinds()) {
                    listed = listed || kinds.get(childId).isUsr();
                    if (isServed(biz, kinds.get(childId))) {
                        listed = true;
                        //xxx: one shortcut for an entity in an org (its key is org~entity), so the first folder wins
                        folderByLink.putIfAbsent(childId, id);
                    }
                }
                if (listed && id != BizTreeConstants.FOLDER_SYS_ADMIN) {
                    folders.add(folder);
                    log.info("BizTreeFolders: folder {} lists the kinds {}", id, folder.getChildKinds());
                }
            }
        }
        rootFolders.add(kinds.get(BizTreeConstants.FOLDER_SYS_ADMIN));
        warnNoFolder(biz, kinds);
    }

    //xxx: an entity kind is one that another entity can have as a child (34 -> 50): nothing else in the kinds file
    // tells it from a shortcut kind. A folder that lists 50 in place of 51 is found here
    private void warnNoFolder(IEsqBiz biz, EsqObjectKindStorage kinds) {
        Set<Integer> entityKinds = new TreeSet<>();
        for (EsqObjectKind parent : kinds.getAll()) {
            //xxx: under an org the entity sits in the folder itself, so it needs no shortcut
            if (parent.isEntity() && !parent.isOrg() && parent.getChildKinds() != null) {
                for (Integer childId : parent.getChildKinds()) {
                    if (isServed(biz, kinds.get(childId))) {
                        entityKinds.add(childId);
                    }
                }
            }
        }
        for (Integer kind : entityKinds) {
            if (folderKindFor(kind) == null) {
                log.warn("BizTreeFolders: kind {} gets no shortcut: no folder lists its shortcut kind {}", kind, linkKind(kind));
            }
        }
    }

    private static boolean isServed(IEsqBiz biz, EsqObjectKind kind) {
        return kind.inFamily(EsqConstants.FAMILY_BIZ) && biz.ownsFamily(kind.getFamily());
    }

    /** The folders of an org. The root org has the folder of the system admins only. */
    public List<EsqObjectKind> foldersOf(int orgKind) {
        return orgKind > 1 ? folders : rootFolders;
    }

    public Integer folderKindFor(int bizKind) {
        return folderByLink.get(linkKind(bizKind));
    }

    /** The folder an entity of an org sits in: the one that lists the entity kind itself. Null when there is none. */
    public Integer homeFolderFor(int bizKind) {
        return folderByLink.get(bizKind);
    }

    public static int linkKind(int kind) {
        return kind + 1;
    }
}
