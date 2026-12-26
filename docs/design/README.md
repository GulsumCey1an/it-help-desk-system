# Design models

Sources (`*.mmd` Mermaid, `use-case.dot` Graphviz) are the editable originals; PNGs are rendered with `mmdc -i X.mmd -o X.png` and `dot -Tpng use-case.dot -o use-case.png`.

| Model | Relation to requirements | Consistency with code (14 Dec 2026) |
|---|---|---|
| `uml/use-case.png` | UR-01…UR-08, actors = stakeholders STK-1…STK-3 | Implemented: submit, track, assign, view assigned. Others planned. |
| `uml/class-diagram.png` | SR-01…SR-07, SR-10, SR-16 | Matches `com.helpdesk.domain`, `service`, `persistence` on the KAN-31 branch. Multiplicities: one creator, 0..1 technician, ≥1 audit entry per ticket. |
| `uml/seq-submit-ticket.png` | SR-01, SR-02, SR-05, SR-06 — includes the validation-failure alternative | Matches `TicketController.submit` → `TicketService.submit`. |
| `uml/seq-assign-ticket.png` | SR-03, SR-04, NFR-03 — includes not-found and permission-failure paths | Matches; the concurrency note depends on D-02 (KAN-33). |
| `uml/state-ticket.png` | SR-08, SR-09, SR-11, SR-12 | All transitions are implemented (26 Dec 2026). Two differences remain until KAN-47: a supervisor cannot close yet, and a rejected third reopen closes the ticket (D-07). |
| `uml/architecture.png` | SRS §7 decisions 1–4 | Matches packages and toolchain. |

Design evolution: before 14 Dec the model had no identifier on `Ticket` and no service/repository layer; adding SR-05 and the web interface introduced `TicketIdGenerator`, `TicketService`, the `TicketRepository` port and `PermissionDeniedException` (to distinguish 403 from 409).
