# AI Assistance Log

Course rule: record purpose and important outputs adopted from generative AI; verify them and note substantial corrections. Never fabricate meetings, commits, TDD failures, reviews or pipeline runs.

| Date | Member / session | Tool | Purpose | Output adopted | Verification / corrections |
|---|---|---|---|---|---|
| 2026-12-07 | Gülsüm | ChatGPT | Course requirements analysis and project planning | Draft scope, stack, Kanban policies and evidence recovery plan in `project-baseline.md` | Team review pending; check against assignment and current backlog. |
| 2026-12-14 | Gülsüm (session under Gülsüm's GitHub/Jira accounts) | ChatGPT | Audit of repository and Jira | List of findings (missing ticket ID, no PR reviews, Java version difference, unverified Red) | Re-checked on 14 Dec by Claude: Java version is now consistent (21 in `pom.xml` and CI); other findings confirmed. |
| 2026-12-14 | Gülsüm (same accounts) | Claude (Anthropic) | Audit of spec vs. repo/Jira; compliance matrix | `docs/compliance-matrix.md` | Each "Verified" row links to a commit, CI run or Jira key that was opened during the audit. |
| 2026-12-14 | Gülsüm | Claude | Requirements baseline drafting | SRS v1.0, elicitation record, decision tables, scenarios, RTM, change log, risk register, validation log | Requirement IDs aligned with existing test names; facts about code checked against the source. Elicitation interview and independent review explicitly marked **not held**. Team must review (KAN-30). |
| 2026-12-14 | Gülsüm | Claude | TDD cycles G1–G4 and integration KAN-31 (code, tests, UI, CI steps) | Commits `c169e89`…`3f2426d`, `26b87d0` | Every Red/Green outcome is the real GitHub Actions output for that commit (links in `tdd/tdd-evidence.md`). Tests were written before the implementation in each cycle; API-only scaffolds are declared in the Red commit messages. Corrections made after CI feedback: D-04 (UI layout), D-05 (CI awk syntax). Gülsüm must be able to explain each change. |
| 2026-12-14 | Gülsüm | Claude | Kanban policy, metrics from Jira changelog, improvement log, week-3 report | `process/*.md`, report DOCX/PDF | Metrics computed from the Jira changelog values shown in `kanban-metrics.md`; no metric estimated. Policy v1.0 still needs team confirmation. |
| 2026-12-14 | Gülsüm | Claude | Jira housekeeping and final-phase plan | KAN-5 reopened; KAN-12/14 to Review with comments; KAN-29…KAN-46 created; owners/due dates set | Ownership follows the team's agreed module split; members should confirm or adjust their items. |

Record further assistance and actual verification here. Do not mark pending reviews as completed.
