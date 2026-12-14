package com.helpdesk.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class Ticket {
    private static final Set<String> ALLOWED_CATEGORIES = Set.of("HARDWARE", "NETWORK", "SOFTWARE", "ACCOUNT");
    static final int MAX_TITLE_LENGTH = 100;
    static final int MAX_DESCRIPTION_LENGTH = 2000;

    private final String id;
    private final String title;
    private final String description;
    private final String category;
    private final Priority priority;
    private final User creator;
    private final LocalDateTime createdAt;
    private final LocalDateTime slaDeadline;

    private TicketStatus status;
    private User assignedTechnician;
    private String resolutionNote;
    private LocalDateTime resolvedAt;
    private int reopenCount;
    private final List<AuditLog> auditLogs = new ArrayList<>();

    /**
     * Creates a ticket that has not been registered yet (no identifier).
     * Used by domain unit tests; the application always registers tickets with an ID (SR-05).
     */
    public Ticket(String title, String description, String category, Priority priority, User creator, LocalDateTime createdAt) {
        this(null, title, description, category, priority, creator, createdAt);
    }

    public Ticket(String id, String title, String description, String category, Priority priority, User creator, LocalDateTime createdAt) {
        validateCreationInputs(title, description, category, priority, creator, createdAt);

        this.id = id;
        this.title = title.trim();
        this.description = description.trim();
        this.category = category.toUpperCase();
        this.priority = priority;
        this.creator = creator;
        this.createdAt = createdAt;
        this.slaDeadline = createdAt.plusHours(priority.getSlaHours());
        this.status = TicketStatus.OPEN;
        this.reopenCount = 0;

        this.auditLogs.add(new AuditLog(null, TicketStatus.OPEN, creator, createdAt, "Ticket submitted"));
    }

    public void assignTo(User technician, User assignedBy, LocalDateTime timestamp) {
        validateAssignment(technician, assignedBy, timestamp);

        TicketStatus previous = this.status;
        this.assignedTechnician = technician;
        this.status = TicketStatus.ASSIGNED;
        this.auditLogs.add(new AuditLog(previous, TicketStatus.ASSIGNED, assignedBy, timestamp,
                "Assigned to technician: " + technician.getFullName()));
    }

    private void validateAssignment(User technician, User assignedBy, LocalDateTime timestamp) {
        if (assignedBy == null || assignedBy.getRole() != Role.SUPERVISOR) {
            throw new IllegalStateException("Only a supervisor can assign tickets");
        }
        if (technician == null || technician.getRole() != Role.TECHNICIAN) {
            throw new IllegalArgumentException("Ticket must be assigned to a valid technician");
        }
        if (this.status == TicketStatus.CLOSED) {
            throw new IllegalStateException("Closed tickets cannot be assigned");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }
    }

    private void validateCreationInputs(String title, String description, String category, Priority priority, User creator, LocalDateTime createdAt) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        if (title.trim().length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must not exceed " + MAX_TITLE_LENGTH + " characters");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be blank");
        }
        if (description.trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        if (category == null || !ALLOWED_CATEGORIES.contains(category.toUpperCase())) {
            throw new IllegalArgumentException("Invalid ticket category");
        }
        if (priority == null || creator == null || createdAt == null) {
            throw new IllegalArgumentException("Priority, creator, and timestamp are required");
        }
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public User getCreator() { return creator; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getSlaDeadline() { return slaDeadline; }
    public TicketStatus getStatus() { return status; }
    public User getAssignedTechnician() { return assignedTechnician; }
    public String getResolutionNote() { return resolutionNote; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public int getReopenCount() { return reopenCount; }
    public List<AuditLog> getAuditLogs() { return Collections.unmodifiableList(auditLogs); }
}