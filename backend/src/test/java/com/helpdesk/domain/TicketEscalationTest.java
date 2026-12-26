package com.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KAN-34 / CR-01 (approved with modification by the client on 14 Dec 2026), SR-17:
 * a ticket that misses its response deadline (SR-15: still OPEN or ASSIGNED) is escalated.
 * Escalation alerts the IT manager and raises a non-critical priority by one level; the raised
 * priority starts a new response window from the escalation time.
 */
class TicketEscalationTest {

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final LocalDateTime created = LocalDateTime.of(2026, 12, 14, 12, 0);

    private Ticket ticket(Priority priority) {
        return new Ticket("HD-000001", "Server room switch down", "No network in building C", "NETWORK",
                priority, requester, created);
    }

    @Test
    void criticalTicketIsNotEscalatedAtTheDeadlineButOneMinuteLater_CR01() {
        Ticket critical = ticket(Priority.CRITICAL); // deadline 14:00

        assertFalse(critical.escalateIfOverdue(LocalDateTime.of(2026, 12, 14, 14, 0), selin));
        assertEquals(0, critical.getEscalationCount());

        LocalDateTime escalation = LocalDateTime.of(2026, 12, 14, 14, 1);
        assertTrue(critical.escalateIfOverdue(escalation, selin));
        assertEquals(1, critical.getEscalationCount());
        assertEquals(escalation, critical.getLastEscalatedAt());
        assertEquals(Priority.CRITICAL, critical.getPriority(), "CRITICAL cannot be raised further");
        AuditLog last = critical.getAuditLogs().get(critical.getAuditLogs().size() - 1);
        assertTrue(last.getNote().contains("IT manager alerted"), last.getNote());
        assertEquals(TicketStatus.OPEN, last.getNewState(), "escalation does not change the status");
    }

    @Test
    void nonCriticalPriorityIsRaisedOneLevelAndGetsANewResponseWindow_CR01() {
        Ticket low = ticket(Priority.LOW); // deadline +48 h
        LocalDateTime escalation = created.plusHours(48).plusMinutes(1);

        assertTrue(low.escalateIfOverdue(escalation, selin));

        assertEquals(Priority.MEDIUM, low.getPriority());
        assertEquals(escalation.plusHours(Priority.MEDIUM.getSlaHours()), low.getSlaDeadline());
        assertFalse(low.isOverdue(escalation.plusMinutes(1)), "a new response window starts after escalation");
        String note = low.getAuditLogs().get(low.getAuditLogs().size() - 1).getNote();
        assertTrue(note.contains("LOW -> MEDIUM"), note);
    }

    @Test
    void priorityIsRaisedOneLevelAtATime_CR01() {
        assertEquals(Priority.MEDIUM, Priority.LOW.next());
        assertEquals(Priority.HIGH, Priority.MEDIUM.next());
        assertEquals(Priority.CRITICAL, Priority.HIGH.next());
        assertEquals(Priority.CRITICAL, Priority.CRITICAL.next());
    }

    @Test
    void assignedTicketAfterTheDeadlineIsEscalated_CR01_CR02() {
        Ticket high = ticket(Priority.HIGH); // deadline 20:00
        high.assignTo(mert, selin, created.plusMinutes(5));

        assertTrue(high.escalateIfOverdue(created.plusHours(8).plusMinutes(1), selin));
        assertEquals(Priority.CRITICAL, high.getPriority());
    }

    @Test
    void ticketInProgressIsNotEscalatedAfterTheDeadline_CR01_CR02() {
        Ticket high = ticket(Priority.HIGH);
        high.assignTo(mert, selin, created.plusMinutes(5));
        high.startWork(mert, created.plusMinutes(10));

        assertFalse(high.escalateIfOverdue(created.plusHours(9), selin));
        assertEquals(0, high.getEscalationCount());
        assertEquals(Priority.HIGH, high.getPriority());
    }

    @Test
    void sameBreachIsNotEscalatedTwice_CR01() {
        Ticket medium = ticket(Priority.MEDIUM);
        LocalDateTime escalation = created.plusHours(24).plusMinutes(1);

        assertTrue(medium.escalateIfOverdue(escalation, selin));
        assertFalse(medium.escalateIfOverdue(escalation.plusMinutes(5), selin));
        assertEquals(1, medium.getEscalationCount());
    }

    @Test
    void onlyASupervisorCanRunEscalation_ticketUnchanged_CR01() {
        Ticket low = ticket(Priority.LOW);
        int entries = low.getAuditLogs().size();

        assertThrows(PermissionDeniedException.class,
                () -> low.escalateIfOverdue(created.plusDays(3), mert));

        assertEquals(Priority.LOW, low.getPriority());
        assertEquals(0, low.getEscalationCount());
        assertEquals(entries, low.getAuditLogs().size());
    }
}
