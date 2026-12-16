package no.nav.oebs.melosys.config.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MelosysMetricsTest {

    private SimpleMeterRegistry meterRegistry;
    private MelosysMetrics melosysMetrics;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        melosysMetrics = new MelosysMetrics(meterRegistry);
    }

    @Test
    void registersCountersWithZeroBeforeFirstEvent() {
        assertThat(count(MelosysMetrics.FAKTURASTATUS_JOB, "success")).isZero();
        assertThat(count(MelosysMetrics.FAKTURASTATUS_JOB, "failure")).isZero();
        assertThat(meterRegistry.get(MelosysMetrics.KAFKA_LISTENER_ERRORS).counter().count()).isZero();
    }

    @Test
    void countsJobResultsSeparately() {
        melosysMetrics.fakturaStatusJobSucceeded();
        melosysMetrics.fakturaStatusJobSucceeded();
        melosysMetrics.fakturaStatusJobFailed();

        assertThat(count(MelosysMetrics.FAKTURASTATUS_JOB, "success")).isEqualTo(2);
        assertThat(count(MelosysMetrics.FAKTURASTATUS_JOB, "failure")).isEqualTo(1);
    }

    @Test
    void countsKafkaListenerErrors() {
        melosysMetrics.kafkaListenerFailed();

        assertThat(meterRegistry.get(MelosysMetrics.KAFKA_LISTENER_ERRORS).counter().count()).isEqualTo(1);
    }

    private double count(String name, String result) {
        return meterRegistry.get(name).tag("result", result).counter().count();
    }
}
