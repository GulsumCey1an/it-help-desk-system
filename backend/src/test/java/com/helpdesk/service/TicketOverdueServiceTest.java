package com.helpdesk.service;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;
import com.helpdesk.persistence.InMemoryTicketRepository;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-35: the service evaluates SR-15 with its controlled clock. */
class TicketOverdueServiceTest {

    @Test
    void ticketBecomesOverdueWhenTheServiceClockPassesTheDeadline_SR15() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-14T09:00:00Z"), ZoneId.of("Europe/Istanbul"));
        TicketService service = new TicketService(new InMemoryTicketRepository(), new TicketIdGenerator(), clock);
        User elif = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
        Ticket ticket = service.submit(elif, "VPN", "Cannot connect", "NETWORK", Priority.CRITICAL);

        clock.advance(Duration.ofHours(2));
        assertFalse(service.isOverdue(ticket), "exactly at the deadline is not overdue");

        clock.advance(Duration.ofMinutes(1));
        assertTrue(service.isOverdue(ticket));
    }
}
