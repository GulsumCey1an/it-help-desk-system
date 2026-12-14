# Process Improvement Log

Only actions actually taken are recorded; "effect" is filled in when measured.

| ID | Date | Observation (evidence) | Action | Before | After / effect | Status |
|---|---|---|---|---|---|---|
| PI-1 | 14 Dec 2026 | PR #3 and PR #4 merged with no review; Review column never used (Jira changelog, PR history) | DoD v1.0 + exit policies (`kanban-process.md`); KAN-5/12/14 returned; reviewers requested; branch protection proposed | 0 of 2 merged feature PRs reviewed | **Measured 14 Dec 15:00: not effective yet** — PR #9 and #10 were again merged by their author without review (0 of 4 merged feature PRs reviewed). Next action: branch protection by the repository owner (KAN-37, release-process.md §4) | Action taken; effect negative so far |
| PI-2 | 14 Dec 2026 | Red commits `bd1435e`, `757ecb5` had no CI run: Red, Green and Refactor were pushed in one go, so failure output was not attributable | Rule: push RED alone, wait for failing CI, then GREEN. Applied in G1–G4 | 0 of 2 Red revisions with own CI run | 4 of 4 new Red revisions with own CI run (`tdd-evidence.md`) | Done (before/after evidence) |
| PI-3 | 14 Dec 2026 | Board transitions done in batches after the work (10 Dec 01:22–01:27; 14 Dec 11:51–12:00) | Policy: transition when branch created / PR opened | Cycle time of KAN-14 = 0 min | Re-measure at week 4 | Action taken |
| PI-4 | 14 Dec 2026 | Build artefacts (`target/`) committed in `dfd2273` | `.gitignore` extended by Hatice in `a2b64fc` | `target/` in commit | No build output in later commits | Done |
| PI-5 | 14 Dec 2026 | Docker image build failed on Maven Central rate limit (D-09) although the tested jar already existed | Build once, deploy the tested artifact: the image copies the jar from the test job | Image rebuilt the application (run 49280620889 failed) | Image built from the tested jar; 3 consecutive green container smoke tests (runs 49281014555, 49281020371, 49281026402) | Done (before/after evidence) |
| PI-6 | 14 Dec 2026 | Coverage was only reported, never enforced | JaCoCo coverage gate (domain/service ≥ 80 % lines) in `verify` | No gate | Gate active; controlled exercise with 99 % fails the build (run 49280136371) | Done |
| PI-7 | 14 Dec 2026 | Board showed 6 Done items without review; 0 reviews on 17 PRs | Team meeting: DoD accepted by all, items returned to Review, Review-full pull rule, every PR reviewed by another member | 0 reviewed PRs (15:15) | 4 reviews posted by 16:25 (PR #5–#8, Furkan); effect on merge behaviour to be measured week 4 | Action taken |
