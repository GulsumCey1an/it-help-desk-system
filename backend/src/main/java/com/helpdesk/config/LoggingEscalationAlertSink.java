package com.helpdesk.config;

import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.User;
import com.helpdesk.service.EscalationAlertSink;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** CR-01 (KAN-34): the alert is written to the application log; e-mail delivery is out of scope (spec: defer external e-mail). */
public class LoggingEscalationAlertSink implements EscalationAlertSink {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingEscalationAlertSink.class);

    @Override
    public void alert(User itManager, Ticket ticket) {
        LOG.warn("ESCALATION ALERT to {} <{}>: ticket {} missed its response deadline; priority now {}, escalation #{}",
                itManager.getFullName(), itManager.getEmail(), ticket.getId(), ticket.getPriority(),
                ticket.getEscalationCount());
    }
}
