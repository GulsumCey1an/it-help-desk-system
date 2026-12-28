package com.helpdesk.service;

import com.helpdesk.domain.Ticket;

import java.util.List;

/**
 * CR-01 (KAN-34): automatic escalation check. Runs the escalation as the IT manager (first supervisor in the
 * directory) and sends one alert per escalated ticket. Framework-free so it can be tested with a controlled clock.
 * (scaffold, KAN-34 automatic-alert red)
 */
public class EscalationAlertJob {

    public EscalationAlertJob(TicketService tickets, UserDirectory users, EscalationAlertSink sink) {
    }

    public List<Ticket> run() {
        return List.of();
    }
}
