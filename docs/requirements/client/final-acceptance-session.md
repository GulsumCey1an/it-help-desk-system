# Client Acceptance Session (KAN-44)

**Status: prepared, not held.** Fill in during the session; do not complete any result beforehand.

| Item | Value |
|---|---|
| Date and place | |
| Role-player (simulated client) | |
| Team participants | |
| Release tag and commit | |

Start the tagged release with the quick start in `README.md`. The role-player gives the result for each row: **Accepted**, **Rejected** or **Deferred**.

| # | Scenario | Steps | Expected result | Result | Comment |
|---|---|---|---|---|---|
| 1 | SC-1 | As Elif, submit "Projector in B-204 shows no signal" (HARDWARE, HIGH) | An `HD-` number is shown; status OPEN; deadline 8 h later | | |
| 2 | SC-1 | Submit with an empty title | Title error; no ticket created | | |
| 3 | SC-1 | As Can, look for Elif's ticket | It is not listed | | |
| 4 | SC-2 | As Selin, assign the ticket to Mert | Status ASSIGNED; history names Mert | | |
| 5 | SC-3 | As Mert, start work and resolve with the note "fixed" | Refused: at least 15 characters needed | | |
| 6 | SC-3 | Resolve with "Replaced HDMI cable and tested output" | Status RESOLVED; note stored | | |
| 7 | SC-3 | As Elif, reopen; Mert resolves again; repeat once more | Two reopens accepted | | |
| 8 | SC-3 | As Elif, try a third reopen | Refused; ticket stays RESOLVED | | |
| 9 | SC-3 | As Selin, close the ticket | Status CLOSED | | |
| 10 | SC-4 | Show a CRITICAL ticket submitted more than 2 h earlier and not started | Marked overdue | | |
| 11 | CR-01 | Escalate an overdue HIGH ticket | IT manager alerted; priority CRITICAL | | |
| 12 | SR-14 | As Selin, view counts by status and priority | Counts match the ticket list | | |

Rows 1–11 can be shown in the web page. Row 12 is available through the API only (`GET /api/tickets/counts-by-status`, `/counts-by-priority`). For rows 10 and 11, submit a CRITICAL ticket more than 2 h before the session and a HIGH ticket more than 8 h before it, and do not restart the application.

## Outcome
| Question | Answer |
|---|---|
| Is the release accepted? | |
| Defects to fix before delivery | |
| Items deferred, with their risk | |
