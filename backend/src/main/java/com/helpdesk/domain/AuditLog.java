package com.helpdesk.domain;

import java.time.LocalDateTime;

public class AuditLog {
    private final TicketStatus previousState;
    private final TicketStatus newState;
    private final User performedBy;
    private final LocalDateTime timestamp;
    private final String note;

    public AuditLog(TicketStatus previousState, TicketStatus newState, User performedBy, LocalDateTime timestamp, String note) {
        this.previousState = previousState;
        this.newState = newState;
        this.performedBy = performedBy;
        this.timestamp = timestamp;
        this.note = note;
    }

    public TicketStatus getPreviousState() { return previousState; }
    public TicketStatus getNewState() { return newState; }
    public User getPerformedBy() { return performedBy; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getNote() { return note; }
}
