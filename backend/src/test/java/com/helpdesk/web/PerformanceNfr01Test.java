package com.helpdesk.web;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.User;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserDirectory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * NFR-01 measurement (KAN-39): with 1,000 synthetic tickets stored, the 95th-percentile server-side
 * response time of POST /api/tickets and GET /api/tickets must be <= 300 ms over 200 sequential
 * requests each, after 20 warm-up requests. Measured in-process (MockMvc) on the CI runner.
 */
@SpringBootTest(properties = "helpdesk.demo-data=false")
@AutoConfigureMockMvc
@DirtiesContext
class PerformanceNfr01Test {

    private static final String BODY = """
            {"title":"Performance probe","description":"Synthetic load","category":"SOFTWARE","priority":"LOW"}""";

    @Autowired private MockMvc mvc;
    @Autowired private TicketService tickets;
    @Autowired private UserDirectory users;

    @Test
    void p95ResponseTimesStayWithin300msWith1000StoredTickets_NFR01() throws Exception {
        User elif = users.findById(10L).orElseThrow();
        for (int i = 0; i < 1000; i++) {
            tickets.submit(elif, "Seed " + i, "Synthetic seed ticket", "HARDWARE", Priority.values()[i % 4]);
        }

        double postP95 = p95(() -> mvc.perform(post("/api/tickets").header("X-User-Id", 11)
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isCreated()));
        double getP95 = p95(() -> mvc.perform(get("/api/tickets").header("X-User-Id", 20))
                .andExpect(status().isOk()));

        System.out.printf("NFR-01 RESULT: stored>=1000, POST /api/tickets p95 = %.1f ms, GET /api/tickets (supervisor, all tickets) p95 = %.1f ms%n",
                postP95, getP95);
        assertTrue(postP95 <= 300, "POST p95 " + postP95 + " ms exceeds 300 ms");
        assertTrue(getP95 <= 300, "GET p95 " + getP95 + " ms exceeds 300 ms");
    }

    interface Call { void run() throws Exception; }

    private static double p95(Call call) throws Exception {
        for (int i = 0; i < 20; i++) call.run();
        List<Double> ms = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            long t = System.nanoTime();
            call.run();
            ms.add((System.nanoTime() - t) / 1_000_000.0);
        }
        Collections.sort(ms);
        return ms.get((int) Math.ceil(0.95 * ms.size()) - 1);
    }
}
