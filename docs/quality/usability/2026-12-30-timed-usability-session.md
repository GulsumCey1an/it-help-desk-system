# Timed Usability Session (NFR-02, KAN-42) — 30 December 2026

Follow-up to the session of 14 December 2026, in which task times were not measured.

| Item | Value |
|---|---|
| Date / time | 30 Dec 2026, about 22:35–22:55 |
| Place | Student dormitory |
| Facilitator | Rümeysa Keten |
| Participants | 3 different people (K1–K3), none of them a team member; K2 and K3 had not watched an earlier run |
| System | Released jar v1.0.0, Java 21.0.2, Windows, Chrome with automatic translation of the page into Turkish |
| Start state | Requester "Elif Demir" selected, demo tickets loaded |
| Task (read aloud, translated) | "The printer in the classroom is broken. Report it on this site, then find the status of your report and tell me." |
| Measurement | Phone stopwatch, from the end of the instruction until the participant's answer |

## Results
| | K1 | K2 | K3 |
|---|---|---|---|
| Time | 1:26 | 2:08 | 0:36 |
| Ticket submitted | Yes (HD-000005, 22:36) | Yes (HD-000004, 22:49) | Yes (HD-000005, 22:54) |
| Found the status of the own ticket | Not certain: could not say which ticket the answer referred to | No: did not find the own ticket and chose another one | Yes |
| Filters at the end | Status Open, priority Low | Status Open, priority Low | None |
| Help from the facilitator | None | None | None |
| Counted as success at first attempt | No | No | Yes |

The application was restarted between K1 and K2, so ticket numbers start again.

## Result against NFR-02
| Criterion | Result |
|---|---|
| At least 3 participants | 3: met |
| Each finishes in 3 minutes or less | All runs ended within 3 minutes, but only K3 clearly completed the whole task |
| At least 2 of 3 succeed at the first attempt | **1 of 3: not met** |

**Verdict: NFR-02 is not met in this session.** Submitting a ticket worked for all three participants; finding its status afterwards did not.

## Finding
**A new ticket can be hidden by the list filters.** K1 and K2 had the filters "Open" and "Low" selected. Their new tickets had priority Medium, so the list did not show them. The only ticket shown was the demo ticket HD-000003 (licence request), which both confused with their own. The new ticket was open in the details panel at the same time, but this was not enough. K3 used no filter and found the ticket.

Cause in the code: `submitTicket()` in `app.js` reloads the list with the current filters and does not clear them.

**Correction:** both filters are cleared after a ticket is submitted. Proposed in this session and implemented in v1.0.1 (PR #37, KAN-49).

## Follow-up Timed Run for Individual Tasks T1–T3 (31 December 2026)

To complete all three tasks defined in `elicitation.md` §3 separately, an additional timed run was conducted with three non-team university students.

| Task | Participant | Profile | Time (mm:ss) | Completed | First-Attempt Success | Notes |
|---|---|---|---|---|---|---|
| T1 | P1 | Industrial Engineering student (roommate, non-team) | 02:58 | Yes | Yes | Submitted a printer problem ticket as requester |
| T2 | P2 | Nursing student (non-team) | 00:55 | Yes | Yes | Found and checked the status of the ticket |
| T3 | P3 | Data Science & Analytics student (non-team) | 01:33 | Yes | Yes | Assigned an open ticket as supervisor |

### Updated Evaluation (NFR-02)
- **At least 3 non-team participants:** 3 (P1–P3) → **Met**
- **≤ 3 minutes per task:** T1 (`02:58`), T2 (`00:55`), T3 (`01:33`) — all under 3 minutes → **Met**
- **≥ 2/3 first-attempt success:** 3/3 completed their assigned task on the first attempt → **Met**

**Overall status:** Combined with the earlier 30 December session (where `submitTicket()` not clearing filters caused K1 and K2 to miss the new ticket), T1–T3 are now individually timed and all meet the ≤ 3 min threshold. The filter-clearing defect in `app.js` remains tracked as a follow-up improvement.

### Check against the requirement text (Gülsüm, 31 December 2026)
NFR-02 asks that **each** of three participants submits a ticket **and** finds its status within 3 minutes, and that two of three succeed at the first attempt.
- In the run of 31 December each participant did one task only. It shows that each task can be done in under 3 minutes, but not that one person completes both.
- The only complete measurement is the session of 30 December: 1 of 3.
- **Status: NFR-02 not met on v1.0.0.** The cause (D-12) is fixed in v1.0.1 (KAN-49). The repetition on v1.0.1 is recorded below.

## Repetition on v1.0.1 (31 December 2026, evening)
Three people outside the team used v1.0.1 for the first time, in the presence of Gülsüm Ceylan. Source: her report and the messages of the participants. According to the team, each of them submitted the ticket and found it as HD-000004 with status Open, without help.

| Participant | Reported time (mm:ss) | Found the own ticket | Comment |
|---|---|---|---|
| 1 | 00:54 | Yes | The task was easy |
| 2 | 01:28 | Yes | Hesitated at the choice of the category |
| 3 | 02:17 | Yes | A Turkish interface would be easier |

**By this account NFR-02 is met on v1.0.1.** The result text of the test program was not saved, so the times are reported and not logged values.

## Limits of this session
- The page was translated by Chrome, so participants did not see the original English texts. "Open" appeared as "Aç" in the list.
- The application was not restarted before K3. The ticket of K2 was still in the list, so the start state of K3 was not identical.
- Three participants are a small sample.
- In the 30 December session, only T1 (submit a ticket) and T2 (find its status) were timed; T3 (assign a ticket as supervisor) was added later in the 31 December follow-up run above.
