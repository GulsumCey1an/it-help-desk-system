# Requirements Elicitation Record

Client: **simulated** — IT Support Unit of a public university. Nothing below is presented as a statement from a real organization.

## 1. E-1 Document analysis (performed)

| Item | Detail |
|---|---|
| Period | 4–14 December 2026 |
| Performed by | Backlog drafting: Hatice Nur Filizoğlu (Jira KAN-4…KAN-27, 4–6 Dec); consolidation into SRS v1.0: Gülsüm Ceylan (14 Dec, AI-assisted — see AI Assistance Log) |
| Documents analysed | (a) Course guide, Topic 4 "IT Help Desk and Service Request Workflow"; (b) the team's Jira backlog with acceptance criteria; (c) general service-desk practice for priority-based response targets and reopen handling (no proprietary standard used) |
| Focus | Actors and their goals, ticket lifecycle states, rules with timing or permissions, data items, exceptions, what is out of scope |

### Findings → requirement candidates
| # | Finding | Candidate(s) | Decision |
|---|---|---|---|
| F-1 | Topic 4 names creation, classification, assignment, status changes and dashboard as core scope | UR-01, UR-03, UR-04, UR-05, UR-07 | Accepted into baseline |
| F-2 | Key rules: transition permissions, resolution criteria, reopening limits, response deadlines | SR-08, SR-09, SR-11, SR-12, SR-10 | Accepted; numeric values are assumptions A-04, A-05 |
| F-3 | Change challenge suggested by the course: priority-based escalation | CR-01 | Kept **out** of baseline; handled as change request |
| F-4 | Deferred: automatic diagnosis, external e-mail | Out-of-scope list | Accepted |
| F-5 | KAN-5 AC4 requires a unique ticket ID, but the implementation merged on 14 Dec has none | SR-05 | Accepted; defect D-01 |
| F-6 | KAN-6 AC5: requesters must not see other users' tickets | SR-07, NFR-03 | Accepted |
| F-7 | "Response deadline" is not defined (assignment vs. start of work) | Q-1 / A-03 | Ambiguity — to interview |
| F-8 | Reopening "limits" not quantified; requester and supervisor goals conflict | Q-2 / A-05 | Conflict — proposed 7 days / 2 reopens |
| F-9 | Personal data of students/staff would be processed in a real deployment | NFR-07 | Synthetic data only |

## 2. E-2 Structured interview with simulated-client role-player — HELD 14 Dec 2026

**Status:** performed with Doç. Dr. Barış Çukurbaşı as role-player; answers in `client/2026-12-14-role-player-review.md`. Original guide below.

**Status before the session:** not performed. Requires a person outside the team (e.g., the instructor, a student of another team, or IT staff willing to role-play). Results must be recorded with date, participants, findings and decisions; nothing is to be filled in before the meeting happens.

Role to be played: Service-desk Supervisor and Head of IT Support Unit (STK-3, STK-4). Duration 20–30 min.

Questions:
1. Which situations count as a *response* to a ticket — assignment to a technician, or the technician starting work? (Q-1, SR-10/SR-15)
2. Are 48/24/8/2 calendar hours acceptable response targets for LOW/MEDIUM/HIGH/CRITICAL? Should nights and weekends count? (A-04)
3. For how long after resolution may a requester reopen a ticket, and how many times? (Q-2, SR-12)
4. Who may close a resolved ticket — only the requester, the supervisor, or automatically after a period?
5. Should a technician be able to reject or hand back an assignment?
6. Which figures must the dashboard show first? Are counts by status and priority enough for the first release?
7. What should happen when a ticket's response deadline passes (escalation, notification)? (CR-01)
8. Which data about requesters may be stored (name, e-mail, department)? (NFR-07)
9. Please review requirements UR-01…UR-08 and SR-01…SR-16: which are wrong, missing or unclear?

Recording template: date · participants · question · answer/observation · resulting decision · affected requirement IDs · follow-up Jira key.

## 3. E-3 Prototype evaluation (PLANNED — final phase)
Three non-team participants, tasks: (T1) submit a printer problem as a requester; (T2) find the status of that ticket; (T3) as supervisor, assign an open ticket. Measures: completion, time, errors, comments. Feeds NFR-02.
