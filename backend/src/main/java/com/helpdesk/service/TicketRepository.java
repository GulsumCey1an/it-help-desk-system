package com.helpdesk.service;

import com.helpdesk.domain.Ticket;

import java.util.List;
import java.util.Optional;

/** Storage port for tickets. Implementations must be safe for concurrent use. */
public interface TicketRepository {

    Ticket save(Ticket ticket);

    Optional<Ticket> findById(String id);

    List<Ticket> findAll();
}
