# Course Specification Compliance Matrix

Assessed 31 Dec 2026 against *Software Engineering Semester Project 2026 Fall*. **Verified** = evidence exists and was checked; **Partial** = some evidence, gaps named; **Missing** = no evidence yet; **N/A** = does not apply to a Kanban team. "Week" = checkpoint the item belongs to.

## §1 Team formation and method
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 1.1 | Kanban team of 3–5 | 1 | Verified | 4 members, Jira accounts for all four |
| 1.2 | Method chosen and justified | 1 | Verified | `process/kanban-process.md` §1 |
| 1.3 | Defined workflow start/end, work-item definition, entry/exit policies | 1 | Verified | `kanban-process.md` §2–3 (v1.0, accepted by the team 14 Dec) |
| 1.4 | Explicit WIP limits, breach inspection | 1 | Verified | Limits 5/2/2; Review breach (10 > 2) inspected at the 14 Dec meeting with a pull rule |
| 1.5 | Blocked-work handling | 1 | Verified | `kanban-process.md` §4 |
| 1.6 | TDD during development, not a separate phase | 2 | Verified | Red/Green/Refactor revisions on feature branches (`tdd/tdd-evidence.md`) |
| 1.7 | Track WIP, throughput, cycle time, age; define cycle-time start/end | 3 | Verified | `process/kanban-metrics.md`, recomputed for the final phase (§5) |
| 1.8 | At least one observed bottleneck + action | 3 | Verified | B-1 review bypass, B-2 review queue → pull rule, reviews, branch protection; Review 10 → 4 |
| 1.9 | Regular improvement discussions | 3–6 | Verified | Team meeting 14 Dec (`process/meetings/`), improvement log PI-1…PI-8 |
| 1.10 | Sprint/velocity artefacts | — | N/A | Kanban team; none created |

## §2 Client, stakeholders, scope
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 2.1 | Client identified (simulated allowed, role/goals/context) | 1 | Verified | SRS §1.4 |
| 2.2 | Independent requirement review by instructor / other team / role-player | 2 | Verified | Doç. Dr. Barış Çukurbaşı as role-player, 14 Dec (`requirements/client/`) |
| 2.3 | ≥3 stakeholder roles incl. operator and affected non-user; goals, conflicts, authority, contact | 1 | Verified | SRS §2.1 (7 roles) |
| 2.4 | Weekly client feedback with dates, participants, decisions; unanswered questions logged | 1–6 | Partial | Client sessions 14 Dec and 29 Dec and written acceptance of version 1.0.1 on 31 Dec recorded; no weekly session is recorded; final acceptance: `requirements/client/final-acceptance-session.md` |
| 2.5 | Problem, outcome, boundary, interfaces, out-of-scope | 1 | Verified | SRS §1.3, §7 |
| 2.6 | Feasibility (technology, team, data, infrastructure, time, external access) | 3 | Verified | Feasibility section in the week-3 report; architecture decisions and risks |
| 2.7 | 4–6 core capabilities, MVP, 2–3 deferrable features | 1 | Verified | SRS §1.3, §2.5 |
| 2.8 | Risk register with owner, likelihood, impact, mitigation; reviewed each checkpoint | 1 | Verified | `requirements/risk-register.md` (first review 14 Dec) |

