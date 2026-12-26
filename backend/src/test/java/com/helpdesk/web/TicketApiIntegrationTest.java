package com.helpdesk.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests of the REST interface with the real service and repository (KAN-31).
 * Synthetic users: 10 Elif (END_USER), 11 Can (END_USER), 20 Selin (SUPERVISOR), 30 Mert (TECHNICIAN).
 */
@SpringBootTest(properties = "helpdesk.demo-data=false")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketApiIntegrationTest {

    private static final String VALID = """
            {"title":"VPN error","description":"Cannot connect from home","category":"NETWORK","priority":"HIGH"}""";

    @Autowired
    private MockMvc mvc;

    private String submitAs(long userId, String json) throws Exception {
        MvcResult result = mvc.perform(post("/api/tickets").header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void IT01_validSubmissionReturns201WithGeneratedIdAndIsListedForTheRequester() throws Exception {
        mvc.perform(post("/api/tickets").header("X-User-Id", 10)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is("HD-000001")))
                .andExpect(jsonPath("$.status", is("OPEN")))
                .andExpect(jsonPath("$.auditTrail", hasSize(1)));

        mvc.perform(get("/api/tickets").header("X-User-Id", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is("HD-000001")))
                .andExpect(jsonPath("$[0].requester.fullName", is("Elif Demir")));
    }

    @Test
    void IT02_invalidSubmissionReturns400WithFieldMessageAndStoresNothing() throws Exception {
        mvc.perform(post("/api/tickets").header("X-User-Id", 10).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \",\"description\":\"x\",\"category\":\"NETWORK\",\"priority\":\"LOW\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Title")));

        mvc.perform(get("/api/tickets").header("X-User-Id", 20))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void IT03_requesterReceives403AndNoDataForAnotherRequestersTicket() throws Exception {
        String canTicket = submitAs(11, VALID);

        mvc.perform(get("/api/tickets/" + canTicket).header("X-User-Id", 10))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").doesNotExist())
                .andExpect(jsonPath("$.status", is(403)));
        mvc.perform(get("/api/tickets").header("X-User-Id", 10))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void IT04_onlySupervisorCanAssignAndRejectedAttemptLeavesTicketUnchanged() throws Exception {
        String id = submitAs(10, VALID);

        mvc.perform(post("/api/tickets/" + id + "/assignment").header("X-User-Id", 10)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":30}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/tickets/" + id).header("X-User-Id", 20))
                .andExpect(jsonPath("$.status", is("OPEN")))
                .andExpect(jsonPath("$.auditTrail", hasSize(1)));

        mvc.perform(post("/api/tickets/" + id + "/assignment").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ASSIGNED")))
                .andExpect(jsonPath("$.assignedTechnician.fullName", is("Mert Yildiz")));

        mvc.perform(get("/api/tickets").header("X-User-Id", 30))
                .andExpect(jsonPath("$[0].id", is(id)));
    }

    @Test
    void IT05_requestsWithoutKnownUserAreRejectedWith401AndUnknownTicketWith404() throws Exception {
        mvc.perform(get("/api/tickets")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/tickets").header("X-User-Id", 999)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/tickets/HD-999999").header("X-User-Id", 20)).andExpect(status().isNotFound());
    }

    @Test
    void IT06_assigningToANonTechnicianReturns400() throws Exception {
        String id = submitAs(10, VALID);
        mvc.perform(post("/api/tickets/" + id + "/assignment").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("technician")));
    }

    @Test
    void IT07_secondAssignmentOfAnAssignedTicketReturns409AndKeepsFirstTechnician_D02() throws Exception {
        String id = submitAs(10, VALID);
        mvc.perform(post("/api/tickets/" + id + "/assignment").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":30}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/tickets/" + id + "/assignment").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":31}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("ASSIGNED")));

        mvc.perform(get("/api/tickets/" + id).header("X-User-Id", 20))
                .andExpect(jsonPath("$.assignedTechnician.fullName", is("Mert Yildiz")))
                .andExpect(jsonPath("$.auditTrail", hasSize(2)));
    }

    @Test
    void IT09_supervisorReclassifiesAndRequesterIsRefused_SR13() throws Exception {
        String id = submitAs(10, VALID); // HIGH, NETWORK
        String body = "{\"category\":\"HARDWARE\",\"priority\":\"CRITICAL\"}";

        mvc.perform(put("/api/tickets/" + id + "/classification").header("X-User-Id", 10)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/tickets/" + id + "/classification").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("HARDWARE")))
                .andExpect(jsonPath("$.priority", is("CRITICAL")))
                .andExpect(jsonPath("$.auditTrail", hasSize(2)));

        mvc.perform(put("/api/tickets/" + id + "/classification").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"category\":\"PRINTERS\",\"priority\":\"LOW\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void IT10_supervisorReassignsAndStaleRequestGets409_KAN13() throws Exception {
        String id = submitAs(10, VALID);
        mvc.perform(post("/api/tickets/" + id + "/assignment").header("X-User-Id", 20)
                .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":30}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/tickets/" + id + "/reassignment").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":31,\"expectedTechnicianId\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedTechnician.fullName", is("Deniz Acar")))
                .andExpect(jsonPath("$.auditTrail", hasSize(3)));

        mvc.perform(post("/api/tickets/" + id + "/reassignment").header("X-User-Id", 20)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":30,\"expectedTechnicianId\":30}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/tickets/" + id + "/reassignment").header("X-User-Id", 10)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":30,\"expectedTechnicianId\":31}"))
                .andExpect(status().isForbidden());
    }
    @Test
    void IT11_filterByStatusDoesNotBypassVisibilityRules_KAN27_SR06_SR07() throws Exception {
        String elifOpen = submitAs(10, VALID); // OPEN, HIGH (Elif)
        submitAs(11, VALID); // OPEN, HIGH (Can)

        // End user Elif filtering by OPEN should only see her own ticket, never Can's
        mvc.perform(get("/api/tickets").header("X-User-Id", 10)
                        .param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(elifOpen)));
    }

    @Test
    void IT12_invalidStatusFilterReturns400_KAN27() throws Exception {
        mvc.perform(get("/api/tickets").header("X-User-Id", 10)
                        .param("status", "FOO"))
                .andExpect(status().isBadRequest());
    }
}
