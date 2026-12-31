# Evidence Index — IT Help Desk and Service Request Workflow

Kanban team: Gülsüm Ceylan · Furkan Üstüncan · Rümeysa Keten · Hatice Nur Filizoğlu — Manisa Celal Bayar University, Software Engineering 2026 Fall.
Final assessment: release tag **v1.0.1**; source revision `151673d`, CI run 52983449390. Earlier releases: v1.0.0 (`4f5ea89`, CI run 52609658049), v0.5.0 (`0f05a43`, CI run 52289660962), v0.4.0 (`00f3d76`, CI run 49326884625).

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
| UML and architecture | `design/README.md`, `design/uml/` |
| TDD cycles | `tdd/tdd-evidence.md`, CI extracts in `tdd/evidence/` |
| Tests | `backend/src/test/java` (unit, service, `web` integration, `acceptance`), `e2e/ui-journey.mjs` |
| CI history | https://github.com/GulsumCey1an/it-help-desk-system/actions |
| Coverage / NFR checks | `quality/nfr-measurements.md` |
| Defects, fault injection | `quality/defect-log.md`, `quality/fault-injection.md` |
| Screenshots (from CI UI journey, real running build) | `evidence/screenshots/` |
| External dependencies and licences | `release/dependencies.md` |
| AI assistance | `ai-assistance-log.md` |
| **Final report** | `reports/Final_Report_EN.pdf` (English), `reports/Final_Rapor_TR.pdf` (Turkish) |
| Client acceptance (29 Dec session, 31 Dec follow-up) | `requirements/client/final-acceptance-session.md` |
| Quick-start guide | `README.md` in the repository root |
| Week-3 integrated progress report | `reports/Week3_Integrated_Progress_Report.pdf` (+ .docx) |
| Client feedback (role-player, 14 Dec) | `requirements/client/2026-12-14-role-player-review.md` (+ photo) |
| Usability session (14 Dec) | `quality/usability/2026-12-14-usability-evaluation.md` (+ photo) |
| Timed usability sessions (30–31 Dec) | `quality/usability/2026-12-30-timed-usability-session.md` |
| Team meeting (14 Dec) | `process/meetings/2026-12-14-team-meeting.md` (+ photo) |
| Releases | https://github.com/GulsumCey1an/it-help-desk-system/releases · images `ghcr.io/gulsumcey1an/it-help-desk-system:<tag>` |
| Deployment / setup and rollback guide | `release/setup-and-rollback-guide.md`, `release/release-process.md` |

## Run locally
```
cd backend
mvn clean verify          # build + all tests + coverage report (target/site/jacoco)
java -jar target/it-helpdesk-backend-1.0.1.jar
# open http://localhost:8080 and choose a synthetic user in "Acting as"
```
