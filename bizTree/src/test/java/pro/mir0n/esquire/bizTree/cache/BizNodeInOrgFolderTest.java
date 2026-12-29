package pro.mir0n.esquire.bizTree.cache;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import pro.mir0n.esquire.backend.biz.EsqBizMock;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.bizTree.BizTreeConstants;
import pro.mir0n.esquire.bizTree.cache.impl.BizTreeCacheRepository;
import pro.mir0n.esquire.bizTree.h2.BizTreeH2Config;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BizNodeInOrgFolderTest {

    private static final String FAMILY = "asset";
    private static final int    ASSET  = 960;
    private static final int    DEED   = 962;
    private static final int    SET    = 964;
    private static final int    FOLDER = 16;
    private static final int    LINKS  = 18;
    private static final int    ADMIN  = 932;
    private static final int    USR    = 938;
    private static final int    USRS   = 14;

    private JdbcTemplate           cache;
    private BizTreeCacheRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        EsqObjectKind.declareBizFamily(FAMILY);
        kind(ASSET, true, null);
        kind(DEED, true, null);
        kind(DEED + 1, true, null);
        kind(SET, true, null);
        usrKind(ADMIN);
        usrKind(USR);
        kind(BizTreeConstants.FOLDER_ADMIN, false, List.of(ADMIN));
        kind(USRS, false, List.of(USR));
        kind(FOLDER, false, List.of(ASSET));
        kind(LINKS, false, List.of(DEED + 1));
        IEsqBiz biz = new EsqBizMock() {
            @Override
            public boolean ownsFamily(String family) {
                return FAMILY.equals(family);
            }
        };
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().addLast(new ResourcePropertySource("classpath:META-INF/h2-cache-sql.properties"));
        BizTreeCacheSql templates = new BizTreeH2Config().bizTreeCacheSql(env);
        cache = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1"));
        cache.execute(templates.ddl.createTable().replace("{table}", "ESQ_TREE"));
        cache.update("INSERT INTO ESQ_TREE (TREE_PK, TREE_ET_PK, TREE_NAME, TREE_ENTITY_PK, TREE_LEVEL, TREE_PATH,"
                + " TREE_ENTITY_PATH) VALUES ('1', 0, 'System', 1, 0, '1.', '1.')");
        repository = new BizTreeCacheRepository(cache, CacheSqlSet.forTable(templates, "ESQ_TREE"), new BizTreeFolders(biz));
        repository.insertOrgNodes(5, 20, "Office 5", null, "1", "1.5.");
        repository.insertOrgNodes(7, 20, "Office 7", null, "1", "1.7.");
        repository.insertUsrNode(40, ADMIN, "Admin", null, 5, "1.5.40.", 0);
    }

    @AfterEach
    void tearDown() {
        kind(BizTreeConstants.FOLDER_ADMIN, false, null);
        kind(USRS, false, null);
        kind(FOLDER, false, null);
        kind(LINKS, false, null);
    }

    private static void usrKind(int id) {
        EsqObjectKind ret = new EsqObjectKind();
        ret.setId(id);
        ret.setUsr(true);
        EsqObjectKindStorage.getInstance().init(ret);
    }

    private static void kind(int id, boolean biz, List<Integer> childKinds) {
        EsqObjectKind ret = new EsqObjectKind();
        ret.setId(id);
        ret.setTitle("Kind " + id);
        ret.setChildKinds(childKinds);
        if (biz) {
            ret.setFamily(FAMILY, "true");
        }
        EsqObjectKindStorage.getInstance().init(ret);
    }

    private void assertNode(String pk, String parentPk, String path, String entityPath, int level) {
        Map<String, Object> row = cache.queryForMap("SELECT * FROM ESQ_TREE WHERE TREE_PK = ?", pk);
        assertThat(row.get("TREE_TREE_PK_PARENT")).isEqualTo(parentPk);
        assertThat(row.get("TREE_PATH")).isEqualTo(path);
        assertThat(row.get("TREE_ENTITY_PATH")).isEqualTo(entityPath);
        assertThat(row.get("TREE_LEVEL")).isEqualTo(level);
    }

    @Test
    @DisplayName("a new org: the org has change numbers, its folders have none")
    void foldersHaveNoChangeNumbers() {
        Map<String, Object> org = cache.queryForMap("SELECT * FROM ESQ_TREE WHERE TREE_PK = '5'");
        assertThat(org.get("TREE_ENTITY_CHANGE_NO")).isEqualTo(1L);
        assertThat(org.get("TREE_PATH_CHANGE_NO")).isEqualTo(1L);

        List<Map<String, Object>> folders = cache.queryForList("SELECT * FROM ESQ_TREE WHERE TREE_TREE_PK_PARENT = '5'");
        assertThat(folders).isNotEmpty();
        for (Map<String, Object> folder : folders) {
            assertThat(folder.get("TREE_ENTITY_CHANGE_NO")).isNull();
            assertThat(folder.get("TREE_PATH_CHANGE_NO")).isNull();
        }
    }

    @Test
    @DisplayName("created under an org: in the folder that lists its kind, with no shortcut")
    void createdInTheFolder() {
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);

        assertNode("100", "5~16", "1.5.5~16.100.", "1.5.", 3);
        assertThat(cache.queryForObject("SELECT COUNT(*) FROM ESQ_TREE WHERE TREE_ENTITY_PK = 100", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("the org moves: the entity stays in the org's folder, whichever event comes first")
    void movesWithTheOrg() {
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);
        repository.insertBizNode(101, ASSET, "A101", null, 5, "1.5.", 0);

        repository.moveBizNode(100, ASSET, "1.7.5.");
        repository.moveOrgNode(5, "1.7.5.");
        repository.moveBizNode(101, ASSET, "1.7.5.");

        assertNode("5~16", "5", "1.7.5.5~16.", "1.7.5.", 3);
        assertNode("100", "5~16", "1.7.5.5~16.100.", "1.7.5.", 4);
        assertNode("101", "5~16", "1.7.5.5~16.101.", "1.7.5.", 4);
    }

    @Test
    @DisplayName("a user kind of the domain with a folder of its own: created there, and moved there")
    void userInItsOwnFolder() {
        repository.insertUsrNode(41, USR, "U41", null, 5, "1.5.41.", 0);
        assertNode("41", "5~14", "1.5.5~14.41.", "1.5.41.", 3);

        repository.moveUsrNode(41, USR, "1.7.41.");
        assertNode("41", "7~14", "1.7.7~14.41.", "1.7.41.", 3);
    }

    @Test
    @DisplayName("moved to an org right under the root: in that org's folder")
    void movesToAnotherOrg() {
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);

        repository.moveBizNode(100, ASSET, "1.7.");

        assertNode("100", "7~16", "1.7.7~16.100.", "1.7.", 3);
    }

    @Test
    @DisplayName("created under a user: under the user, with a shortcut in the org's folder")
    void underAUserAsBefore() {
        repository.insertBizNode(102, DEED, "D102", null, 40, "1.5.40.", 0);

        assertNode("102", "40", "1.5.5~4.40.102.", "1.5.40.", 4);
        assertNode("5~102", "5~18", "1.5.5~18.5~102.", "1.5.40.", 3);
    }

    private void shortcut(String parentPk, int usrPk, String parentPath, String entityPath, int level) {
        cache.update("INSERT INTO ESQ_TREE (TREE_PK, TREE_ET_PK, TREE_NAME, TREE_TREE_PK_PARENT, TREE_TREE_PK_LINK,"
                + " TREE_ENTITY_PK, TREE_LEVEL, TREE_PATH, TREE_ENTITY_PATH) VALUES (?, ?, 'U', ?, ?, ?, ?, ?, ?)",
                parentPk + "~" + usrPk, USR + 1, parentPk, usrPk, usrPk, level, parentPath + parentPk + "~" + usrPk + ".",
                entityPath);
    }

    private int countRows(int usrPk) {
        return cache.queryForObject("SELECT COUNT(*) FROM ESQ_TREE WHERE TREE_ENTITY_PK = ?", Integer.class, usrPk);
    }

    @Test
    @DisplayName("a user with shortcuts under two entities: a move under the same org, a new name, and a delete reach every shortcut")
    void shortcutsFollowTheUser() {
        repository.insertUsrNode(41, USR, "U41", null, 5, "1.5.41.", 0);
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);
        repository.insertBizNode(101, ASSET, "A101", null, 5, "1.5.", 0);
        shortcut("100", 41, "1.5.5~16.100.", "1.5.41.", 4);
        shortcut("101", 41, "1.5.5~16.101.", "1.5.41.", 4);

        repository.insertOrgNodes(9, 20, "Office 9", null, "5", "1.5.9.");
        repository.moveUsrNode(41, USR, "1.5.9.41.");
        assertNode("41", "9~14", "1.5.9.9~14.41.", "1.5.9.41.", 4);
        assertNode("100~41", "100", "1.5.5~16.100.100~41.", "1.5.9.41.", 4);
        assertNode("101~41", "101", "1.5.5~16.101.101~41.", "1.5.9.41.", 4);

        repository.updateNode(41, "New name", "d", 0);
        assertThat(cache.queryForList("SELECT DISTINCT TREE_NAME FROM ESQ_TREE WHERE TREE_ENTITY_PK = 41", String.class))
                .containsExactly("New name");

        repository.deleteNodes("100");
        assertThat(countRows(41)).isEqualTo(2);
        repository.deleteNodes("41");
        assertThat(countRows(41)).isZero();
    }

    @Test
    @DisplayName("one shortcut: a copy of the user's node under the entity, added once, and dropped alone")
    void oneShortcut_addedAndDropped() {
        repository.insertUsrNode(41, USR, "U41", "about", 5, "1.5.41.", 1);
        repository.stampEntityChangeNo(41, 7L);
        repository.stampPathChangeNo(41, 3L);
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);
        repository.insertBizNode(101, ASSET, "A101", null, 5, "1.5.", 0);

        repository.insertLinkNode("100", "41", USR + 1);
        repository.insertLinkNode("100", "41", USR + 1);
        repository.insertLinkNode("101", "41", USR + 1);
        repository.insertLinkNode("100", "999", USR + 1);
        repository.insertLinkNode("999", "41", USR + 1);

        assertThat(countRows(41)).isEqualTo(3);
        assertNode("100~41", "100", "1.5.5~16.100.100~41.", "1.5.41.", 4);
        Map<String, Object> row = cache.queryForMap("SELECT * FROM ESQ_TREE WHERE TREE_PK = '100~41'");
        assertThat(row.get("TREE_ET_PK")).isEqualTo(USR + 1);
        assertThat(row.get("TREE_NAME")).isEqualTo("U41");
        assertThat(row.get("TREE_DESC")).isEqualTo("about");
        assertThat(row.get("TREE_TREE_PK_LINK")).isEqualTo("41");
        assertThat(row.get("TREE_STATUS")).isEqualTo(1);
        assertThat(row.get("TREE_ENTITY_CHANGE_NO")).isEqualTo(7L);
        assertThat(row.get("TREE_PATH_CHANGE_NO")).isEqualTo(3L);

        repository.deleteNodes("100~41");
        assertThat(cache.queryForList("SELECT TREE_PK FROM ESQ_TREE WHERE TREE_ENTITY_PK = 41", String.class))
                .containsExactlyInAnyOrder("41", "101~41");
    }

    @Test
    @DisplayName("a user leaves the org of an entity: that shortcut goes, a shortcut under the new org stays")
    void shortcutGoes_whenTheUserLeavesTheOrg() {
        repository.insertUsrNode(41, USR, "U41", null, 5, "1.5.41.", 0);
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);
        repository.insertBizNode(170, ASSET, "A170", null, 7, "1.7.", 0);
        shortcut("100", 41, "1.5.5~16.100.", "1.5.41.", 4);
        shortcut("170", 41, "1.7.7~16.170.", "1.5.41.", 4);

        repository.moveUsrNode(41, USR, "1.7.41.");

        assertThat(cache.queryForList("SELECT TREE_PK FROM ESQ_TREE WHERE TREE_ENTITY_PK = 41", String.class))
                .containsExactlyInAnyOrder("41", "170~41");
    }

    @Test
    @DisplayName("the org moves with its entity and its user: the shortcut stays, whichever event comes first")
    void shortcutStays_whenTheOrgMoves() {
        for (boolean userFirst : new boolean[]{true, false}) {
            int asset = userFirst ? 100 : 101;
            int usr   = userFirst ? 41 : 42;
            String oldPath = userFirst ? "1.5." : "1.7.5.";
            String newPath = userFirst ? "1.7.5." : "1.5.";
            repository.insertUsrNode(usr, USR, "U", null, 5, oldPath + usr + ".", 0);
            repository.insertBizNode(asset, ASSET, "A", null, 5, oldPath, 0);
            shortcut(String.valueOf(asset), usr, oldPath + "5~16." + asset + ".", oldPath + usr + ".", 4);

            repository.moveOrgNode(5, newPath);
            if (userFirst) {
                repository.moveUsrNode(usr, USR, newPath + usr + ".");
                repository.moveBizNode(asset, ASSET, newPath);
            } else {
                repository.moveBizNode(asset, ASSET, newPath);
                repository.moveUsrNode(usr, USR, newPath + usr + ".");
            }

            assertNode(asset + "~" + usr, String.valueOf(asset), newPath + "5~16." + asset + "." + asset + "~" + usr + ".",
                    newPath + usr + ".", userFirst ? 5 : 4);
        }
    }

    @Test
    @DisplayName("an entity moves: the shortcuts under it follow, and keep the entity path of the user")
    void shortcutsFollowTheirParent() {
        repository.insertBizNode(100, ASSET, "A100", null, 5, "1.5.", 0);
        shortcut("100", 41, "1.5.5~16.100.", "1.5.41.", 4);

        repository.moveBizNode(100, ASSET, "1.7.5.");

        assertNode("100~41", "100", "1.7.5.5~16.100.100~41.", "1.5.41.", 5);
    }

    @Test
    @DisplayName("a kind in no folder: right under the org, it moves with the org, and its shortcuts follow or go")
    void rightUnderTheOrg() {
        repository.insertUsrNode(41, USR, "U41", null, 5, "1.5.41.", 0);
        repository.insertBizNode(103, SET, "S103", null, 5, "1.5.", 0);
        assertNode("103", "5", "1.5.103.", "1.5.", 2);
        shortcut("103", 41, "1.5.103.", "1.5.41.", 3);

        repository.moveBizNode(103, SET, "1.7.5.");
        repository.moveOrgNode(5, "1.7.5.");
        repository.moveUsrNode(41, USR, "1.7.5.41.");
        assertNode("103", "5", "1.7.5.103.", "1.7.5.", 3);
        assertNode("103~41", "103", "1.7.5.103.103~41.", "1.7.5.41.", 4);

        repository.moveUsrNode(41, USR, "1.7.41.");
        assertThat(countRows(41)).isEqualTo(1);
    }

    @Test
    @DisplayName("a shortcut under an entity of a user stays when the user it leads to moves")
    void underAUser_theShortcutStays() {
        repository.insertUsrNode(41, USR, "U41", null, 5, "1.5.41.", 0);
        repository.insertBizNode(102, DEED, "D102", null, 40, "1.5.40.", 0);
        shortcut("102", 41, "1.5.5~4.40.102.", "1.5.41.", 5);

        repository.moveUsrNode(41, USR, "1.7.41.");

        assertThat(countRows(41)).isEqualTo(2);
    }
}
