package com.helpdesk.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class Ticket {
    private static final Set<String> ALLOWED_CATEGORIES = Set.of("HARDWARE", "NETWORK", "SOFTWARE", "ACCOUNT");
    static final int MAX_TITLE_LENGTH = 100;
    static final int MAX_DESCRIPTION_LENGTH = 2000;
    private static final int MIN_RESOLUTION_NOTE_LENGTH = 15;
    private static final int MAX_REOPEN_COUNT = 2;
    private static final Duration REOPEN_WINDOW = Duration.ofHours(72);

    private final String id;
    private final String title;
    private final String description;
    private String category;
    private Priority priority;
    private final User creator;
    private final LocalDateTime createdAt;
    private LocalDateTime slaDeadline;

    private TicketStatus status;
    private User assignedTechnician;
    private String resolutionNote;
    private LocalDateTime resolvedAt;
    private int reopenCount;
    private int escalationCount;
    private LocalDateTime lastEscalatedAt;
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

    public synchronized void assignTo(User technician, User assignedBy, LocalDateTime timestamp) {
        validateAssignment(technician, assignedBy, timestamp);

        TicketStatus previous = this.status;
        this.assignedTechnician = technician;
        this.status = TicketStatus.ASSIGNED;
        this.auditLogs.add(new AuditLog(previous, TicketStatus.ASSIGNED, assignedBy, timestamp,
                "Assigned to technician: " + technician.getFullName()));
    }

    public void startWork(User technician, LocalDateTime timestamp) {
        if (this.status != TicketStatus.ASSIGNED && this.status != TicketStatus.REOPENED) {
            throw new IllegalStateException("Ticket must be assigned or reopened before starting work");
        }
        validateAssignedTechnicianAction(technician, timestamp);

        TicketStatus previous = this.status;
        this.status = TicketStatus.IN_PROGRESS;
        this.auditLogs.add(new AuditLog(previous, TicketStatus.IN_PROGRESS, technician, timestamp,
                "Work started by technician"));
    }

    public void resolve(String note, User technician, LocalDateTime timestamp) {
        if (this.status != TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Ticket must be in progress before it can be resolved");
        }
        validateAssignedTechnicianAction(technician, timestamp);
        if (note == null || note.trim().length() < MIN_RESOLUTION_NOTE_LENGTH) {
            throw new IllegalArgumentException("Resolution note must be at least 15 characters");
        }

        TicketStatus previous = this.status;
        this.resolutionNote = note.trim();
        this.resolvedAt = timestamp;
        this.status = TicketStatus.RESOLVED;
        this.auditLogs.add(new AuditLog(previous, TicketStatus.RESOLVED, technician, timestamp,
                "Resolved: " + this.resolutionNote));
    }

    public void reopen(User requester, LocalDateTime timestamp) {
        if (this.status != TicketStatus.RESOLVED) {
            throw new IllegalStateException("Only resolved tickets can be reopened");
        }
        validateCreatorAction(requester, timestamp);

        if (Duration.between(this.resolvedAt, timestamp).compareTo(REOPEN_WINDOW) > 0) {
            throw new IllegalStateException("Ticket cannot be reopened after 72 hours");
        }
        if (this.reopenCount >= MAX_REOPEN_COUNT) {
           throw new IllegalStateException("Maximum reopen limit reached");
        }

        this.reopenCount++;
        this.status = TicketStatus.REOPENED;
        this.auditLogs.add(new AuditLog(TicketStatus.RESOLVED, TicketStatus.REOPENED, requester, timestamp,
                "Ticket reopened by creator (attempt " + this.reopenCount + ")"));
    }

    /** SR-09: the requester or a supervisor closes a RESOLVED ticket. */
    public void close(User actor, LocalDateTime timestamp) {
        if (this.status != TicketStatus.RESOLVED) {
            throw new IllegalStateException("Only resolved tickets can be closed");
        }
        boolean isCreator = this.creator.equals(actor);
        boolean isSupervisor = actor != null && actor.getRole() == Role.SUPERVISOR;
        if (!isCreator && !isSupervisor) {
            throw new PermissionDeniedException("Only the ticket creator or a supervisor can close this ticket");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }

        this.status = TicketStatus.CLOSED;
        this.auditLogs.add(new AuditLog(TicketStatus.RESOLVED, TicketStatus.CLOSED, actor, timestamp,
                isCreator ? "Ticket confirmed and closed by creator" : "Ticket closed by supervisor"));
    }

    private void validateCreatorAction(User requester, LocalDateTime timestamp) {
        if (requester == null || !requester.equals(this.creator)) {
            throw new PermissionDeniedException("Only the ticket creator can reopen or close this ticket");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }
    }

    private void validateAssignedTechnicianAction(User technician, LocalDateTime timestamp) {
        if (technician == null || !technician.equals(this.assignedTechnician)) {
            throw new PermissionDeniedException("Only the assigned technician can update or resolve this ticket");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }
    }

    private void validateAssignment(User technician, User assignedBy, LocalDateTime timestamp) {
        if (assignedBy == null || assignedBy.getRole() != Role.SUPERVISOR) {
            throw new PermissionDeniedException("Only a supervisor can assign tickets");
        }
        if (technician == null || technician.getRole() != Role.TECHNICIAN) {
            throw new IllegalArgumentException("Ticket must be assigned to a valid technician");
        }
        if (this.status != TicketStatus.OPEN && this.status != TicketStatus.REOPENED) {
            throw new IllegalStateException("Ticket in status " + this.status
                    + " cannot be assigned; only OPEN or REOPENED tickets can");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }
    }

    private void validateCreationInputs(String title, String description, String category, Priority priority, User creator, LocalDateTime createdAt) {
        requireText(title, "Title", MAX_TITLE_LENGTH);
        requireText(description, "Description", MAX_DESCRIPTION_LENGTH);
        requireCategory(category);
        if (priority == null || creator == null || createdAt == null) {
            throw new IllegalArgumentException("Priority, creator, and timestamp are required");
        }
    }

    /**
     * KAN-13: a supervisor hands an ASSIGNED or IN_PROGRESS ticket to another technician.
     * {@code expectedCurrentTechnician} must match the current assignee, otherwise the request is stale.
     */
    public synchronized void reassign(User newTechnician, User expectedCurrentTechnician, User supervisor,
                                     LocalDateTime timestamp) {
        if (supervisor == null || supervisor.getRole() != Role.SUPERVISOR) {
            throw new PermissionDeniedException("Only a supervisor can reassign tickets");
        }
        if (this.status != TicketStatus.ASSIGNED && this.status != TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Ticket in status " + this.status + " cannot be reassigned");
        }
        if (newTechnician == null || newTechnician.getRole() != Role.TECHNICIAN) {
            throw new IllegalArgumentException("Ticket must be reassigned to a valid technician");
        }
        if (newTechnician.equals(this.assignedTechnician)) {
            throw new IllegalArgumentException("Ticket is already assigned to " + newTechnician.getFullName());
        }
        if (!this.assignedTechnician.equals(expectedCurrentTechnician)) {
            throw new IllegalStateException("Assignment changed meanwhile; current technician is "
                    + this.assignedTechnician.getFullName());
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }
        User previous = this.assignedTechnician;
        TicketStatus previousStatus = this.status;
        this.assignedTechnician = newTechnician;
        this.status = TicketStatus.ASSIGNED;
        this.auditLogs.add(new AuditLog(previousStatus, TicketStatus.ASSIGNED, supervisor, timestamp,
                "Reassigned from " + previous.getFullName() + " to " + newTechnician.getFullName()));
    }

    /**
     * SR-13: a supervisor changes category and/or priority of a ticket that is not CLOSED.
     * A priority change recomputes the response deadline from the original creation time (SR-10).
     */
    public synchronized void reclassify(String newCategory, Priority newPriority, User actor, LocalDateTime timestamp) {
        if (actor == null || actor.getRole() != Role.SUPERVISOR) {
            throw new PermissionDeniedException("Only a supervisor can change category or priority");
        }
        String normalizedCategory = requireCategory(newCategory);
        if (newPriority == null || timestamp == null) {
            throw new IllegalArgumentException("Priority and timestamp are required");
        }
        if (this.status == TicketStatus.CLOSED) {
            throw new IllegalStateException("Closed tickets cannot be reclassified");
        }
        String before = this.category + "/" + this.priority;
        this.category = normalizedCategory;
        this.priority = newPriority;
        this.slaDeadline = this.createdAt.plusHours(newPriority.getSlaHours());
        this.auditLogs.add(new AuditLog(this.status, this.status, actor, timestamp,
                "Reclassified: " + before + " -> " + this.category + "/" + this.priority));
    }

    /**
     * SR-15 v1.1 (CR-02): a ticket is overdue when no technician has started work
     * (status OPEN or ASSIGNED) strictly after its response deadline.
     */
    public boolean isOverdue(LocalDateTime now) {
        boolean awaitingResponse = status == TicketStatus.OPEN || status == TicketStatus.ASSIGNED;
        return awaitingResponse && now.isAfter(slaDeadline);
    }

    /**
     * CR-01 / SR-17 (KAN-34): if the ticket is overdue (SR-15), escalate it: the IT manager is alerted
     * (audit entry, returned by the escalation run) and a non-critical priority is raised one level.
     * The (raised) priority starts a new response window from the escalation time, so the same breach
     * is escalated only once; a ticket that is still not started after the new deadline escalates again.
     *
     * @return true if the ticket was escalated
     */
    public synchronized boolean escalateIfOverdue(LocalDateTime now, User supervisor) {
        if (supervisor == null || supervisor.getRole() != Role.SUPERVISOR) {
            throw new PermissionDeniedException("Only a supervisor (IT manager) can run the escalation check");
        }
        if (now == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }
        if (!isOverdue(now)) {
            return false;
        }
        Priority before = this.priority;
        this.priority = before.next();
        this.slaDeadline = now.plusHours(this.priority.getSlaHours());
        this.escalationCount++;
        this.lastEscalatedAt = now;
        String change = before == this.priority
                ? "priority stays " + before
                : "priority " + before + " -> " + this.priority;
        this.auditLogs.add(new AuditLog(this.status, this.status, supervisor, now,
                "Escalated: response deadline missed; " + change + "; IT manager alerted"));
        return true;
    }

    public int getEscalationCount() { return escalationCount; }
    public LocalDateTime getLastEscalatedAt() { return lastEscalatedAt; }

    /** Visibility rule SR-07 / decision table DT-2. */
    public boolean isVisibleTo(User viewer) {
        if (viewer == null) {
            return false;
        }
        return switch (viewer.getRole()) {
            case SUPERVISOR -> true;
            case TECHNICIAN -> viewer.equals(assignedTechnician);
            case END_USER -> viewer.equals(creator);
        };
    }

    /** Validates a category against the allowed set and returns its normalized (upper-case) form. */
    private static String requireCategory(String category) {
        if (category == null || !ALLOWED_CATEGORIES.contains(category.toUpperCase())) {
            throw new IllegalArgumentException("Invalid ticket category");
        }
        return category.toUpperCase();
    }

    private static void requireText(String value, String field, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        if (value.trim().length() > maxLength) {
            throw new IllegalArgumentException(field + " must not exceed " + maxLength + " characters");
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