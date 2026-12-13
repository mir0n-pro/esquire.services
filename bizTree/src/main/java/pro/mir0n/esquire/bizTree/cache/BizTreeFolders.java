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
 * The folders of an org that list shortcuts to biz entities, read once from the kinds file: a folder is a kind below
 * the org kinds, and its childKinds name the shortcut kinds it lists.
 */
@Slf4j
public class BizTreeFolders {

    private final List<EsqObjectKind>   folders      = new ArrayList<>();
    private final Map<Integer, Integer> folderByLink = new HashMap<>();

    public BizTreeFolders(IEsqBiz biz) {
        EsqObjectKindStorage kinds = EsqObjectKindStorage.getInstance();
        for (int id = BizTreeConstants.KIND_ORG_MIN; id < BizTreeConstants.KIND_ORG_MAX; id++) {
            EsqObjectKind folder = kinds.get(id);
            if (folder.getChildKinds() != null) {
                boolean listsBiz = false;
                for (Integer childId : folder.getChildKinds()) {
                    if (isServed(biz, kinds.get(childId))) {
                        listsBiz = true;
                        //xxx: one shortcut for an entity in an org (its key is org~entity), so the first folder wins
                        folderByLink.putIfAbsent(childId, id);
                    }
                }
                if (listsBiz) {
                    folders.add(folder);
                    log.info("BizTreeFolders: folder {} lists the shortcut kinds {}", id, folder.getChildKinds());
                }
            }
        }
        warnNoFolder(biz, kinds);
    }

    //xxx: an entity kind is one that another entity can have as a child (34 -> 50): nothing else in the kinds file
    // tells it from a shortcut kind. A folder that lists 50 in place of 51 is found here
    private void warnNoFolder(IEsqBiz biz, EsqObjectKindStorage kinds) {
        Set<Integer> entityKinds = new TreeSet<>();
        for (EsqObjectKind parent : kinds.getAll()) {
            if (parent.isEntity() && parent.getChildKinds() != null) {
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

    public List<EsqObjectKind> all() {
        return folders;
    }

    public Integer folderKindFor(int bizKind) {
        return folderByLink.get(linkKind(bizKind));
    }

    public static int linkKind(int kind) {
        return kind + 1;
    }
}
