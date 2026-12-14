package com.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KAN-35 / SR-15 / scenario SC-4: a ticket still OPEN after its response deadline is overdue.
 * SRS v1.1 / CR-02: the response is the technician starting work, so OPEN and ASSIGNED tickets can be overdue.
 */
class TicketSlaOverdueTest {

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final LocalDateTime created = LocalDateTime.of(2026, 12, 14, 12, 0);

    private Ticket critical() {
        return new Ticket("HD-000001", "Server room switch down", "No network in building C", "NETWORK",
                Priority.CRITICAL, requester, created); // deadline 14:00
    }

    @Test
    void openTicketIsNotOverdueOneMinuteBeforeOrExactlyAtTheDeadline_SR15_SC4() {
        Ticket ticket = critical();

        assertFalse(ticket.isOverdue(LocalDateTime.of(2026, 12, 14, 13, 59)));
        assertFalse(ticket.isOverdue(LocalDateTime.of(2026, 12, 14, 14, 0)));
    }

    @Test
    void openTicketIsOverdueOneMinuteAfterTheDeadline_SR15_SC4() {
        assertTrue(critical().isOverdue(LocalDateTime.of(2026, 12, 14, 14, 1)));
    }

    @Test
    void lowPriorityDeadlineIs48HoursLater_SR10_SR15() {
        Ticket low = new Ticket("HD-000002", "Mouse", "Scroll wheel broken", "HARDWARE", Priority.LOW, requester, created);

        assertFalse(low.isOverdue(created.plusHours(48)));
        assertTrue(low.isOverdue(created.plusHours(48).plusMinutes(1)));
    }

    // CR-02 (client decision 14 Dec 2026): "response" = technician starts work.
    // Removed test assignedTicketIsNotAnOpenBreachEvenAfterTheDeadline_SR15_A03 — the old behaviour
    // (assignment counts as response) is no longer required.

    @Test
    void assignedButNotStartedTicketIsOverdueAfterTheDeadline_SR15_CR02() {
        Ticket ticket = critical();
        ticket.assignTo(mert, selin, created.plusMinutes(30));

        assertFalse(ticket.isOverdue(created.plusHours(2)));
        assertTrue(ticket.isOverdue(created.plusHours(2).plusMinutes(1)),
                "assignment alone is not a response any more");
    }

    @Test
    void ticketIsNotOverdueOnceATechnicianHasStartedWork_SR15_CR02() {
        Ticket ticket = critical();
        ticket.assignTo(mert, selin, created.plusMinutes(30));
        ticket.startWork(mert, created.plusHours(1));

        assertFalse(ticket.isOverdue(created.plusHours(5)));
    }
}
