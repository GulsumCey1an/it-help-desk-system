package com.helpdesk.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** KAN-34 / CR-01: escalation through the API, with the application clock under test control. */
@SpringBootTest(properties = "helpdesk.demo-data=false")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketEscalationApiTest {

    static final class SettableClock extends Clock {
        private Instant now = Instant.parse("2026-12-14T09:00:00Z");
        void advance(Duration d) { now = now.plus(d); }
        @Override public ZoneId getZone() { return ZoneId.of("Europe/Istanbul"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    @TestConfiguration
    static class ClockConfig {
        @Bean
        @Primary
        SettableClock testClock() {
            return new SettableClock();
        }
    }

    @Autowired private MockMvc mvc;
    @Autowired private SettableClock clock;

    private void submit(String priority) throws Exception {
        mvc.perform(post("/api/tickets").header("X-User-Id", 10).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Printer\",\"description\":\"Paper jam\",\"category\":\"HARDWARE\",\"priority\":\""
                        + priority + "\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void IT11_supervisorEscalationRaisesPriorityAndIsVisibleInTheTicket_CR01() throws Exception {
        submit("HIGH"); // HD-000001, deadline +8 h

        clock.advance(Duration.ofHours(8).plusMinutes(1));
        mvc.perform(post("/api/tickets/escalations").header("X-User-Id", 20))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is("HD-000001")))
                .andExpect(jsonPath("$[0].priority", is("CRITICAL")))
                .andExpect(jsonPath("$[0].escalationCount", is(1)));

        mvc.perform(get("/api/tickets/HD-000001").header("X-User-Id", 20))
                .andExpect(jsonPath("$.escalationCount", is(1)))
                .andExpect(jsonPath("$.overdue", is(false)));
    }

    @Test
    void IT12_endUserCannotRunTheEscalationCheck_CR01() throws Exception {
        submit("CRITICAL");
        clock.advance(Duration.ofHours(3));

        mvc.perform(post("/api/tickets/escalations").header("X-User-Id", 10))
                .andExpect(status().isForbidden());
    }
}
