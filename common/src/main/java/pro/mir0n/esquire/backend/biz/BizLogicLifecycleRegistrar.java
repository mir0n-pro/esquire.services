/*
 *  Esquire frameworks (tm)
 *  common library
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: application listener: starts BizLogic on
 *                   ApplicationEnvironmentPreparedEvent, attaches the EntityManager on ApplicationStartedEvent,
 *                   stops BizLogic with the context's beans
 */

package pro.mir0n.esquire.backend.biz;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;

/**
 * Starts {@link BizLogic} once the config is readable, gives its module the service's database access, and stops it
 * with the context's beans.
 */
public class BizLogicLifecycleRegistrar implements ApplicationListener<ApplicationEvent>, Ordered {

    //xxx: after the config files are loaded, and before the messaging bus builds its rods: a refused module stops
    // the start with nothing to close
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 1;
    }

    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (event instanceof ApplicationEnvironmentPreparedEvent e) {
            BizLogic.getInstance().start(e.getEnvironment());
        } else if (event instanceof ApplicationPreparedEvent e) {
            //xxx: not on ContextClosedEvent: that comes before the running requests are drained, and they still need
            // the module. Beans are destroyed after the drain, and the one registered first goes last
            DefaultListableBeanFactory beans = (DefaultListableBeanFactory) e.getApplicationContext().getBeanFactory();
            beans.registerDisposableBean(BizLogic.class.getName(), BizLogic.getInstance()::stop);
        } else if (event instanceof ApplicationStartedEvent e) {
            //xxx: the database is there now, and the listeners of ApplicationReadyEvent may already read the module
            e.getApplicationContext().getBeanProvider(EntityManager.class)
                    .ifAvailable(BizLogic.getInstance().getBiz()::attach);
        }
    }
}
