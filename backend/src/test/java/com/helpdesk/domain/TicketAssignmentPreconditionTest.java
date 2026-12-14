package com.helpdesk.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KAN-33 / defect D-02: SR-03 allows assignment only from OPEN or REOPENED.
 * A ticket that already has a technician must not be silently re-assigned (scenario SC-2).
 */
class TicketAssignmentPreconditionTest {

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final User selin = new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR);
    private final User okan = new User(21L, "Okan Tas", "okan.tas@example.edu", Role.SUPERVISOR);
    private final User mert = new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN);
    private final User deniz = new User(31L, "Deniz Acar", "deniz.acar@example.edu", Role.TECHNICIAN);
    private final LocalDateTime t0 = LocalDateTime.of(2026, 12, 14, 9, 0);
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = new Ticket("HD-000001", "Laptop", "Does not boot", "HARDWARE", Priority.HIGH, requester, t0);
    }

    @Test
    void secondAssignmentOfAnAssignedTicketIsRejectedAndKeepsFirstTechnician_SR03_SC2() {
        ticket.assignTo(mert, selin, t0.plusMinutes(1));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> ticket.assignTo(deniz, okan, t0.plusMinutes(1)));

        assertTrue(error.getMessage().contains("ASSIGNED"), "message should name the current status");
        assertEquals(mert, ticket.getAssignedTechnician());
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(2, ticket.getAuditLogs().size(), "rejected attempt must not write an audit entry");
    }

    @Test
    void openTicketCanStillBeAssigned_SR03_regression() {
        ticket.assignTo(mert, selin, t0.plusMinutes(1));

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(mert, ticket.getAssignedTechnician());
    }

    @Test
    void permissionIsCheckedBeforeStateSoUnauthorizedActorsLearnNothing_NFR03() {
        ticket.assignTo(mert, selin, t0.plusMinutes(1));

        assertThrows(PermissionDeniedException.class, () -> ticket.assignTo(deniz, requester, t0.plusMinutes(2)));
    }

    /**
     * SC-2 concurrency: of many simultaneous assignment attempts exactly one succeeds.
     * Hardening test added after GREEN; a race cannot be forced reliably, so it is not used as a RED.
     */
    @Test
    void concurrentAssignmentsLetExactlyOneSupervisorWin_SC2() throws InterruptedException {
        AtomicInteger successes = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        for (int i = 0; i < 8; i++) {
            User technician = i % 2 == 0 ? mert : deniz;
            pool.submit(() -> {
                start.await();
                try {
                    ticket.assignTo(technician, selin, t0.plusMinutes(1));
                    successes.incrementAndGet();
                } catch (IllegalStateException expected) {
                    // lost the race
                }
                return null;
            });
        }
        start.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));

        assertEquals(1, successes.get());
        assertEquals(2, ticket.getAuditLogs().size());
    }
}
