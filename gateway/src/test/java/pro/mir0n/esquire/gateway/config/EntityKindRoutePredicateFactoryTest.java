package pro.mir0n.esquire.gateway.config;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

class EntityKindRoutePredicateFactoryTest {

    private final EntityKindRoutePredicateFactory factory = new EntityKindRoutePredicateFactory();

    @BeforeAll
    static void initStorage() {
        EsqObjectKindStorage.getInstance().init(
            new EsqObjectKind(10, "org", "Org", "orgs", "",
                true, false, "", false, false, "", null, null, null, false, false, false, "New", "Delete", null)
        );
        EsqObjectKind asset = new EsqObjectKind(50, "cl_asset", "Client Asset", "cl_assets", "",
                false, false, "", false, false, "", null, null, null, false, false, false, "New", "Delete", null);
        EsqObjectKind.declareBizFamily("asset");
        asset.setFamily("asset", "true");
        EsqObjectKindStorage.getInstance().init(asset);
    }

    // ---- helpers ----

    private Predicate<ServerWebExchange> predicate(String check) {
        EntityKindRoutePredicateFactory.Config config = new EntityKindRoutePredicateFactory.Config();
        config.setCheck(check);
        return factory.apply(config);
    }

    private ServerWebExchange exchangeWithKind(String kind) {
        return MockServerWebExchange.from(
            MockServerHttpRequest.get("/esq-cmd-new").queryParam("kind", kind).build()
        );
    }

    private ServerWebExchange exchangeWithoutKind() {
        return MockServerWebExchange.from(
            MockServerHttpRequest.get("/esq-cmd-new").build()
        );
    }

    // ---- a trait: asset ----

    @Test
    void trait_assetKind_returnsTrue() {
        assertThat(predicate("asset").test(exchangeWithKind("50"))).isTrue();
    }

    @Test
    void trait_orgKind_returnsFalse() {
        assertThat(predicate("asset").test(exchangeWithKind("10"))).isFalse();
    }

    @Test
    void trait_unknownKind_returnsFalse() {
        assertThat(predicate("asset").test(exchangeWithKind("999"))).isFalse();
    }

    @Test
    void trait_missingKindParam_returnsFalse() {
        assertThat(predicate("asset").test(exchangeWithoutKind())).isFalse();
    }

    @Test
    void trait_nonNumericKind_returnsFalse() {
        assertThat(predicate("asset").test(exchangeWithKind("abc"))).isFalse();
    }

    // ---- a trait the kind does not carry ----

    @Test
    void family_fromYamlText_isInterned() {
        assertThat(predicate(new String("asset")).test(exchangeWithKind("50"))).isTrue();
    }

    @Test
    void family_org_returnsTrueForOrgKind() {
        assertThat(predicate("org").test(exchangeWithKind("10"))).isTrue();
        assertThat(predicate("org").test(exchangeWithKind("50"))).isFalse();
    }

    @Test
    void biz_anyBizFamily_neverOrg() {
        assertThat(predicate("biz").test(exchangeWithKind("50"))).isTrue();
        assertThat(predicate("biz").test(exchangeWithKind("10"))).isFalse();
        assertThat(predicate("biz").test(exchangeWithKind("999"))).isFalse();
    }

    @Test
    void absentTrait_returnsFalse() {
        assertThat(predicate("isAdmin").test(exchangeWithKind("50"))).isFalse();
    }
}
