# Final Report — IT Help Desk and Service Request Workflow

**DRAFT, 26 Dec 2026.** Items marked **[final]** are completed after the final release. Software Engineering 2026 Fall, Manisa Celal Bayar University.

Team: Gülsüm Ceylan, Furkan Üstüncan, Hatice Nur Filizoğlu, Rümeysa Keten. Method: Kanban.
Release tag and source revision used for assessment: **[final]**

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
- Rümeysa's computer was out of service at the week-3 checkpoint, so her code work moved to the final phase (KAN-47) **[final: result]**.

## 4. Requirement changes
| Change | Before | After | Status |
|---|---|---|---|
| CR-02 | Assigning a ticket counted as a response | Only starting work counts | Released in v0.4.0 |
| CR-01 | Overdue tickets were only marked | IT manager alerted; non-critical priority raised one level | PR #27 in review **[final]** |

The client session also fixed the minimum resolution note (15 characters), the reopen limit (72 hours, twice) and the right of a supervisor to close a ticket.

## 5. Testing
| Measure | Result |
|---|---|
| Automated tests on `main` (`470d076`) | 66, all passing **[final]** |
| Core line coverage | 95.6 % with the KAN-43 test; gate 80 % **[final]** |
| Documented TDD cycles | 13 on `main`, F6 in PR #27 **[final]** |
| Performance (NFR-01) | p95 1.5 ms submit, 11.5 ms list; limit 300 ms |
| Usability (NFR-02) | 3 of 3 completed the tasks, 4/5; task times not measured **[final]** |
| Client acceptance | **[final]** |

In the fault-injection exercise one of two faults passed all 66 tests although core coverage was above 95 %. A new test now covers the exact 72-hour limit (`quality/fault-injection.md`).

## 6. Delivery
Every release tag builds a jar and a Docker image after tests, browser journey and container check pass. Independent setup and rollback rehearsal: **[final]**.

## 7. Process learning
- **Review was the bottleneck.** On 14 December ten items waited in a column with a limit of two. After the team agreed to review before starting new work, 14 pull requests were approved and merged that evening.
- **A failing test must be pushed on its own.** The first failing tests had no CI run of their own, so the rule was changed.
- **Build once.** A Docker build failed because it downloaded the dependencies again (D-09). The image now uses the jar that was already tested.
- **Flow metrics for weeks 4–6:** **[final]**

## 8. Known limitations
- Tickets are lost on restart; the H2/JDBC adapter is tested but not used by the running application.
- Start, resolve, close and reopen have no buttons in the web page **[final]**.
- Dashboard counts are not limited to supervisors and do not include overdue tickets **[final]**.
- D-06 and D-07 are open **[final]**.
- There is no real login.

## 9. Use of AI
AI tools were used for analysis, drafting, code and tests. Purpose, adopted output and checks are listed in `ai-assistance-log.md`. Each member remains responsible for explaining their own work.

## 10. Evidence
Everything is linked from the evidence index, `docs/README.md`. User guidance is in the quick start of `README.md`.
