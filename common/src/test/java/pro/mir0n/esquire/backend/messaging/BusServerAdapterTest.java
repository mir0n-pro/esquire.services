package pro.mir0n.esquire.backend.messaging;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BusServerAdapterTest {

    @Test
    void kinds_areComparedAsNumbers() {
        assertThat(BusServerAdapter.subscriptionOf(List.of(60))).isEqualTo("EntityKind = 60");
        assertThat(BusServerAdapter.subscriptionOf(List.of(33, 35, 60)))
                .isEqualTo("EntityKind = 33 OR EntityKind = 35 OR EntityKind = 60");
    }

    @Test
    void noKinds_isRefused() {
        assertThatThrownBy(() -> BusServerAdapter.subscriptionOf(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
