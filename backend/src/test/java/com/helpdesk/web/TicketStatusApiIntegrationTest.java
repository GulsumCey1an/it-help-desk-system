package com.helpdesk.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TicketStatusApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullTicketLifecycleThroughApi() throws Exception {
        // 1. Submit ticket as end user (Elif, id=10)
        MvcResult created = mockMvc.perform(post("/api/tickets")
                        .header(CurrentUserResolver.HEADER, "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Projector issue","description":"No signal","category":"HARDWARE","priority":"HIGH"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String body = created.getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        // 2. Assign to technician (Mert, id=30) as supervisor (Selin, id=20)
        mockMvc.perform(post("/api/tickets/{id}/assignment", id)
                        .header(CurrentUserResolver.HEADER, "20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"technicianId":30}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        // 3. Start work as assigned technician (Mert, id=30)
        mockMvc.perform(post("/api/tickets/{id}/start", id)
                        .header(CurrentUserResolver.HEADER, "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // 4. Resolve as assigned technician (Mert, id=30)
        mockMvc.perform(post("/api/tickets/{id}/resolve", id)
                        .header(CurrentUserResolver.HEADER, "30")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resolutionNote":"Replaced the faulty HDMI cable and tested projection."}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // 5. Reopen as requester (Elif, id=10)
        mockMvc.perform(post("/api/tickets/{id}/reopen", id)
                        .header(CurrentUserResolver.HEADER, "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REOPENED"));

        // 6. Start again & resolve again as technician (Mert, id=30)
        mockMvc.perform(post("/api/tickets/{id}/start", id)
                        .header(CurrentUserResolver.HEADER, "30"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/tickets/{id}/resolve", id)
                        .header(CurrentUserResolver.HEADER, "30")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resolutionNote":"Replaced wall socket adapter and verified stability."}
                                """))
                .andExpect(status().isOk());

        // 7. Close as requester (Elif, id=10)
        mockMvc.perform(post("/api/tickets/{id}/close", id)
                        .header(CurrentUserResolver.HEADER, "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }
}