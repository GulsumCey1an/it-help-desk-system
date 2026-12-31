# Software Requirements Specification — IT Help Desk and Service Request Workflow

| Item | Value |
|---|---|
| Document ID | SRS-HD |
| Version | 1.3 (29 Dec 2026; baseline 1.0 kept in Git history) |
| Baseline date | 14 December 2026 |
| Status | Validated by simulated-client role-player on 14 Dec 2026 (V-2); see `client/2026-12-14-role-player-review.md` |
| Owner | Gülsüm Ceylan (requirements engineering); co-editor Hatice Nur Filizoğlu |
| Repository | https://github.com/GulsumCey1an/it-help-desk-system |
| Board | Jira project KAN — https://it-help-desk-team.atlassian.net |

Structure follows the Chapter 4 (Sommerville) educational SRS template adapted to this project. ISO/IEC/IEEE 29148:2018 is used only as a reference for requirement quality attributes; no compliance claim is made.

---

## 1. Introduction

### 1.1 Purpose
This document specifies the requirements of a small web-based IT help desk that lets members of a university submit IT support tickets and lets the IT Support Unit classify, assign, work on, resolve and monitor them under explicit, testable business rules.

### 1.2 Intended readers
Development team (all four members), the simulated client role-player, the course instructor (assessor and independent reviewer).

### 1.3 Product scope
**Problem.** University IT requests currently arrive through mixed informal channels (e-mail, phone, walk-in). Requests are lost, ownership is unclear, requesters cannot see progress, and the unit cannot show whether it responds within agreed times.

**Intended outcome.** One traceable workflow in which every request has a unique reference, a responsible technician, a controlled lifecycle, a priority-based response deadline and a visible status for the requester and the supervisor.

**System boundary.** In scope: ticket submission and tracking, classification (category, priority), technician assignment, controlled status transitions, resolution and reopening, a basic service dashboard, SLA response deadlines. Out of scope (explicitly deferred): e-mail/notification integration, automatic machine diagnosis, single sign-on with the university directory (users are synthetic and selected via a simulated identity header), file attachments, knowledge base, mobile application, real personal data.

**Minimum viable product (MVP).** Capabilities C1–C6 in §2.5. Deferrable features: dashboard filtering (KAN-27), reassignment history (KAN-13), attachments.

### 1.4 Client
The client is **simulated**: the *IT Support Unit of a Turkish public university* (role modelled on Manisa Celal Bayar University). No statement in this document is presented as having come from the real university. Client decisions are taken by a team-appointed role-player and by the course instructor; until a role-player review takes place, open questions are recorded as assumptions (§8) rather than answered.

### 1.5 Definitions and glossary
| Term | Meaning |
|---|---|
| Ticket | A recorded IT service request or incident with a unique ID and lifecycle. |
| Requester | A student or staff member who submits a ticket (role `END_USER`). |
| Technician | IT Support Unit staff member who works on assigned tickets (role `TECHNICIAN`). |
| Supervisor | Service-desk supervisor who classifies and assigns tickets (role `SUPERVISOR`). |
| Category | One of `HARDWARE`, `NETWORK`, `SOFTWARE`, `ACCOUNT`. |
| Priority | One of `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`. |
| SLA response deadline | Latest time by which a technician must start work on the ticket (SR-10, A-03 v1.1). |
| Response | A technician starts work on the ticket (status IN_PROGRESS) — decided by the client, 14 Dec (CR-02). |
| Resolution note | Technician's description of the fix; mandatory for resolution. |
| Reopen | Requester's rejection of a resolution that returns the ticket to active work. |
| Audit entry | Immutable record of a state change: previous state, new state, actor, time, note. |
| Controlled clock | Injected time source used so time rules can be tested deterministically. |

### 1.6 References
Course guide *Software Engineering Semester Project 2026 Fall*; Sommerville, *Software Engineering*, Ch. 4; ISO/IEC/IEEE 29148:2018 overview.

---

## 2. Overall description

