# Design models

The two sequence diagrams have Mermaid sources (`*.mmd`), rendered with `mmdc -i X.mmd -o X.png`. The use case, class, state and architecture diagrams were redrawn for v1.0.1 on 31 Dec 2026; their editable sources are the `*.svg` files. The earlier versions are in the Git history.

| Model | Relation to requirements | Consistency with code |
|---|---|---|
| `uml/use-case.png` | UR-01…UR-08, actors = stakeholders STK-1…STK-3 | All use cases are implemented (29 Dec 2026). |
| `uml/class-diagram.png` | SR-01…SR-18 | Redrawn from the code of v1.0.1 (31 Dec 2026). Multiplicities: one creator, 0..1 technician, ≥1 audit entry per ticket. |
| `uml/seq-submit-ticket.png` | SR-01, SR-02, SR-05, SR-06 — includes the validation-failure alternative | Matches `TicketController.submit` → `TicketService.submit`. |
| `uml/seq-assign-ticket.png` | SR-03, SR-04, NFR-03 — includes not-found and permission-failure paths | Matches; the rejection of a second assignment (D-02, KAN-33) is implemented. |
| `uml/state-ticket.png` | SR-08, SR-09, SR-11, SR-12 | Matches the code of v1.0.1: resolution note of at least 15 characters, reopening within 72 h, reassignment. KAN-47 added closing by a supervisor and removed the side effect of a rejected third reopen (D-07). |
| `uml/architecture.png` | SRS §7 decisions 1–4 | Matches packages and toolchain of v1.0.1, incl. the database profile and the escalation job. |

Design evolution: before 14 Dec the model had no identifier on `Ticket` and no service/repository layer; adding SR-05 and the web interface introduced `TicketIdGenerator`, `TicketService`, the `TicketRepository` port and `PermissionDeniedException` (to distinguish 403 from 409).
