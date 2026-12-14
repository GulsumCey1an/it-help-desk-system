# Kanban Flow Metrics — Week 3 checkpoint

Data source: Jira changelog of project KAN, read on **14 Dec 2026 ≈13:15 (UTC+3)** through the Jira API. Definitions in `kanban-process.md` §7 (cycle time = first transition into In Progress → first transition into Done). Epics are excluded. No value below is estimated.

## 1. Raw transition data
| Item | Created | → Ready | → In Progress (start) | → Done (first) | Later correction (14 Dec, DoD audit) |
|---|---|---|---|---|---|
| KAN-5 Submit ticket | 04 Dec 10:50 | 10 Dec 01:22 | 10 Dec 01:22 | 14 Dec 11:51 | → In Progress (AC4 unique ID missing, no review) |
| KAN-12 Assign ticket | 06 Dec 16:30 | 10 Dec 01:23 | 14 Dec 11:52 | 14 Dec 12:00 | → Review (no peer review) |
| KAN-14 Assignment permissions | 06 Dec 16:32 | 10 Dec 01:23 | 14 Dec 12:00 | 14 Dec 12:00 | → Review (no peer review) |
| KAN-28 Audit + week-3 report | 07 Dec 12:59 | — | 10 Dec 01:23 | — | still In Progress |
| KAN-6, KAN-9, KAN-16 | 04–06 Dec | 10 Dec 01:23 | — | — | Ready |
| Others (KAN-8, 10, 13, 18, 19, 21–23, 25–27) | 06 Dec | — | — | — | Backlog |

## 2. Metrics
| Metric | Value | Comment |
|---|---|---|
| Throughput, week 49 (30 Nov–6 Dec) | 0 | Backlog creation only |
| Throughput, week 50 (7–13 Dec) | 0 | Code existed only on an unmerged branch (`feature/ticket-workflow`, 7 Dec) |
| Throughput, week 51 (14 Dec, so far) | 3 recorded → **0 that meet the DoD** | All 3 were returned by the DoD audit |
| Cycle time KAN-5 | 4 d 10 h 29 min (106.5 h) | Started 10 Dec, but the first commit for it is from 14 Dec 11:34 → most of the time was waiting, not working |
| Cycle time KAN-12 | 8 min | Moved after the code was already written |
| Cycle time KAN-14 | 0 min | Ready → In Progress → Done in the same minute |
| Work item age KAN-28 | 4 d 11 h 52 min | Oldest active item |
| Work item age KAN-5 (since original start) | 4 d 11 h 53 min | Reopened |
| WIP (In Progress + Review), 10–13 Dec | 2 (KAN-5, KAN-28) | at In Progress limit 2 |
| WIP after audit, 14 Dec 13:15 | In Progress 2 (KAN-5, KAN-28); Review 2 (KAN-12, KAN-14) | at both limits |

## 3. Interpretation and bottleneck analysis
**B-1 Review stage bypassed (observed).** The board has a Review column with limit 2, but until 14 Dec no item ever entered it: PR #3 and PR #4 were merged by their author with no review, and Jira items jumped from In Progress to Done. The near-zero cycle times of KAN-12/KAN-14 are therefore an artefact of updating Jira *after* the work, not evidence of fast flow, and the 106 h of KAN-5 is mostly waiting.
*Action taken (14 Dec):* items returned to Review/In Progress; DoD v1.0 and explicit exit policies written; post-merge reviews requested from Furkan (PR #4) and Rümeysa (KAN-14); proposal to enable branch protection on `main` (1 approval + green CI). *Effect to measure:* share of merged PRs with a non-author review; Review-column dwell time next checkpoint.

**B-2 Review capacity now limits flow (expected for the next days).** With the new policy, 4 more items (KAN-5/6 code, KAN-30 requirements, KAN-31 integration) are ready for review while Review already holds 2 → the Review limit is the constraint. Policy: no member pulls new In Progress work while Review is full; each member reviews at least one PR from their own account first.

**Board hygiene finding.** Jira transitions were made in batches (10 Dec 01:22–01:27 and 14 Dec 11:51–12:00) rather than when work actually started, which makes cycle time unreliable. Policy added: move an item when its branch is created (start) and when its PR is opened (Review).

Metrics will be recomputed from the changelog at the week-4 and week-6 checkpoints for before/after comparison.
