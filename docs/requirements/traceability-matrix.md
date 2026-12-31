# Requirements Traceability Matrix

Snapshot 31 Dec 2026, final release v1.0.1. Status: **V** verified by passing automated tests in CI · **P** partially · **–** not implemented.

| Req. | UR | Jira | Design | Code | Tests | TDD cycle | Status |
|---|---|---|---|---|---|---|---|
| SR-01 | UR-01 | KAN-5 | seq-submit, state | `Ticket` ctor, `TicketService.submit`, `TicketController.submit` | `TicketCreationTest`, `TicketSubmissionServiceTest`, IT01, AT01, UI journey | H1, G2 | V |
| SR-02 | UR-01 | KAN-5 | FS-1, seq-submit (alt) | `Ticket.validateCreationInputs/requireText` | `TicketCreationTest…SR02`, `TicketValidationBoundaryTest`, IT02, AT02, UI journey | H1, G2 | V |
| SR-03 | UR-04 | KAN-12, KAN-33 | FS-2, seq-assign | `Ticket.assignTo`, `TicketService.assign`, `POST /assignment` | `TicketAssignmentTest…SR03`, `TicketAssignmentPreconditionTest`, `TicketAssignmentServiceTest`, IT04, IT07, AT03, UI journey | H2, F1 | V |
| SR-04 | UR-04 | KAN-14 | FS-2, seq-assign (failure) | `Ticket.validateAssignment` | `TicketAssignmentTest…SR04`, IT04, IT06, AT03 | H2, G4 | V |
| SR-05 | UR-01 | KAN-5 | class | `TicketIdGenerator`, `TicketService.submit` | `TicketIdGeneratorTest`, `TicketSubmissionServiceTest`, IT01, AT01 | G1, G2 | V |
| SR-06 | UR-02 | KAN-6 | seq-submit | `TicketService.listVisibleTickets/getVisibleTicket`, `GET /api/tickets[/id]` | `TicketVisibilityServiceTest`, IT01, AT01 | G3 | V |
| SR-07 | UR-02 | KAN-6 | DT-2 | `Ticket.isVisibleTo` | `TicketVisibilityServiceTest`, IT03, AT02, UI journey | G3 | V |
| SR-08 | UR-05 | KAN-16, KAN-18 | state | `Ticket.startWork/resolve/reopen/close`, `POST /start`, `/resolve`, `/reopen`, `/close` | `TicketResolutionTest`, `TicketStatusApiIntegrationTest` (normal flow), `TicketTransitionMatrixTest` (all pairs), UI journey SC-3 | H3, H4, G5 | V |
| SR-09 | UR-05, UR-06 | KAN-19, KAN-47 | state | `Ticket.close/validateCreatorAction/validateAssignedTechnicianAction` | `TicketResolutionTest`, `TicketLifecycleClosureTest`, UI journey | H3, H4, R2, R3, G6 | V |
| SR-10 | UR-08 | KAN-9 | class (Priority) | `Priority`, `Ticket` ctor (`main`) | `TicketCreationTest…SR10`, `TicketSubmissionServiceTest` | H1 | V |
| SR-11 | UR-05 | KAN-16, KAN-21 | FS-3 | `Ticket.resolve`, `POST /resolve` | `TicketResolutionTest`, `TicketStatusApiIntegrationTest` | H3 | V |
| SR-12 | UR-06 | KAN-22, KAN-23, KAN-47 | DT-1, state | `Ticket.reopen`, `POST /reopen` | `TicketLifecycleClosureTest`, `TicketReopenBoundaryTest`, UI journey | H4, R1 | V |
| SR-13 | UR-03 | KAN-8, KAN-9, KAN-10 | – | `Ticket.reclassify`, `PUT /classification` | `TicketClassificationTest`, IT09, UI journey | F3 | V |
| SR-14 | UR-07 | KAN-24, KAN-25, KAN-26 | – | `TicketService.countTicketsByStatus/countTicketsByPriority/countOverdueTickets`, `GET /counts-by-status`, `/counts-by-priority`, `/counts-overdue`, web page | `TicketStatusCountApiTest`, `TicketPriorityCountApiTest`, `TicketDashboardApiTest` (IT14, IT15), UI journey | KAN-25, KAN-26 Red/Green commits, G7 | V |
| SR-15 | UR-08 | KAN-35, KAN-48 | SC-4 | `Ticket.isOverdue`, `overdue` in API/UI | `TicketSlaOverdueTest`, `TicketOverdueServiceTest`, IT08 | F2, F5 | V |
| SR-16 | UR-04, UR-05 | KAN-5, KAN-12, KAN-16 | class (AuditLog) | `AuditLog`, `Ticket` | `TicketCreationTest`, `TicketAssignmentTest`, `TicketResolutionTest`, `TicketReassignmentTest`, AT03 | H1, H2, H3, F4 | V |
| NFR-01 | UR-01 | KAN-39 | – | – | `PerformanceNfr01Test` | – | V |
| NFR-02 | UR-01, UR-02 | KAN-42, KAN-49 | – | `app.js` `submitTicket` | `quality/usability/2026-12-30-timed-usability-session.md`, UI journey (KAN-49) | – | P (not met on v1.0.0; met on v1.0.1 by the team's account, reported times) |
| NFR-03 | UR-02, UR-04 | KAN-14, KAN-31 | DT-2 | `ApiExceptionHandler`, `PermissionDeniedException` | IT03–IT05, IT13, IT14, AT02, AT03 | G4, R2 | V |
| NFR-04 | UR-01 | KAN-5 | – | `TicketIdGenerator` | `concurrentAllocation…NFR04` | G1 | V (unit level) |
| NFR-05 | – | KAN-37 | – | JaCoCo gate in `pom.xml`, CI summary | CI | – | V |
| NFR-06 | – | KAN-36 | architecture | Actuator health, Dockerfile HEALTHCHECK | `HealthEndpointTest`, CI container smoke test | – | V |
| NFR-07 | – | KAN-31 | – | `InMemoryUserDirectory`, `DemoDataLoader` | review | – | V |
| CR-01 / SR-17 | UR-08 | KAN-34 | DT-3 | `Ticket.escalateIfOverdue`, `TicketService.escalateOverdueTickets`, `POST /escalations`, `EscalationAlertJob` | `TicketEscalationTest`, `TicketEscalationServiceTest`, `TicketEscalationApiTest` (IT11, IT12) | F6, F6b | V |
| SR-18 (proposed) | UR-04 | KAN-13 | SC-2 | `Ticket.reassign`, `POST /reassignment` | `TicketReassignmentTest`, IT10 | F4 | V; requirement text pending team approval |

Acceptance tests ↔ scenarios: AT01 → SC-1 normal flow; AT02 → SC-1 exceptions 2a, 4a; AT03 → SC-2 (concurrency part: `TicketAssignmentPreconditionTest`, IT07). UI journey (`e2e/ui-journey.mjs`) → SC-1, SC-2 and SC-3 through the browser.
