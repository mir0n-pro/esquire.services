/*
 *  Esquire frameworks (tm)
 *  blinkyPostern service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: the blinkyPostern process, the side gate of the blinky app; the bus health
 *                   on /actuator/health, kept out of the readiness group
 * 12/09/2026 mir0n  v2.0.5 -- the bus keys add rr-claims
 */
package pro.mir0n.esquire.blinkyPostern;

import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.Ordered;
import pro.mir0n.esquire.backend.o11y.ObservabilityConfig;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusHealthIndicator;
import pro.mir0n.messaging.MessagingBus;

/**
 * The blinkyPostern process: the side gate of the blinky app. Money commands come in over a WebSocket and go
 * on to paacMan over the biz bus.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@Import({ObservabilityConfig.class, BlinkyPosternConfig.class})
public class BlinkyPosternApplication {

    private static final org.slf4j.Logger devLog =
            LoggerFactory.getLogger("develop." + BlinkyPosternApplication.class.getName());

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(BlinkyPosternApplication.class);
        app.addListeners(new MessagingBusLifecycleRegistrar());
        app.run(args);
    }

    //xxx: the bus health goes to /actuator/health but NOT to the readiness group -- with the broker down the
    // postern stays ready and every command answers 503
    public static class MessagingBusLifecycleRegistrar implements ApplicationListener<ApplicationEvent>, Ordered {

        @Override
        public int getOrder() {
            return Ordered.LOWEST_PRECEDENCE;
        }

        @Override
        public void onApplicationEvent(ApplicationEvent event) {
            MessagingBus bus = MessagingBus.getInstance();
            if (event instanceof ApplicationEnvironmentPreparedEvent e) {
                bus.init(e.getEnvironment(), new String[]{EsqConstants.BUS_KEY_BIZ, EsqConstants.BUS_KEY_CLAIMS,
                        EsqConstants.BUS_KEY_RR_CLAIMS});
                devLog.debug("MessagingBus initiated (rods built, paused)");
            } else if (event instanceof ApplicationReadyEvent e) {
                bus.start();
                devLog.debug("MessagingBus started (rods running)");
                BusHealthIndicator.register(e.getApplicationContext(), bus);
                devLog.debug("MessagingBus health indicator registered");
            } else if (event instanceof ContextClosedEvent) {
                bus.close();
                devLog.debug("MessagingBus closed (rods shut down)");
            }
        }
    }
}
