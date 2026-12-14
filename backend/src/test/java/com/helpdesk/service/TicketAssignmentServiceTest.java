package com.helpdesk.service;

import com.helpdesk.domain.PermissionDeniedException;
import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;
import com.helpdesk.persistence.InMemoryTicketRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

/** Service-level orchestration of the assignment rule (SR-03, SR-04). */
class TicketAssignmentServiceTest {

    private final User elif = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final TicketService service = new TicketService(new InMemoryTicketRepository(), new TicketIdGenerator(),
            Clock.fixed(Instant.parse("2026-12-14T07:00:00Z"), ZoneId.of("Europe/Istanbul")));

    @Test
    void supervisorAssignmentIsTimestampedWithServiceClock_SR03() {
        Ticket ticket = service.submit(elif, "Laptop", "Does not boot", "HARDWARE", Priority.CRITICAL);

        Ticket assigned = service.assign(selin, ticket.getId(), mert);

        assertEquals(TicketStatus.ASSIGNED, assigned.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 0), assigned.getAuditLogs().get(1).getTimestamp());
    }

    @Test
    void unknownTicketCannotBeAssigned() {
        assertThrows(TicketNotFoundException.class, () -> service.assign(selin, "HD-000099", mert));
    }

    @Test
    void requesterCannotAssign_SR04() {
        Ticket ticket = service.submit(elif, "Laptop", "Does not boot", "HARDWARE", Priority.CRITICAL);
        assertThrows(PermissionDeniedException.class, () -> service.assign(elif, ticket.getId(), mert));
    }
}
