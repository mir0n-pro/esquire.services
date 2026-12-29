package pro.mir0n.esquire.bizTree.cache;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.EsqBizMock;
import pro.mir0n.esquire.backend.biz.IEsqBiz;
import pro.mir0n.esquire.backend.biz.IEsqBizNode;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.jpa.entity.EsqOrgJpa;
import pro.mir0n.esquire.backend.jpa.entity.EsqUsrJpa;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.bizTree.BizTreeConstants;
import pro.mir0n.esquire.bizTree.jpa.EsqOrgRepository;
import pro.mir0n.esquire.bizTree.jpa.EsqUsrRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BizTreeCacheLoaderTest {

    @Mock private EsqOrgRepository  orgRepo;
    @Mock private EsqUsrRepository  usrRepo;
    private final TestBiz           biz = new TestBiz();
    @Mock private JdbcTemplate      cacheDb;

    private BizTreeCacheLoader loader;

    private static final String FAMILY = "leaf";

    @BeforeAll
    static void seedKindStorage() {
        for (int id : new int[]{32, 34, 36, 38}) {
            EsqObjectKind usr = new EsqObjectKind();
            usr.setId(id);
            usr.setUsr(true);
            EsqObjectKindStorage.getInstance().init(usr);
        }
        bizFolder(BizTreeConstants.FOLDER_SYS_ADMIN, "Sys Admin-s", List.of(32));
        bizFolder(BizTreeConstants.FOLDER_ADMIN, "All Admin-s", List.of(32));
        bizFolder(8, "All clients", List.of(34));
        bizFolder(10, "All merchants", List.of(36));

        EsqObjectKind.declareBizFamily(FAMILY);
        for (int id : new int[]{50, 51, 52, 53, 54, 55}) {
            EsqObjectKind leaf = new EsqObjectKind();
            leaf.setId(id);
            leaf.setFamily(FAMILY, "true");
            EsqObjectKindStorage.getInstance().init(leaf);
        }
    }

    private static void bizFolder(int id, String title, List<Integer> childKinds) {
        EsqObjectKind folder = new EsqObjectKind();
        folder.setId(id);
        folder.setTitle(title);
        folder.setDesc(title + " folder");
        folder.setChildKinds(childKinds);
        EsqObjectKindStorage.getInstance().init(folder);
    }

    @AfterEach
    void stopBiz() {
        BizLogic.getInstance().stop();
        bizFolder(6, null, null);
        bizFolder(12, null, null);
        bizFolder(14, null, null);
    }

    @BeforeEach
    void setUp() {
        bizFolder(6, "All leaves", List.of(51));
        loader = newLoader(biz);
        when(cacheDb.batchUpdate(anyString(), anyList()))
                .thenAnswer(inv -> new int[((List<?>) inv.getArgument(1)).size()]);
    }

    // ---- helpers ----

    private BizTreeCacheLoader newLoader(IEsqBiz module) {
        BizLogic.getInstance().start(module);
        BizTreeCacheSql templates = new BizTreeCacheSql(
                new BizTreeCacheSql.Ddl("", "", ""),
                new BizTreeCacheSql.Repo("", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", ""),
                new BizTreeCacheSql.Loader("INSERT", "UPDATE", "SELECT")
        );
        CacheSqlSet sql = CacheSqlSet.forTable(templates, "ESQ_TREE");
        // A mock tx manager: TransactionTemplate runs the callback (getTransaction returns null, commit is a
        // no-op), so the read section executes exactly as before; the timeout/opt-out is exercised in integration.
        PlatformTransactionManager txManager = mock(PlatformTransactionManager.class);
        return new BizTreeCacheLoader(orgRepo, usrRepo, cacheDb, sql, new BizTreeFolders(module), txManager, 0);
    }

    private EsqOrgJpa org(String id, int kind, String parentId, String path) {
        EsqOrgJpa o = new EsqOrgJpa();
        o.setId(id); o.setKind(kind); o.setName("Org-" + id);
        o.setDesc("desc"); o.setParentId(parentId); o.setPath(path);
        return o;
    }

    private EsqUsrJpa usr(String id, int kind, String parentId, String path, String deleted) {
        EsqUsrJpa u = new EsqUsrJpa();
        u.setId(id); u.setKind(kind); u.setName("Usr-" + id);
        u.setDesc("desc"); u.setParentId(parentId); u.setPath(path); u.setDeleted(deleted);
        return u;
    }

    private IEsqBizNode leaf(String id, int kind, String usrId, String path, String status) {
        return new Node(id, kind, "LEAF-" + id, "desc", usrId, path, status);
    }

    private record Node(String id, Integer kind, String name, String desc, String parentId, String path,
                        String status) implements IEsqBizNode {
        @Override public String getId() { return id; }
        @Override public Integer getKind() { return kind; }
        @Override public String getName() { return name; }
        @Override public String getDesc() { return desc; }
        @Override public String getParentId() { return parentId; }
        @Override public String getPath() { return path; }
        @Override public String getStatus() { return status; }
        @Override public Long getChangeNo() { return 1L; }
        @Override public Long getPathChangeNo() { return 1L; }
    }

    private static class TestBiz extends EsqBizMock {
        private List<IEsqBizNode> nodes = List.of();

        @Override
        public boolean ownsFamily(String family) {
            return FAMILY.equals(family);
        }

        @Override
        public List<? extends IEsqBizNode> treeNodes() {
            return nodes;
        }

        @Override
        public int encodeStatus(int kind, String status) {
            int ret = super.encodeStatus(kind, status);
            if ("C".equals(status)) {
                ret = kind == 52 ? 3 : STATUS_DELETED;
            }
            return ret;
        }
    }

    @SuppressWarnings("unchecked")
    private List<Object[]> captureNodes() {
        ArgumentCaptor<List<Object[]>> captor = ArgumentCaptor.forClass(List.class);
        verify(cacheDb).batchUpdate(eq("INSERT"), captor.capture());
        return captor.getValue();
    }

    // ---- org: root org (etPk == 1) generates org node + sys-admin folder ----

    @Test
    @DisplayName("root org (etPk=1) -> 2 nodes: org + sys-admin folder")
    void rootOrg_generates2Nodes() {
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("1", 1, null, "1.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of());

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0)[0]).isEqualTo("1");      // org pk
        assertThat(rows.get(1)[0]).isEqualTo("1~2");    // sys-admin folder pk
        assertThat(rows.get(1)[1]).isEqualTo(2);        // folder etPk
        assertThat(rows.get(1)[2]).isEqualTo("Sys Admin-s");
    }

    // ---- org: non-root org (etPk > 1) generates org node + 4 folder nodes ----

    @Test
    @DisplayName("non-root org (etPk=3) -> 5 nodes: org + 4 folders")
    void nonRootOrg_generates5Nodes() {
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("2", 3, "1", "1.2.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of());

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).hasSize(5);
        assertThat(rows.get(0)[0]).isEqualTo("2");
        assertThat(rows.get(1)[0]).isEqualTo("2~4");
        assertThat(rows.get(2)[0]).isEqualTo("2~6");
        assertThat(rows.get(2)[2]).isEqualTo("All leaves");
        assertThat(rows.get(2)[3]).isEqualTo("All leaves folder");
        assertThat(rows.get(3)[0]).isEqualTo("2~8");
        assertThat(rows.get(4)[0]).isEqualTo("2~10");
    }

    // ---- user: orgPk=1 -> folder type 2 (sys-admin) ----

    @Test
    @DisplayName("user in org 1 -> parent = 1~2")
    void user_inRootOrg_parentIsSysAdminFolder() {
        when(orgRepo.findAllForTree()).thenReturn(List.of());
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 4, "1", "1.10.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0)[4]).isEqualTo("1~2");    // parentPk
    }

    // ---- user: etPk=34 -> folder type 8 (clients) ----

    @Test
    @DisplayName("user etPk=34 (client) -> parent = orgPk~8")
    void user_client_parentIsClientsFolder() {
        when(orgRepo.findAllForTree()).thenReturn(List.of());
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("20", 34, "2", "1.2.20.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows.get(0)[4]).isEqualTo("2~8");
    }

    // ---- user: etPk=36 -> folder type 10 (merchants) ----

    @Test
    @DisplayName("user etPk=36 (merchant) -> parent = orgPk~10")
    void user_merchant_parentIsMerchantsFolder() {
        when(orgRepo.findAllForTree()).thenReturn(List.of());
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("30", 36, "2", "1.2.30.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows.get(0)[4]).isEqualTo("2~10");
    }

    // ---- the status is the number the module gives ----

    @Test
    @DisplayName("deleted user -> status = 1")
    void user_deleted_statusIsDeleted() {
        when(orgRepo.findAllForTree()).thenReturn(List.of());
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 34, "2", "1.2.10.", "Y")));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows.get(0)[10]).isEqualTo(1);
    }

    // ---- asset: generates direct node + shortcut node ----

    @Test
    @DisplayName("asset -> 2 nodes: direct (under user) + shortcut (under org~6)")
    void asset_generates2Nodes_directAndShortcut() {
        when(orgRepo.findAllForTree()).thenReturn(List.of());
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 4, "2", "1.2.10.", null)));
        biz.nodes = List.of(leaf("100", 50, "10", "1.2.10.100.", "A"));

        loader.load();

        List<Object[]> rows = captureNodes();
        // user node + 2 asset nodes
        assertThat(rows).hasSize(3);
        Object[] direct   = rows.get(1);
        Object[] shortcut = rows.get(2);

        assertThat(direct[0]).isEqualTo("100");         // direct pk
        assertThat(direct[4]).isEqualTo("10");          // parent = user pk
        assertThat(direct[5]).isNull();                 // no link

        assertThat(shortcut[0]).isEqualTo("2~100");     // shortcut pk = orgPk~assetPk
        assertThat(shortcut[1]).isEqualTo(51);          // etPk + 1
        assertThat(shortcut[4]).isEqualTo("2~6");       // parent = org assets folder
        assertThat(shortcut[5]).isEqualTo("100");       // link = direct pk
    }

    @Test
    @DisplayName("one letter, two kinds: each has the number of its kind, and a shortcut has the number of its node")
    void asset_status_isAskedByKindAndLetter() {
        when(orgRepo.findAllForTree()).thenReturn(List.of());
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 34, "2", "1.2.10.", "N")));
        biz.nodes = List.of(leaf("100", 50, "10", "1.2.10.100.", "C"), leaf("101", 52, "10", "1.2.10.101.", "C"));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows.get(0)[10]).isEqualTo(0);
        assertThat(rows.get(1)[10]).isEqualTo(1);
        assertThat(rows.get(2)[10]).isEqualTo(1);
        assertThat(rows.get(3)[10]).isEqualTo(3);
    }

    @Test
    @DisplayName("no folder lists the leaf's shortcut kind: the org gets 3 folders, the leaf gets no shortcut")
    void noFolder_noShortcut() {
        bizFolder(6, "All leaves", null);
        biz.nodes = List.of(leaf("100", 50, "10", "1.2.10.", "O"));
        loader = newLoader(biz);
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("2", 3, "1", "1.2.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 34, "2", "1.2.10.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).extracting(r -> r[0]).containsExactly("2", "2~4", "2~8", "2~10", "10", "100");
    }

    @Test
    @DisplayName("a folder belongs to a kind: two kinds share folder 6, the third has its own folder 12")
    void folderByKind() {
        bizFolder(6, "All leaves", List.of(51, 53));
        bizFolder(12, "All papers", List.of(55));
        biz.nodes = List.of(leaf("100", 50, "10", "1.2.10.", "O"), leaf("101", 52, "10", "1.2.10.", "O"),
                leaf("102", 54, "10", "1.2.10.", "O"));
        loader = newLoader(biz);
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("2", 3, "1", "1.2.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 34, "2", "1.2.10.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).extracting(r -> r[0])
                .containsExactly("2", "2~4", "2~6", "2~8", "2~10", "2~12", "10", "100", "2~100", "101", "2~101",
                        "102", "2~102");
        assertThat(rows).filteredOn(r -> r[5] != null).extracting(r -> r[4]).containsExactly("2~6", "2~6", "2~12");
    }

    @Test
    @DisplayName("a user kind of the domain with a folder of its own: the org gets the folder, the user is in it")
    void userKindWithItsOwnFolder() {
        bizFolder(14, "All partners", List.of(38));
        loader = newLoader(biz);
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("2", 3, "1", "1.2.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 38, "2", "1.2.10.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).extracting(r -> r[0]).containsExactly("2", "2~4", "2~6", "2~8", "2~10", "2~14", "10");
        assertThat(rows.get(5)[2]).isEqualTo("All partners");
        assertThat(rows.get(5)[3]).isEqualTo("All partners folder");
        assertThat(rows.get(6)[4]).isEqualTo("2~14");
    }

    @Test
    @DisplayName("the mock: the tree loads with orgs and users only")
    void mock_orgsAndUsersOnly() {
        loader = newLoader(new EsqBizMock());
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("2", 3, "1", "1.2.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("10", 34, "2", "1.2.10.", null)));

        loader.load();

        List<Object[]> rows = captureNodes();
        assertThat(rows).extracting(r -> r[0]).containsExactly("2", "2~4", "2~8", "2~10", "10");
    }

    @Test
    @DisplayName("an entity of an org goes to the folder that lists its kind, a shortcut under the entity leads to the user")
    void orgEntityInFolder_withShortcut() {
        bizFolder(12, "Sets", List.of(54));
        loader = newLoader(biz);
        when(orgRepo.findAllForTree()).thenReturn(List.of(org("2", 20, "1", "1.2.")));
        when(usrRepo.findAllForTree()).thenReturn(List.of(usr("30", 34, "2", "1.2.30.", "Y")));
        IEsqBizNode set    = leaf("60", 54, "2", "1.2.", null);
        IEsqBizNode member = leaf("30", 34, "60", "1.2.30.", "Y");
        biz.nodes = List.of(set, new Shortcut(member));

        loader.load();

        List<Object[]> rows = captureNodes();
        Object[] setRow  = rows.stream().filter(r -> "60".equals(r[0])).findFirst().orElseThrow();
        Object[] linkRow = rows.stream().filter(r -> "60~30".equals(r[0])).findFirst().orElseThrow();
        assertThat(setRow[4]).isEqualTo("2~12");
        assertThat(setRow[5]).isNull();
        assertThat(linkRow[1]).isEqualTo(35);
        assertThat(linkRow[4]).isEqualTo("60");
        assertThat(linkRow[5]).isEqualTo("30");
        assertThat(linkRow[6]).isEqualTo(30L);
        assertThat(linkRow[9]).isEqualTo("1.2.30.");
        assertThat(linkRow[10]).isEqualTo(1);
    }

    private record Shortcut(IEsqBizNode to) implements IEsqBizNode {
        @Override public String getId() { return to.getId(); }
        @Override public Integer getKind() { return to.getKind(); }
        @Override public String getName() { return to.getName(); }
        @Override public String getDesc() { return to.getDesc(); }
        @Override public String getParentId() { return to.getParentId(); }
        @Override public String getPath() { return to.getPath(); }
        @Override public String getStatus() { return to.getStatus(); }
        @Override public Long getChangeNo() { return to.getChangeNo(); }
        @Override public Long getPathChangeNo() { return to.getPathChangeNo(); }
        @Override public boolean isShortcut() { return true; }
    }
}
