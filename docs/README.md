# Evidence Index — IT Help Desk and Service Request Workflow

Kanban team: Gülsüm Ceylan · Furkan Üstüncan · Rümeysa Keten · Hatice Nur Filizoğlu — Manisa Celal Bayar University, Software Engineering 2026 Fall.
Status: **week 3 (14 Dec 2026, 19:40)** — release **v0.4.0** (tag on `00f3d76`, CI run 49326884625). Final release tag and source revision will be added at week 6.

| Area | Evidence |
|---|---|
| Repository | https://github.com/GulsumCey1an/it-help-desk-system (public) |
| Board | Jira project KAN, board "KAN board" — https://it-help-desk-team.atlassian.net |
| Compliance check | `compliance-matrix.md` |
| Kanban policies, DoD, WIP | `process/kanban-process.md` |
| Flow metrics, bottleneck | `process/kanban-metrics.md` |
| Process improvements | `process/process-improvement-log.md` |
| Contributions | `process/contribution-records.md` |
| SRS | `requirements/srs.md` |
| Elicitation | `requirements/elicitation.md` |
| Validation | `requirements/validation-log.md` |
| Change log | `requirements/change-log.md` |
| Risk register | `requirements/risk-register.md` |
| Traceability | `requirements/traceability-matrix.md` |
| UML and architecture | `design/README.md`, `design/uml/*.png` |
| TDD cycles | `tdd/tdd-evidence.md`, CI extracts in `tdd/evidence/` |
| Tests | `backend/src/test/java` (unit, service, `web` integration, `acceptance`), `e2e/ui-journey.mjs` |
| CI history | https://github.com/GulsumCey1an/it-help-desk-system/actions |
| Coverage / NFR checks | `quality/nfr-measurements.md` |
| Defects | `quality/defect-log.md` |
| Screenshots (from CI UI journey, real running build) | `evidence/screenshots/` |
| AI assistance | `ai-assistance-log.md` |
| Week-3 integrated progress report | `reports/Week3_Integrated_Progress_Report.pdf` (+ .docx) |
| Client feedback (role-player, 14 Dec) | `requirements/client/2026-12-14-role-player-review.md` (+ photo) |
| Usability session (14 Dec) | `quality/usability/2026-12-14-usability-evaluation.md` (+ photo) |
| Team meeting (14 Dec) | `process/meetings/2026-12-14-team-meeting.md` (+ photo) |
| Release v0.4.0 | https://github.com/GulsumCey1an/it-help-desk-system/releases/tag/v0.4.0 · image `ghcr.io/gulsumcey1an/it-help-desk-system:v0.4.0` |
| Deployment / setup and rollback guide | `release/setup-and-rollback-guide.md`, `release/release-process.md` (rehearsal pending, KAN-38) |

## Run locally
```
cd backend
mvn clean verify          # build + all tests + coverage report (target/site/jacoco)
java -jar target/it-helpdesk-backend-0.4.0.jar
# open http://localhost:8080 and choose a synthetic user in "Acting as"
```
