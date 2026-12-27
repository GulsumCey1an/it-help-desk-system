package com.helpdesk.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TicketResolutionTest {

    @Test
    void shouldAllowAssignedTechnicianToStartAndResolveWith15CharNote_SR04_SR05() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User technician = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 13, 30);

        Ticket ticket = new Ticket("Database Timeout", "Connection pool exhausted", "SOFTWARE", Priority.HIGH, requester, now);
        ticket.assignTo(technician, supervisor, now.plusMinutes(10));

        ticket.startWork(technician, now.plusMinutes(20));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());

        // Exactly 15 characters accepted (SR-05)
        ticket.resolve("Fixed pool size", technician, now.plusHours(1));
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
        assertEquals("Fixed pool size", ticket.getResolutionNote());
        assertEquals(now.plusHours(1), ticket.getResolvedAt());
        assertEquals(4, ticket.getAuditLogs().size());
    }

    @Test
    void shouldRejectUnassignedStartShortNoteOrWrongTechnician_SR04_SR05() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User tech1 = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        User tech2 = new User(4L, "Ayşe Demir", "ayse@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 13, 30);

        Ticket ticket = new Ticket("Email Sync Issue", "Outlook not syncing", "SOFTWARE", Priority.MEDIUM, requester, now);

        // SR-04: Open ticket cannot start work before assignment
        assertThrows(IllegalStateException.class, () ->
            ticket.startWork(tech1, now.plusMinutes(5))
        );

        ticket.assignTo(tech1, supervisor, now.plusMinutes(10));
        ticket.startWork(tech1, now.plusMinutes(15));

        // Wrong technician cannot resolve
        assertThrows(PermissionDeniedException.class, () ->
            ticket.resolve("Reconfigured mail profile", tech2, now.plusMinutes(30))
        );

        // SR-05: 14-character note is rejected
        assertThrows(IllegalArgumentException.class, () ->
            ticket.resolve("12345678901234", tech1, now.plusMinutes(30))
        );
    }
}
