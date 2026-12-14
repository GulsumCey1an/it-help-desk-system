# TDD Evidence — Red–Green–Refactor Cycles

Course rule: at least max(5, team size) = **5** representative cycles; every member at least one identifiable cycle. Status on 14 Dec 2026: **6 cycles documented, from 2 of 4 members** (Hatice 2, Gülsüm 4). Furkan and Rümeysa cycles are planned (§3).

Every revision below is preserved in Git. Red revisions that were never merged keep their branch. Failure/passing output was produced by GitHub Actions (`ubuntu-latest`, Temurin 21, `mvn clean test` / `mvn clean verify`) for the **exact** commit; extracts are saved in `docs/tdd/evidence/` and the run URL is the primary evidence.

## 1. Cycles

| # | Owner | Jira | Req. | Test(s) | RED revision → CI run → failure | GREEN revision → CI run | REFACTOR revision → CI run |
|---|---|---|---|---|---|---|---|
| H1 | Hatice | KAN-5 | SR-01, SR-02, SR-10 | `TicketCreationTest` (2) | `bd1435e` → [49256262895](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49256262895) → compilation error: `cannot find symbol class User / Ticket` | `dfd2273` → [49261664700](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49261664700) ✔ 2 tests | `a2b64fc` extract input-validation helper, ignore `target/` → [49246930457](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49246930457) ✔ |
| H2 | Hatice | KAN-12, KAN-14 | SR-03, SR-04 | `TicketAssignmentTest` (2) | `757ecb5` → [49256262464](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49256262464) → compilation error: `cannot find symbol method assignTo(User,User,LocalDateTime)` | `4a88afa` → [49261664745](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49261664745) ✔ 4 tests | `f23817a` extract assignment validation helper → [49249491538](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49249491538) ✔ |
| G1 | Gülsüm | KAN-5 | SR-05, NFR-04 | `TicketIdGeneratorTest` (2) | `c169e89` → [49257508669](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49257508669) → `expected: <1000> but was: <0>`; `UnsupportedOperationException: Ticket ID generation not implemented` | `8c098f3` → [49259370288](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259370288) ✔ 6 tests | No refactoring needed: 3-line implementation with a single responsibility |
| G2 | Gülsüm | KAN-5 | SR-01, SR-02 (length limits), SR-05 | `TicketSubmissionServiceTest` (3), `TicketValidationBoundaryTest` (2) | `ce84cb9` → [49259470593](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259470593) → 3 failures, 2 errors, e.g. `Expected IllegalArgumentException to be thrown, but nothing was thrown` (title of 101 chars accepted) | `18ec548` → [49259629564](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259629564) ✔ 11 tests | `3dc6826` extract `requireText` for title/description → [49259743949](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259743949) ✔ 11 |
| G3 | Gülsüm | KAN-6 | SR-06, SR-07 (DT-2) | `TicketVisibilityServiceTest` (6) | `9c3a460` → [49259804589](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259804589) → 6 failing, e.g. `expected: <PermissionDeniedException> but was: <UnsupportedOperationException>` | `a8103a8` → [49259838610](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259838610) ✔ 17 tests | `1ef9183` move visibility rule into `Ticket.isVisibleTo` (exhaustive switch) → [49259963330](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49259963330) ✔ 17 |
| G4 | Gülsüm | KAN-14 (integration need of KAN-31) | SR-04, NFR-03, AC-14.1 | `TicketAssignmentTest.shouldRejectAssignment…_SR04` (changed expectation) | `583892c` → [49260117803](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49260117803) → `expected: <PermissionDeniedException> but was: <IllegalStateException>` | `9a8e1f1` → [49260169100](https://github.com/GulsumCey1an/it-help-desk-system/actions/runs/49260169100) ✔ 17 tests | No refactoring needed (one-line change) |

## 2. Why each Red failure demonstrates missing behaviour
- **H1, H2** — the failures are *compilation* failures: the tests reference a class (`Ticket`, `User`) or method (`assignTo`) that did not exist. They show that the behaviour was absent, but they are a weaker form of Red than an assertion failure because they do not show which expectation fails. Both Red commits were pushed together with later commits on 14 Dec, so no CI run existed for them; on 14 Dec 2026 (12:38 local) the unchanged revisions were pushed to `feature/KAN-5-tdd-red-evidence` and `feature/KAN-12-tdd-red-evidence` to obtain attributable output. The run date is therefore later than the commit date; the revision is identical.
- **G1–G3** — the Red commits contain the tests plus *API-only scaffolds* (methods throwing `UnsupportedOperationException`, `getId()` returning `null`) so that the tests compile and fail on behaviour: wrong/absent values, missing exceptions, 101-character titles accepted.
- **G4** — the test was changed to require a distinguishable permission error; the existing implementation threw `IllegalStateException`, which the API layer would have to map to 409 instead of 403. The failure shows that permission errors were not distinguishable from state conflicts.

No Red was produced by an environment problem: in every Red run the other test classes passed (see "Tests run" lines in the evidence files).

## 3. Planned cycles (final phase) — to make every member's contribution identifiable
| Planned | Owner | Jira | Requirement | First failing test to write |
|---|---|---|---|---|
| F1 | Furkan | KAN-33 (D-02) | SR-03 pre-condition | Assigning an ASSIGNED / IN_PROGRESS / RESOLVED ticket is rejected, assignee unchanged |
| F2 | Furkan | KAN-35 | SR-13, SR-15 | Overdue at deadline +1 min, not at deadline (controlled clock) |
| R1 | Rümeysa | KAN-18 | SR-08 | Every non-listed transition pair rejected, status unchanged |
| R2 | Rümeysa | KAN-21 / KAN-23 | SR-11, SR-12 (DT-1) | Note of 9 chars rejected / 10 accepted; reopen at 168 h ok, 168 h + 1 min rejected |
| HN3 | Hatice | KAN-25 / KAN-26 | SR-14 | Counts per status and priority |
| CR-01 | Furkan + Rümeysa | KAN-34 | SR-17 (after approval) | Requirement change: revised tests first, regression of SLA tests |

Process rule adopted after H1/H2 (process improvement PI-2): **push the RED commit alone and wait for the failing CI run before committing GREEN.**
