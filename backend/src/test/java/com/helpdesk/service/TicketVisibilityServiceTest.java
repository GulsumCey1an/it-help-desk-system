package com.helpdesk.service;

import com.helpdesk.domain.PermissionDeniedException;
import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;
import com.helpdesk.persistence.InMemoryTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.helpdesk.domain.TicketStatus;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-6: requesters track only their own tickets (SR-06, SR-07, decision table DT-2). */
class TicketVisibilityServiceTest {

    private final User elif = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User can = new User(11L, "Can Aksoy", "can.aksoy@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final User deniz = new User(31L, "Deniz Acar", "deniz.acar@example.edu", Role.TECHNICIAN);

    private MutableClock clock;
    private TicketService service;
    private Ticket elifFirst;
    private Ticket canTicket;
    private Ticket elifSecond;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-14T07:00:00Z"), ZoneId.of("Europe/Istanbul"));
        service = new TicketService(new InMemoryTicketRepository(), new TicketIdGenerator(), clock);
        elifFirst = service.submit(elif, "VPN error", "Cannot connect to VPN", "NETWORK", Priority.MEDIUM);
        clock.advance(Duration.ofMinutes(5));
        canTicket = service.submit(can, "Printer offline", "Office 204 printer", "HARDWARE", Priority.LOW);
        clock.advance(Duration.ofMinutes(5));
        elifSecond = service.submit(elif, "Password reset", "Account locked", "ACCOUNT", Priority.HIGH);
    }

    @Test
    void requesterListsOnlyOwnTicketsNewestFirst_SR06() {
        List<Ticket> visible = service.listVisibleTickets(elif);

        assertEquals(List.of(elifSecond.getId(), elifFirst.getId()),
                visible.stream().map(Ticket::getId).toList());
    }

    @Test
    void requesterCanOpenOwnTicketDetails_SR06() {
        Ticket details = service.getVisibleTicket(elif, elifFirst.getId());

        assertEquals("VPN error", details.getTitle());
        assertEquals(1, details.getAuditLogs().size());
    }

    @Test
    void requesterIsRefusedAnotherRequestersTicket_SR07_DT2_R3() {
        assertThrows(PermissionDeniedException.class,
                () -> service.getVisibleTicket(elif, canTicket.getId()));
    }

    @Test
    void supervisorSeesAllTickets_SR07_DT2_R1() {
        assertEquals(3, service.listVisibleTickets(selin).size());
        assertEquals(canTicket.getId(), service.getVisibleTicket(selin, canTicket.getId()).getId());
    }

    @Test
    void technicianSeesOnlyTicketsAssignedToThem_SR07_DT2_R4_R5() {
        canTicket.assignTo(mert, selin, clock.instant().atZone(clock.getZone()).toLocalDateTime());

        assertEquals(List.of(canTicket.getId()),
                service.listVisibleTickets(mert).stream().map(Ticket::getId).toList());
        assertTrue(service.listVisibleTickets(deniz).isEmpty());
        assertThrows(PermissionDeniedException.class,
                () -> service.getVisibleTicket(deniz, canTicket.getId()));
    }

    @Test
    void unknownTicketIdIsReportedAsNotFound() {
        assertThrows(TicketNotFoundException.class, () -> service.getVisibleTicket(selin, "HD-999999"));
    }
    @Test
    void filtersVisibleTicketsByStatusPriorityAndBothNewestFirst_KAN27() {
        canTicket.assignTo(mert, selin, clock.instant().atZone(clock.getZone()).toLocalDateTime());

        List<Ticket> openOnly = service.listVisibleTickets(selin, TicketStatus.OPEN, null);
        assertEquals(List.of(elifSecond.getId(), elifFirst.getId()),
                openOnly.stream().map(Ticket::getId).toList());

        List<Ticket> highOnly = service.listVisibleTickets(selin, null, Priority.HIGH);
        assertEquals(List.of(elifSecond.getId()),
                highOnly.stream().map(Ticket::getId).toList());

        List<Ticket> openAndMedium = service.listVisibleTickets(selin, TicketStatus.OPEN, Priority.MEDIUM);
        assertEquals(List.of(elifFirst.getId()),
                openAndMedium.stream().map(Ticket::getId).toList());

        assertTrue(service.listVisibleTickets(selin, TicketStatus.ASSIGNED, Priority.HIGH).isEmpty());
    }
}