## §3 Requirements engineering
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 3.1 | ≥2 elicitation techniques, one with direct stakeholder interaction | 1 | Verified | Document analysis, structured interview (14 Dec), prototype evaluation with 3 users (14 Dec) |
| 3.2 | Questions/focus, findings, assumptions, candidates recorded | 1 | Verified | `elicitation.md` |
| 3.3 | Conflicts, dependencies, priorities; one ambiguity resolved | 1 | Verified | SRS §8 (Q-1 ambiguity, Q-2 conflict) |
| 3.4 | Two classification dimensions; domain-derived and organizational requirements | 2 | Verified | SRS §3–4 (UR/SR, F/NF, OR-01…04, NFR-07 domain-derived) |
| 3.5 | ≥6 UR, ≥12 SR, ≥4 measurable NFR | 2 | Verified | 8 UR, 18 SR, 7 NFR |
| 3.6 | Per requirement: ID, statement, classification, source, rationale, priority, dependencies, status, version, verification | 2 | Verified | SRS tables |
| 3.7 | ≥2 form-based specifications, ≥1 decision table | 2 | Verified | FS-1…FS-3; DT-1, DT-2, DT-3 |
| 3.8 | NFR with measure, threshold, conditions; checks demonstrated | 3 | Verified (NFR-02 partial) | NFR-01, 03, 04, 05, 06, 07 measured; NFR-02 timed on 30 Dec and not met on v1.0.0 (1 of 3); cause D-12 fixed in v1.0.1; repeated on 31 Dec, met by the team's account (3 of 3, reported times without a log) |
| 3.9 | ≥3 detailed scenarios | 2 | Verified | SC-1…SC-4 |
| 3.10 | Acceptance criteria for every implemented item | 2 | Verified | SRS §5.7 + Jira |
| 3.11 | Validation with client/role-player; issues and decisions recorded | 2 | Verified | V-1 internal, V-2 role-player (validation-log.md) |
| 3.12 | Change log from first baseline | 3 | Verified | `change-log.md` |
| 3.13 | ≥2 meaningful changes, one affecting implemented rule | 4–6 | Verified | CR-02 (PR #18, changes an implemented rule) and CR-01 (PR #27), both test-first and released |

## §4 Requirements document and UML
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 4.1 | SRS with intro, scope, stakeholders, glossary, UR, SR, interfaces, models, NFR, assumptions, change history | 2 | Verified | `requirements/srs.md` |
| 4.2 | Use case, class, 2 sequence (one failure path), 1 state diagram | 2 | Verified | `design/uml/` |
| 4.3 | Architecture with responsibilities, interfaces, ≥2 justified decisions | 3 | Verified | SRS §7, `architecture.png` |
| 4.4 | Diagrams consistent with code and rules; evolution explained | 3 | Verified | `design/README.md` |

## §5 Toolchain
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 5.1 | Shared PM tool with history | 1 | Verified | Jira KAN |
| 5.2 | Shared documentation | 1 | Verified | Versioned `docs/` in repository |
| 5.3 | Java + Maven + JUnit | 1 | Verified | `backend/pom.xml` (Java 21, JUnit 5) |
| 5.4 | CI pipeline as code | 1 | Verified | `.github/workflows/ci.yml` |
| 5.5 | Docker for server application | 4 | Verified | Dockerfile, Compose, CI container smoke test; image v0.4.0 pushed to GHCR |
| 5.6 | UI automation where relevant | 3 | Verified | `e2e/ui-journey.mjs` runs in CI |
| 5.7 | Integration diagram/table of tools | 3 | Verified | `architecture.png` toolchain part |

## §6 Git collaboration
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 6.1 | Instructor read access to repo, board, docs, CI | 1 | Verified (Jira: invitation by site admin 14 Dec) | Repository, docs and CI public; instructor invited to Jira by Hatice (site admin) |
| 6.2 | Short-lived branches, PRs, task IDs in branches/commits | 1 | Verified | `feature/KAN-n-…` branches, commit prefixes |
| 6.3 | Main protected: checks + review | 2 | Verified | Enabled 14 Dec by the owner: PR + 1 approval + `test-and-coverage` |
| 6.4 | Every feature/bug PR reviewed by another member | 2 | Verified (with documented exceptions) | Since 14 Dec every PR was approved by another member before merge; #1, #3, #4, #9, #10 (all 14 Dec) were merged without review and are reported as violations; two documentation commits in #36 were written by its reviewer |
| 6.5 | No credentials / personal data | 1 | Verified | Synthetic data only; no secrets in repo |
| 6.6 | Release tags tied to work and CI | 6 | Verified | v0.4.0 (run 49326884625), v0.5.0 (run 52289660962), v1.0.0 (run 52609658049); v1.0.1 (run 52983449390), final |
| 6.7 | Every student: requirements, tests, implementation, review | 6 | Verified | All four members, see `process/contribution-records.md` |

## §7 TDD and testing
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 7.1 | Core rules developed test-first | 2 | Verified | `tdd/tdd-evidence.md` |
| 7.2 | ≥5 documented cycles; every student ≥1 | 6 | Verified | 22 cycles from all four members |
| 7.3 | Each cycle: ID, test, Red rev + failure, Green rev + pass, Refactor | 2 | Verified | `tdd/tdd-evidence.md` with CI links |
| 7.4 | Red revisions preserved | 2 | Verified | Retained branches `feature/*-tdd-red-evidence` |
| 7.5 | Valid, invalid, boundary, authorization, state transitions covered | 3 | Verified | `TicketTransitionMatrixTest` covers all 30 status/operation pairs; 403 checks through the API (IT13); D-06 and D-07 fixed test-first (KAN-47) |
| 7.6 | ≥3 integration tests | 3 | Verified | IT01–IT17, health, counts, persistence, NFR-01 |
| 7.7 | ≥3 acceptance scenarios | 3 | Verified | AT01–AT03 + UI journey |
| 7.8 | Coverage of core reported, scope stated, ≥80 % | 3 | Verified | 96.8 % lines core (domain + service, 300/310), gate enforced |
| 7.9 | Controlled fault injection | 5 | Verified | `quality/fault-injection.md` (KAN-43): one fault detected, one missed and covered by a new boundary test |
| 7.10 | Requirement change through tests + regression | 4 | Verified | CR-02 (PR #18), CR-01 (PR #27), full regression each time |

## §8 CI, delivery, operation
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 8.1 | Automated build + tests on shared changes, readable results | 1 | Verified | Runs on push/PR; reports uploaded; summary in log |
| 8.2 | Failed checks stop packaging | 3 | Verified | `mvn verify` order + upload only on success |
| 8.3 | Versioned artefact / container, deployed to test env | 4 | Verified | v0.4.0 and v0.5.0: jar release and GHCR image; container smoke-tested in CI |
| 8.4 | Genuine failed pipeline explained and fixed | 4 | Verified | D-08 run 49279024642, D-09 run 49280620889 — diagnosed and fixed; controlled gate exercise labelled |
| 8.5 | Independent setup, health check, rollback, data compatibility | 5 | Verified | Independent setup (Rümeysa, 26–27 Dec) and rollback v0.5.0 → v0.4.0 (Furkan, 28 Dec): `release/setup-and-rollback-guide.md` §5 |

## §9 Defect learning and process metrics
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 9.1 | Defect log with symptom, discovery, cause, severity, action, regression | 3 | Verified | `quality/defect-log.md` (D-01…D-12) |
| 9.2 | ≥3 significant defects / exercises analysed; ≥1 lesson changes test/policy/pipeline | 6 | Verified | D-01…D-12 analysed; lessons changed policy (PI-2), pipeline (PI-5, D-10) and process (PI-7) |
| 9.3 | ≥2 process improvements with before/after evidence | 6 | Verified | PI-2, PI-4, PI-5, PI-6, PI-7, PI-8 with before/after |

## §10–11 Checkpoints, DoD, demonstration
| # | Requirement | Wk | Status | Evidence / gap |
|---|---|---|---|---|
| 10.1 | Week-1 evidence (team, method, client, MVP, stack, risks, tools, CI) | 1 | Verified (late) | Created 4–7 Dec, completed 14 Dec |
| 10.2 | Week-2 evidence (usable workflow, stakeholder review, SRS, models, peer review, R-G-R, build) | 2 | Verified (late) | Completed 14 Dec: stakeholder review, peer reviews, merges |
| 10.3 | Week-3 integrated progress report | 3 | Verified | Week 3 report DOCX/PDF |
| 10.4 | DoD agreed and recorded | 1 | Verified | Accepted by all four members, 14 Dec |
| 10.5 | Unfinished work not moved to Done | — | Verified (with exceptions) | Four cards were moved to Done before their merge in weeks 4–6; listed in `process/kanban-metrics.md` §5 |
| 10.6 | Evidence index | 3/6 | Verified | `docs/README.md` |

## §14 Responsible AI
| 14.1 | AI use recorded with purpose, outputs, verification | all | Verified | `ai-assistance-log.md` |
