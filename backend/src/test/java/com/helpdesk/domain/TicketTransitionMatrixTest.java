package com.helpdesk.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.helpdesk.domain.TicketStatus.ASSIGNED;
import static com.helpdesk.domain.TicketStatus.CLOSED;
import static com.helpdesk.domain.TicketStatus.IN_PROGRESS;
import static com.helpdesk.domain.TicketStatus.OPEN;
import static com.helpdesk.domain.TicketStatus.REOPENED;
import static com.helpdesk.domain.TicketStatus.RESOLVED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** SR-08 (KAN-18): every status operation in every status, always requested by a permitted user. */
class TicketTransitionMatrixTest {

    enum Operation { ASSIGN, START, RESOLVE, REOPEN, CLOSE }

    private static final Map<Operation, Set<TicketStatus>> ALLOWED_FROM = Map.of(
            Operation.ASSIGN, Set.of(OPEN, REOPENED),
            Operation.START, Set.of(ASSIGNED, REOPENED),
            Operation.RESOLVE, Set.of(IN_PROGRESS),
            Operation.REOPEN, Set.of(RESOLVED),
            Operation.CLOSE, Set.of(RESOLVED));
    private static final Map<Operation, TicketStatus> RESULT = Map.of(
            Operation.ASSIGN, ASSIGNED, Operation.START, IN_PROGRESS, Operation.RESOLVE, RESOLVED,
            Operation.REOPEN, REOPENED, Operation.CLOSE, CLOSED);

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 14, 9, 0);
    private static final User REQUESTER = new User(1L, "Elif Demir", "elif@example.edu", Role.END_USER);
    private static final User SUPERVISOR = new User(2L, "Selin Kara", "selin@example.edu", Role.SUPERVISOR);
    private static final User TECHNICIAN = new User(3L, "Mert Yildiz", "mert@example.edu", Role.TECHNICIAN);

    static Stream<Arguments> allPairs() {
        return Arrays.stream(TicketStatus.values())
                .flatMap(from -> Arrays.stream(Operation.values()).map(op -> Arguments.of(from, op)));
    }

    @ParameterizedTest(name = "{1} from {0}")
    @MethodSource("allPairs")
    void onlyTheTransitionsOfTheStateModelAreAccepted_SR08(TicketStatus from, Operation operation) {
        Ticket ticket = ticketIn(from);
        assertEquals(from, ticket.getStatus(), "test set-up");
        int auditEntries = ticket.getAuditLogs().size();

        if (ALLOWED_FROM.get(operation).contains(from)) {
            apply(ticket, operation, T0.plusHours(6));
            assertEquals(RESULT.get(operation), ticket.getStatus());
            assertEquals(auditEntries + 1, ticket.getAuditLogs().size());
        } else {
            assertThrows(IllegalStateException.class, () -> apply(ticket, operation, T0.plusHours(6)));
            assertEquals(from, ticket.getStatus(), "a rejected request must not change the status");
            assertEquals(auditEntries, ticket.getAuditLogs().size(), "a rejected request must not be audited");
        }
    }

    private static Ticket ticketIn(TicketStatus status) {
        Ticket ticket = new Ticket("Printer Jam", "Paper jam in Lab 2", "HARDWARE", Priority.LOW, REQUESTER, T0);
        Operation[] path = switch (status) {
            case OPEN -> new Operation[] {};
            case ASSIGNED -> new Operation[] {Operation.ASSIGN};
            case IN_PROGRESS -> new Operation[] {Operation.ASSIGN, Operation.START};
            case RESOLVED -> new Operation[] {Operation.ASSIGN, Operation.START, Operation.RESOLVE};
            case REOPENED -> new Operation[] {Operation.ASSIGN, Operation.START, Operation.RESOLVE, Operation.REOPEN};
            case CLOSED -> new Operation[] {Operation.ASSIGN, Operation.START, Operation.RESOLVE, Operation.CLOSE};
        };
        LocalDateTime at = T0;
        for (Operation step : path) {
            at = at.plusMinutes(10);
            apply(ticket, step, at);
        }
        return ticket;
    }

    private static void apply(Ticket ticket, Operation operation, LocalDateTime at) {
        switch (operation) {
            case ASSIGN -> ticket.assignTo(TECHNICIAN, SUPERVISOR, at);
            case START -> ticket.startWork(TECHNICIAN, at);
            case RESOLVE -> ticket.resolve("Cleared rollers and tested print", TECHNICIAN, at);
            case REOPEN -> ticket.reopen(REQUESTER, at);
            case CLOSE -> ticket.close(REQUESTER, at);
        }
    }
}
