package com.helpdesk.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KAN-13: a supervisor hands an assigned or in-progress ticket to another technician.
 * The supervisor names the technician they believe is assigned, so a concurrent change is detected
 * instead of being silently overwritten (scenario SC-2). Ownership history stays in the audit trail.
 */
class TicketReassignmentTest {

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final User deniz = new User(31L, "Deniz Acar", "deniz.acar@example.edu", Role.TECHNICIAN);
    private final LocalDateTime t0 = LocalDateTime.of(2026, 12, 15, 9, 0);
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = new Ticket("HD-000001", "Laptop", "Does not boot", "HARDWARE", Priority.HIGH, requester, t0);
        ticket.assignTo(mert, selin, t0.plusMinutes(5));
    }

    @Test
    void supervisorReassignsAssignedTicketAndHistoryIsKept_KAN13() {
        ticket.reassign(deniz, mert, selin, t0.plusHours(1));

        assertEquals(deniz, ticket.getAssignedTechnician());
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(3, ticket.getAuditLogs().size());
        assertTrue(ticket.getAuditLogs().get(2).getNote().contains("Mert Yildiz")
                && ticket.getAuditLogs().get(2).getNote().contains("Deniz Acar"));
    }

    @Test
    void reassigningInProgressTicketReturnsItToAssignedForTheNewTechnician_KAN13() {
        ticket.startWork(mert, t0.plusMinutes(10));

        ticket.reassign(deniz, mert, selin, t0.plusHours(1));

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus(), "new technician must start the work himself");
        assertEquals(deniz, ticket.getAssignedTechnician());
    }

    @Test
    void staleExpectedTechnicianIsRejectedWithoutChange_SC2() {
        ticket.reassign(deniz, mert, selin, t0.plusHours(1));

        assertThrows(IllegalStateException.class, () -> ticket.reassign(mert, mert, selin, t0.plusHours(1)));
        assertEquals(deniz, ticket.getAssignedTechnician());
        assertEquals(3, ticket.getAuditLogs().size());
    }

    @Test
    void onlySupervisorMayReassignAndOnlyToAnotherTechnician_NFR03() {
        assertThrows(PermissionDeniedException.class, () -> ticket.reassign(deniz, mert, mert, t0.plusHours(1)));
        assertThrows(IllegalArgumentException.class, () -> ticket.reassign(requester, mert, selin, t0.plusHours(1)));
        assertThrows(IllegalArgumentException.class, () -> ticket.reassign(mert, mert, selin, t0.plusHours(1)));
        assertEquals(mert, ticket.getAssignedTechnician());
    }

    @Test
    void openTicketHasNothingToReassign_KAN13() {
        Ticket open = new Ticket("HD-000002", "Mouse", "Broken", "HARDWARE", Priority.LOW, requester, t0);
        assertThrows(IllegalStateException.class, () -> open.reassign(deniz, null, selin, t0.plusHours(1)));
    }
}
