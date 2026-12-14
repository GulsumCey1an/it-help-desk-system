package com.helpdesk.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TicketAssignmentTest {

    @Test
    void shouldAssignOpenTicketToTechnicianBySupervisor_SR03() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User technician = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 12, 0);

        Ticket ticket = new Ticket("Printer Not Working", "Office 204 printer offline", "HARDWARE", Priority.MEDIUM, requester, now);
        ticket.assignTo(technician, supervisor, now.plusMinutes(15));

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(technician, ticket.getAssignedTechnician());
        assertEquals(2, ticket.getAuditLogs().size());
    }

    @Test
    void shouldRejectAssignmentByNonSupervisorOrToNonTechnician_SR04() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User technician = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 12, 0);

        Ticket ticket = new Ticket("VPN Error", "Cannot connect to campus VPN", "NETWORK", Priority.HIGH, requester, now);

        // END_USER cannot assign a ticket: a permission error, distinguishable from a state conflict (NFR-03)
        assertThrows(PermissionDeniedException.class, () ->
            ticket.assignTo(technician, requester, now.plusMinutes(5))
        );

        // Cannot assign a ticket to an END_USER
        assertThrows(IllegalArgumentException.class, () ->
            ticket.assignTo(requester, supervisor, now.plusMinutes(5))
        );

        // Rejected attempts leave the ticket unchanged (AC-14.1)
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertNull(ticket.getAssignedTechnician());
        assertEquals(1, ticket.getAuditLogs().size());
    }
}
