package com.helpdesk.config;

import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.persistence.InMemoryTicketRepository;
import com.helpdesk.persistence.InMemoryUserDirectory;
import com.helpdesk.persistence.JdbcTicketRepository;
import com.helpdesk.service.EscalationAlertJob;
import com.helpdesk.service.EscalationAlertSink;
import com.helpdesk.service.TicketRepository;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.ZoneId;

/** Wires the framework-free domain and service layer into Spring. */
@Configuration
public class HelpDeskConfiguration {

    @Bean
    public Clock clock(@Value("${helpdesk.time-zone:Europe/Istanbul}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    @Bean
    public TicketIdGenerator ticketIdGenerator(TicketRepository repository) {
        return new TicketIdGenerator(
                repository instanceof JdbcTicketRepository jdbc ? jdbc.findHighestSequenceNumber() : 0);
    }

    /** KAN-40: "database" (profile of the same name) keeps tickets across restarts; "memory" is the default. */
    @Bean
    public TicketRepository ticketRepository(@Value("${helpdesk.storage:memory}") String storage,
                                             JdbcTemplate jdbcTemplate, UserDirectory users) {
        return switch (storage) {
            case "database" -> new JdbcTicketRepository(jdbcTemplate, users);
            case "memory" -> new InMemoryTicketRepository();
            default -> throw new IllegalArgumentException("helpdesk.storage must be memory or database: " + storage);
        };
    }

    @Bean
    public UserDirectory userDirectory() {
        return InMemoryUserDirectory.withSyntheticUsers();
    }

    @Bean
    public TicketService ticketService(TicketRepository repository, TicketIdGenerator idGenerator, Clock clock) {
        return new TicketService(repository, idGenerator, clock);
    }

    /** CR-01 (KAN-34): alert channel for escalations (log; e-mail out of scope). */
    @Bean
    public EscalationAlertSink escalationAlertSink() {
        return new LoggingEscalationAlertSink();
    }

    /** CR-01 (KAN-34): automatic escalation check, run by {@link EscalationScheduler}. */
    @Bean
    public EscalationAlertJob escalationAlertJob(TicketService tickets, UserDirectory users, EscalationAlertSink sink) {
        return new EscalationAlertJob(tickets, users, sink);
    }
}
