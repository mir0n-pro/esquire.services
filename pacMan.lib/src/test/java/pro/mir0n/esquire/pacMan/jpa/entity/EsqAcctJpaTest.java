package pro.mir0n.esquire.pacMan.jpa.entity;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EsqAcctJpaTest {

    @Test
    void esqAcct_carriesSuperFieldsPlusAccountData() {
        EsqAcctJpa acct = new EsqAcctJpa();
        acct.setName("C100");
        acct.setParentId("200");
        acct.setCcy("USD");
        acct.setBalance(123.45);
        acct.setStatus("O");
        acct.setFundedDate("2026-06-05");
        acct.setNegativeAllowed("N");

        Map<String, Object> body = new HashMap<>();
        acct.fillMap(body);

        assertThat(body)
                .containsEntry("name", "C100")          // -> accl_id
                .containsEntry("parentId", "200")       // -> accl_usr_pk
                .containsEntry("ccy", "USD")
                .containsEntry("balance", 123.45)
                .containsEntry("status", "O")
                .containsEntry("fundedDate", "2026-06-05")
                .containsEntry("negativeAllowed", "N");
    }
}