### 2.1 Stakeholders
| ID | Role | Type | Goals | Conflicts | Decision authority | Contact arrangement |
|---|---|---|---|---|---|---|
| STK-1 | Requester (student / academic or administrative staff) | Operates the system | Report a problem quickly, get a reference, see progress, reopen if not fixed | Wants unlimited reopening and fast response vs. STK-3 need for closure | None; provides feedback | Usability check participants (synthetic accounts) |
| STK-2 | IT Technician | Operates the system | Clear queue of assigned work, enough information, recognised resolutions | Prefers few mandatory fields vs. STK-3 reporting needs | Executes; proposes changes | Represented by team role-play |
| STK-3 | Service-desk Supervisor | Operates the system | Classify, prioritise, assign, monitor deadlines and workload | Wants strict rules vs. STK-1 convenience | Approves classification and assignment rules | Simulated-client role-player |
| STK-4 | Head of IT Support Unit (client representative) | Affected, does not use daily | Measurable service levels, accountability, audit trail | Budget/time vs. scope | Final authority on scope and change requests | Simulated-client role-player; weekly review (planned) |
| STK-5 | Departments affected by outages (faculties, offices) | Affected without using the system | Short disruption of teaching and administration | Their urgency vs. global priority policy | None | Represented through priority policy |
| STK-6 | Data-protection officer (KVKK) | Affected / constraint owner | No unnecessary personal data | Detailed records vs. data minimisation | Veto on personal-data handling | Constraint recorded as NFR-07; synthetic data only |
| STK-7 | Course instructor | Independent reviewer | Evidence of process, requirements, TDD, CI | — | Approves scope; may issue change challenges | Course checkpoints |

### 2.2 Elicitation techniques
| # | Technique | Status | Evidence |
|---|---|---|---|
| E-1 | **Document analysis** of the course topic description (Topic 4), the team's initial Jira backlog (KAN-4…KAN-27, created 4–6 Dec 2026), and common service-desk practice (priority-based response targets, resolution/closure, reopening) | Performed 4–14 Dec 2026 | `elicitation.md` §1, Jira history |
| E-2 | **Structured interview** with the simulated-client role-player (Supervisor + Head of Unit roles) | **Held 14 Dec 2026** with Doç. Dr. Barış Çukurbaşı as role-player | `client/2026-12-14-role-player-review.md`; guide `elicitation.md` §2 |
| E-3 | **Prototype evaluation** of the working web increment with three non-team participants (feeds NFR-02) | **Held 14 Dec 2026** (3 non-team students); timed session 30 Dec | `../quality/usability/` |

E-2 is the direct-stakeholder technique required by the course guide; it was held on 14 Dec and its decisions are recorded in v1.1 of this SRS and in `change-log.md`.

### 2.3 User characteristics
Requesters: occasional users, no training. Technicians and supervisors: daily users, short training (quick-start guide).

### 2.4 Operating environment and constraints
Java 21, Spring Boot web application (REST API + browser UI), Maven, JUnit 5, JaCoCo, GitHub Actions; Docker for packaging (final phase). Synthetic data only. Runs on a single host; modern desktop browsers.

### 2.5 Core capabilities (MVP)
| ID | Capability | Jira epic |
|---|---|---|
| C1 | Ticket creation and tracking | KAN-4 |
| C2 | Classification and priority | KAN-7 |
| C3 | Technician assignment | KAN-11 |
| C4 | Status management | KAN-15 |
| C5 | Resolution and reopening | KAN-20 |
| C6 | Service dashboard | KAN-24 |
| C7 | SLA response deadline (escalation is change request CR-01) | KAN-9 / CR-01 |

---

## 3. User requirements

Classification dimension 1 = level (User), dimension 2 = nature (F = functional, NF = non-functional). Mandatory language: **shall**.

