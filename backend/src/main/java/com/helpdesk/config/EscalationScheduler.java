package com.helpdesk.config;

import com.helpdesk.domain.Ticket;
import com.helpdesk.service.EscalationAlertJob;

import java.util.List;

/** CR-01 (KAN-34): runs the escalation check on a schedule. (scaffold, KAN-34 automatic-alert red) */
public class EscalationScheduler {

    private final EscalationAlertJob job;

    public EscalationScheduler(EscalationAlertJob job) {
        this.job = job;
    }

    public List<Ticket> runEscalationCheck() {
        return job.run();
    }
}
