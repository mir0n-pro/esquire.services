package pro.mir0n.esquire.pacMan;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.MapPropertySource;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.dto.EsqEntityFactory;
import pro.mir0n.esquire.backend.dto.entity.EsqOrg;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.pacMan.dto.entity.EsqAcct;
import pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PacBizTest {

    @BeforeAll
    static void start() {
        assertThat(EsqObjectKindStorage.getInstance().init((String) null)).isTrue();
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().addFirst(new MapPropertySource("test",
                Map.of(BizLogic.MODULE_PROPERTY, PacBiz.class.getName())));
        BizLogic.getInstance().start(env);
    }

    @AfterAll
    static void stop() {
        BizLogic.getInstance().stop();
    }

    @Test
    @DisplayName("the shipped kinds file and the pac module fit: the module starts")
    void moduleStarts() {
        assertThat(BizLogic.getInstance().getBiz()).isInstanceOf(PacBiz.class);
    }

    @Test
    @DisplayName("common's factory makes the account through the module, and still makes an org")
    void factory_makesAccount() {
        EsqEntityFactory factory = EsqEntityFactory.getInstance();
        assertThat(factory.createEntity(PacKinds.KIND_CL_ACCT)).isInstanceOf(EsqAcct.class);
        assertThat(factory.createEntity(PacKinds.KIND_P_ACCT)).isInstanceOf(EsqAcct.class);
        assertThat(factory.createEntity(20)).isInstanceOf(EsqOrg.class);
    }

    @Test
    @DisplayName("a row object carries its kind; a kind of another family gives none")
    void entityJpa_onlyForAccounts() {
        PacBiz biz = new PacBiz();
        assertThat(biz.createEntityJpa(PacKinds.KIND_MR_ACCT)).isInstanceOf(EsqAcctJpa.class);
        assertThat(biz.createEntityJpa(PacKinds.KIND_MR_ACCT).getKind()).isEqualTo(PacKinds.KIND_MR_ACCT);
        assertThat(biz.createEntityJpa(20)).isNull();
    }

    @Test
    @DisplayName("auditKey: the account's statement for its own family, null for another")
    void auditKey_ownFamilyOnly() {
        assertThat(new PacBiz().auditKey("acct")).isEqualTo("account");
        assertThat(new PacBiz().auditKey("other")).isNull();
    }
}
