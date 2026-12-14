package com.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KAN-35 / SR-15 / scenario SC-4: a ticket still OPEN after its response deadline is overdue.
 * Baseline assumption A-03: the response is the assignment, so assigned tickets are not open breaches.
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

    @Test
    void assignedTicketIsNotAnOpenBreachEvenAfterTheDeadline_SR15_A03() {
        Ticket ticket = critical();
        ticket.assignTo(mert, selin, created.plusHours(3));

        assertFalse(ticket.isOverdue(created.plusHours(4)));
    }
}
