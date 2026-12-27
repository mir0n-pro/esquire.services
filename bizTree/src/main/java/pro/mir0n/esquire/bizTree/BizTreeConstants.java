/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/25/2026 mir0n  created: centralized constants for status codes, folder kinds, entity kind
 *                   ranges, folder names, H2 column names, JSON field names, key separator
 * 03/26/2026 mir0n  folderKindForUsr(): data-driven folder routing via EsqObjectKindStorage childKinds;
 *                   KIND_USR_CLIENT/KIND_USR_MERCHANT removed
 * 03/31/2026 mir0n  folderKindForUsr(): skip FOLDER_SYS_ADMIN -- prevents admin users from being mis-routed into root-org sys-admin folder
 * 12/13/2026 mir0n  v2.0.5 -- FOLDER_ACCOUNT, FOLDER_ACCOUNT_NAME and FOLDER_ACCOUNT_DESC removed
 * 12/23/2026 mir0n  v2.0.6 -- FOLDER_CLIENT, FOLDER_MERCHANT and the FOLDER_*_NAME and FOLDER_*_DESC constants
 *                   removed
 * 12/27/2026 mir0n  v2.0.7 -- decodeStatus(), the STATUS_* and the FLAG_* constants removed
 */
package pro.mir0n.esquire.bizTree;

import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

/**
 * Centralized constants for the BizTree service.
 *
 * Covers: folder entity kinds,
 * entity kind ranges, H2 column names, and the folder composite-key separator.
 */
public class BizTreeConstants {

    private BizTreeConstants() {}

    // --- Folder entity kinds (tree_et_pk for virtual folder nodes) ---
    public static final int FOLDER_SYS_ADMIN = 2;    // root-org sys-admin folder
    public static final int FOLDER_ADMIN     = 4;    // all-admins folder

    // --- Root org primary key ---
    public static final long ORG_ROOT_PK = 1L;

    // --- Entity kind ranges (for broadcast consumer dispatch) ---
    public static final int KIND_ORG_MIN = 0;
    public static final int KIND_ORG_MAX = 20;
    public static final int KIND_USR_MIN = 30;
    public static final int KIND_USR_MAX = 50;

    // --- H2 cache table column names ---
    public static final String COL_PK        = "tree_pk";
    public static final String COL_PARENT_PK = "tree_tree_pk_parent";
    public static final String COL_LINK_PK   = "tree_tree_pk_link";
    public static final String COL_NAME      = "tree_name";
    public static final String COL_ET_PK     = "tree_et_pk";
    public static final String COL_ENTITY_PK = "tree_entity_pk";
    public static final String COL_STATUS    = "tree_status";
    public static final String COL_LEVEL     = "tree_level_adj";
    public static final String COL_DESC      = "tree_desc";
    public static final String COL_PATH      = "tree_path";


    // --- Folder routing helper ---
    // Returns the folder kind for a non-root-org user by searching EsqObjectKindStorage:
    // finds the folder kind (id < KIND_ORG_MAX) whose childKinds contains etPk.
    // Defaults to FOLDER_ADMIN if no match is found.
    public static int folderKindForUsr(int etPk) {
        int ret = FOLDER_ADMIN;
        for (EsqObjectKind k : EsqObjectKindStorage.getInstance().getAll()) {
            if (k.getId() < KIND_ORG_MAX && k.getChildKinds() != null && k.getChildKinds().contains(etPk)) {
                if (k.getId() == FOLDER_SYS_ADMIN) {
                    continue;
                }
                ret = k.getId();
                break;
            }
        }
        return ret;
    }
}
