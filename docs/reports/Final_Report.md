# Final Report — IT Help Desk and Service Request Workflow

29 December 2026. Software Engineering 2026 Fall, Manisa Celal Bayar University.

Team: Gülsüm Ceylan, Furkan Üstüncan, Hatice Nur Filizoğlu, Rümeysa Keten. Method: Kanban.
Release used for assessment: tag **v1.0.0**; the source revision is the commit this tag points to.

## 1. Product and scope
University IT requests that arrive by e-mail, phone or in person get lost, and nobody can see who is responsible. The product gives every request a number, a responsible technician, a response deadline based on priority and a visible history.

The core covers ticket creation and tracking, classification, assignment, status changes, resolution and reopening, and dashboard counts. E-mail integration, automatic diagnosis, university login and attachments were left out. The client is simulated; the role-player was Doç. Dr. Barış Çukurbaşı.

## 2. Important decisions
| Decision | Reason | Consequence |
|---|---|---|
| Kanban | Four members with uneven availability; small independent items | Review became the visible bottleneck |
| Business rules in plain Java classes | Fast tests without a web server | Extra mapping code for the API and database |
| In-memory storage behind an interface | A working increment early | Data returns to the demo set after a restart |
| Simulated identity | No real passwords or personal data | Not suitable for production |
| Injected clock | Deadlines can be tested to the minute | Every time rule receives the time from outside |

## 3. Deviations from the plan
- Work started late. The shared repository was created on 7 December, and much of the first three weeks' evidence was completed on 14 December.
- PR #3, #4, #9 and #10 were merged by their author without review. Branch protection has required one approval and green tests since 14 December.
- Rümeysa's computer was out of service at the week-3 checkpoint, so her code work moved to the final phase. She then completed KAN-47 test-first (three TDD cycles, PR #32 and #33) and the independent setup attempt.
- Client feedback was planned weekly. After the session of 14 December no weekly session is recorded.
- Counts by status and priority were delivered in the API but not in the web page.

## 4. Requirement changes
| Change | Before | After | Status |
|---|---|---|---|
| CR-02 | Assigning a ticket counted as a response | Only starting work counts | Released in v0.4.0 |
| CR-01 | Overdue tickets were only marked | IT manager alerted; non-critical priority raised one level | Released in v0.5.0; the check runs every 5 minutes |

The client session also fixed the minimum resolution note (15 characters), the reopen limit (72 hours, twice) and the right of a supervisor to close a ticket.

## 5. Testing
| Measure | Result |
|---|---|
| Automated tests | 86, all passing |
| Core line coverage | 95.7 % (286 of 299 lines); gate 80 % |
| Documented TDD cycles | 20, from all four members |
| Performance (NFR-01) | p95 1.5 ms submit, 11.5 ms list; limit 300 ms |
| Usability (NFR-02) | 3 of 3 completed the tasks, 4/5; task times not measured |
| Client acceptance (29 Dec, simulated client) | Accepted; e-mail alert and counts in the web page deferred (`requirements/client/final-acceptance-session.md`) |

In the fault-injection exercise one of two faults passed all 66 tests although core coverage was above 95 %. A new test now covers the exact 72-hour limit (`quality/fault-injection.md`).

## 6. Delivery
Every release tag builds a jar and a Docker image after tests, browser journey and container check pass. 

Rümeysa, who did not write the guide, started the project on her own Windows computer, first from source and then from the released jar v0.4.0. She found one missing step, which was added to the guide. Furkan rolled back from v0.5.0 to v0.4.0 in about 3 minutes and confirmed the version and health check. Data are in memory, so no data had to be migrated.

## 7. Process learning
- **Review was the bottleneck.** On 14 December ten items waited in a column with a limit of two. After the team agreed to review before starting new work, 14 pull requests were approved and merged that evening.
- **A failing test must be pushed on its own.** The first failing tests had no CI run of their own, so the rule was changed.
- **Build once.** A Docker build failed because it downloaded the dependencies again (D-09). The image now uses the jar that was already tested.
- **Reviews became slow again when we worked at different times.** After 14 December the median time from opening to merging a pull request was almost two days, compared with about 4 h 30 min in review on 14 December. A fixed daily review slot would have helped more than a WIP limit alone.
- **A review question improved the product.** The client had asked for an automatic alert, but the first version of CR-01 needed a button press. The review of PR #27 found this before the release.
- **The board was not always accurate.** Four cards were moved to Done before their pull request was merged; `process/kanban-metrics.md` reports them.

## 8. Known limitations
- Tickets are lost on restart; the H2/JDBC adapter is tested but not used by the running application.
- Counts by status and priority are available only through the API, are not limited to supervisors and do not include overdue tickets.
- The escalation alert is written to the application log; no e-mail is sent.
- Not every invalid status transition has its own test.
- Usability task times were not measured (NFR-02).
- There is no real login.

## 9. Use of AI
AI tools were used for analysis, drafting, code and tests. Purpose, adopted output and checks are listed in `ai-assistance-log.md`. Each member remains responsible for explaining their own work.

## 10. Evidence
Everything is linked from the evidence index, `docs/README.md`. User guidance is in the quick start of `README.md`.
