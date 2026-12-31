# Client Acceptance Session (KAN-44)

**Status: held on 29 Dec 2026.** Result: accepted, with two items deferred. **Follow-up on 31 Dec 2026:** version 1.0.1 accepted.

| Item | Value |
|---|---|
| Date | 29 Dec 2026 |
| Role-player (simulated client) | Doç. Dr. Barış Çukurbaşı |
| Conducted by | Gülsüm Ceylan |
| Release shown | Not recorded |
| Source of this record | Gülsüm's notes, reported on the same day. The notes were written up with an AI tool, so this record gives the decisions only and quotes no wording. |

## Decisions
| # | Question | Requirement | Decision |
|---|---|---|---|
| 1 | The ticket number and response deadline are shown after submission | SR-01, SR-05, SR-10 | Accepted |
| 2 | A blank title is refused with an error message | SR-02 | Accepted |
| 3 | A requester cannot see another requester's ticket | SR-07 | Accepted |
| 4 | Only a supervisor assigns tickets | SR-03, SR-04 | Accepted |
| 5 | A resolution note needs at least 15 characters | SR-11 | Accepted |
| 6 | The requester sees the resolution note | SR-06, SR-11 | Accepted |
| 7 | A ticket can be reopened at most twice, within 72 hours | SR-12 | Accepted |
| 8 | A third reopen is refused and the ticket stays resolved | SR-12 | Accepted |
| 9 | The requester or a supervisor closes a resolved ticket | SR-09 | Accepted |
| 10 | The priority of an overdue ticket is raised one level | SR-17 | Accepted |
| 11 | The alert to the IT manager is written to the log, not sent by e-mail | SR-17 | Deferred: e-mail expected in the next version |
| 12 | Counts by status and priority are not in the web page | SR-14 | Deferred to a later version |

**After the session:** the counts of row 12 were added to the web page later on 29 Dec (KAN-24). They were not shown to the client, so the decision above is unchanged. The client saw and accepted them on 31 Dec (next section).

## Follow-up on 31 Dec 2026: version 1.0.1
| Item | Value |
|---|---|
| How | WhatsApp, not a live session: Gülsüm sent a 73-second screen recording and six questions at 16:57; the client answered at 17:00 |
| Shown in the recording | Submission, supervisor counts, assignment, start of work, refusal of a short resolution note, resolution, closing |
| Not shown | Reopening, escalation, list filters |
| Version | Build of 1.0.1 before its release, revision `60f483e` |
| Source | Screenshot of the chat, kept by the team; it is not published because it shows a private chat |

| # | Question | Client answer (summary, translated) |
|---|---|---|
| 1 | Do you accept version 1.0.1? | Yes, suitable from the client's point of view |
| 2 | Are the workload counts, deferred before, suitable (SR-14)? | Yes, a good addition |
| 3 | Can the e-mail alert wait for the next version (SR-17)? | Yes |
| 4 | Is any correction needed? | No |
| 5 | On which other days did we meet, and what was requested? | The client does not remember the dates and would have to check their notes |
| 6 | May the photos of the meetings be published? | Yes |

## Outcome
| Question | Answer |
|---|---|
| Is the release accepted? | Yes, with the two deferred items |
| Defects to fix before delivery | None requested |
| Items deferred, with their risk | E-mail alert: the IT manager may notice an escalation late, because the log must be checked. Counts in the web page: no remaining risk, delivered after the session. |

## Demonstration checklist
Prepared for the session. The notes do not record which steps were run live.

Start the tagged release with the quick start in `README.md`. 

| # | Scenario | Steps | Expected result |
|---|---|---|---|
| 1 | SC-1 | As Elif, submit "Projector in B-204 shows no signal" (HARDWARE, HIGH) | An `HD-` number is shown; status OPEN; deadline 8 h later |
| 2 | SC-1 | Submit with an empty title | Title error; no ticket created |
| 3 | SC-1 | As Can, look for Elif's ticket | It is not listed |
| 4 | SC-2 | As Selin, assign the ticket to Mert | Status ASSIGNED; history names Mert |
| 5 | SC-3 | As Mert, start work and resolve with the note "fixed" | Refused: at least 15 characters needed |
| 6 | SC-3 | Resolve with "Replaced HDMI cable and tested output" | Status RESOLVED; note stored |
| 7 | SC-3 | As Elif, reopen; Mert resolves again; repeat once more | Two reopens accepted |
| 8 | SC-3 | As Elif, try a third reopen | Refused; ticket stays RESOLVED |
| 9 | SC-3 | As Selin, close the ticket | Status CLOSED |
| 10 | SC-4 | Show a CRITICAL ticket submitted more than 2 h earlier and not started | Marked overdue |
| 11 | CR-01 | Escalate an overdue HIGH ticket | IT manager alerted; priority CRITICAL |
| 12 | SR-14 | As Selin, view counts by status and priority | Counts match the ticket list |

All rows can be shown in the web page of release v1.0.0. For rows 10 and 11, submit a CRITICAL ticket more than 2 h before the session and a HIGH ticket more than 8 h before it, and do not restart the application.
