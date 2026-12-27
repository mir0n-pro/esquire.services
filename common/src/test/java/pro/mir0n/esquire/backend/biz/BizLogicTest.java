package pro.mir0n.esquire.backend.biz;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BizLogicTest {

    public static class AssetBiz extends EsqBizFake {
        public AssetBiz() {
            super("asset");
        }
    }

    public abstract static class EsqBizFake implements IEsqBiz {
        private final String family;
        boolean stopped;

        EsqBizFake(String family) {
            this.family = family;
        }

        @Override public boolean ownsFamily(String name) { return family.equals(name); }
        @Override public String queries() { return "fake"; }
        @Override public void attach(EntityManager em) { }
        @Override public void stop() { stopped = true; }
        @Override public Long newEntityId() { return 77L; }
        @Override public pro.mir0n.esquire.backend.dto.EsqEntity createEntity(int kind) { return null; }
        @Override public pro.mir0n.esquire.backend.jpa.EsqEntityJpa createEntityJpa(int kind) { return null; }
        @Override public void insert(pro.mir0n.esquire.backend.jpa.EsqEntityJpa e, String u, String c, String r) { }
        @Override public java.util.List<pro.mir0n.esquire.backend.jpa.EsqEntityJpa> children(String p, String r) { return java.util.List.of(); }
        @Override public java.util.List<? extends IEsqBizNode> treeNodes() { return java.util.List.of(); }
        @Override public String auditKey(String name) { return null; }
    }

    private final BizLogic logic = BizLogic.getInstance();

    @AfterEach
    void stop() {
        logic.stop();
    }

    @Test
    @DisplayName("no module named and no biz family declared: the mock")
    void noName_noFamily_isMock() {
        logic.start(null, null, Set.of());
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
    }

    @Test
    @DisplayName("encodeStatus: the default marks a deleted user, and nothing else")
    void encodeStatus_default_isTheUsersFlag() {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
        IEsqBiz mock = new EsqBizMock();
        assertThat(mock.encodeStatus(34, "Y")).isEqualTo(IEsqBiz.STATUS_DELETED);
        assertThat(mock.encodeStatus(34, "N")).isEqualTo(IEsqBiz.STATUS_OK);
        assertThat(mock.encodeStatus(34, "C")).isEqualTo(IEsqBiz.STATUS_OK);
        assertThat(mock.encodeStatus(34, null)).isEqualTo(IEsqBiz.STATUS_OK);
        assertThat(mock.encodeStatus(20, "Y")).isEqualTo(IEsqBiz.STATUS_OK);
        assertThat(mock.encodeStatus(-5, "Y")).isEqualTo(IEsqBiz.STATUS_OK);
    }

    @Test
    @DisplayName("newEntityId: the mock has no rule (null), a named module gives its own id")
    void newEntityId_mockIsNull_moduleIsItsOwn() {
        logic.start(null, null, Set.of());
        assertThat(logic.getBiz().newEntityId()).isNull();
        logic.start(AssetBiz.class.getName(), null, Set.of("asset"));
        assertThat(logic.getBiz().newEntityId()).isEqualTo(77L);
    }

    @Test
    @DisplayName("no module named while a biz family is declared: the start fails, the family named")
    void noName_withFamily_fails() {
        assertThatThrownBy(() -> logic.start(" ", null, Set.of("asset")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("asset").hasMessageContaining(BizLogic.MODULE_PROPERTY);
    }

    @Test
    @DisplayName("the mock named on purpose is allowed next to a declared family")
    void namedMock_isAllowed() {
        logic.start(EsqBizMock.class.getName(), null, Set.of("asset"));
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
    }

    @Test
    @DisplayName("a named module that owns every declared family is taken")
    void namedModule_isTaken() {
        logic.start(AssetBiz.class.getName(), null, Set.of("asset"));
        assertThat(logic.getBiz()).isInstanceOf(AssetBiz.class);
    }

    @Test
    @DisplayName("a named module that misses a declared family fails the start and is not taken")
    void namedModule_missingFamily_fails() {
        assertThatThrownBy(() -> logic.start(AssetBiz.class.getName(), null, Set.of("asset", "omnibus")))
                .hasMessageContaining("omnibus");
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
    }

    @Test
    @DisplayName("an unknown class and a class that is no biz module fail the start, the name in the message")
    void badClass_fails() {
        assertThatThrownBy(() -> logic.start("no.such.Biz", null, Set.of())).hasMessageContaining("no.such.Biz");
        assertThatThrownBy(() -> logic.start("java.lang.String", null, Set.of())).hasMessageContaining("java.lang.String");
    }

    @Test
    @DisplayName("start(Environment) reads the property and the declared families")
    void start_readsEnvironment() {
        EsqObjectKind.declareBizFamily("asset");
        assertThatThrownBy(() -> logic.start(new MockEnvironment())).hasMessageContaining("asset");
        logic.start(new MockEnvironment().withProperty(BizLogic.MODULE_PROPERTY, EsqBizMock.class.getName()));
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
    }

    @Test
    @DisplayName("queries that are another module's fail the start, both names in the message")
    void foreignQueries_fail() {
        assertThatThrownBy(() -> logic.start(AssetBiz.class.getName(), "biz/mock", Set.of("asset")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("biz/mock").hasMessageContaining("fake");
        assertThatThrownBy(() -> logic.start(EsqBizMock.class.getName(), "fake", Set.of("asset")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
    }

    @Test
    @DisplayName("the module's own queries are taken, read from the environment")
    void ownQueries_areTaken() {
        logic.start(new MockEnvironment().withProperty(BizLogic.MODULE_PROPERTY, EsqBizMock.class.getName())
                .withProperty(BizLogic.QUERIES_PROPERTY, "biz/mock"));
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
        logic.start(AssetBiz.class.getName(), "fake", Set.of("asset"));
        assertThat(logic.getBiz()).isInstanceOf(AssetBiz.class);
    }

    @Test
    @DisplayName("stop releases the module and goes back to the mock")
    void stop_releases() {
        logic.start(AssetBiz.class.getName(), null, Set.of("asset"));
        AssetBiz module = (AssetBiz) logic.getBiz();
        logic.stop();
        assertThat(module.stopped).isTrue();
        assertThat(logic.getBiz()).isInstanceOf(EsqBizMock.class);
    }
}
