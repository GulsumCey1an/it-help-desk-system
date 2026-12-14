package com.helpdesk.acceptance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance scenarios over real HTTP against the running application (SRS §5.6).
 * AT-01 = SC-1 normal flow, AT-02 = SC-1 exceptions, AT-03 = SC-2 assignment.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "helpdesk.demo-data=false")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketWorkflowAcceptanceTest {

    private static final long ELIF = 10, CAN = 11, SELIN = 20, MERT = 30;

    @Autowired
    private TestRestTemplate http;
    private final ObjectMapper json = new ObjectMapper();

    private ResponseEntity<String> call(HttpMethod method, String path, long user, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-User-Id", String.valueOf(user));
        return http.exchange(path, method, new HttpEntity<>(body, headers), String.class);
    }

    private JsonNode read(ResponseEntity<String> response) throws Exception {
        return json.readTree(response.getBody());
    }

    private Map<String, Object> ticket(String title, String priority) {
        return Map.of("title", title, "description", "Synthetic description", "category", "HARDWARE",
                "priority", priority);
    }

    @Test
    void AT01_requesterSubmitsTicketReceivesReferenceAndTracksIt_SC1() throws Exception {
        ResponseEntity<String> created = call(HttpMethod.POST, "/api/tickets", ELIF,
                ticket("Projector in B-204 shows no signal", "HIGH"));

        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        JsonNode body = read(created);
        String id = body.get("id").asText();
        assertTrue(id.matches("HD-\\d{6}"), "reference must have the HD-nnnnnn form");
        assertEquals("OPEN", body.get("status").asText());

        JsonNode mine = read(call(HttpMethod.GET, "/api/tickets", ELIF, null));
        assertEquals(1, mine.size());
        assertEquals(id, mine.get(0).get("id").asText());
        assertEquals("OPEN", mine.get(0).get("status").asText());

        JsonNode details = read(call(HttpMethod.GET, "/api/tickets/" + id, ELIF, null));
        assertEquals("Ticket submitted", details.get("auditTrail").get(0).get("note").asText());
    }

    @Test
    void AT02_invalidSubmissionAndForeignTicketAreRefusedWithoutSideEffects_SC1_exceptions() throws Exception {
        ResponseEntity<String> invalid = call(HttpMethod.POST, "/api/tickets", ELIF,
                Map.of("title", "", "description", "d", "category", "HARDWARE", "priority", "LOW"));
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());

        String canId = read(call(HttpMethod.POST, "/api/tickets", CAN, ticket("Printer offline", "LOW")))
                .get("id").asText();
        ResponseEntity<String> foreign = call(HttpMethod.GET, "/api/tickets/" + canId, ELIF, null);
        assertEquals(HttpStatus.FORBIDDEN, foreign.getStatusCode());
        assertFalse(foreign.getBody().contains("Printer offline"), "no ticket data may be disclosed");

        assertEquals(0, read(call(HttpMethod.GET, "/api/tickets", ELIF, null)).size());
        assertEquals(1, read(call(HttpMethod.GET, "/api/tickets", SELIN, null)).size());
    }

    @Test
    void AT03_supervisorAssignsTicketAfterRequesterAttemptIsRejected_SC2() throws Exception {
        String id = read(call(HttpMethod.POST, "/api/tickets", ELIF, ticket("Laptop will not boot", "CRITICAL")))
                .get("id").asText();

        assertEquals(HttpStatus.FORBIDDEN,
                call(HttpMethod.POST, "/api/tickets/" + id + "/assignment", ELIF, Map.of("technicianId", MERT))
                        .getStatusCode());

        ResponseEntity<String> assigned = call(HttpMethod.POST, "/api/tickets/" + id + "/assignment", SELIN,
                Map.of("technicianId", MERT));
        assertEquals(HttpStatus.OK, assigned.getStatusCode());

        JsonNode asTechnician = read(call(HttpMethod.GET, "/api/tickets", MERT, null));
        assertEquals(1, asTechnician.size());
        assertEquals("ASSIGNED", asTechnician.get(0).get("status").asText());
        JsonNode asRequester = read(call(HttpMethod.GET, "/api/tickets/" + id, ELIF, null));
        assertEquals("Mert Yildiz", asRequester.get("assignedTechnician").get("fullName").asText());
        assertEquals(2, asRequester.get("auditTrail").size());
    }
}
