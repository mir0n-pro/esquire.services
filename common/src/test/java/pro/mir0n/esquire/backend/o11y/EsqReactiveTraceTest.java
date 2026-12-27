package pro.mir0n.esquire.backend.o11y;

import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.contextpropagation.ObservationThreadLocalAccessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.util.context.Context;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class EsqReactiveTraceTest {

    @Test
    @DisplayName("the request's observation is current while the timer records, and only then")
    void recordsInsideTheObservation() {
        ObservationRegistry registry = ObservationRegistry.create();
        registry.observationConfig().observationHandler(context -> true);
        Observation observation = Observation.start("request", registry);
        AtomicReference<Observation> seen = new AtomicReference<>();
        Timer timer = Mockito.mock(Timer.class);
        Mockito.doAnswer(call -> {
            seen.set(registry.getCurrentObservation());
            return null;
        }).when(timer).record(12L, TimeUnit.MILLISECONDS);

        EsqReactiveTrace.record(timer, 12L, Context.of(ObservationThreadLocalAccessor.KEY, observation));

        assertSame(observation, seen.get());
        assertNull(registry.getCurrentObservation());
    }

    @Test
    @DisplayName("without an observation the timer still records")
    void recordsWithoutAnObservation() {
        Timer timer = new SimpleMeterRegistry().timer("t");

        EsqReactiveTrace.record(timer, 12L, Context.empty());

        assertEquals(1, timer.count());
    }
}
