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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** SR-14 (KAN-24): workload counts for supervisors, including overdue tickets. */
@SpringBootTest(properties = "helpdesk.demo-data=false")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketDashboardApiTest {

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
        SettableClock dashboardClock() {
            return new SettableClock();
        }
    }

    @Autowired private MockMvc mvc;
    @Autowired private SettableClock clock;

    @Test
    void IT14_onlyASupervisorMayReadTheCounts_SR14() throws Exception {
        for (String path : new String[] {"counts-by-status", "counts-by-priority", "counts-overdue"}) {
            for (int user : new int[] {10, 30}) {
                mvc.perform(get("/api/tickets/" + path).header(CurrentUserResolver.HEADER, user))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    void IT15_countsMatchTheStoredTickets_SR14() throws Exception {
        submit("CRITICAL");
        submit("LOW");
        submit("LOW");
        mvc.perform(get("/api/tickets/counts-by-status").header(CurrentUserResolver.HEADER, 20))
                .andExpect(jsonPath("$.OPEN", is(3))).andExpect(jsonPath("$.CLOSED", is(0)));
        mvc.perform(get("/api/tickets/counts-by-priority").header(CurrentUserResolver.HEADER, 20))
                .andExpect(jsonPath("$.CRITICAL", is(1))).andExpect(jsonPath("$.LOW", is(2)));

        clock.advance(Duration.ofHours(2));
        expectOverdue(0);
        clock.advance(Duration.ofMinutes(1));
        expectOverdue(1);
    }

    private void expectOverdue(int count) throws Exception {
        mvc.perform(get("/api/tickets/counts-overdue").header(CurrentUserResolver.HEADER, 20))
                .andExpect(status().isOk()).andExpect(jsonPath("$.overdue", is(count)));
    }

    private void submit(String priority) throws Exception {
        mvc.perform(post("/api/tickets").header(CurrentUserResolver.HEADER, 10).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Switch down\",\"description\":\"Building C\",\"category\":\"NETWORK\",\"priority\":\"" + priority + "\"}"))
                .andExpect(status().isCreated());
    }
}
