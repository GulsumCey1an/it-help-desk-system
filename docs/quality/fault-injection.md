# Controlled Fault-Injection Exercise (KAN-43)

**This is a controlled exercise, not a genuine defect.** Performed on 26 Dec 2026 by Gülsüm Ceylan with AI assistance. The faults existed only in isolated working copies of `main` at `470d076` and were never committed.

Rule under test: SR-12, a resolved ticket may be reopened within 72 hours and at most twice.

| Fault | Change in `Ticket.reopen` | Existing tests | Result |
|---|---|---|---|
| F-A | Limit `>=` changed to `>` (a third reopen becomes possible) | `TicketLifecycleClosureTest`: 1 of 2 failed | **Detected** |
| F-B | Window `> 72 h` changed to `>= 72 h` (reopening at exactly 72 h is refused) | All 66 tests passed | **Not detected** |

## What we learned
Line coverage of the core was above 95 %, but no test used the exact 72-hour boundary, so F-B survived. We added `TicketReopenBoundaryTest` (`70fbd6e`):

1. with fault F-B it fails: `Ticket cannot be reopened after 72 hours`;
2. with the correct code all 68 tests pass and the coverage gate is met.

Lesson: for each time limit, test the exact limit and one minute after it.

## Evidence
`fault-injection/FA-detected.txt`, `fault-injection/FB-missed-then-detected.txt`, `fault-injection/restored-green.txt`

## Regression after a requirement change
| Change | Test intentionally replaced | Regression |
|---|---|---|
| CR-02 (KAN-48) | `assignedTicketIsNotAnOpenBreach…`: an assigned ticket now stays overdue until work starts | 59 tests passed, CI run 49292003759 |
| CR-01 (KAN-34) | None: new behaviour | 80 tests passed, CI run 52288758965; `main` after the merge: CI run 52289370743 |
| KAN-47 (D-06, D-07, SR-09) | `TicketLifecycleClosureTest` and `TicketResolutionTest`: expected exception type and final status corrected | 86 tests passed together with the boundary test (29 Dec, local `mvn verify`) |
