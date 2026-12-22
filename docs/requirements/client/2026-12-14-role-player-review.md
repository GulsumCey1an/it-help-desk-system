# Independent Requirements Review and Client Interview (E-2, V-2)

| Item | Value |
|---|---|
| Date | 14 December 2026 (decisions recorded in the SRS, change log and Jira the same day) |
| Place | XR Lab, Manisa Celal Bayar University (Faculty of Engineering) |
| Role-player | **Doç. Dr. Barış Çukurbaşı**, acting as Head of the University IT Unit (Bilgi İşlem Birimi yöneticisi) — simulated client STK-3/STK-4. Not a team member. |
| Team participants | Gülsüm Ceylan (conducted the session); team as reported by Gülsüm |
| Technique | Structured interview (E-2) using the guide in `elicitation.md` §2, plus review of the working increment (prototype evaluation element) |
| Evidence | Photo `2026-12-14-role-player-session.png`; answers transcribed by Gülsüm immediately after the session (Turkish original summarised in English below) |

The organisation remains simulated; the role-player's answers are recorded as simulated-client decisions, not as decisions of the real university IT department.

## Answers and resulting decisions
| # | Question | Answer (role-player) | Rationale given | Decision / affected requirements |
|---|---|---|---|---|
| 1 | When does a ticket count as responded to? (Q-1) | When a technician **starts working** on it. Assignment alone does not mean the problem is being handled. | Assignment ≠ handling | **Q-1 closed.** A-03 replaced: response = transition to IN_PROGRESS. Changes SR-15 (implemented on branch, PR #12) → **CR-02** (change to an implemented rule) |
| 2 | Response targets | Critical 2 h, High 8 h, Medium 24 h, Low 48 h; **weekends included** | Measurable, easy to test | SR-10 confirmed; A-04 (calendar hours) confirmed |
| 3 | Resolution note | Mandatory, **at least 15 characters** | Keeps a record of how the problem was solved | **RC-1 resolved for SR-11:** SRS 10 → 15 (code on `main` already uses 15) |
| 4 | Reopening | Yes, **within 72 hours, at most 2 times** | Requester can report an unsolved problem again | **RC-1 resolved for SR-12/A-05:** SRS 168 h → 72 h, limit 2 (code already uses these values). D-07 (state change on a rejected request) remains a defect |
| 5 | Who may close a resolved ticket? | The requester **or the IT manager (supervisor)** | Requester confirms; manager can complete the process | **RC-1 resolved for SR-09:** SRS kept; code must allow supervisor close (part of KAN-47) |
| 6 | Escalation of overdue tickets (CR-01) | Yes: **automatic alert to the IT manager** and **non-critical tickets raised one priority level** | Overdue tickets must not be overlooked | **CR-01 approved with modification** → KAN-34 may start; SR-17 to be specified accordingly |
| 7 | Dashboard | Counts by status and priority **plus overdue tickets** | Manager monitors workload and service performance | SR-14 extended (overdue count) — KAN-25/26 |
| 8 | Personal data to store | Full name, institutional e-mail, department/unit | Avoid unnecessary personal data | NFR-07 refined; `User` lacks department → backlog item |
| 9 | General evaluation | The **ticket's processing history must be visible to the requester** | Transparency and traceability | Already satisfied: requester sees the audit trail in ticket details (SR-06) — confirmed in the session |

## Validation outcome (V-2)
Validity and realism of UR-01…UR-08 confirmed; issues found: three conflicting values (RC-1), one wrong interpretation (Q-1/A-03), one missing data item (department), one missing dashboard measure (overdue count). All are recorded in `change-log.md`.
