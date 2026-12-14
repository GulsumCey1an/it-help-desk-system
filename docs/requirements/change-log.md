# Requirements Change Log

Baseline: SRS v1.0, 14 December 2026. Every change after the baseline is recorded here and in Jira. Only changes that have actually been requested are listed; nothing is pre-filled as approved or implemented.

| Request ID | Date | Requester | Reason | Affected requirements | Impact analysis | Decision | Implementation status |
|---|---|---|---|---|---|---|---|
| CH-00 | 2026-12-14 | Team (Gülsüm Ceylan) | Establish first baseline from document analysis and audited backlog | All | — | Baseline v1.0 approved by the team; client validation pending | n/a |
| CR-01 | 2026-12-14 | Course instructor (Topic 4 change challenge in the project guide) | Add a **priority-based escalation policy**: tickets that pass their response deadline are escalated | New SR-17 (escalation), changes SR-15 (overdue), SR-10 (deadline); UR-08; DT-3 (to be written); dashboard SR-14 | Domain: new escalation level/flag on `Ticket`; service: scheduled or on-read evaluation using controlled clock; tests: new boundary tests at deadline; UI: escalation marker; regression of `TicketCreationTest` SLA tests. Effort ≈ 1–2 days. Depends on answer to Q-1. | **Proposed** — awaiting simulated-client role-player approval (E-2) | Not started — Jira KAN-34 |
| CR-02 | — | To be raised by the client review (E-2) | The course requires a second change that alters an **already implemented rule**. Candidates identified for discussion: reopen limit/window (SR-12), response definition (SR-10/Q-1), assignment pre-conditions (SR-03). | TBD | TBD | Not yet requested | — |
