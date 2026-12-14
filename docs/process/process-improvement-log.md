# Process Improvement Log

Only actions actually taken are recorded; "effect" is filled in when measured.

| ID | Date | Observation (evidence) | Action | Before | After / effect | Status |
|---|---|---|---|---|---|---|
| PI-1 | 14 Dec 2026 | PR #3 and PR #4 merged with no review; Review column never used (Jira changelog, PR history) | DoD v1.0 + exit policies (`kanban-process.md`); KAN-5/12/14 returned; reviewers requested; branch protection proposed | 0 of 2 merged feature PRs reviewed | To measure at week 4: reviewed share of merged PRs (target 100 %) | Action taken; effect pending |
| PI-2 | 14 Dec 2026 | Red commits `bd1435e`, `757ecb5` had no CI run: Red, Green and Refactor were pushed in one go, so failure output was not attributable | Rule: push RED alone, wait for failing CI, then GREEN. Applied in G1–G4 | 0 of 2 Red revisions with own CI run | 4 of 4 new Red revisions with own CI run (`tdd-evidence.md`) | Done (before/after evidence) |
| PI-3 | 14 Dec 2026 | Board transitions done in batches after the work (10 Dec 01:22–01:27; 14 Dec 11:51–12:00) | Policy: transition when branch created / PR opened | Cycle time of KAN-14 = 0 min | Re-measure at week 4 | Action taken |
| PI-4 | 14 Dec 2026 | Build artefacts (`target/`) committed in `dfd2273` | `.gitignore` extended by Hatice in `a2b64fc` | `target/` in commit | No build output in later commits | Done |
