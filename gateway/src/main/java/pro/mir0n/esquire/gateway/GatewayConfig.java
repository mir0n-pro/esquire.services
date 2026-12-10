/*
 *  Esquire frameworks (tm)
 *  gateway service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 08/14/2026 mir0n  created: the gateway's @ComponentScan and @ConfigurationPropertiesScan, the one place its
 *                   packages are named; excludes GatewayApplication
 * 11/29/2026 mir0n  v2.0.4 -- bizBusClient() @Bean: common's BizBusClient on esq.gateway.biz-bus.timeout-seconds /
 *                   max-pending / sweep-ms, start / stop
 * 12/09/2026 mir0n  v2.0.5 -- bizBusClient() on BUS_KEY_BIZ
 */

package pro.mir0n.esquire.gateway;

import io.micrometer.tracing.Tracer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import pro.mir0n.esquire.backend.messaging.biz.BizBusClient;
import pro.mir0n.esquire.common.EsqConstants;

/**
 * The gateway, as a set of beans: the route predicate factory, the filters and the reactive security chain.
 * <p>
 * Everything that says WHICH packages make up the gateway lives here and nowhere else, so a process that
 * wants the gate inside it imports this one class instead of copying the list.
 * {@code GatewayApplication} is the gateway PROCESS: a main() and the startup listener.
 * <p>
 * The application class is excluded from the scan on purpose. Standing alone it is the primary source and is
 * registered directly, so the exclusion changes nothing; inside a composed process it must not be picked up
 * at all.
 */
@Configuration
@ComponentScan(
        basePackages = "pro.mir0n.esquire.gateway",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = GatewayApplication.class))
@ConfigurationPropertiesScan(basePackages = "pro.mir0n.esquire.gateway")
public class GatewayConfig {

    @Bean(initMethod = "start", destroyMethod = "stop")
    public BizBusClient bizBusClient(@Value("${esq.gateway.biz-bus.timeout-seconds:30}") long timeoutSeconds,
                                     @Value("${esq.gateway.biz-bus.max-pending:10000}") int maxPending,
                                     @Value("${esq.gateway.biz-bus.sweep-ms:500}") long sweepMs,
                                     ObjectProvider<Tracer> tracerProvider) {
        return new BizBusClient(EsqConstants.BUS_KEY_BIZ, timeoutSeconds, maxPending, sweepMs, tracerProvider);
    }
}
