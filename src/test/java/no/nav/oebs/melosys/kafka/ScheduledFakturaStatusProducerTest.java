package no.nav.oebs.melosys.kafka;

import no.nav.oebs.melosys.config.metrics.MelosysMetrics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobExecutionContext;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduledFakturaStatusProducerTest {

    @Mock
    private StatusFakturaProducerService statusFakturaProducerService;

    @Mock
    private MelosysMetrics melosysMetrics;

    @Mock
    private JobExecutionContext jobExecutionContext;

    @Test
    void execute_success_countsSuccess() {
        new ScheduledFakturaStatusProducer(statusFakturaProducerService, melosysMetrics).execute(jobExecutionContext);

        verify(statusFakturaProducerService).hentOgSplitFakturaStatus();
        verify(melosysMetrics).fakturaStatusJobSucceeded();
        verify(melosysMetrics, never()).fakturaStatusJobFailed();
    }

    @Test
    void execute_failure_countsFailureAndRethrows() {
        RuntimeException failure = new RuntimeException("Simulated DB failure");
        doThrow(failure).when(statusFakturaProducerService).hentOgSplitFakturaStatus();

        ScheduledFakturaStatusProducer job = new ScheduledFakturaStatusProducer(statusFakturaProducerService, melosysMetrics);

        assertThatThrownBy(() -> job.execute(jobExecutionContext)).isSameAs(failure);
        verify(melosysMetrics).fakturaStatusJobFailed();
        verify(melosysMetrics, never()).fakturaStatusJobSucceeded();
    }
}
