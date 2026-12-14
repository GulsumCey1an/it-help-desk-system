# Defect Log

| ID | Symptom | Discovery | Affected behaviour / requirement | Root cause | Class | Severity | Corrective action | Regression evidence | Status |
|---|---|---|---|---|---|---|---|---|---|
| D-01 | Tickets have no identifier although KAN-5 was Done | Audit / requirements validation V1-1 (14 Dec) | SR-05, KAN-5 AC4 | Acceptance criterion not translated into a test; item closed without review | Requirement omission | Major | TDD cycles G1, G2 (`c169e89`…`3dc6826`) | `TicketIdGeneratorTest`, `TicketSubmissionServiceTest`, IT01, AT01 | Fixed on branch (PR pending review) |
| D-02 | A ticket in ASSIGNED/IN_PROGRESS/RESOLVED can be assigned again; previous technician silently replaced | Requirements validation V1-2 | SR-03, SC-2 | Pre-condition implemented as "not CLOSED" instead of "OPEN or REOPENED" | Logic | Major | KAN-33 (Furkan, TDD) | — | Open |
| D-03 | Build output (`backend/target/**`, ~2,000 lines) committed | Code review of history | Repository hygiene | `.gitignore` lacked `target/` | Configuration | Minor | `a2b64fc` (Hatice) | No `target/` in later commits | Fixed |
| D-04 | Technician column cut off when the details panel is open (1440 px) | UI journey screenshot, CI run 49261019650 | UI usability, SC-2 | Fixed-width drawer + 8 columns | UI layout | Minor | `26b87d0` hide secondary columns while drawer open | UI journey re-run | Fixed on branch |
| D-05 | Coverage summary step printed an `awk` syntax error | CI log of `e1e7e98` | CI reporting | GNU-awk syntax on mawk runner | Configuration | Minor | `3f2426d` rewrite in Python | `COVERAGE` lines in run of `3f2426d` | Fixed on branch |

Planned controlled diagnostic exercise (final phase): fault injection on SR-12 reopen limit (`<` → `<=`) in an isolated working copy; expect the boundary test to fail, then restore.
