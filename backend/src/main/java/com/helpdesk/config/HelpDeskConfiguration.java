package com.helpdesk.config;

import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.persistence.InMemoryTicketRepository;
import com.helpdesk.persistence.InMemoryUserDirectory;
import com.helpdesk.service.EscalationAlertJob;
import com.helpdesk.service.EscalationAlertSink;
import com.helpdesk.service.TicketRepository;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
    public TicketIdGenerator ticketIdGenerator() {
        return new TicketIdGenerator();
    }

    @Bean
    public TicketRepository ticketRepository() {
        return new InMemoryTicketRepository();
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
