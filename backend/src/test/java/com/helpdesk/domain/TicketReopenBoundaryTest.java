package com.helpdesk.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** KAN-43: exact boundary of the 72-hour reopen window (SR-12), added after fault F-B was not detected. */
class TicketReopenBoundaryTest {

    private static final LocalDateTime RESOLVED_AT = LocalDateTime.of(2026, 12, 14, 12, 0);

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User supervisor = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User technician = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private Ticket ticket;

    @BeforeEach
    void resolvedTicket() {
        ticket = new Ticket("Projector shows no signal", "No picture in room B-204", "HARDWARE",
                Priority.HIGH, requester, RESOLVED_AT.minusHours(3));
        ticket.assignTo(technician, supervisor, RESOLVED_AT.minusHours(2));
        ticket.startWork(technician, RESOLVED_AT.minusHours(1));
        ticket.resolve("Replaced the HDMI cable", technician, RESOLVED_AT);
    }

    @Test
    void reopenIsAcceptedExactly72HoursAfterResolution_SR12() {
        ticket.reopen(requester, RESOLVED_AT.plusHours(72));

        assertEquals(TicketStatus.REOPENED, ticket.getStatus());
        assertEquals(1, ticket.getReopenCount());
    }

    @Test
    void reopenIsRejectedWithoutChangeOneMinuteAfter72Hours_SR12() {
        int auditEntries = ticket.getAuditLogs().size();

        assertThrows(IllegalStateException.class,
                () -> ticket.reopen(requester, RESOLVED_AT.plusHours(72).plusMinutes(1)));

        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
        assertEquals(0, ticket.getReopenCount());
        assertEquals(auditEntries, ticket.getAuditLogs().size());
    }
}
