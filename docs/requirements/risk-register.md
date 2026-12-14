# Risk Register

Scale: Likelihood / Impact 1 (low) – 3 (high); Score = L × I. Reviewed at each checkpoint.

| ID | Risk | Owner | L | I | Score | Mitigation | Status (14 Dec 2026) |
|---|---|---|---|---|---|---|---|
| R-01 | Late start compresses the six-week window; final deadline 1 Jan 2027 | Gülsüm | 3 | 3 | 9 | Narrow MVP (C1–C6), WIP limits, daily board check, defer C6 filters and reassignment history | Open — active |
| R-02 | No independent client/role-player review → weak requirements validation evidence | Gülsüm | 3 | 2 | 6 | Ask instructor or another team for a 20-min role-play this week; interview guide ready | Open |
| R-03 | Unbalanced technical contribution (most code from one member) | Furkan | 3 | 3 | 9 | Ownership map per module; each member owns ≥1 TDD cycle and reviews ≥1 PR from own account | Open — observed |
| R-04 | Changes merged without peer review | Furkan | 3 | 2 | 6 | Branch protection on `main` (1 approval + CI); post-merge reviews for PR #3/#4 | Open — observed (PR #3, #4) |
| R-05 | Build environment blocked from Maven Central in AI-assisted workspace | Gülsüm | 2 | 2 | 4 | CI as authoritative build; dependency allow-list requested | Open |
| R-06 | Time-dependent rules (SLA, reopen window) flaky in tests | Furkan | 2 | 2 | 4 | Inject `java.time.Clock`; boundary tests with fixed instants | Mitigation planned |
| R-07 | In-memory store loses data on restart; persistence defects found late | Hatice | 2 | 2 | 4 | Repository interface; JDBC/H2 adapter + integration tests in final phase | Open |
| R-08 | Requirement change (CR-01) arrives late and breaks existing tests | Rümeysa | 2 | 2 | 4 | Impact analysis done; regression suite in CI | Open |
| R-09 | AI-generated artefacts accepted without verification | All | 2 | 3 | 6 | AI Assistance Log with verification column; each member explains own work | Open |
| R-10 | Docker image/deployment not reproducible on another machine | Furkan | 2 | 2 | 4 | Independent setup attempt by a different member in week 5 | Planned |
