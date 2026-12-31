# Initial NFR Measurements — Week 3

| NFR | Check performed | Conditions | Result | Verdict |
|---|---|---|---|---|
| NFR-03 Access control | Automated tests: IT03 (foreign ticket → 403, no data), IT04 (requester assign → 403, ticket unchanged), IT05 (no/unknown user → 401), AT02, AT03, `TicketVisibilityServiceTest`, UI journey ("another requester cannot see the new ticket") | CI run of `3f2426d` | All pass. Covered operations: view other's ticket, list, assign. Not yet covered: transitions, classification (not implemented) | Partially verified |
| NFR-04 ID integrity | `concurrentAllocationNeverReturnsTheSameIdentifierTwice_SR05_NFR04`: 10 threads × 100 IDs | CI runner, JUnit | 1,000 distinct IDs | Verified at generator level; end-to-end concurrent HTTP submissions not yet measured |
| NFR-05 Coverage / build time | JaCoCo `jacoco.csv`, CI run of `3f2426d` | All tests (29) | Core (domain + service) **94.6 % lines (123/130)**, 74.4 % branches; all code 87.3 % lines. Build job ≈ 30–40 s | Meets ≥ 80 % now; must be kept as rules are added |
| NFR-07 Synthetic data | Review of seed users (`InMemoryUserDirectory`) and demo tickets: `example.edu` addresses, invented names | Code review | No real personal data | Verified |
| NFR-01 Performance | `PerformanceNfr01Test`: 1,000 stored tickets, 20 warm-up + 200 measured requests each | CI runner ubuntu-latest, in-process (MockMvc), run 49298183720 | POST p95 1.5 ms; GET (supervisor, all tickets) p95 11.5 ms; threshold 300 ms | Verified, on `main` and in release v0.4.0 (PR #19); excludes network/browser time |
| NFR-02 Usability | Session with 3 non-team students, tasks T1–T3, 8-question survey (`usability/2026-12-14-usability-evaluation.md`) | 14 Dec, XR Lab, working increment | All three completed submit-and-find-status without help; score 4/5; task times not timed | Partially verified — timed session planned (KAN-42) |
| NFR-06 Health | CI job `docker-image`: container reaches `healthy` and `/actuator/health` returns UP | GitHub runner, image from tested jar | `healthy` within ≈ 6–10 s (start period 40 s); runs 49279322129, 49281014555 | Verified, on `main`; release run 49326884625 |

Current figures at release v0.4.0 (run 49326884625): 60 tests; core (domain + service) **95.0 % lines (211/222)**, 78.5 % branches; all code 89.4 % lines (305/341).

## Update 29 Dec 2026 (v1.0.0 candidate)
| NFR | Check | Conditions | Result |
|---|---|---|---|
| NFR-01 | `PerformanceNfr01Test` with the `database` profile | Local Windows PC, in-process, 1,000 stored tickets | POST p95 1.8 ms; GET (supervisor, all tickets) p95 25.3 ms; threshold 300 ms |
| NFR-03 | IT13, IT14, `TicketTransitionMatrixTest` | Local run, revision `faa6cd3` | Transitions and workload counts now covered |
| NFR-05 | JaCoCo | Local run, revision `faa6cd3`, 122 tests | Core 96.8 % lines (300/310) |

## Update 31 Dec 2026
| NFR | Check | Conditions | Result |
|---|---|---|---|
| NFR-02 | Timed session, 3 non-team participants, submit and find status | Release v1.0.0, 30 Dec | 1:26, 2:08, 0:36; 1 of 3 found the own ticket: **not met**. Cause D-12 fixed in v1.0.1 |
| NFR-02 | Single tasks T1, T2, T3, one participant each | 31 Dec | 2:58, 0:55, 1:33; supporting evidence only |
| NFR-02 | Repetition of the complete task, 3 non-team participants | v1.0.1, 31 Dec, evening | 3 of 3 found the own ticket; reported times 0:54, 1:28, 2:17: **met by the team's account**. The program log was not saved |
