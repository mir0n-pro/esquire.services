package pro.mir0n.esquire.audit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pro.mir0n.esquire.backend.biz.BizLogic;
import pro.mir0n.esquire.backend.biz.EsqBizMock;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import static org.assertj.core.api.Assertions.assertThat;

class AuditKeepDirectorTest {

    @BeforeAll
    static void loadKinds() {
        EsqObjectKindStorage.getInstance().init((String) null);
        BizLogic.getInstance().start(new EsqBizMock() {
            @Override
            public String auditKey(String family) {
                return "acct".equals(family) ? "account" : null;
            }
        });
    }

    @AfterAll
    static void stopBiz() {
        BizLogic.getInstance().stop();
    }

    @Test
    void declaresAuditSqlGroupAndKinds() {
        AuditKeepDirector director = new AuditKeepDirector();
        assertThat(director.sqlGroup()).isEqualTo("audit");
        assertThat(director.kinds())
                .isNotEmpty()
                .containsEntry(20, AuditKinds.ORG)
                .containsEntry(50, "account");
    }
}
