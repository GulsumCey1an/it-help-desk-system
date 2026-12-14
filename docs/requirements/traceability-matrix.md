# Requirements Traceability Matrix

Snapshot 14 Dec 2026. Code/test references are to branch `feature/KAN-31-web-integration` (stacked on KAN-5 and KAN-6 branches) unless marked `main`. Status: **V** verified by passing automated tests in CI · **P** partially · **–** not implemented.

| Req. | UR | Jira | Design | Code | Tests | TDD cycle | Status |
|---|---|---|---|---|---|---|---|
| SR-01 | UR-01 | KAN-5 | seq-submit, state | `Ticket` ctor, `TicketService.submit`, `TicketController.submit` | `TicketCreationTest`, `TicketSubmissionServiceTest`, IT01, AT01, UI journey | H1, G2 | V |
| SR-02 | UR-01 | KAN-5 | FS-1, seq-submit (alt) | `Ticket.validateCreationInputs/requireText` | `TicketCreationTest…SR02`, `TicketValidationBoundaryTest`, IT02, AT02, UI journey | H1, G2 | V |
| SR-03 | UR-04 | KAN-12 | FS-2, seq-assign | `Ticket.assignTo` (`main`), `TicketService.assign`, `POST /assignment` | `TicketAssignmentTest…SR03`, `TicketAssignmentServiceTest`, IT04, AT03, UI journey | H2, F1 | V on branch (PR #11) |
| SR-04 | UR-04 | KAN-14 | FS-2, seq-assign (failure) | `Ticket.validateAssignment` | `TicketAssignmentTest…SR04`, IT04, IT06, AT03 | H2, G4 | V |
| SR-05 | UR-01 | KAN-5 | class | `TicketIdGenerator`, `TicketService.submit` | `TicketIdGeneratorTest`, `TicketSubmissionServiceTest`, IT01, AT01 | G1, G2 | V |
| SR-06 | UR-02 | KAN-6 | seq-submit | `TicketService.listVisibleTickets/getVisibleTicket`, `GET /api/tickets[/id]` | `TicketVisibilityServiceTest`, IT01, AT01 | G3 | V |
| SR-07 | UR-02 | KAN-6 | DT-2 | `Ticket.isVisibleTo` | `TicketVisibilityServiceTest`, IT03, AT02, UI journey | G3 | V |
| SR-08 | UR-05 | KAN-16, KAN-18 | state | – | – | planned R1 | – |
| SR-09 | UR-05, UR-06 | KAN-19 | state | – | – | planned | – |
| SR-10 | UR-08 | KAN-9 | class (Priority) | `Priority`, `Ticket` ctor (`main`) | `TicketCreationTest…SR10`, `TicketSubmissionServiceTest` | H1 | V |
| SR-11 | UR-05 | KAN-21 | FS-3 | – (fields exist, no behaviour) | – | planned R2 | – |
| SR-12 | UR-06 | KAN-22, KAN-23 | DT-1, state | – | – | planned R2 | – |
| SR-13 | UR-03 | KAN-8, KAN-9, KAN-10 | – | `Ticket.reclassify`, `PUT /classification` | `TicketClassificationTest`, IT09, UI journey | F3 | V on branch (PR #13) |
| SR-14 | UR-07 | KAN-25, KAN-26 | – | – | – | planned HN3 | – |
| SR-15 | UR-08 | KAN-35 | SC-4 | `Ticket.isOverdue`, `overdue` in API/UI | `TicketSlaOverdueTest`, `TicketOverdueServiceTest`, IT08 | F2 | V on branch (PR #12) |
| SR-16 | UR-04, UR-05 | KAN-5, KAN-12 | class (AuditLog) | `AuditLog`, `Ticket` | `TicketCreationTest`, `TicketAssignmentTest`, AT03 | H1, H2 | P (create/assign only) |
| NFR-01 | UR-01 | KAN-39 | – | – | – | – | – |
| NFR-02 | UR-01, UR-02 | KAN-42 | – | – | – | – | – |
| NFR-03 | UR-02, UR-04 | KAN-14, KAN-31 | DT-2 | `ApiExceptionHandler`, `PermissionDeniedException` | IT03–IT05, AT02, AT03 | G4 | P |
| NFR-04 | UR-01 | KAN-5 | – | `TicketIdGenerator` | `concurrentAllocation…NFR04` | G1 | V (unit level) |
| NFR-05 | – | KAN-37 | – | JaCoCo in `pom.xml`, CI summary | CI | – | P (measured; gate planned) |
| NFR-06 | – | KAN-36 | architecture | Actuator health, Dockerfile HEALTHCHECK | `HealthEndpointTest`, CI container smoke test | – | V on branch (PR #14) |
| NFR-07 | – | KAN-31 | – | `InMemoryUserDirectory`, `DemoDataLoader` | review | – | V |
| CR-01 / SR-17 | UR-08 | KAN-34 | – | – | – | – | Proposed |
| SR-18 (proposed) | UR-04 | KAN-13 | SC-2 | `Ticket.reassign`, `POST /reassignment` | `TicketReassignmentTest`, IT10 | F4 | V on branch (PR #16); requirement text pending team approval |

Acceptance tests ↔ scenarios: AT01 → SC-1 normal flow; AT02 → SC-1 exceptions 2a, 4a; AT03 → SC-2 (without the concurrency part, blocked by D-02). UI journey (`e2e/ui-journey.mjs`) → SC-1 + SC-2 through the browser.
