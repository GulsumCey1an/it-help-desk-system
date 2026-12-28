package com.helpdesk.service;

import com.helpdesk.domain.PermissionDeniedException;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-34 / CR-01: the escalation run uses the service clock and returns the escalated tickets as the alert list. */
class TicketEscalationServiceTest {

    private final User elif = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);

    @Test
    void escalatesOnlyOverdueTicketsAndStoresTheChange_CR01() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-14T09:00:00Z"), ZoneId.of("Europe/Istanbul"));
        InMemoryTicketRepository repository = new InMemoryTicketRepository();
        TicketService service = new TicketService(repository, new TicketIdGenerator(), clock);
        Ticket critical = service.submit(elif, "VPN down", "Nobody can connect", "NETWORK", Priority.CRITICAL);
        Ticket low = service.submit(elif, "Mouse", "Scroll wheel broken", "HARDWARE", Priority.LOW);

        clock.advance(Duration.ofHours(2).plusMinutes(1)); // only the CRITICAL deadline has passed
        List<Ticket> alert = service.escalateOverdueTickets(selin);

        assertEquals(List.of(critical.getId()), alert.stream().map(Ticket::getId).toList());
        assertEquals(1, repository.findById(critical.getId()).orElseThrow().getEscalationCount());
        assertEquals(0, repository.findById(low.getId()).orElseThrow().getEscalationCount());
        assertTrue(service.escalateOverdueTickets(selin).isEmpty(), "a second run immediately after finds nothing new");
    }

    @Test
    void nonSupervisorCannotRunTheEscalationCheck_CR01() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-14T09:00:00Z"), ZoneId.of("Europe/Istanbul"));
        TicketService service = new TicketService(new InMemoryTicketRepository(), new TicketIdGenerator(), clock);

        assertThrows(PermissionDeniedException.class, () -> service.escalateOverdueTickets(elif));
    }
}
