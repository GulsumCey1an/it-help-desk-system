package com.helpdesk.config;

import com.helpdesk.domain.Ticket;
import com.helpdesk.service.EscalationAlertJob;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CR-01 (KAN-34): runs the escalation check automatically, by default every 5 minutes
 * ({@code helpdesk.escalation.interval}, ISO-8601 duration). Can be switched off with
 * {@code helpdesk.escalation.scheduler.enabled=false}; the supervisor button stays available.
 */
@Component
@EnableScheduling
@ConditionalOnProperty(name = "helpdesk.escalation.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class EscalationScheduler {

    private final EscalationAlertJob job;

    public EscalationScheduler(EscalationAlertJob job) {
        this.job = job;
    }

    @Scheduled(fixedDelayString = "${helpdesk.escalation.interval:PT5M}",
            initialDelayString = "${helpdesk.escalation.interval:PT5M}")
    public List<Ticket> runEscalationCheck() {
        return job.run();
    }
}
