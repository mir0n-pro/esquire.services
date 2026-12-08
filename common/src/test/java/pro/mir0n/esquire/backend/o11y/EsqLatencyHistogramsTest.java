package pro.mir0n.esquire.backend.o11y;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EsqLatencyHistogramsTest {

    private static boolean buckets(MeterFilter filter, String name) {
        Meter.Id id = new Meter.Id(name, Tags.empty(), null, null, Meter.Type.TIMER);
        DistributionStatisticConfig config = filter.configure(id, DistributionStatisticConfig.DEFAULT);
        return Boolean.TRUE.equals(config.isPercentileHistogram());
    }

    @Test
    @DisplayName("a timer a service names in histogram-timers gets buckets; one it does not name gets none")
    void serviceTimers() {
        MeterFilter filter = new ObservabilityConfig().esqLatencyHistograms(true, " esq.socket.outer, esq.socket.inner ");
        assertThat(buckets(filter, "esq.socket.outer")).isTrue();
        assertThat(buckets(filter, "esq.socket.inner")).isTrue();
        assertThat(buckets(filter, "esq.socket.other")).isFalse();
        assertThat(buckets(filter, "esq.gw.outer")).isTrue();
    }

    @Test
    @DisplayName("no histogram-timers: the framework's own timers only; histograms off: no buckets at all")
    void noServiceTimers() {
        assertThat(buckets(new ObservabilityConfig().esqLatencyHistograms(true, ""), "esq.socket.outer")).isFalse();
        assertThat(buckets(new ObservabilityConfig().esqLatencyHistograms(false, "esq.socket.outer"),
                "esq.socket.outer")).isFalse();
    }
}
