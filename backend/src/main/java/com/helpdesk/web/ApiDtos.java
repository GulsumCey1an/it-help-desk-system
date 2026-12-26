package com.helpdesk.web;

import com.helpdesk.domain.AuditLog;
import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;

import java.time.LocalDateTime;
import java.util.List;

/** Request and response bodies of the REST API. */
public final class ApiDtos {

    private ApiDtos() {
    }

    public record CreateTicketRequest(String title, String description, String category, Priority priority) {
    }

    public record AssignTicketRequest(Long technicianId) {
    }

    public record ReassignTicketRequest(Long technicianId, Long expectedTechnicianId) {
    }

    public record ClassifyTicketRequest(String category, Priority priority) {
    }

    public record UserView(Long id, String fullName, String role) {
        static UserView of(User user) {
            return user == null ? null : new UserView(user.getId(), user.getFullName(), user.getRole().name());
        }
    }

    public record TicketSummary(String id, String title, String category, Priority priority, TicketStatus status,
                                LocalDateTime createdAt, LocalDateTime slaDeadline, boolean overdue,
                                UserView requester, UserView assignedTechnician, int escalationCount) {
        static TicketSummary of(Ticket t, boolean overdue) {
            return new TicketSummary(t.getId(), t.getTitle(), t.getCategory(), t.getPriority(), t.getStatus(),
                    t.getCreatedAt(), t.getSlaDeadline(), overdue, UserView.of(t.getCreator()),
                    UserView.of(t.getAssignedTechnician()), t.getEscalationCount());
        }
    }

    public record AuditEntry(TicketStatus previousState, TicketStatus newState, UserView performedBy,
                             LocalDateTime timestamp, String note) {
        static AuditEntry of(AuditLog log) {
            return new AuditEntry(log.getPreviousState(), log.getNewState(), UserView.of(log.getPerformedBy()),
                    log.getTimestamp(), log.getNote());
        }
    }

    public record TicketDetails(String id, String title, String description, String category, Priority priority,
                                TicketStatus status, LocalDateTime createdAt, LocalDateTime slaDeadline, boolean overdue,
                                UserView requester, UserView assignedTechnician, String resolutionNote,
                                int reopenCount, int escalationCount, List<AuditEntry> auditTrail) {
        static TicketDetails of(Ticket t, boolean overdue) {
            return new TicketDetails(t.getId(), t.getTitle(), t.getDescription(), t.getCategory(), t.getPriority(),
                    t.getStatus(), t.getCreatedAt(), t.getSlaDeadline(), overdue, UserView.of(t.getCreator()),
                    UserView.of(t.getAssignedTechnician()), t.getResolutionNote(), t.getReopenCount(),
                    t.getEscalationCount(), t.getAuditLogs().stream().map(AuditEntry::of).toList());
        }
    }

    public record ApiError(int status, String error, String message) {
    }
    public record ResolveTicketRequest(String resolutionNote) {
        
    }
}
