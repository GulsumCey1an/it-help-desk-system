# Initial NFR Measurements — Week 3

| NFR | Check performed | Conditions | Result | Verdict |
|---|---|---|---|---|
| NFR-03 Access control | Automated tests: IT03 (foreign ticket → 403, no data), IT04 (requester assign → 403, ticket unchanged), IT05 (no/unknown user → 401), AT02, AT03, `TicketVisibilityServiceTest`, UI journey ("another requester cannot see the new ticket") | CI run of `3f2426d` | All pass. Covered operations: view other's ticket, list, assign. Not yet covered: transitions, classification (not implemented) | Partially verified |
| NFR-04 ID integrity | `concurrentAllocationNeverReturnsTheSameIdentifierTwice_SR05_NFR04`: 10 threads × 100 IDs | CI runner, JUnit | 1,000 distinct IDs | Verified at generator level; end-to-end concurrent HTTP submissions not yet measured |
| NFR-05 Coverage / build time | JaCoCo `jacoco.csv`, CI run of `3f2426d` | All tests (29) | Core (domain + service) **94.6 % lines (123/130)**, 74.4 % branches; all code 87.3 % lines. Build job ≈ 30–40 s | Meets ≥ 80 % now; must be kept as rules are added |
| NFR-07 Synthetic data | Review of seed users (`InMemoryUserDirectory`) and demo tickets: `example.edu` addresses, invented names | Code review | No real personal data | Verified |
| NFR-01 Performance | `PerformanceNfr01Test`: 1,000 stored tickets, 20 warm-up + 200 measured requests each | CI runner ubuntu-latest, in-process (MockMvc), run 49298183720 | POST p95 1.5 ms; GET (supervisor, all tickets) p95 11.5 ms; threshold 300 ms | Verified on branch (PR #19); excludes network/browser time |
| NFR-02 Usability | Not yet measured; needs 3 non-team participants | — | — | Planned (E-3) |
| NFR-06 Health | CI job `docker-image`: container reaches `healthy` and `/actuator/health` returns UP | GitHub runner, image from tested jar | `healthy` within ≈ 6–10 s (start period 40 s); runs 49279322129, 49281014555 | Verified on branch (PR #14) |
