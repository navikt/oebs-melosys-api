package no.nav.oebs.melosys.kafka;

import lombok.extern.slf4j.Slf4j;
import no.nav.oebs.melosys.config.metrics.MelosysMetrics;
import org.apache.kafka.clients.consumer.Consumer;
import org.springframework.kafka.listener.ConsumerAwareListenerErrorHandler;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

@Slf4j
@Service(value = "kafkaErrorHandler")
public class KafkaErrorHandler implements ConsumerAwareListenerErrorHandler{

    private final MelosysMetrics melosysMetrics;

    public KafkaErrorHandler(MelosysMetrics melosysMetrics) {
        this.melosysMetrics = melosysMetrics;
    }

    public Object handleError(Message<?> message, ListenerExecutionFailedException e, Consumer<?, ?> consumer) {
        melosysMetrics.kafkaListenerFailed();
        log.warn("Exception thrown during kafka consuming with error message: {} and cause: {}",
                e.getMessage(), e.getCause() != null ? e.getCause().toString() : "unknown cause");

        return null;
    }
}
