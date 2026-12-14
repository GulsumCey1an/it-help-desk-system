package com.helpdesk.service;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;
import com.helpdesk.persistence.InMemoryTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-5: submission through the service stores a ticket with a unique ID (SR-01, SR-02, SR-05). */
class TicketSubmissionServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private InMemoryTicketRepository repository;
    private TicketService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTicketRepository();
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T07:00:00Z"), ZONE); // 10:00 local
        service = new TicketService(repository, new TicketIdGenerator(), clock);
    }

    @Test
    void validSubmissionIsStoredOpenWithGeneratedIdAndClockTime_SR01_SR05() {
        Ticket ticket = service.submit(requester, "Projector shows no signal", "Room B-204 projector",
                "HARDWARE", Priority.HIGH);

        assertEquals("HD-000001", ticket.getId());
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 0), ticket.getCreatedAt());
        assertEquals(LocalDateTime.of(2026, 12, 14, 18, 0), ticket.getSlaDeadline());
        assertSame(ticket, repository.findById("HD-000001").orElseThrow());
    }

    @Test
    void consecutiveSubmissionsReceiveDistinctIdsAndAreAllStored_SR05() {
        Ticket first = service.submit(requester, "VPN error", "Cannot connect", "NETWORK", Priority.MEDIUM);
        Ticket second = service.submit(requester, "Password reset", "Locked out", "ACCOUNT", Priority.LOW);

        assertNotEquals(first.getId(), second.getId());
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void invalidSubmissionIsRejectedAndNothingIsStored_SR02() {
        assertThrows(IllegalArgumentException.class, () ->
                service.submit(requester, "  ", "Description", "NETWORK", Priority.LOW));

        assertTrue(repository.findAll().isEmpty(), "no ticket may be created for invalid input");
    }
}
