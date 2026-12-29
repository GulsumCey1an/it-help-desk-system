package com.helpdesk.config;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.User;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserDirectory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Submits a few synthetic tickets through the real service at start-up so that a
 * fresh demo instance is not empty. A database that already holds tickets is left unchanged. Disabled with helpdesk.demo-data=false (tests).
 */
@Component
@ConditionalOnProperty(name = "helpdesk.demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataLoader implements ApplicationRunner {

    private final TicketService tickets;
    private final UserDirectory users;

    public DemoDataLoader(TicketService tickets, UserDirectory users) {
        this.tickets = tickets;
        this.users = users;
    }

    @Override
    public void run(ApplicationArguments args) {
        User elif = users.findById(10L).orElseThrow();
        User can = users.findById(11L).orElseThrow();
        User selin = users.findById(20L).orElseThrow();
        if (!tickets.listVisibleTickets(selin).isEmpty()) {
            return;
        }
        User mert = users.findById(30L).orElseThrow();

        tickets.submit(can, "Printer in office 204 is offline",
                "The shared printer shows 'offline' on all office PCs since this morning.", "HARDWARE", Priority.MEDIUM);
        var vpn = tickets.submit(elif, "Cannot connect to campus VPN",
                "VPN client reports an authentication error when working from home.", "NETWORK", Priority.HIGH);
        tickets.submit(elif, "Licence request for statistics software",
                "Need the statistics package installed on the lab B-112 computers for next week's course.",
                "SOFTWARE", Priority.LOW);
        tickets.assign(selin, vpn.getId(), mert);
    }
}
