package com.helpdesk.service;

import com.helpdesk.domain.PermissionDeniedException;
import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;
import com.helpdesk.domain.TicketStatus;

import java.util.EnumMap;
import java.util.Map;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Application service for the ticket workflow. Operations that change a stored ticket run one at a time,
 * so two simultaneous requests cannot both act on the same old state (SR-03).
 */
public class TicketService {

    private final TicketRepository repository;
    private final TicketIdGenerator idGenerator;
    private final Clock clock;

    public TicketService(TicketRepository repository, TicketIdGenerator idGenerator, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);
    }

    /** SR-01, SR-02, SR-05: validates, registers with a unique ID and stores a new ticket. */
    public Ticket submit(User requester, String title, String description, String category, Priority priority) {
        Ticket ticket = new Ticket(idGenerator.next(), title, description, category, priority,
                requester, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** SR-06, SR-07: tickets the viewer may see, newest first. */
    public List<Ticket> listVisibleTickets(User viewer) {
        Objects.requireNonNull(viewer, "viewer is required");
        return repository.findAll().stream()
                .filter(ticket -> ticket.isVisibleTo(viewer))
                .sorted(Comparator.comparing(Ticket::getCreatedAt).thenComparing(Ticket::getId).reversed())
                .toList();
    }
    /** KAN-27: tickets the viewer may see, optionally filtered by status and/or priority, newest first. */
    public List<Ticket> listVisibleTickets(User viewer, TicketStatus status, Priority priority) {
        Objects.requireNonNull(viewer, "viewer is required");
        return repository.findAll().stream()
                .filter(ticket -> ticket.isVisibleTo(viewer))
                .filter(ticket -> status == null || ticket.getStatus() == status)
                .filter(ticket -> priority == null || ticket.getPriority() == priority)
                .sorted(Comparator.comparing(Ticket::getCreatedAt).thenComparing(Ticket::getId).reversed())
                .toList();
    }

    /** SR-06, SR-07: one ticket, if the viewer may see it (decision table DT-2). */
    public Ticket getVisibleTicket(User viewer, String ticketId) {
        Objects.requireNonNull(viewer, "viewer is required");
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        if (!ticket.isVisibleTo(viewer)) {
            throw new PermissionDeniedException("You are not permitted to view ticket " + ticketId);
        }
        return ticket;
    }

    /**
     * SR-03, SR-04: assigns a visible ticket to a technician. Authorization and
     * state rules are enforced by {@link Ticket#assignTo}.
     */
    public synchronized Ticket assign(User actor, String ticketId, User technician) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.assignTo(technician, actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** SR-15: overdue against the service clock. */
    public boolean isOverdue(Ticket ticket) {
        return ticket.isOverdue(LocalDateTime.now(clock));
    }

    /** SR-13: supervisor changes category and/or priority. */
    public synchronized Ticket reclassify(User actor, String ticketId, String category, Priority priority) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.reclassify(category, priority, actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** KAN-13: supervisor hands a ticket to another technician. */
    public synchronized Ticket reassign(User actor, String ticketId, User newTechnician, User expectedCurrentTechnician) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.reassign(newTechnician, expectedCurrentTechnician, actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }
    /** KAN-16: assigned technician starts working on an ASSIGNED or REOPENED ticket. */
    public synchronized Ticket startWork(User actor, String ticketId) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.startWork(actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** KAN-16: assigned technician resolves an IN_PROGRESS ticket with a resolution note. */
    public synchronized Ticket resolve(User actor, String ticketId, String note) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.resolve(note, actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** KAN-16: requester reopens a RESOLVED ticket within the allowed window and limit. */
    public synchronized Ticket reopen(User actor, String ticketId) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.reopen(actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** KAN-16: requester closes a RESOLVED ticket. */
    public synchronized Ticket close(User actor, String ticketId) {
        Ticket ticket = repository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticket.close(actor, LocalDateTime.now(clock));
        return repository.save(ticket);
    }

    /** SR-14 (KAN-25): counts all tickets by status for a supervisor, including zero-count statuses. */
    public Map<TicketStatus, Long> countTicketsByStatus(User viewer) {
        requireDashboardAccess(viewer);
        Map<TicketStatus, Long> counts = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            counts.put(status, 0L);
        }
        for (Ticket ticket : repository.findAll()) {
            counts.merge(ticket.getStatus(), 1L, Long::sum);
        }
        return counts;
    }

    /** SR-14 (KAN-26): counts all tickets by priority for a supervisor, including zero-count priorities. */
    public Map<Priority, Long> countTicketsByPriority(User viewer) {
        requireDashboardAccess(viewer);
        Map<Priority, Long> counts = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            counts.put(priority, 0L);
        }
        for (Ticket ticket : repository.findAll()) {
            counts.merge(ticket.getPriority(), 1L, Long::sum);
        }
        return counts;
    }

    /** SR-14, SR-15 (KAN-24): number of tickets that are overdue now, for a supervisor. */
    public long countOverdueTickets(User viewer) {
        requireDashboardAccess(viewer);
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.findAll().stream().filter(ticket -> ticket.isOverdue(now)).count();
    }

    private static void requireDashboardAccess(User viewer) {
        if (viewer == null || viewer.getRole() != Role.SUPERVISOR) {
            throw new PermissionDeniedException("Only a supervisor can view the workload counts");
        }
    }

    /** CR-01 / SR-17 (KAN-34): escalate every overdue ticket and return them as the alert list for the IT manager. */
    public synchronized List<Ticket> escalateOverdueTickets(User supervisor) {
        if (supervisor == null || supervisor.getRole() != Role.SUPERVISOR) {
            throw new PermissionDeniedException("Only a supervisor (IT manager) can run the escalation check");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        List<Ticket> escalated = new ArrayList<>();
        for (Ticket ticket : repository.findAll()) {
            if (ticket.escalateIfOverdue(now, supervisor)) {
                escalated.add(repository.save(ticket));
            }
        }
        return escalated;
    }
}
