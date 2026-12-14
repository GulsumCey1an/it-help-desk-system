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

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/** KAN-35: the API reports SR-15 overdue state using the application clock. */
@SpringBootTest(properties = "helpdesk.demo-data=false")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketOverdueApiTest {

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

    @Test
    void IT08_criticalTicketIsReportedOverdueOnlyAfterItsDeadline_SR15() throws Exception {
        mvc.perform(post("/api/tickets").header("X-User-Id", 10).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Switch down\",\"description\":\"Building C\",\"category\":\"NETWORK\",\"priority\":\"CRITICAL\"}"))
                .andExpect(jsonPath("$.overdue", is(false)));

        clock.advance(Duration.ofHours(2));
        mvc.perform(get("/api/tickets").header("X-User-Id", 20)).andExpect(jsonPath("$[0].overdue", is(false)));

        clock.advance(Duration.ofMinutes(1));
        mvc.perform(get("/api/tickets").header("X-User-Id", 20)).andExpect(jsonPath("$[0].overdue", is(true)));
        mvc.perform(get("/api/tickets/HD-000001").header("X-User-Id", 20)).andExpect(jsonPath("$.overdue", is(true)));
    }
}
