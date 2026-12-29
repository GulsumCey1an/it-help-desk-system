package com.helpdesk.web;

import com.helpdesk.domain.Priority;
import com.helpdesk.domain.TicketStatus;
import com.helpdesk.domain.User;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserDirectory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** SR-09, NFR-03: a status request by a user without permission returns 403 and changes nothing. */
@SpringBootTest
@AutoConfigureMockMvc
class TicketStatusPermissionApiTest {

    private static final long ELIF = 10, CAN = 11, SELIN = 20, MERT = 30, DENIZ = 31;

    @Autowired private MockMvc mvc;
    @Autowired private TicketService tickets;
    @Autowired private UserDirectory users;

    @Test
    void IT13_statusRequestsWithoutPermissionReturn403AndChangeNothing_SR09_NFR03() throws Exception {
        String id = tickets.submit(user(ELIF), "Monitor flickers", "Room A-101", "HARDWARE", Priority.LOW).getId();
        tickets.assign(user(SELIN), id, user(MERT));

        assertForbidden(id, "start", DENIZ, TicketStatus.ASSIGNED);
        assertForbidden(id, "start", ELIF, TicketStatus.ASSIGNED);

        tickets.startWork(user(MERT), id);
        assertForbidden(id, "resolve", DENIZ, TicketStatus.IN_PROGRESS);
        assertForbidden(id, "resolve", SELIN, TicketStatus.IN_PROGRESS);

        tickets.resolve(user(MERT), id, "Replaced the display cable");
        assertForbidden(id, "reopen", SELIN, TicketStatus.RESOLVED);
        assertForbidden(id, "reopen", MERT, TicketStatus.RESOLVED);
        assertForbidden(id, "close", MERT, TicketStatus.RESOLVED);
        assertForbidden(id, "close", CAN, TicketStatus.RESOLVED);
    }

    private void assertForbidden(String id, String action, long userId, TicketStatus unchanged) throws Exception {
        int auditEntries = tickets.getVisibleTicket(user(SELIN), id).getAuditLogs().size();
        mvc.perform(post("/api/tickets/{id}/" + action, id).header(CurrentUserResolver.HEADER, userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resolutionNote\":\"Replaced the display cable\"}"))
                .andExpect(status().isForbidden());
        assertEquals(unchanged, tickets.getVisibleTicket(user(SELIN), id).getStatus());
        assertEquals(auditEntries, tickets.getVisibleTicket(user(SELIN), id).getAuditLogs().size());
    }

    private User user(long id) {
        return users.findById(id).orElseThrow();
    }
}
