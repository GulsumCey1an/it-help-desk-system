package com.helpdesk.service;

import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.User;

import java.util.List;
import java.util.Objects;

/**
 * CR-01 (KAN-34): automatic escalation check. Runs the escalation as the IT manager (first supervisor in the
 * directory) and sends one alert per escalated ticket. Framework-free so it can be tested with a controlled clock.
 */
public class EscalationAlertJob {

    private final TicketService tickets;
    private final UserDirectory users;
    private final EscalationAlertSink sink;

    public EscalationAlertJob(TicketService tickets, UserDirectory users, EscalationAlertSink sink) {
        this.tickets = Objects.requireNonNull(tickets);
        this.users = Objects.requireNonNull(users);
        this.sink = Objects.requireNonNull(sink);
    }

    public List<Ticket> run() {
        User itManager = users.findAll().stream()
                .filter(u -> u.getRole() == Role.SUPERVISOR)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No IT manager (supervisor) in the user directory"));
        List<Ticket> escalated = tickets.escalateOverdueTickets(itManager);
        escalated.forEach(ticket -> sink.alert(itManager, ticket));
        return escalated;
    }
}
