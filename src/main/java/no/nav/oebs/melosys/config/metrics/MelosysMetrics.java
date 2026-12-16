package no.nav.oebs.melosys.config.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MelosysMetrics {

    static final String FAKTURASTATUS_JOB = "oebs.melosys.fakturastatus.job";
    static final String KAFKA_LISTENER_ERRORS = "oebs.melosys.kafka.listener.errors";

    private final Counter fakturaStatusJobSuccess;
    private final Counter fakturaStatusJobFailure;
    private final Counter kafkaListenerErrors;

    public MelosysMetrics(MeterRegistry meterRegistry) {
        this.fakturaStatusJobSuccess = Counter.builder(FAKTURASTATUS_JOB)
                .description("Kjøringer av jobben som sender fakturastatus fra OeBS til Kafka")
                .tag("result", "success")
                .register(meterRegistry);
        this.fakturaStatusJobFailure = Counter.builder(FAKTURASTATUS_JOB)
                .description("Kjøringer av jobben som sender fakturastatus fra OeBS til Kafka")
                .tag("result", "failure")
                .register(meterRegistry);
        this.kafkaListenerErrors = Counter.builder(KAFKA_LISTENER_ERRORS)
                .description("Fakturameldinger fra Kafka som feilet i lytteren")
                .register(meterRegistry);
    }

    public void fakturaStatusJobSucceeded() {
        fakturaStatusJobSuccess.increment();
    }

    public void fakturaStatusJobFailed() {
        fakturaStatusJobFailure.increment();
    }

    public void kafkaListenerFailed() {
        kafkaListenerErrors.increment();
    }
}
