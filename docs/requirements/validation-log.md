# Requirements Validation Log

Checks applied: validity, consistency, completeness, realism, verifiability, comprehensibility, traceability.

## V-1 Internal team review of baseline v1.0 — 14 Dec 2026 (performed by Gülsüm Ceylan, AI-assisted)
This is an internal check, **not** the independent review required by the course. Issues found and decisions:

| # | Check | Issue | Decision / action |
|---|---|---|---|
| V1-1 | Consistency | KAN-5 was Done in Jira but AC4 (unique ID) not implemented | KAN-5 reopened; SR-05 added; defect D-01 |
| V1-2 | Consistency | SR-03 (assign only from OPEN/REOPENED) vs. code, which accepts any non-CLOSED state | Defect D-02 logged for the assignment owner |
| V1-3 | Verifiability | "Response deadline" undefined | A-03 / Q-1 recorded; SR-15 made explicitly dependent |
| V1-4 | Realism | Reopen limits not quantified; stakeholder conflict | A-05 / Q-2; DT-1 written so values are parameters |
| V1-5 | Verifiability | NFRs in backlog were qualitative | NFR-01…NFR-07 rewritten with measure, threshold and conditions |
| V1-6 | Completeness | No length limits on title/description | Added to SR-02 (100 / 2,000 chars) — pending client confirmation |
| V1-7 | Traceability | Test names used SR01…SR04/SR10 with no SRS | SRS numbering aligned to existing test tags |
| V1-8 | Comprehensibility | Glossary missing | Added SRS §1.5 |
| V1-9 | Consistency | `docs/project-baseline.md` (7 Dec) proposed WIP 4/3/2; Jira board configured 5/2/2 | Board values adopted in `kanban-process.md`; baseline note superseded |

## V-2 Independent review with simulated-client role-player — 14 Dec 2026
Role-player: Doç. Dr. Barış Çukurbaşı (Head of IT Unit role). Full record: `client/2026-12-14-role-player-review.md`. Issues: RC-1 (3 values), Q-1 interpretation, missing department data, missing overdue count on dashboard. Decisions recorded in the change log (CR-01 approved modified, CR-02 approved, RC-1 resolved).

## V-3 Test-case generation as validation
Writing tests for SR-05 surfaced the concurrency aspect (two simultaneous submissions), which was added to SR-05 and NFR-04.

## V-4 Final acceptance with the simulated client — 29 Dec 2026
Ten items accepted, two deferred, no change requested before delivery. Record: `client/final-acceptance-session.md`.
