package com.helpdesk.web;
import org.springframework.web.bind.annotation.RequestParam;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;
import com.helpdesk.service.TicketService;
import com.helpdesk.web.ApiDtos.AssignTicketRequest;
import com.helpdesk.web.ApiDtos.ClassifyTicketRequest;
import com.helpdesk.web.ApiDtos.CreateTicketRequest;
import com.helpdesk.web.ApiDtos.ReassignTicketRequest;
import com.helpdesk.web.ApiDtos.ResolveTicketRequest;
import com.helpdesk.web.ApiDtos.TicketDetails;
import com.helpdesk.web.ApiDtos.TicketSummary;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.helpdesk.domain.Priority;
import java.util.Map;

/** REST interface of the ticket workflow (KAN-31). */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService tickets;
    private final CurrentUserResolver currentUser;

    public TicketController(TicketService tickets, CurrentUserResolver currentUser) {
        this.tickets = tickets;
        this.currentUser = currentUser;
    }

    /** SR-01, SR-02, SR-05. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDetails submit(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                @RequestBody CreateTicketRequest request) {
        User requester = currentUser.resolve(userId);
        return details(tickets.submit(requester, request.title(), request.description(),
                request.category(), request.priority()));
    }

    /** SR-06, SR-07, KAN-27. */
 @GetMapping
 public List<TicketSummary> list(
         @RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
         @RequestParam(required = false) TicketStatus status,
         @RequestParam(required = false) Priority priority) {
     return tickets.listVisibleTickets(currentUser.resolve(userId), status, priority).stream()
             .map(t -> TicketSummary.of(t, tickets.isOverdue(t))).toList();
 }
    /** KAN-26: returns ticket counts grouped by priority for dashboard monitoring. */
    @GetMapping("/counts-by-priority")
    public Map<Priority, Long> countsByPriority(
            @RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId) {
        return tickets.countTicketsByPriority(currentUser.resolve(userId));
    }

    /** KAN-25: returns ticket counts grouped by status for dashboard monitoring. */
    @GetMapping("/counts-by-status")
    public Map<TicketStatus, Long> countsByStatus(
            @RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId) {
        return tickets.countTicketsByStatus(currentUser.resolve(userId));
    }

    /** SR-14 (KAN-24): number of overdue tickets for dashboard monitoring. */
    @GetMapping("/counts-overdue")
    public Map<String, Long> countOverdue(
            @RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId) {
        return Map.of("overdue", tickets.countOverdueTickets(currentUser.resolve(userId)));
    }

    /** CR-01 / SR-17 (KAN-34): run the escalation check; returns the escalated tickets (alert to the IT manager). */
    @PostMapping("/escalations")
    public List<TicketSummary> escalate(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId) {
        return tickets.escalateOverdueTickets(currentUser.resolve(userId)).stream()
                .map(t -> TicketSummary.of(t, tickets.isOverdue(t))).toList();
    }

    /** SR-06, SR-07. */
    @GetMapping("/{id}")
    public TicketDetails details(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                 @PathVariable String id) {
        return details(tickets.getVisibleTicket(currentUser.resolve(userId), id));
    }

    /** SR-03, SR-04. */
    @PostMapping("/{id}/assignment")
    public TicketDetails assign(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                @PathVariable String id, @RequestBody AssignTicketRequest request) {
        User actor = currentUser.resolve(userId);
        if (request == null || request.technicianId() == null) {
            throw new IllegalArgumentException("technicianId is required");
        }
        User technician = currentUser.require(request.technicianId(), "technician");
        return details(tickets.assign(actor, id, technician));
    }

    /** KAN-13. */
    @PostMapping("/{id}/reassignment")
    public TicketDetails reassign(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                  @PathVariable String id, @RequestBody ReassignTicketRequest request) {
        User actor = currentUser.resolve(userId);
        if (request == null || request.technicianId() == null || request.expectedTechnicianId() == null) {
            throw new IllegalArgumentException("technicianId and expectedTechnicianId are required");
        }
        return details(tickets.reassign(actor, id, currentUser.require(request.technicianId(), "technician"),
                currentUser.require(request.expectedTechnicianId(), "technician")));
    }

    /** SR-13. */
    @PutMapping("/{id}/classification")
    public TicketDetails classify(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                  @PathVariable String id, @RequestBody ClassifyTicketRequest request) {
        User actor = currentUser.resolve(userId);
        if (request == null) {
            throw new IllegalArgumentException("category and priority are required");
        }
        return details(tickets.reclassify(actor, id, request.category(), request.priority()));
    }

    /** KAN-16: start work. */
    @PostMapping("/{id}/start")
    public TicketDetails start(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                               @PathVariable String id) {
        User actor = currentUser.resolve(userId);
        return details(tickets.startWork(actor, id));
    }

    /** KAN-16: resolve ticket. */
    @PostMapping("/{id}/resolve")
    public TicketDetails resolve(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                 @PathVariable String id,
                                 @RequestBody ResolveTicketRequest request) {
        User actor = currentUser.resolve(userId);
        if (request == null || request.resolutionNote() == null) {
            throw new IllegalArgumentException("resolutionNote is required");
        }
        return details(tickets.resolve(actor, id, request.resolutionNote()));
    }

    /** KAN-16: reopen ticket. */
    @PostMapping("/{id}/reopen")
    public TicketDetails reopen(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                                @PathVariable String id) {
        User actor = currentUser.resolve(userId);
        return details(tickets.reopen(actor, id));
    }

    /** KAN-16: close ticket. */
    @PostMapping("/{id}/close")
    public TicketDetails close(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId,
                               @PathVariable String id) {
        User actor = currentUser.resolve(userId);
        return details(tickets.close(actor, id));
    }

    private TicketDetails details(com.helpdesk.domain.Ticket ticket) {
        return TicketDetails.of(ticket, tickets.isOverdue(ticket));
    }
}