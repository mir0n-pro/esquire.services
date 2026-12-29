/*
 *  Esquire frameworks (tm)
 *  Mesnie service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 08/12/2026 mir0n  created: enyMan and keySmith in ONE process, each imported as its own @Configuration, with
 *                   kcMaster's identity work served in that same process. Declares what a PROCESS owns: the roles
 *                   repository, one AuditBusBridge, one IIdentityGateway, the startup storages and one
 *                   MessagingBusLifecycleRegistrar over the entity and audit buses. No kc rod is built.
 * 08/17/2026 mir0n  v1.2.13 T3.1 -- @Bean IMeterOwner meterOwner(entityBusId) declared here: a
 *                   MesnieMeterOwner, handed the entity bus id from the property the bus itself reads
 * 10/19/2026 mir0n  v2.0.1 -- the meter owner reads the entity bus id under BusConstants.CONFIG_ROOT
 * 11/18/2026 mir0n  v2.0.2 -- the ClaimsBusPublisher bean on esq.pure-oauth; the claims bus is built while
 *                   esq.pure-oauth is on
 * 11/23/2026 mir0n  v2.0.3 -- the ClaimsBusPublisher bean out; the claims bus is always built beside the entity
 *                   and audit buses
 * 12/09/2026 mir0n  v2.0.5 -- the bus keys add rr-claims
 * 12/10/2026 mir0n  v2.0.5 -- PacManLib.install() after the kinds load
 * 12/13/2026 mir0n  v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; PacManLib.install() removed
 * 12/13/2026 mir0n  v2.0.5 -- the audit @Bean is an ICommitBridge: a CommitBridge (herald-messaging) with the audit
 *                   message type and EsqEventContext, in place of AuditBusBridge
 * 12/29/2026 mir0n  v2.0.7 -- names no service: the configurations, the bus keys and the validators come from
 *                   Household; the identityGateway() @Bean out
 */

package pro.mir0n.esquire.mesnie;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import pro.mir0n.esquire.backend.service.EsqEventContext;
import pro.mir0n.messaging.bridge.CommitBridge;
import pro.mir0n.messaging.bridge.ICommitBridge;
import pro.mir0n.esquire.backend.biz.BizLogicLifecycleRegistrar;
import pro.mir0n.esquire.backend.o11y.IMeterOwner;
import pro.mir0n.esquire.backend.o11y.ObservabilityConfig;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.backend.storage.EsqRolesStorage;
import pro.mir0n.esquire.backend.storage.roles.JpaRolesRepository;
import pro.mir0n.esquire.backend.validator.ValidatorFactory;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusHealthIndicator;
import pro.mir0n.messaging.MessagingBus;
import pro.mir0n.messaging.BusConstants;

/**
 * Mesnie -- the household under one roof: several services as modules of ONE process.
 * <p>
 * Which modules, is said by {@code esquire.modules} in the configuration ({@link Household}). Each module brings its
 * own Spring configuration, its bus keys and its validators, so no service is named here.
 * <p>
 * What Mesnie owns is what a PROCESS owns: the roles repository, the audit bridge, the startup storages, and one bus
 * lifecycle over the buses of all modules. A bus between two modules has both ends in this process: its
 * {@code rod-class} is an in-process one, and an in-memory queue takes the place of the broker.
 */
@Slf4j
@SpringBootConfiguration
@EnableAutoConfiguration
@Import({ObservabilityConfig.class, HouseholdImportSelector.class})
@EnableJpaRepositories(basePackages = "pro.mir0n.esquire.backend.storage.roles")
public class MesnieApplication {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + MesnieApplication.class.getName());

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(MesnieApplication.class);
        app.addListeners(new MesnieApplicationStartingListener());
        app.addListeners(new MesnieApplicationReadyListener());
        app.addListeners(new BizLogicLifecycleRegistrar());
        // the bus lifecycle (build/start/close) in one call -- registered LAST so start() runs after roles load.
        app.addListeners(new MessagingBusLifecycleRegistrar());

        app.run(args);
    }

    /** The ONE audit bridge of this process, over the audit-bus x-rod the facade built from the audit-bus ref
     *  (role SERVER): an in-process keep (audit-b) or a bus producer (audit-c), per AUDIT_BUS_ID. The modules
     *  inject it by type, so exactly one may exist -- each service's own AuditConfig is out of its scan. */
    @Bean
    public ICommitBridge audit() {
        return new CommitBridge(MessagingBus.getInstance().getXRod(EsqConstants.BUS_KEY_AUDIT),
                BusConstants.MSG_TYPE_AUDIT, new EsqEventContext());
    }

    /** Which module each meter belongs to. Wired here, in the process that composes them; a service standing alone
     *  contributes none and every one of its meters carries its own name. */
    @Bean
    public IMeterOwner meterOwner(Environment env) {
        return new MesnieMeterOwner(Household.getInstance().getModules(), env);
    }

    public static class MesnieApplicationStartingListener implements ApplicationListener<ApplicationStartingEvent> {
        @Override
        public void onApplicationEvent(ApplicationStartingEvent event) {
            devLog.debug("ApplicationStartingEvent received: {}", event.getTimestamp());

            boolean result = EsqObjectKindStorage.getInstance().init((String) null);
            if (!result) {
                System.out.println("Failed to load esq-object-kinds.xml");
                System.exit(-1); // Exit the JVM immediately
            }
            devLog.debug("EsqObjectKindStorage loaded");

            result = EsqEntityDictionaryStorage.getInstance().init((String) null);
            if (!result) {
                System.out.println("Failed to load esq-entity-dictionaries.xml");
                System.exit(-1); // Exit the JVM immediately
            }
            devLog.debug("EsqEntityDictionaryStorage loaded");
        }
    }

    public static class MesnieApplicationReadyListener implements ApplicationListener<ApplicationReadyEvent> {
        @Override
        public void onApplicationEvent(ApplicationReadyEvent event) {
            JpaRolesRepository repo = event.getApplicationContext().getBean(JpaRolesRepository.class);
            boolean result = EsqRolesStorage.getInstance().init(repo);
            if (!result) {
                System.out.println("Failed to load EsqRolesStorage");
                System.exit(-1);
            }
            devLog.debug("EsqRolesStorage loaded");
        }
    }


    /** One registrar for the whole household: the modules first, then the buses they name. */
    public static class MessagingBusLifecycleRegistrar implements ApplicationListener<ApplicationEvent>, Ordered {

        @Override
        public int getOrder() {
            return Ordered.LOWEST_PRECEDENCE;   // each bus phase runs after the service's same-event listeners
        }

        @Override
        public void onApplicationEvent(ApplicationEvent event) {
            MessagingBus bus = MessagingBus.getInstance();
            if (event instanceof ApplicationEnvironmentPreparedEvent e) {
                Household household = Household.getInstance();
                household.init(e.getEnvironment());
                //xxx: one ValidatorFactory for the JVM, and it takes the whole map at once
                ValidatorFactory.getInstance().init(household.validators());
                bus.init(e.getEnvironment(), household.busKeys());
                devLog.debug("MessagingBus initiated (rods built, paused)");
            } else if (event instanceof ApplicationReadyEvent e) {
                bus.start();                             // run them -- traffic flows only from here
                devLog.debug("MessagingBus started (rods running)");
                BusHealthIndicator.register(e.getApplicationContext(), bus);   // forward bus connection health to /actuator/health (no @Bean)
                devLog.debug("MessagingBus health indicator registered");
            } else if (event instanceof ContextClosedEvent) {
                bus.close();                             // drain in-flight + close transport
                devLog.debug("MessagingBus closed (rods shut down)");
            }
        }
    }
}
