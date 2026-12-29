package com.helpdesk.persistence;

import com.helpdesk.domain.Ticket;
import com.helpdesk.service.TicketRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory ticket store, the default for tests and quick demonstrations.
 * Data is not kept across restarts; the "database" profile uses {@link JdbcTicketRepository}.
 */
public class InMemoryTicketRepository implements TicketRepository {

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

    @Override
    public Ticket save(Ticket ticket) {
        Objects.requireNonNull(ticket.getId(), "Only registered tickets with an ID can be stored");
        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    @Override
    public Optional<Ticket> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<Ticket> findAll() {
        return new ArrayList<>(tickets.values());
    }
}
