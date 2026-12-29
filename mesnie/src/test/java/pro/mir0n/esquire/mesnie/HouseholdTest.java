package pro.mir0n.esquire.mesnie;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;
import pro.mir0n.esquire.backend.module.IMicromodule;
import pro.mir0n.esquire.backend.validator.IValidator;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.enyMan.EnyManConfig;
import pro.mir0n.esquire.kcMaster.KcMasterConfig;
import pro.mir0n.esquire.keySmith.KeySmithConfig;
import pro.mir0n.messaging.BusConstants;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HouseholdTest {

    private static final String KEY_SMITH = "pro.mir0n.esquire.keySmith.KeySmithModule";

    private static Household household(String... classNames) {
        MockEnvironment env = new MockEnvironment();
        for (int i = 0; i < classNames.length; i++) {
            env.setProperty("esquire.modules[" + i + "]", classNames[i]);
        }
        Household ret = new Household();
        ret.init(env);
        return ret;
    }

    @Test
    @DisplayName("the shipped application.yml names the three modules, and declares every bus they speak on")
    void shippedConfiguration() throws Exception {
        MockEnvironment env = new MockEnvironment();
        for (PropertySource<?> source : new YamlPropertySourceLoader().load("yml", new ClassPathResource("application.yml"))) {
            env.getPropertySources().addLast(source);
        }
        Household household = new Household();
        household.init(env);

        assertThat(household.configurations()).containsExactly(EnyManConfig.class.getName(),
                KeySmithConfig.class.getName(), KcMasterConfig.class.getName());
        assertThat(household.busKeys()).containsExactlyInAnyOrder(EsqConstants.BUS_KEY_ENTITY,
                EsqConstants.BUS_KEY_AUDIT, EsqConstants.BUS_KEY_CLAIMS, EsqConstants.BUS_KEY_KC,
                EsqConstants.BUS_KEY_RR_CLAIMS);
        assertThat(household.validators()).isNotEmpty();
        for (String key : household.busKeys()) {
            assertThat(env.containsProperty(BusConstants.CONFIG_ROOT + "." + key + ".messaging-bus.bus-id")).as(key).isTrue();
        }
    }

    @Test
    @DisplayName("a module that cannot be created stops the start, and the message names it")
    void unknownModule() {
        assertThatThrownBy(() -> household(KEY_SMITH, "pro.mir0n.NoSuchModule"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("pro.mir0n.NoSuchModule");
    }

    @Test
    @DisplayName("a class that is not a module, a module named twice, and an empty list stop the start")
    void badLists() {
        assertThatThrownBy(() -> household("java.lang.Object")).hasMessageContaining("is not an IMicromodule");
        assertThatThrownBy(() -> household(KEY_SMITH, KEY_SMITH)).hasMessageContaining("named twice");
        assertThatThrownBy(() -> household()).hasMessageContaining("esquire.modules is empty");
    }

    @Test
    @DisplayName("two modules with a validator for the same kind are a fault")
    void sameKindTwice() {
        Household household = household(KEY_SMITH, SecondKeySmith.class.getName());
        assertThatThrownBy(household::validators).hasMessageContaining("second");
    }

    public static class SecondKeySmith implements IMicromodule {

        @Override
        public String name() {
            return "second";
        }

        @Override
        public Class<?> configuration() {
            return KeySmithConfig.class;
        }

        @Override
        public String[] busKeys() {
            return new String[0];
        }

        @Override
        public Map<Integer, IValidator> validators() {
            return new pro.mir0n.esquire.keySmith.KeySmithModule().validators();
        }
    }
}
