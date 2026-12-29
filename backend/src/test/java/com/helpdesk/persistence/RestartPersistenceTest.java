package com.helpdesk.persistence;

import com.helpdesk.HelpDeskApplication;
import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserDirectory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/** KAN-40 (risk R-07): with the "database" profile the running application keeps its tickets across a restart. */
class RestartPersistenceTest {

    @TempDir
    Path dataDir;

    @Test
    void IT16_ticketsAndTheirHistorySurviveARestart() {
        String id;
        int ticketsBefore;
        try (ConfigurableApplicationContext app = start()) {
            TicketService tickets = app.getBean(TicketService.class);
            id = tickets.submit(user(app, 10), "Projector shows no signal", "Room B-204", "HARDWARE", Priority.HIGH).getId();
            tickets.assign(user(app, 20), id, user(app, 30));
            ticketsBefore = tickets.listVisibleTickets(user(app, 20)).size();
        }

        try (ConfigurableApplicationContext app = start()) {
            TicketService tickets = app.getBean(TicketService.class);
            List<Ticket> stored = tickets.listVisibleTickets(user(app, 20));
            assertThat(stored).extracting(Ticket::getId).contains(id);
            assertThat(stored).as("demo data must not be added twice").hasSize(ticketsBefore);

            Ticket ticket = tickets.getVisibleTicket(user(app, 20), id);
            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.ASSIGNED);
            assertThat(ticket.getAuditLogs()).hasSize(2);

            String nextId = tickets.submit(user(app, 10), "New ticket", "After the restart", "SOFTWARE", Priority.LOW).getId();
            assertThat(stored).as("SR-05: IDs stay unique after a restart").extracting(Ticket::getId).doesNotContain(nextId);
        }
    }

    @Test
    void IT17_onlyOneOfSeveralSimultaneousAssignmentsSucceeds() throws Exception {
        try (ConfigurableApplicationContext app = start(); ExecutorService pool = Executors.newFixedThreadPool(8)) {
            assertThat(app.getEnvironment().getProperty("helpdesk.storage")).isEqualTo("database");
            TicketService tickets = app.getBean(TicketService.class);
            for (int round = 0; round < 10; round++) {
                String id = tickets.submit(user(app, 10), "Switch down", "Building C", "NETWORK", Priority.HIGH).getId();
                Callable<Boolean> assign = () -> {
                    try {
                        tickets.assign(user(app, 20), id, user(app, 30));
                        return true;
                    } catch (IllegalStateException alreadyAssigned) {
                        return false;
                    }
                };
                int accepted = 0;
                for (Future<Boolean> result : pool.invokeAll(java.util.Collections.nCopies(8, assign))) {
                    accepted += result.get() ? 1 : 0;
                }
                assertThat(accepted).isEqualTo(1);
                assertThat(tickets.getVisibleTicket(user(app, 20), id).getAuditLogs()).hasSize(2);
            }
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(HelpDeskApplication.class).profiles("database")
                .run("--server.port=0", "--HELPDESK_DATA_DIR=" + dataDir.toAbsolutePath());
    }

    private static User user(ConfigurableApplicationContext app, long id) {
        return app.getBean(UserDirectory.class).findById(id).orElseThrow();
    }
}
