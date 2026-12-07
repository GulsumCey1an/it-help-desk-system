package edu.helpdesk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TicketTest {
    @Test void newTicketStartsOpen() {
        Ticket ticket = Ticket.create("Cannot connect to Wi-Fi");
        assertEquals("Cannot connect to Wi-Fi", ticket.title());
        assertEquals(Ticket.Status.OPEN, ticket.status());
    }
    @Test void blankTitleIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Ticket.create("  "));
    }
}
