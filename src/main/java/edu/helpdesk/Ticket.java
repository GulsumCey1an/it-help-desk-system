package edu.helpdesk;
public record Ticket(String title, Status status) {
    public enum Status { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
    public static Ticket create(String title) {
        // Implementation follows the first acceptance test.
        throw new UnsupportedOperationException("Ticket creation not implemented");
    }
}
