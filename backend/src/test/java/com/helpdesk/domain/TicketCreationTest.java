package com.helpdesk.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TicketCreationTest {

    @Test
    void shouldCreateTicketInOpenStatusWithCalculatedSlaDeadline_SR01_SR10() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 14, 11, 0);

        Ticket ticket = new Ticket("Wi-Fi Connection Drop", "Lab B access point disconnects", "NETWORK", Priority.CRITICAL, requester, createdAt);

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals(createdAt.plusHours(2), ticket.getSlaDeadline());
        assertEquals(1, ticket.getAuditLogs().size());
    }

    @Test
    void shouldRejectBlankTitleOrInvalidCategory_SR02() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 11, 0);

        assertThrows(IllegalArgumentException.class, () ->
            new Ticket("   ", "Valid description", "NETWORK", Priority.LOW, requester, now)
        );
        assertThrows(IllegalArgumentException.class, () ->
            new Ticket("Valid title", "Valid description", "INVALID_CAT", Priority.LOW, requester, now)
        );
    }
}