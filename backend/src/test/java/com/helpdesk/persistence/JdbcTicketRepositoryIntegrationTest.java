package com.helpdesk.persistence;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.Role;
import com.helpdesk.domain.Ticket;
import com.helpdesk.domain.TicketIdGenerator;
import com.helpdesk.domain.User;
import com.helpdesk.service.UserDirectory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcTicketRepositoryIntegrationTest {

    private JdbcDataSource dataSource;
    private JdbcTemplate jdbcTemplate;
    private UserDirectory userDirectory;
    private User requester;
    private User supervisor;
    private User technician;

    @BeforeEach
    void setUp() {
        String dbName = "helpdesk_test_" + UUID.randomUUID();
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1;MODE=PostgreSQL");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
        jdbcTemplate = new JdbcTemplate(dataSource);

        userDirectory = InMemoryUserDirectory.withSyntheticUsers();
        requester = userDirectory.findById(10L).orElseThrow();
        supervisor = userDirectory.findById(20L).orElseThrow();
        technician = userDirectory.findById(30L).orElseThrow();
    }
        

    @Test
    void saveAndFindRoundTripIncludesAuditTrail() {
        JdbcTicketRepository repository = new JdbcTicketRepository(jdbcTemplate, userDirectory);
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 22, 10, 0);

        Ticket ticket = new Ticket("TCK-2026-0001", "VPN Issue", "Cannot connect to office VPN",
                "NETWORK", Priority.HIGH, requester, createdAt);
        ticket.assignTo(technician, supervisor, createdAt.plusMinutes(5));

        repository.save(ticket);

        Optional<Ticket> loadedOpt = repository.findById("TCK-2026-0001");
        assertThat(loadedOpt).isPresent();

        Ticket loaded = loadedOpt.get();
        assertThat(loaded.getTitle()).isEqualTo("VPN Issue");
        assertThat(loaded.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(loaded.getAssignedTechnician()).isEqualTo(technician);
        assertThat(loaded.getAuditLogs()).hasSize(2);
        assertThat(loaded.getAuditLogs().get(0).getNote()).isEqualTo("Ticket submitted");
        assertThat(loaded.getAuditLogs().get(1).getNote()).contains("Assigned to technician");
    }

    @Test
    void longResolutionNoteIsStored() {
        JdbcTicketRepository repository = new JdbcTicketRepository(jdbcTemplate, userDirectory);
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 22, 10, 0);
        String note = "Replaced the cable. ".repeat(300).trim();
        Ticket ticket = new Ticket("HD-000001", "VPN Issue", "Cannot connect", "NETWORK", Priority.HIGH, requester, createdAt);
        ticket.assignTo(technician, supervisor, createdAt.plusMinutes(5));
        ticket.startWork(technician, createdAt.plusMinutes(6));
        ticket.resolve(note, technician, createdAt.plusMinutes(7));

        repository.save(ticket);

        assertThat(repository.findById("HD-000001").orElseThrow().getResolutionNote()).isEqualTo(note);
    }

    @Test
    void findAllReturnsTicketsInConsistentOrder() {
        JdbcTicketRepository repository = new JdbcTicketRepository(jdbcTemplate, userDirectory);
        LocalDateTime baseTime = LocalDateTime.of(2026, 12, 22, 9, 0);

        Ticket first = new Ticket("TCK-2026-0001", "First ticket", "Desc 1",
                "HARDWARE", Priority.LOW, requester, baseTime);
        Ticket second = new Ticket("TCK-2026-0002", "Second ticket", "Desc 2",
                "SOFTWARE", Priority.MEDIUM, requester, baseTime.plusMinutes(10));

        repository.save(second);
        repository.save(first);

        List<Ticket> all = repository.findAll();
        assertThat(all).extracting(Ticket::getId)
                .containsExactly("TCK-2026-0001", "TCK-2026-0002");
    }

   @Test
void findsHighestSequenceNumberAfterRestart() {
    JdbcTicketRepository firstInstance = new JdbcTicketRepository(jdbcTemplate, userDirectory);
    LocalDateTime createdAt = LocalDateTime.of(2026, 12, 22, 11, 0);

    firstInstance.save(new Ticket("HD-000005", "Existing ticket", "Persisted before restart",
            "ACCOUNT", Priority.CRITICAL, requester, createdAt));

    JdbcTicketRepository restartedInstance = new JdbcTicketRepository(jdbcTemplate, userDirectory);
    int highestSequence = restartedInstance.findHighestSequenceNumber();

    assertThat(highestSequence).isEqualTo(5);
}
}
