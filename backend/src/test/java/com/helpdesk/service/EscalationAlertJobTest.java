package com.helpdesk.service;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;
import com.helpdesk.persistence.InMemoryTicketRepository;
import com.helpdesk.persistence.InMemoryUserDirectory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KAN-34 / CR-01: the client asked for an automatic alert to the IT manager (14 Dec, answer 6).
 * The scheduled job runs the escalation as the IT manager and alerts once per escalated ticket.
 */
class EscalationAlertJobTest {

    private record Alert(Long managerId, String ticketId) { }

    private final List<Alert> alerts = new ArrayList<>();
    private MutableClock clock;
    private TicketService service;
    private EscalationAlertJob job;
    private User elif;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-14T09:00:00Z"), ZoneId.of("Europe/Istanbul"));
        UserDirectory users = InMemoryUserDirectory.withSyntheticUsers();
        elif = users.findById(10L).orElseThrow();
        service = new TicketService(new InMemoryTicketRepository(), new TicketIdGenerator(), clock);
        job = new EscalationAlertJob(service, users, (manager, t) -> alerts.add(new Alert(manager.getId(), t.getId())));
    }

    @Test
    void overdueTicketIsEscalatedAutomaticallyAndTheItManagerIsAlertedOnce_CR01() {
        Ticket critical = service.submit(elif, "VPN down", "Nobody can connect", "NETWORK", Priority.CRITICAL);

        clock.advance(Duration.ofHours(2).plusMinutes(1));
        List<Ticket> escalated = job.run();

        assertEquals(List.of(critical.getId()), escalated.stream().map(Ticket::getId).toList());
        assertEquals(List.of(new Alert(20L, critical.getId())), alerts, "alert goes to the IT manager (supervisor Selin)");

        clock.advance(Duration.ofMinutes(5));
        assertTrue(job.run().isEmpty(), "the same breach is not alerted again");
        assertEquals(1, alerts.size());
    }

    @Test
    void noAlertWhileNoTicketIsOverdue_CR01() {
        service.submit(elif, "Mouse", "Scroll wheel broken", "HARDWARE", Priority.LOW);

        clock.advance(Duration.ofHours(47));

        assertTrue(job.run().isEmpty());
        assertTrue(alerts.isEmpty());
    }
}
