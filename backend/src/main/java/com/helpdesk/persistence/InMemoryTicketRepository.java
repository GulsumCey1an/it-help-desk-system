package com.helpdesk.persistence;

import com.helpdesk.domain.Ticket;
import com.helpdesk.service.TicketRepository;

import java.util.List;
import java.util.Optional;

/** RED scaffold: storage behaviour not implemented yet. */
public class InMemoryTicketRepository implements TicketRepository {

    @Override
    public Ticket save(Ticket ticket) {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public Optional<Ticket> findById(String id) {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public List<Ticket> findAll() {
        throw new UnsupportedOperationException("not implemented");
    }
}
