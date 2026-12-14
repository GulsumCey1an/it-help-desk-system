package com.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** SR-02 boundary values: title 1..100, description 1..2000 characters after trimming. */
class TicketValidationBoundaryTest {

    private final User requester = new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER);
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 14, 10, 0);

    @Test
    void titleOfExactly100CharactersIsAcceptedAnd101IsRejected_SR02() {
        assertDoesNotThrow(() -> create("a".repeat(100), "desc"));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> create("a".repeat(101), "desc"));
        assertTrue(error.getMessage().toLowerCase().contains("title"));
    }

    @Test
    void descriptionOfExactly2000CharactersIsAcceptedAnd2001IsRejected_SR02() {
        assertDoesNotThrow(() -> create("title", "d".repeat(2000)));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> create("title", "d".repeat(2001)));
        assertTrue(error.getMessage().toLowerCase().contains("description"));
    }

    private Ticket create(String title, String description) {
        return new Ticket(title, description, "SOFTWARE", Priority.LOW, requester, now);
    }
}
