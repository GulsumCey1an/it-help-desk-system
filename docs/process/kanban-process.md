# Kanban Process Definition

Version 1.0 — proposed 14 Dec 2026 by Gülsüm Ceylan; **accepted by the whole team at the meeting of 14 Dec 2026, ≈16:30** (`meetings/2026-12-14-team-meeting.md`). Changes are recorded in §9.

## 1. Why Kanban
Four members with uneven availability and a fixed six-week window. Work arrives as small, independent rule-rich items (validation, assignment, transitions, SLA). Kanban lets us pull work continuously, limit parallel work and expose waiting (especially review) without artificial Sprint ceremonies. XP practices (TDD, CI, pairing for difficult rules) are used inside the Kanban flow.

## 2. Work items
| Type (Jira) | Represents | Size guideline |
|---|---|---|
| Epic | One product capability (C1–C7) or the process/evidence stream (KAN-29) | not pulled directly |
| Story / Task | One independently reviewable change that satisfies acceptance criteria — normally one PR, ≤ 2 working days | split if larger |
| Task with label `defect` | A defect with symptom, cause and regression test | as task |
| Task with label `change-request` | An approved requirement change (CR-n) | as task |

Each pulled item references requirement IDs (SR/UR/NFR) and has acceptance criteria.

## 3. Workflow and column policies
Board: *KAN board* (Jira). Columns map to statuses: Backlog → Ready (`Hazır`) → In Progress (`Devam Ediyor`) → Review (`İNCELEME`) → Done (`Tamam`). The workflow **begins** when an item is accepted into Ready and **ends** when it reaches Done.

| Column | Entry policy (to enter) | Exit policy (to leave) | WIP limit |
|---|---|---|---|
| Backlog | Any idea, requirement, defect or change request; ordered by priority | Meets Ready entry policy | — |
| Ready | Acceptance criteria written; requirement IDs linked; dependencies known and not blocking; size ≤ 2 days; owner proposed | A member pulls it and has capacity | **5** |
| In Progress | Pulled by its assignee; feature branch `feature/KAN-n-…` (or `docs/…`) created; TDD starts here for rule items | Implementation + tests complete, CI green on branch, PR opened with Jira key and requirement IDs | **2** |
| Review | Open PR; CI green; author is not the reviewer | ≥1 approving review by another member that comments on behaviour, requirements, tests or maintainability; review findings resolved | **2** |
| Done | Definition of Done met (§5) | — | — |

**WIP breach inspection.** A column above its limit is discussed at the next stand-up/meeting: no new item is pulled into In Progress while Review is at its limit; members first review. Breaches and actions are logged in `process-improvement-log.md`.

## 4. Blocked work
An item that cannot progress keeps its column and counts against WIP. The owner adds a Jira comment starting with `BLOCKED:` naming the cause, what is needed, and from whom, and flags the item. Blocked items are the first topic of the next coordination check (Gülsüm/Furkan). If blocked > 2 days, the item is split or returned to Ready with the reason recorded.

## 5. Definition of Done (v1.0)
An item is Done only when **all** hold:
1. Acceptance criteria are met and demonstrable.
2. Rule-bearing code was developed test-first; relevant unit/integration/acceptance tests pass.
3. The change was reviewed in a PR by a member other than the author.
4. CI is green on the merge commit to `main`.
5. Requirements/traceability/docs affected by the change are updated.
6. No unresolved critical defect prevents the intended use.

*Code complete* (merged to `main`) is distinguished from *release ready* (packaged, deployed to test environment, smoke-tested) — release readiness is tracked by the release checklist in the final phase.

## 6. Prioritisation policy
Order in Backlog/Ready: (1) defects that break an implemented rule or the `main` build; (2) items on the critical path of the next checkpoint (end-to-end workflow before additional features); (3) Must requirements before Should; (4) items unblocking other members; (5) oldest first. Class of service: *Expedite* only for a broken `main` (may exceed WIP by 1, must be logged).

## 7. Flow metrics — definitions
| Metric | Definition | Source |
|---|---|---|
| Work in progress (WIP) | Number of items in In Progress + Review at a point in time | Jira board / changelog |
| Throughput | Items that first reached Done per calendar week (Mon–Sun) | Jira changelog |
| Cycle time | **Start:** timestamp of the item's *first* transition into In Progress. **End:** timestamp of its *first* transition into Done. Reopened items keep the original start; a later return to Done is reported separately. | Jira changelog |
| Work item age | Now − first transition into In Progress, for items not yet Done | Jira changelog |
| Lead time (supporting) | Done − created | Jira |

Metrics are recomputed from the Jira changelog for each checkpoint; see `kanban-metrics.md`.

## 8. Cadences
Coordination check (Gülsüm, Furkan) on working days; team meeting twice weekly (board walk right-to-left: Review → In Progress → Ready); improvement discussion at each checkpoint with entries in `process-improvement-log.md`.

## 9. Policy change history
| Version | Date | Change | Reason |
|---|---|---|---|
| draft | 2026-12-07 | `docs/project-baseline.md` proposed Ready 4 / In Progress 3 / Review 2 | Initial proposal (PR #1) |
| 1.0 | 2026-12-14 | Adopted limits actually configured on the KAN board (Ready 5 / In Progress 2 / Review 2); added explicit entry/exit policies, blocked-work rule, DoD v1.0 | Audit found the draft and board diverged; Review column had never been used (see metrics) |
| 1.0 accepted | 2026-12-14 | Team accepted DoD, WIP/Review pull rule and peer-review rule | Meeting of 14 Dec |
