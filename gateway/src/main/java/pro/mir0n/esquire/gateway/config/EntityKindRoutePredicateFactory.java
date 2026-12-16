/*
 *  Esquire frameworks (tm)
 *  Gateway service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 04/07/2026 mir0n  created: custom route predicate factory -- routes by entity kind check (isAcct/isOrg/isUsr)
 * 12/10/2026 mir0n  v2.0.5 -- EntityKind=<family>: the kind's EsqObjectKind.inFamily() on the family, interned once;
 *                   the CHECKS map (isAcct, isOrg, isUsr) removed
 */
package pro.mir0n.esquire.gateway.config;

import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.List;
import java.util.function.Predicate;

/**
 * Custom route predicate factory that tests the {@code kind} query parameter against
 * a named entity-kind check from {@link EsqObjectKindStorage}.
 *
 * <p>YAML usage: {@code - EntityKind=biz}: the family the kind must be in ({@code org}, {@code usr},
 * {@code biz} for any biz family, or one biz family by its name).
 */
@Component
public class EntityKindRoutePredicateFactory
        extends AbstractRoutePredicateFactory<EntityKindRoutePredicateFactory.Config> {

    public EntityKindRoutePredicateFactory() {
        super(Config.class);
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("check");
    }

    @Override
    public Predicate<ServerWebExchange> apply(Config config) {
        //xxx: interned once here, so inFamily's identity check holds for the YAML's text
        String family = null;
        if (config.getCheck() != null) {
            family = config.getCheck().intern();
        }
        String routeFamily = family;
        return exchange -> {
            boolean ret = false;
            String kindParam = exchange.getRequest().getQueryParams().getFirst("kind");
            if (kindParam != null && routeFamily != null) {
                try {
                    int kindId = Integer.parseInt(kindParam);
                    ret = EsqObjectKindStorage.getInstance().get(kindId).inFamily(routeFamily);
                } catch (NumberFormatException ignored) {}
            }
            return ret;
        };
    }

    public static class Config {
        private String check;
        public String getCheck() { return check; }
        public void setCheck(String check) { this.check = check; }
    }
}
