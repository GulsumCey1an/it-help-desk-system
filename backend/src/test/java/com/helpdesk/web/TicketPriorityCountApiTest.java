package com.helpdesk.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TicketPriorityCountApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsTicketCountsGroupedByAllPriorities() throws Exception {
        mockMvc.perform(get("/api/tickets/counts-by-priority")
                        .header(CurrentUserResolver.HEADER, "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.LOW").isNumber())
                .andExpect(jsonPath("$.MEDIUM").isNumber())
                .andExpect(jsonPath("$.HIGH").isNumber())
                .andExpect(jsonPath("$.CRITICAL").isNumber());
    }
}