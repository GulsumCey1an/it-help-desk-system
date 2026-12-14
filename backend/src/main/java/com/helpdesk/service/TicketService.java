package com.helpdesk.service;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Application service for the ticket workflow. */
public class TicketService {

    private final TicketRepository repository;
    private final TicketIdGenerator idGenerator;
    private final Clock clock;

    public TicketService(TicketRepository repository, TicketIdGenerator idGenerator, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);
    }

    /** SR-01, SR-02, SR-05: validates, registers with a unique ID and stores a new ticket. */
    public Ticket submit(User requester, String title, String description, String category, Priority priority) {
        Ticket ticket = new Ticket(idGenerator.next(), title, description, category, priority,
                requester, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** SR-06, SR-07 (RED scaffold): tickets the viewer may see, newest first. */
    public List<Ticket> listVisibleTickets(User viewer) {
        throw new UnsupportedOperationException("not implemented");
    }

    /** SR-06, SR-07 (RED scaffold): one ticket, if the viewer may see it. */
    public Ticket getVisibleTicket(User viewer, String ticketId) {
        throw new UnsupportedOperationException("not implemented");
    }
}
