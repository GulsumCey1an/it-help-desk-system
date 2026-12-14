# Evidence Index — IT Help Desk and Service Request Workflow

Kanban team: Gülsüm Ceylan · Furkan Üstüncan · Rümeysa Keten · Hatice Nur Filizoğlu — Manisa Celal Bayar University, Software Engineering 2026 Fall.
Status: **week-3 draft (14 Dec 2026)**. Final release tag and source revision will be added at week 6.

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
| Client feedback | none yet — KAN-41 |
| Deployment / setup guide | not yet — KAN-36, KAN-38 |

## Run locally
```
cd backend
mvn clean verify          # build + all tests + coverage report (target/site/jacoco)
java -jar target/it-helpdesk-backend-1.0.0-SNAPSHOT.jar
# open http://localhost:8080 and choose a synthetic user in "Acting as"
```
