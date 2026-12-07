package edu.helpdesk;
public record Ticket(String title, Status status) {
    public enum Status { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
    public static Ticket create(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Ticket title is required");
        }
        return new Ticket(title.strip(), Status.OPEN);
    }
}