| ID | Statement | Nature | Source | Rationale | Priority | Dependencies | Status | Ver. | Verification |
|---|---|---|---|---|---|---|---|---|---|
| UR-01 | A requester shall be able to report an IT problem by submitting a ticket and shall receive a unique reference for it. | F | E-1 (Topic 4; KAN-5) | Requests must be traceable | Must | — | Baseline | 1.0 | Acceptance AT-01 |
| UR-02 | A requester shall be able to see the tickets they submitted and the current status of each, and no other requester's tickets. | F + NF (privacy) | E-1 (KAN-6) | Transparency; data minimisation | Must | UR-01 | Baseline | 1.0 | Acceptance AT-02 |
| UR-03 | The supervisor shall be able to classify tickets by category and priority. | F | E-1 (KAN-7) | Routing and urgency | Must | UR-01 | Baseline | 1.0 | Test SR-13 |
| UR-04 | The supervisor shall be able to assign each ticket to a responsible technician. | F | E-1 (KAN-11) | Clear ownership | Must | UR-01 | Baseline | 1.0 | Acceptance AT-03 |
| UR-05 | A technician shall be able to progress assigned tickets and resolve them with a description of the solution. | F | E-1 (KAN-15, KAN-20) | Accountable resolution | Must | UR-04 | Baseline | 1.0 | Tests SR-08, SR-11 |
| UR-06 | A requester shall be able to reopen a resolved ticket that was not fixed, within limits agreed with the IT unit. | F | E-1 (KAN-22, KAN-23); conflict STK-1/STK-3 | Quality feedback without endless loops | Should | UR-05 | Baseline; A-05 decided by the client 14 Dec | 1.0 | Test SR-12 |
| UR-07 | The supervisor shall be able to see an overview of current workload by status and priority. | F | E-1 (KAN-24) | Monitoring | Should | UR-01 | Baseline | 1.0 | Test SR-14 |
| UR-08 | The IT unit expects every ticket to receive a response within a time that depends on its priority. | NF (performance of service) | E-1 (Topic 4 key rules) | Service-level accountability | Must | UR-03 | Baseline; A-03 closed by the client 14 Dec | 1.0 | Test SR-10 |

---

## 4. System requirements

### 4.1 Functional system requirements
IDs SR-01…SR-04 and SR-10 keep the numbering already used in the test names committed on 14 Dec 2026 (`…_SR01_SR10`, `…_SR02`, `…_SR03`, `…_SR04`) so that existing evidence stays traceable.

