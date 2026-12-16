package no.nav.oebs.melosys.kafka;

import lombok.extern.slf4j.Slf4j;
import no.nav.oebs.melosys.config.metrics.MelosysMetrics;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

@Slf4j
public class ScheduledFakturaStatusProducer  implements Job{

    private final StatusFakturaProducerService statusFakturaProducerService;
    private final MelosysMetrics melosysMetrics;

    public ScheduledFakturaStatusProducer(StatusFakturaProducerService statusFakturaProducerService,
                                          MelosysMetrics melosysMetrics) {
        this.statusFakturaProducerService = statusFakturaProducerService;
        this.melosysMetrics = melosysMetrics;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) {
        try {
            statusFakturaProducerService.hentOgSplitFakturaStatus();
            melosysMetrics.fakturaStatusJobSucceeded();
        } catch (RuntimeException e) {
            melosysMetrics.fakturaStatusJobFailed();
            throw e;
        }
    }

}
