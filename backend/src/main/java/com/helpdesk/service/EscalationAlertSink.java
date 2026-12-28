package com.helpdesk.service;

import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.User;

/** CR-01 (KAN-34): where escalation alerts to the IT manager go. Real e-mail is out of scope; see LoggingEscalationAlertSink. */
public interface EscalationAlertSink {
    void alert(User itManager, Ticket escalatedTicket);
}
