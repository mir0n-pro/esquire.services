package pro.mir0n.esquire.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EsqEventContextTest {

    private final EsqEventContext context = new EsqEventContext();

    @AfterEach
    void tearDown() {
        EsqContextHolder.clear();
    }

    @Test
    @DisplayName("the three ids come from the request context of the thread")
    void ids_comeFromTheContext() {
        EsqContextHolder.set(new EsqRequestContext("corr-1", "req-1", "uid-9", "1.2.", List.of()));
        assertThat(context.correlationId()).isEqualTo("corr-1");
        assertThat(context.requestId()).isEqualTo("req-1");
        assertThat(context.uid()).isEqualTo("uid-9");
    }

    @Test
    @DisplayName("no request context gives no ids")
    void noContext_givesNulls() {
        assertThat(context.correlationId()).isNull();
        assertThat(context.requestId()).isNull();
        assertThat(context.uid()).isNull();
    }
}
