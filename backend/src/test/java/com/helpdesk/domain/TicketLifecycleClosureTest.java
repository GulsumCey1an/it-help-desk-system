package com.helpdesk.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TicketLifecycleClosureTest {

    @Test
    void shouldAllowCreatorToCloseOrReopenWithin72HoursUpToTwoTimes_SR06_SR07_SR08() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User technician = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 14, 0);

        Ticket ticket = new Ticket("VPN Connection Error", "Cannot connect to campus VPN", "NETWORK", Priority.HIGH, requester, now);
        ticket.assignTo(technician, supervisor, now.plusMinutes(10));
        ticket.startWork(technician, now.plusMinutes(20));
        ticket.resolve("Reset VPN client certificate", technician, now.plusHours(1));

        // 1st reopen within 72 hours -> allowed
        ticket.reopen(requester, now.plusHours(25));
        assertEquals(TicketStatus.REOPENED, ticket.getStatus());
        assertEquals(1, ticket.getReopenCount());

        // Resolve again and do 2nd reopen within 72 hours -> allowed
        ticket.startWork(technician, now.plusHours(26));
        ticket.resolve("Updated routing table config", technician, now.plusHours(27));
        ticket.reopen(requester, now.plusHours(50));
        assertEquals(TicketStatus.REOPENED, ticket.getStatus());
        assertEquals(2, ticket.getReopenCount());

        // Resolve again and close explicitly by creator -> CLOSED
        ticket.startWork(technician, now.plusHours(51));
        ticket.resolve("Verified full VPN tunnel access", technician, now.plusHours(52));
        ticket.close(requester, now.plusHours(53));
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void shouldRejectUnauthorizedOrExpiredReopenAndAutoCloseOnThirdAttempt_SR07_SR08() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User otherUser = new User(5L, "Caner Öz", "caner@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User technician = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 14, 0);

        Ticket expiredTicket = new Ticket("Printer Jam", "Paper jam in Lab 2", "HARDWARE", Priority.LOW, requester, now);
        expiredTicket.assignTo(technician, supervisor, now.plusMinutes(10));
        expiredTicket.startWork(technician, now.plusMinutes(20));
        expiredTicket.resolve("Cleared rollers and tested print", technician, now.plusHours(1));

        // KAN-19: Only creator may reopen or close
        assertThrows(PermissionDeniedException.class, () ->
            expiredTicket.reopen(otherUser, now.plusHours(2))
        );

        // SR-07: Reopen attempt after 72 hours is rejected
        assertThrows(IllegalStateException.class, () ->
            expiredTicket.reopen(requester, now.plusHours(73).plusMinutes(1))
        );

        // SR-08: 3rd reopen attempt is rejected and closes the ticket
        Ticket limitTicket = new Ticket("Wi-Fi Drop", "Frequent disconnects in library", "NETWORK", Priority.MEDIUM, requester, now);
        limitTicket.assignTo(technician, supervisor, now.plusMinutes(5));

        for (int i = 0; i < 2; i++) {
            limitTicket.startWork(technician, now.plusHours(i * 2 + 1));
            limitTicket.resolve("Adjusted access point channel", technician, now.plusHours(i * 2 + 2));
            limitTicket.reopen(requester, now.plusHours(i * 2 + 2).plusMinutes(15));
        }

        limitTicket.startWork(technician, now.plusHours(5));
        limitTicket.resolve("Replaced faulty network switch", technician, now.plusHours(6));

        assertThrows(IllegalStateException.class, () ->
            limitTicket.reopen(requester, now.plusHours(7))
        );
        assertEquals(TicketStatus.RESOLVED, limitTicket.getStatus());
    }

    @Test
    void shouldAllowSupervisorToCloseResolvedTicket_SR09() {
        User requester = new User(1L, "Hatice Nur", "hatice@uni.edu.tr", Role.END_USER);
        User supervisor = new User(2L, "Ahmet Yılmaz", "ahmet@uni.edu.tr", Role.SUPERVISOR);
        User technician = new User(3L, "Mehmet Kaya", "mehmet@uni.edu.tr", Role.TECHNICIAN);
        LocalDateTime now = LocalDateTime.of(2026, 12, 14, 14, 0);

        Ticket ticket = new Ticket("Printer Jam", "Paper jam in Lab 2", "HARDWARE", Priority.LOW, requester, now);
        ticket.assignTo(technician, supervisor, now.plusMinutes(10));
        ticket.startWork(technician, now.plusMinutes(20));
        ticket.resolve("Cleared rollers and tested print", technician, now.plusHours(1));

        // A technician may not close the ticket
        assertThrows(PermissionDeniedException.class, () ->
                ticket.close(technician, now.plusHours(2))
        );

        // A supervisor may close it
        ticket.close(supervisor, now.plusHours(3));
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }
}
