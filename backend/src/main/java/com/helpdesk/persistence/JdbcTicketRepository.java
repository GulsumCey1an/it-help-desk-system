package com.helpdesk.persistence;

import com.helpdesk.domain.AuditLog;
import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;
import com.helpdesk.service.TicketRepository;
import com.helpdesk.service.UserDirectory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Relational JDBC persistence adapter for tickets and audit logs (KAN-40).
 * Keeps the domain layer framework-free while persisting state and audit history in H2.
 */
public class JdbcTicketRepository implements TicketRepository {

    private static final Pattern ID_SEQUENCE_PATTERN = Pattern.compile("(\\d+)$");

    private final JdbcTemplate jdbcTemplate;
    private final UserDirectory userDirectory;
    private final TransactionTemplate transaction;

    public JdbcTicketRepository(JdbcTemplate jdbcTemplate, UserDirectory userDirectory) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
        this.userDirectory = Objects.requireNonNull(userDirectory, "userDirectory must not be null");
        this.transaction = new TransactionTemplate(new DataSourceTransactionManager(
                Objects.requireNonNull(jdbcTemplate.getDataSource(), "dataSource must not be null")));
    }

    @Override
    public Ticket save(Ticket ticket) {
        Objects.requireNonNull(ticket.getId(), "Only registered tickets with an ID can be stored");
        transaction.executeWithoutResult(status -> write(ticket));
        return ticket;
    }

    /** The ticket row and its audit entries are written together or not at all. */
    private void write(Ticket ticket) {
        int updated = jdbcTemplate.update(
                """
                UPDATE tickets
                   SET title = ?,
                       description = ?,
                       category = ?,
                       priority = ?,
                       creator_id = ?,
                       created_at = ?,
                       sla_deadline = ?,
                       status = ?,
                       assigned_technician_id = ?,
                       resolution_note = ?,
                       resolved_at = ?,
                       reopen_count = ?
                 WHERE id = ?
                """,
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority().name(),
                String.valueOf(ticket.getCreator().getId()),
                Timestamp.valueOf(ticket.getCreatedAt()),
                Timestamp.valueOf(ticket.getSlaDeadline()),
                ticket.getStatus().name(),
                ticket.getAssignedTechnician() == null ? null : String.valueOf(ticket.getAssignedTechnician().getId()),
                ticket.getResolutionNote(),
                ticket.getResolvedAt() == null ? null : Timestamp.valueOf(ticket.getResolvedAt()),
                ticket.getReopenCount(),
                ticket.getId()
        );

        if (updated == 0) {
            jdbcTemplate.update(
                    """
                    INSERT INTO tickets (
                        id, title, description, category, priority, creator_id,
                        created_at, sla_deadline, status, assigned_technician_id,
                        resolution_note, resolved_at, reopen_count
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    ticket.getId(),
                    ticket.getTitle(),
                    ticket.getDescription(),
                    ticket.getCategory(),
                    ticket.getPriority().name(),
                    String.valueOf(ticket.getCreator().getId()),
                    Timestamp.valueOf(ticket.getCreatedAt()),
                    Timestamp.valueOf(ticket.getSlaDeadline()),
                    ticket.getStatus().name(),
                    ticket.getAssignedTechnician() == null ? null : String.valueOf(ticket.getAssignedTechnician().getId()),
                    ticket.getResolutionNote(),
                    ticket.getResolvedAt() == null ? null : Timestamp.valueOf(ticket.getResolvedAt()),
                    ticket.getReopenCount()
            );
        }

        jdbcTemplate.update("DELETE FROM ticket_audit_logs WHERE ticket_id = ?", ticket.getId());
        List<AuditLog> logs = ticket.getAuditLogs();
        for (int i = 0; i < logs.size(); i++) {
            AuditLog log = logs.get(i);
            jdbcTemplate.update(
                    """
                    INSERT INTO ticket_audit_logs (
                        ticket_id, previous_state, new_state, performed_by_id,
                        event_timestamp, note, seq_order
                    ) VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    ticket.getId(),
                    log.getPreviousState() == null ? null : log.getPreviousState().name(),
                    log.getNewState().name(),
                    String.valueOf(log.getPerformedBy().getId()),
                    Timestamp.valueOf(log.getTimestamp()),
                    log.getNote(),
                    i
            );
        }
    }

    @Override
    public Optional<Ticket> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        List<Ticket> results = jdbcTemplate.query(
                "SELECT * FROM tickets WHERE id = ?",
                ticketRowMapper(),
                id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Ticket> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM tickets ORDER BY created_at ASC, id ASC",
                ticketRowMapper()
        );
    }

    /** Returns the highest numeric suffix found across stored ticket IDs (SR-05 restart safety). */
    public int findHighestSequenceNumber() {
        List<String> ids = jdbcTemplate.queryForList("SELECT id FROM tickets", String.class);
        int max = 0;
        for (String id : ids) {
            if (id == null) {
                continue;
            }
            Matcher matcher = ID_SEQUENCE_PATTERN.matcher(id);
            if (matcher.find()) {
                int parsed = Integer.parseInt(matcher.group(1));
                if (parsed > max) {
                    max = parsed;
                }
            }
        }
        return max;
    }

    private RowMapper<Ticket> ticketRowMapper() {
        return (rs, rowNum) -> {
            String id = rs.getString("id");
            String title = rs.getString("title");
            String description = rs.getString("description");
            String category = rs.getString("category");
            Priority priority = Priority.valueOf(rs.getString("priority"));
            User creator = resolveUser(rs.getString("creator_id"));
            LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
            LocalDateTime slaDeadline = rs.getTimestamp("sla_deadline").toLocalDateTime();
            TicketStatus status = TicketStatus.valueOf(rs.getString("status"));
            String techId = rs.getString("assigned_technician_id");
            User assignedTechnician = techId == null ? null : resolveUser(techId);
            String resolutionNote = rs.getString("resolution_note");
            Timestamp resolvedTs = rs.getTimestamp("resolved_at");
            LocalDateTime resolvedAt = resolvedTs == null ? null : resolvedTs.toLocalDateTime();
            int reopenCount = rs.getInt("reopen_count");

            Ticket ticket = new Ticket(id, title, description, category, priority, creator, createdAt);
            setField(ticket, "slaDeadline", slaDeadline);
            setField(ticket, "status", status);
            setField(ticket, "assignedTechnician", assignedTechnician);
            setField(ticket, "resolutionNote", resolutionNote);
            setField(ticket, "resolvedAt", resolvedAt);
            setField(ticket, "reopenCount", reopenCount);

            List<AuditLog> loadedLogs = jdbcTemplate.query(
                    "SELECT * FROM ticket_audit_logs WHERE ticket_id = ? ORDER BY seq_order ASC",
                    auditLogRowMapper(),
                    id
            );
            @SuppressWarnings("unchecked")
            List<AuditLog> targetLogs = (List<AuditLog>) getField(ticket, "auditLogs");
            targetLogs.clear();
            targetLogs.addAll(loadedLogs);

            return ticket;
        };
    }

    private RowMapper<AuditLog> auditLogRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            String prev = rs.getString("previous_state");
            TicketStatus previousState = prev == null ? null : TicketStatus.valueOf(prev);
            TicketStatus newState = TicketStatus.valueOf(rs.getString("new_state"));
            User performedBy = resolveUser(rs.getString("performed_by_id"));
            LocalDateTime timestamp = rs.getTimestamp("event_timestamp").toLocalDateTime();
            String note = rs.getString("note");
            return new AuditLog(previousState, newState, performedBy, timestamp, note);
        };
    }

    private User resolveUser(String idValue) {
        Long id = Long.valueOf(idValue);
        return userDirectory.findById(id)
                .orElseThrow(() -> new IllegalStateException("Unknown user ID in database: " + idValue));
    }

    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to hydrate Ticket field: " + fieldName, e);
        }
    }

    private static Object getField(Object target, String fieldName) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to access Ticket field: " + fieldName, e);
        }
    }
}
