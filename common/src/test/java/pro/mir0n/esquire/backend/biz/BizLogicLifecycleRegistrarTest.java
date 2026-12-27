package pro.mir0n.esquire.backend.biz;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class BizLogicLifecycleRegistrarTest {

    @Configuration
    static class App {
    }

    private static ConfigurableApplicationContext run(String module) {
        SpringApplication app = new SpringApplication(App.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.addListeners(new BizLogicLifecycleRegistrar());
        return app.run("--" + BizLogic.MODULE_PROPERTY + "=" + module);
    }

    @Test
    @DisplayName("the module runs through the context's close event and is stopped with the beans")
    void stopsAfterTheCloseEvent() {
        pro.mir0n.esquire.backend.dto.EsqObjectKind.declareBizFamily("asset");
        ConfigurableApplicationContext ctx = run(EsqBizMock.class.getName());
        IEsqBiz started = BizLogic.getInstance().getBiz();
        AtomicBoolean aliveOnClose = new AtomicBoolean();
        ctx.addApplicationListener(e -> {
            if (e instanceof org.springframework.context.event.ContextClosedEvent) {
                aliveOnClose.set(BizLogic.getInstance().getBiz() == started);
            }
        });
        ctx.close();
        assertThat(aliveOnClose).isTrue();
        assertThat(BizLogic.getInstance().getBiz()).isNotSameAs(started);
    }

    public static class AttachedBiz extends EsqBizMock {
        private EntityManager em;

        @Override
        public void attach(EntityManager em) {
            this.em = em;
        }
    }

    @Configuration
    static class DbApp {
        @Bean
        EntityManager em() {
            return mock(EntityManager.class);
        }
    }

    @Test
    @DisplayName("the module has the EntityManager before the ready event")
    void attachesBeforeReady() {
        SpringApplication app = new SpringApplication(DbApp.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.addListeners(new BizLogicLifecycleRegistrar());
        AtomicBoolean attached = new AtomicBoolean();
        app.addListeners((ApplicationListener<ApplicationReadyEvent>) e ->
                attached.set(((AttachedBiz) BizLogic.getInstance().getBiz()).em != null));
        app.run("--" + BizLogic.MODULE_PROPERTY + "=" + AttachedBiz.class.getName()).close();
        assertThat(attached).isTrue();
    }

    @Test
    @DisplayName("a module that cannot be used stops the application start")
    void badModule_stopsTheStart() {
        assertThatThrownBy(() -> run("no.such.Biz")).hasStackTraceContaining("no.such.Biz");
    }
}
