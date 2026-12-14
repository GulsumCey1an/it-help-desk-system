package com.helpdesk.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-8, KAN-9, KAN-10 / SR-13: only a supervisor reclassifies; priority change recomputes the deadline. */
class TicketClassificationTest {

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final LocalDateTime created = LocalDateTime.of(2026, 12, 14, 10, 0);
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = new Ticket("HD-000001", "Wi-Fi slow", "Library reading room", "NETWORK", Priority.LOW, requester, created);
    }

    @Test
    void supervisorRaisesPriorityAndDeadlineIsRecomputedFromCreationTime_SR13_SR10() {
        ticket.reclassify("NETWORK", Priority.CRITICAL, selin, created.plusHours(5));

        assertEquals(Priority.CRITICAL, ticket.getPriority());
        assertEquals(created.plusHours(2), ticket.getSlaDeadline(), "deadline counts from creation, not from the change");
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }

    @Test
    void supervisorChangesCategoryAndChangeIsAudited_KAN8_SR16() {
        ticket.reclassify("hardware", Priority.LOW, selin, created.plusMinutes(10));

        assertEquals("HARDWARE", ticket.getCategory());
        assertEquals(2, ticket.getAuditLogs().size());
        AuditLog entry = ticket.getAuditLogs().get(1);
        assertEquals(selin, entry.getPerformedBy());
        assertTrue(entry.getNote().contains("NETWORK/LOW") && entry.getNote().contains("HARDWARE/LOW"));
    }

    @Test
    void requesterAndTechnicianCannotReclassify_SR13_NFR03() {
        assertThrows(PermissionDeniedException.class,
                () -> ticket.reclassify("NETWORK", Priority.CRITICAL, requester, created.plusMinutes(1)));
        assertThrows(PermissionDeniedException.class,
                () -> ticket.reclassify("NETWORK", Priority.CRITICAL, mert, created.plusMinutes(1)));

        assertEquals(Priority.LOW, ticket.getPriority());
        assertEquals(1, ticket.getAuditLogs().size());
    }

    @Test
    void invalidCategoryOrMissingPriorityIsRejectedWithoutChange_KAN10() {
        assertThrows(IllegalArgumentException.class,
                () -> ticket.reclassify("PRINTERS", Priority.LOW, selin, created.plusMinutes(1)));
        assertThrows(IllegalArgumentException.class,
                () -> ticket.reclassify("NETWORK", null, selin, created.plusMinutes(1)));

        assertEquals("NETWORK", ticket.getCategory());
        assertEquals(created.plusHours(48), ticket.getSlaDeadline());
    }

    @Test
    void closedTicketCannotBeReclassified_SR13() {
        ticket.assignTo(mert, selin, created.plusMinutes(1));
        ticket.startWork(mert, created.plusMinutes(2));
        ticket.resolve("Reset the access point and verified speed", mert, created.plusMinutes(30));
        ticket.close(requester, created.plusMinutes(40));

        assertThrows(IllegalStateException.class,
                () -> ticket.reclassify("NETWORK", Priority.HIGH, selin, created.plusMinutes(50)));
    }
}
