# Requirements Traceability Matrix

Snapshot 26 Dec 2026. Code and test references are to `main` at `470d076` unless a pull request is named. Status: **V** verified by passing automated tests in CI · **P** partially · **–** not implemented.

| Req. | UR | Jira | Design | Code | Tests | TDD cycle | Status |
|---|---|---|---|---|---|---|---|
| SR-01 | UR-01 | KAN-5 | seq-submit, state | `Ticket` ctor, `TicketService.submit`, `TicketController.submit` | `TicketCreationTest`, `TicketSubmissionServiceTest`, IT01, AT01, UI journey | H1, G2 | V |
| SR-02 | UR-01 | KAN-5 | FS-1, seq-submit (alt) | `Ticket.validateCreationInputs/requireText` | `TicketCreationTest…SR02`, `TicketValidationBoundaryTest`, IT02, AT02, UI journey | H1, G2 | V |
| SR-03 | UR-04 | KAN-12, KAN-33 | FS-2, seq-assign | `Ticket.assignTo`, `TicketService.assign`, `POST /assignment` | `TicketAssignmentTest…SR03`, `TicketAssignmentPreconditionTest`, `TicketAssignmentServiceTest`, IT04, IT07, AT03, UI journey | H2, F1 | V |
| SR-04 | UR-04 | KAN-14 | FS-2, seq-assign (failure) | `Ticket.validateAssignment` | `TicketAssignmentTest…SR04`, IT04, IT06, AT03 | H2, G4 | V |
| SR-05 | UR-01 | KAN-5 | class | `TicketIdGenerator`, `TicketService.submit` | `TicketIdGeneratorTest`, `TicketSubmissionServiceTest`, IT01, AT01 | G1, G2 | V |
| SR-06 | UR-02 | KAN-6 | seq-submit | `TicketService.listVisibleTickets/getVisibleTicket`, `GET /api/tickets[/id]` | `TicketVisibilityServiceTest`, IT01, AT01 | G3 | V |
| SR-07 | UR-02 | KAN-6 | DT-2 | `Ticket.isVisibleTo` | `TicketVisibilityServiceTest`, IT03, AT02, UI journey | G3 | V |
| SR-08 | UR-05 | KAN-16, KAN-18 | state | `Ticket.startWork/resolve/reopen/close`, `POST /start`, `/resolve`, `/reopen`, `/close` | `TicketResolutionTest`, `TicketStatusApiIntegrationTest` (normal flow only), UI journey SC-3 | H3, H4 | P (not every invalid transition tested) |
| SR-09 | UR-05, UR-06 | KAN-19, KAN-47 | state | `Ticket.validateCreatorAction/validateAssignedTechnicianAction` | `TicketResolutionTest`, `TicketLifecycleClosureTest` | H3, H4 | P (D-06 open; supervisor close not implemented) |
| SR-10 | UR-08 | KAN-9 | class (Priority) | `Priority`, `Ticket` ctor (`main`) | `TicketCreationTest…SR10`, `TicketSubmissionServiceTest` | H1 | V |
| SR-11 | UR-05 | KAN-16, KAN-21 | FS-3 | `Ticket.resolve`, `POST /resolve` | `TicketResolutionTest`, `TicketStatusApiIntegrationTest` | H3 | V |
| SR-12 | UR-06 | KAN-22, KAN-23, KAN-47 | DT-1, state | `Ticket.reopen`, `POST /reopen` | `TicketLifecycleClosureTest` | H4 | P (D-07 open: rejected third reopen closes the ticket) |
| SR-13 | UR-03 | KAN-8, KAN-9, KAN-10 | – | `Ticket.reclassify`, `PUT /classification` | `TicketClassificationTest`, IT09, UI journey | F3 | V |
| SR-14 | UR-07 | KAN-25, KAN-26 | – | `TicketService.countTicketsByStatus/countTicketsByPriority`, `GET /counts-by-status`, `/counts-by-priority` | `TicketStatusCountApiTest`, `TicketPriorityCountApiTest` | KAN-25, KAN-26 Red/Green commits | P (API only; not limited to supervisors) |
| SR-15 | UR-08 | KAN-35, KAN-48 | SC-4 | `Ticket.isOverdue`, `overdue` in API/UI | `TicketSlaOverdueTest`, `TicketOverdueServiceTest`, IT08 | F2, F5 | V |
| SR-16 | UR-04, UR-05 | KAN-5, KAN-12, KAN-16 | class (AuditLog) | `AuditLog`, `Ticket` | `TicketCreationTest`, `TicketAssignmentTest`, `TicketResolutionTest`, `TicketReassignmentTest`, AT03 | H1, H2, H3, F4 | V |
| NFR-01 | UR-01 | KAN-39 | – | – | `PerformanceNfr01Test` | – | V |
| NFR-02 | UR-01, UR-02 | KAN-42 | – | – | `quality/usability/2026-12-14-usability-evaluation.md` | – | P (task times not measured) |
| NFR-03 | UR-02, UR-04 | KAN-14, KAN-31 | DT-2 | `ApiExceptionHandler`, `PermissionDeniedException` | IT03–IT05, AT02, AT03 | G4 | P |
| NFR-04 | UR-01 | KAN-5 | – | `TicketIdGenerator` | `concurrentAllocation…NFR04` | G1 | V (unit level) |
| NFR-05 | – | KAN-37 | – | JaCoCo gate in `pom.xml`, CI summary | CI | – | V |
| NFR-06 | – | KAN-36 | architecture | Actuator health, Dockerfile HEALTHCHECK | `HealthEndpointTest`, CI container smoke test | – | V |
| NFR-07 | – | KAN-31 | – | `InMemoryUserDirectory`, `DemoDataLoader` | review | – | V |
| CR-01 / SR-17 | UR-08 | KAN-34 | DT-3 | `Ticket.escalateIfOverdue`, `TicketService.escalateOverdueTickets`, `POST /escalations` (PR #27) | `TicketEscalationTest`, `TicketEscalationServiceTest`, `TicketEscalationApiTest` (IT11, IT12) | F6 | V on branch (PR #27, in review) |
| SR-18 (proposed) | UR-04 | KAN-13 | SC-2 | `Ticket.reassign`, `POST /reassignment` | `TicketReassignmentTest`, IT10 | F4 | V; requirement text pending team approval |

Acceptance tests ↔ scenarios: AT01 → SC-1 normal flow; AT02 → SC-1 exceptions 2a, 4a; AT03 → SC-2 (concurrency part: `TicketAssignmentPreconditionTest`, IT07). UI journey (`e2e/ui-journey.mjs`) → SC-1 + SC-2 through the browser.