| ID | Statement | UR | Source | Rationale | Priority | Dependencies | Status | Ver. | Verification |
|---|---|---|---|---|---|---|---|---|---|
| SR-01 | When a valid ticket is submitted, the system shall create it in status `OPEN`, record requester and creation time, and write one audit entry "Ticket submitted". | UR-01 | KAN-5 AC1–3 | Lifecycle start | Must | SR-02, SR-05 | Implemented | 1.0 | Unit `TicketCreationTest` |
| SR-02 | The system shall reject a submission whose title or description is missing or blank, whose title exceeds 100 characters, whose description exceeds 2,000 characters, whose category is not one of the allowed values, or whose priority is missing; it shall then create no ticket and return a field-specific error. | UR-01 | KAN-5 AC3, AC5 | Data quality | Must | — | Implemented | 1.0 | Unit + API integration |
| SR-03 | The system shall allow a supervisor to assign a ticket in status `OPEN` or `REOPENED` to a user with role `TECHNICIAN`; the ticket shall move to `ASSIGNED` and an audit entry naming the technician shall be written. | UR-04 | KAN-12 | Ownership | Must | SR-01 | Implemented | 1.0 | Unit `TicketAssignmentTest` |
| SR-04 | The system shall reject an assignment requested by a non-supervisor, or to a user who is not a technician, and shall leave status, assignee and audit trail unchanged. | UR-04 | KAN-14 | Authorization | Must | SR-03 | Implemented | 1.0 | Unit `TicketAssignmentTest` |
| SR-05 | The system shall give every successfully submitted ticket a unique identifier of the form `HD-` followed by six digits (e.g. `HD-000001`), allocated in increasing order, and shall never give the same identifier to two tickets, including when submissions occur concurrently. | UR-01 | KAN-5 AC4 | Reference for requester and staff | Must | — | Implemented | 1.0 | Unit + concurrency test |
| SR-06 | The system shall list, for the requesting requester, only the tickets they submitted, showing ID, title, category, priority, status and SLA deadline, newest first, and shall show the full ticket details including the audit trail on request. | UR-02 | KAN-6 AC1–4 | Transparency | Must | SR-05 | Implemented | 1.0 | Unit + API integration |
| SR-07 | The system shall return "not permitted" and no ticket data when a requester requests a ticket submitted by another requester. Supervisors may view all tickets; technicians may view tickets assigned to them. | UR-02 | KAN-6 AC5 | Privacy | Must | SR-06 | Implemented | 1.0 | Authorization test matrix |
| SR-08 | The system shall permit only the transitions of the ticket state model (§6.4): OPEN→ASSIGNED, ASSIGNED→IN_PROGRESS, IN_PROGRESS→RESOLVED, RESOLVED→CLOSED, RESOLVED→REOPENED, REOPENED→ASSIGNED, REOPENED→IN_PROGRESS. Any other requested transition shall be rejected and the ticket shall remain unchanged. | UR-05 | KAN-16, KAN-18 | Process consistency | Must | SR-03 | Implemented | 1.0 | Unit (all pairs) |
| SR-09 | Transition permissions: only the assigned technician may start work (→IN_PROGRESS) or resolve; only the requester or a supervisor may close a resolved ticket; only the requester may reopen. Unauthorized requests shall be rejected without change. | UR-05, UR-06 | KAN-19 | Authorization | Must | SR-08 | Implemented | 1.0 | Authorization test matrix |
| SR-10 | On creation the system shall set the SLA response deadline to creation time plus 48 h (LOW), 24 h (MEDIUM), 8 h (HIGH) or 2 h (CRITICAL), in calendar hours. | UR-08 | Topic 4 key rule; A-03, A-04 | Service levels | Must | SR-01 | Implemented | 1.0 | Unit `TicketCreationTest` |
| SR-11 | The system shall reject resolution of a ticket unless a resolution note containing at least 15 non-whitespace characters is supplied (v1.1, client decision; was 10); on success it shall store the note and resolution time. | UR-05 | KAN-21 | Accountable resolution | Must | SR-08 | Implemented | 1.0 | Unit `TicketResolutionTest` |
| SR-12 | The system shall accept a reopen request only when (a) the requester of the ticket makes it, (b) the ticket is `RESOLVED`, (c) at most 72 h have passed since resolution (v1.1, client decision; was 168 h), and (d) the ticket has been reopened fewer than 2 times. Otherwise it shall reject the request without change (decision table DT-1). | UR-06 | KAN-22, KAN-23; A-05 | Limit reopen loops | Must | SR-11 | Implemented | 1.0 | Unit (DT-1 rules, boundaries) |
| SR-13 | The system shall allow only a supervisor to change category or priority of a ticket that is not `CLOSED`; a priority change shall recompute the SLA deadline from the original creation time. | UR-03 | KAN-8, KAN-9, KAN-10 | Correct urgency | Should | SR-10 | Implemented | 1.0 | Unit |
| SR-14 | The system shall provide supervisors with counts of tickets per status and per priority and the number of overdue tickets (v1.3, client request of 14 Dec), computed from stored tickets at request time. | UR-07 | KAN-24, KAN-25, KAN-26 | Monitoring | Should | SR-01 | Implemented | 1.3 | Unit + API integration |
| SR-15 | The system shall mark a ticket as *overdue* when no technician has started work (status `OPEN` or `ASSIGNED`) at a time later than its SLA deadline (v1.1, CR-02; was: still `OPEN`), evaluated against a controlled clock. | UR-08 | KAN-9; A-03 | Make breaches visible | Should | SR-10 | Implemented | 1.0 | Unit (deadline −1 min / exact / +1 min) |
| SR-18 | The system shall allow a supervisor to hand an ASSIGNED or IN_PROGRESS ticket to another technician only if the request names the currently assigned technician; the ticket shall return to ASSIGNED and an audit entry shall record both technicians. Otherwise the request shall be rejected without change. | UR-04 | KAN-13; SC-2 | Ownership changes without silent overwrite | Could | SR-03 | Proposed by Furkan Üstüncan 14 Dec (implemented in PR #16), pending team approval | 1.1-draft | Unit `TicketReassignmentTest`, IT10 |
| SR-16 | Every state-changing operation shall append an immutable audit entry with previous state, new state, actor, timestamp and note. | UR-04, UR-05 | Topic 4; STK-4 | Accountability | Must | — | Implemented | 1.0 | Unit |
| SR-17 | When a supervisor runs the escalation check, the system shall escalate every overdue ticket (SR-15): raise a non-`CRITICAL` priority by one level, start a new response window of the resulting priority from the escalation time, write an audit entry and return the ticket in the alert list for the IT manager. A ticket that is not overdue shall stay unchanged, and a request by any other role shall be rejected without change (decision table DT-3). | UR-08 | CR-01 (client decision, 14 Dec) | Urgent breaches get attention | Should | SR-10, SR-15 | Implemented (PR #27); the check also runs automatically every 5 minutes | 1.2 | Unit (deadline exact / +1 min), service, API integration |

### 4.2 Non-functional requirements (measurable)
| ID | Requirement (measure, threshold, conditions) | Level/Nature | Source | Priority | Status | Verification |
|---|---|---|---|---|---|---|
| NFR-01 | **Performance.** With 1,000 synthetic tickets stored, the 95th-percentile server response time of `POST /api/tickets` and `GET /api/tickets` shall be ≤ 300 ms over 200 sequential requests each, measured in-process on the CI runner (`ubuntu-latest`, 2 vCPU) after 20 warm-up requests. | System / NF | STK-1, STK-3 | Should | Verified | Automated measurement test, results in `nfr-measurements.md` |
| NFR-02 | **Usability.** At least 3 participants who are not team members, given only the start page, shall each submit a ticket and find its status in ≤ 3 minutes without assistance; ≥ 2 of 3 must succeed at first attempt. | User / NF | STK-1 | Should | Not met on v1.0.0 (30 Dec: 1 of 3); cause fixed in v1.0.1 (D-12); met on v1.0.1 by the team's account (31 Dec: 3 of 3, reported times) | Moderated test protocol E-3 |
| NFR-03 | **Access control.** For every protected operation (view other's ticket, assign, transition, classify), 100 % of requests by a non-permitted role shall be rejected (HTTP 403) and leave stored state unchanged. | System / NF | STK-6, STK-4 | Must | Verified | Automated authorization matrix |
| NFR-04 | **Integrity of identifiers.** 1,000 tickets submitted from 10 concurrent threads shall receive 1,000 distinct IDs. | System / NF | SR-05 | Must | Verified at generator level | Concurrency unit test |
| NFR-05 | **Maintainability / verification.** JaCoCo line coverage of the core scope (`com.helpdesk.domain`, `com.helpdesk.service`) shall be ≥ 80 % at final release; a full CI build with tests shall complete in ≤ 5 minutes. | Organizational / NF | Course guide | Must | Measured each CI run | JaCoCo report, CI duration |
| NFR-06 | **Operability.** The packaged service shall report `UP` on its health endpoint within 60 s of container start (final phase). | System / NF | Course guide §8 | Should | Verified in CI | Smoke test in pipeline |
| NFR-07 | **Data protection.** The system shall store no real personal data; all users and tickets in repositories, tests and demos shall be synthetic. | System / NF (domain-derived, KVKK) | STK-6 | Must | Implemented (synthetic seed) | Review checklist |

### 4.3 Organizational (development) requirements
| ID | Requirement | Verification |
|---|---|---|
| OR-01 | Every feature or bug-fix change shall reach `main` through a pull request reviewed by a team member other than its author. | PR history |
| OR-02 | Every push and pull request shall trigger an automated build and test run; packaging shall run only if tests pass. | GitHub Actions history |
| OR-03 | Core business rules shall be developed test-first (Red–Green–Refactor) with attributable revisions. | `docs/tdd/tdd-evidence.md` |
| OR-04 | Commits, branches or PRs shall reference a Jira key (KAN-n) and, where applicable, a requirement ID. | Git log |

---

## 5. Detailed specifications

### 5.1 Form-based specification FS-1 — Submit ticket
| Field | Content |
|---|---|
| Function | Submit ticket |
| Requirements | SR-01, SR-02, SR-05, SR-10, SR-16 |
| Description | Creates a new ticket for the current requester. |
| Inputs | title (text), description (text), category (enum), priority (enum), current user (identity) |
| Source | Browser form or `POST /api/tickets` |
| Outputs | Created ticket: id, status, slaDeadline, createdAt |
| Destination | Ticket store; response to client |
| Action | Validate inputs → allocate unique ID → set status `OPEN` → compute SLA deadline from priority → append audit entry → store. |
| Requires | Authenticated (simulated) user. Any role may submit. |
| Pre-condition | None regarding existing tickets. |
| Post-condition (success) | Exactly one new ticket stored; ID unused before; one audit entry. |
| Post-condition (failure) | No ticket stored; no ID consumed is acceptable (gaps allowed, A-06); error lists invalid field(s). |
| Boundaries | title 1–100 chars after trim; description 1–2,000 chars after trim; category case-insensitive. |
| Side effects | Counter of the ID sequence advances. |

### 5.2 Form-based specification FS-2 — Assign ticket to technician
| Field | Content |
|---|---|
| Function | Assign ticket |
| Requirements | SR-03, SR-04, SR-16, NFR-03 |
| Inputs | ticket id, technician id, current user |
| Action | Check actor is `SUPERVISOR` → check target user is `TECHNICIAN` → check ticket status is `OPEN` or `REOPENED` → set assignee → status `ASSIGNED` → audit entry. |
| Pre-condition | Ticket exists and is not `CLOSED`, `RESOLVED`, `IN_PROGRESS`. |
| Post-condition (success) | assignee = technician; status = `ASSIGNED`; audit trail +1. |
| Post-condition (failure) | Ticket unchanged. Unauthorized actor → "not permitted" (403). Invalid technician → validation error (400). Wrong state → conflict (409). Unknown ticket → not found (404). |
| Concurrency | Two supervisors assigning the same ticket simultaneously: the first committed assignment wins; the second fails with a state conflict because the ticket is no longer `OPEN` (scenario SC-2). |

### 5.3 Form-based specification FS-3 — Resolve ticket
| Field | Content |
|---|---|
| Function | Resolve ticket |
| Requirements | SR-08, SR-09, SR-11 |
| Inputs | ticket id, resolution note, current user |
| Action | Check actor is the assigned technician → check status `IN_PROGRESS` → check note has ≥ 15 characters (without leading and trailing spaces) → store note and resolvedAt → status `RESOLVED` → audit entry. |
| Failure | Note with 14 or fewer characters → validation error, state unchanged. |

### 5.4 Decision table DT-1 — Reopen request (SR-12)
| Condition / Rule | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| Actor is the ticket's requester | N | Y | Y | Y | Y |
| Ticket status is `RESOLVED` | – | N | Y | Y | Y |
| Elapsed since resolution ≤ 72 h | – | – | N | Y | Y |
| reopenCount < 2 | – | – | – | N | Y |
| **Outcome** | Reject: not permitted | Reject: invalid state | Reject: window expired | Reject: limit reached | **Accept**: status `REOPENED`, reopenCount + 1, audit entry |

Boundaries to test: exactly 72 h 00 min → accept; 72 h + 1 min → reject; reopenCount 1 → accept, 2 → reject.

### 5.5 Decision table DT-2 — Visibility of a ticket (SR-07)
| Condition / Rule | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| Actor role | SUPERVISOR | END_USER | END_USER | TECHNICIAN | TECHNICIAN |
| Actor is requester | – | Y | N | – | – |
| Actor is assigned technician | – | – | – | Y | N |
| **Outcome** | Visible | Visible | Not permitted | Visible | Not permitted |

### 5.5a Decision table DT-3 — Escalation check (SR-17, CR-01)
| Condition / action | R1 | R2 | R3 | R4 |
|---|---|---|---|---|
| Requested by a supervisor | No | Yes | Yes | Yes |
| Ticket overdue (SR-15) | – | No | Yes | Yes |
| Priority is `CRITICAL` | – | – | No | Yes |
| **Action: reject (403), no change** | X | | | |
| **Action: no change, not in alert list** | | X | | |
| **Action: raise priority one level** | | | X | |
| **Action: keep `CRITICAL`** | | | | X |
| **Action: new response window, audit entry, alert** | | | X | X |

At exactly the deadline the ticket is not overdue (R2).

### 5.6 Detailed scenarios

**SC-1 Submit and track a ticket (UR-01, UR-02; SR-01, SR-02, SR-05, SR-06, SR-07)**
- *Initial state:* Requester Elif (END_USER, synthetic) has no tickets. Last issued ID is `HD-000003`.
- *Normal flow:* (1) Elif opens "New ticket", enters title "Projector in B-204 shows no signal", description, category HARDWARE, priority HIGH, and submits. (2) The system validates, allocates `HD-000004`, sets status OPEN, SLA deadline = submission time + 8 h, writes audit entry. (3) Elif is shown the ID. (4) In "My tickets" she sees `HD-000004` with status OPEN and the deadline; opening it shows the audit trail.
- *Exceptions:* (2a) Title blank → error "Title cannot be blank", no ticket, no list change. (2b) Category not allowed → error, no ticket. (4a) Elif requests `HD-000002` which belongs to Can → "not permitted", no data disclosed.
- *Concurrent activity:* Can submits at the same moment; he receives `HD-000005`; the two IDs differ.
- *Final state:* one new OPEN ticket owned by Elif; audit trail length 1.

**SC-2 Assign a ticket, with unauthorized and concurrent attempts (UR-04; SR-03, SR-04, SR-16; NFR-03)**
- *Initial state:* `HD-000004` OPEN; supervisors Selin and Okan; technician Mert; requester Elif.
- *Normal flow:* Selin selects Mert and assigns. Status → ASSIGNED; assignee Mert; audit entry "Assigned to technician: Mert …".
- *Exceptions:* Elif (END_USER) attempts to assign → "Only a supervisor can assign tickets", nothing changes. Selin selects requester Can as assignee → "must be assigned to a valid technician", nothing changes.
- *Concurrent activity:* Selin and Okan both press "Assign" on `HD-000004` within the same second for different technicians. The first committed operation succeeds; the second is rejected with a state conflict because the ticket is no longer OPEN, so the assignee is not silently overwritten. *(Requires D-02 fix.)*
- *Final state:* exactly one assignee; audit trail length 2.

**SC-3 Resolve, reopen and reopen limit (UR-05, UR-06; SR-08, SR-09, SR-11, SR-12)**
- *Initial state:* `HD-000004` ASSIGNED to Mert; controlled clock 15 Dec 10:00.
- *Normal flow:* Mert starts work (IN_PROGRESS), resolves with note "Replaced HDMI cable and tested output" at 11:00 (RESOLVED). On 17 Dec Elif reports it still fails and reopens (REOPENED, reopenCount 1). Selin re-assigns to Mert, who resolves again on 18 Dec 09:00. Elif reopens again on 19 Dec (reopenCount 2). After the third resolution Elif's further reopen attempt is rejected ("reopen limit reached").
- *Exceptions:* resolution note "fixed" (5 chars) → rejected; reopen on 21 Dec 09:01 (72 h + 1 min after the resolution of 18 Dec 09:00) → rejected; Mert attempts to reopen → not permitted.
- *Final state:* RESOLVED with reopenCount 2; Elif or Selin may close it.

**SC-4 Response deadline boundary (UR-08; SR-10, SR-15)**
- *Initial state:* CRITICAL ticket created 14 Dec 12:00 → deadline 14:00.
- *Flow:* at 13:59 the ticket is not overdue; at 14:00 it is not overdue; at 14:01 it is overdue. Assigning it does not end the breach; it stays overdue until a technician starts work (A-03, CR-02).

### 5.7 Acceptance criteria of implemented work items (Given–When–Then)
| ID | Work item | Criterion |
|---|---|---|
| AC-5.1 | KAN-5 | Given a requester, when a ticket with valid title, description, category and priority is submitted, then a ticket with status OPEN and an ID of form `HD-nnnnnn` is stored and returned. |
| AC-5.2 | KAN-5 | Given a submission with a blank title, when it is submitted, then it is rejected with a title error and the number of stored tickets is unchanged. |
| AC-5.3 | KAN-5 | Given two tickets submitted one after another or concurrently, then their IDs differ. |
| AC-5.4 | KAN-5 | Given priority CRITICAL created at 11:00, then the SLA deadline is 13:00. |
| AC-6.1 | KAN-6 | Given Elif has 2 tickets and Can has 1, when Elif lists her tickets, then exactly her 2 tickets are returned, newest first. |
| AC-6.2 | KAN-6 | Given Can's ticket, when Elif requests its details, then the request is refused as not permitted and no ticket data is returned. |
| AC-6.3 | KAN-6 | Given a supervisor, when they list tickets, then all tickets are returned. |
| AC-12.1 | KAN-12 | Given an OPEN ticket, when a supervisor assigns it to a technician, then status is ASSIGNED, the assignee is the technician and the audit trail has 2 entries. |
| AC-14.1 | KAN-14 | Given an OPEN ticket, when an END_USER tries to assign it, or a supervisor tries to assign it to an END_USER, then the request is rejected and the ticket is unchanged. |

---

## 6. System models
Diagrams are maintained as editable sources (Mermaid or SVG) in `docs/design/uml/` and rendered to PNG. They are consistent with SR-01…SR-18 and the code on `main`.

| Model | File | Related requirements |
|---|---|---|
| Use case diagram | `use-case.png` | UR-01…UR-08 |
| Class diagram (core domain) | `class-diagram.png` | SR-01…SR-16 |
| Sequence 1 — submit and track ticket (incl. validation failure) | `seq-submit-ticket.png` | SR-01, SR-02, SR-05, SR-06 |
| Sequence 2 — assign ticket: success, unauthorized and concurrent-conflict paths | `seq-assign-ticket.png` | SR-03, SR-04, NFR-03 |
| State diagram — ticket lifecycle | `state-ticket.png` | SR-08, SR-09, SR-11, SR-12 |
| Architecture | `architecture.png` | §7 |

### 6.4 Ticket state model (textual)
States: `OPEN`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`, `REOPENED`, `CLOSED` (terminal). Permitted transitions and actors are listed in SR-08/SR-09. `CLOSED` tickets accept no operation.

---

## 7. Architecture (summary)
Layers: browser UI (static HTML/JS) → REST controllers → application service (`TicketService`) → domain model (`Ticket`, `User`, `AuditLog`, enums) → repository interface (in memory by default; H2 database file with the `database` profile, used by Docker Compose). Identity is simulated by an `X-User-Id` header selecting a synthetic user.

Decisions and trade-offs:
1. **Rich domain model with framework-free rules.** Business rules live in `com.helpdesk.domain` with no Spring dependency, so TDD cycles run in milliseconds and the rules are reusable from any interface. Trade-off: mapping code is needed when persistence is added.
2. **In-memory repository behind an interface for the first increment.** Delivers an end-to-end workflow quickly; persistence is an isolated later change. Trade-off: data is lost on restart (seeded synthetic data is recreated); recorded as limitation L-1. Since 29 Dec the `database` profile (KAN-40) removes L-1; changes to stored tickets run one at a time, so the application is limited to one instance.
3. **Simulated identity instead of real authentication.** Avoids handling real credentials (NFR-07) and keeps scope narrow; authorization rules are still enforced server-side. Trade-off: not suitable for production.
4. **Controlled clock (`java.time.Clock`) injected into the service.** Makes SLA and reopen-window rules testable at exact boundaries.

---

## 8. Assumptions, open questions and exceptions
| ID | Assumption / open question | Affects | Status |
|---|---|---|---|
| A-01 | The client is simulated; a role-player outside the team will validate the baseline. | All | Open — role-player to be named |
| A-02 | Any role may submit a ticket (staff can also report problems). | SR-01 | Assumed |
| A-03 | "Response" = technician starts work (`IN_PROGRESS`). Baseline 1.0 assumed assignment; replaced after the client decision (CR-02). | SR-10, SR-15, UR-08 | **Closed 14 Dec (client)** |
| A-04 | SLA hours are calendar hours including weekends. | SR-10 | **Confirmed by client 14 Dec** |
| A-05 | Reopen window 72 h, at most 2 reopenings. | SR-12 | **Decided by client 14 Dec** (was 7 days in v1.0) |
| A-06 | ID sequences may have gaps; IDs are never reused. | SR-05 | Assumed |
| A-07 | Users and roles are seeded synthetic records; no user-management UI. | All | Assumed |

Ambiguity resolution example: KAN story text said tickets have "response deadlines" without defining a response. Two interpretations (A-03) give different overdue results for a ticket that is assigned but not started. The team adopted the narrower, already-implementable interpretation for the baseline, recorded it as Q-1 and made SR-15 depend on it so that a decision in E-2 has a known impact (SR-10, SR-15, tests `SlaPolicyTest`).

## 9. Change history
See `change-log.md`. Version 1.0 is the first baseline (14 Dec 2026); 1.1 records the client decisions of 14 Dec; 1.2 (26 Dec 2026) adds SR-17 and DT-3 for CR-01 and aligns scenarios SC-3 and SC-4 with the client decisions; 1.3 (29 Dec 2026) adds the overdue count to SR-14 and updates the implementation status of the requirements.
