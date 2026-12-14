package com.helpdesk.service;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;

import java.time.Clock;

/** Application service for the ticket workflow. RED scaffold: API only. */
public class TicketService {

    public TicketService(TicketRepository repository, TicketIdGenerator idGenerator, Clock clock) {
    }

    public Ticket submit(User requester, String title, String description, String category, Priority priority) {
        throw new UnsupportedOperationException("not implemented");
    }
}
