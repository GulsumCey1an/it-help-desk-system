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

## 4. Update 14 Dec 2026, 19:30 (after reviews, merges and board reconciliation)
Source: Jira changelog read 19:30. Cycle time = first transition into In Progress → transition into Done that meets the DoD (reviewed, merged, CI green); earlier moves to Done without review are not counted.

| Metric | Value |
|---|---|
| Throughput week 51 (to 14 Dec 19:30) | **18 items Done by the DoD**: KAN-5, 6, 8, 9, 10, 12, 13, 14, 30, 31, 32, 33, 35, 36, 37, 39, 41, 48 |
| Cycle time, items started 14 Dec | KAN-33 4 h 44 min; KAN-35 4 h 39 min; KAN-9 4 h 36 min; KAN-36 4 h 30 min; KAN-37 4 h 25 min; KAN-13 4 h 21 min; KAN-6/30/31/32 ≈ 6 h — median ≈ 4 h 40 min |
| Cycle time KAN-5 | 4 d 18 h (10 Dec 01:22 → 14 Dec 19:16) |
| Time in Review (Furkan's items) | ≈ 4 h 20–40 min of ≈ 4 h 40 min — development 5–64 min, the rest waiting for review |
| WIP at 19:30 | In Progress 1 (KAN-28); Review 4 (limit 2): KAN-16, 18, 19 blocked by KAN-47 (D-06/D-07), KAN-42 waiting for NFR-02 timing; Ready 0 |
| Oldest active item | KAN-28, 4 d 17 h (closes with the week-3 report) |

**B-2 result.** The Review queue (10 at 15:15) was the constraint. After the team meeting's pull rule and peer-review decision, 14 PRs were approved and merged within 32 minutes (18:15–18:47) and branch protection was enabled. Review fell to 4; three of these are blocked by one defect item, so **KAN-47 is pulled first on 15 Dec** (blocked-work policy: split or return to Ready if blocked > 2 days).

## 5. Final phase, 14–28 Dec 2026
Sources: Jira changelog and GitHub pull request history, read on 29 Dec 2026. Times are UTC+3. An item counts as Done when its Jira card is Done **and** its pull request is merged; the later of the two times is used.

| Item | Start (In Progress) | Done | Cycle time | Note |
|---|---|---|---|---|
| KAN-16 | 14 Dec 13:26 | 21 Dec 11:31 | 6 d 22 h | Card moved to Done on 19 Dec, before the merge |
| KAN-28 | 10 Dec 01:23 | 22 Dec 11:00 | 12 d 10 h | Card moved to Done on 21 Dec, before the merge |
| KAN-25 | 21 Dec 14:31 | 23 Dec 01:43 | 1 d 11 h | |
| KAN-26 | 22 Dec 00:37 | 23 Dec 01:43 | 1 d 1 h | |
| KAN-40 | 22 Dec 01:05 | 26 Dec 16:59 | 4 d 16 h | Card moved to Done on 25 Dec, before the merge |
| KAN-21 | not recorded | 23 Dec 02:20 | – | Never entered In Progress |
| KAN-27 | not recorded | 28 Dec 15:22 | – | Card moved to Done on 26 Dec while changes were requested |
| KAN-34 | not recorded | 28 Dec 15:16 | – | Moved from Backlog to Review |
| KAN-38 | not recorded | 28 Dec 15:23 | – | Moved from Backlog to Review |

| Metric | Value |
|---|---|
| Throughput | Week 51 (14–20 Dec): 18; week 52 (21–27 Dec): 6; week 53 (28 Dec only): 3 |
| Median cycle time (5 items with a recorded start) | 4 d 16 h |
| Pull request open → merged (9 PRs merged after 14 Dec) | Median 1 d 22 h; shortest 17 min (#34), longest 7 d 16 h (#21) |
| WIP on 29 Dec | In Progress 2 (KAN-43, KAN-46); Review 2 (KAN-18, KAN-47); both at the limit |

**Interpretation.**
- **Review is still the bottleneck.** On 14 December the team reviewed together and items waited about 4 h 30 min. Later, with members working at different times, the median wait was almost two days. WIP limits reduced the queue but did not make reviews faster.
- **PI-3 was only partly effective.** Four items have no recorded start, and four cards were moved to Done before their merge. The cycle times above are therefore reported from the merge, not from the card.
- **Next time:** agree on a daily review slot and move a card to Done only from the merged pull request.

## 6. Last days, 29–31 Dec 2026
Source: Jira and GitHub, read on 31 Dec 2026, 16:45 (UTC+3).

| Metric | Value |
|---|---|
| Items Done | 8: KAN-18, KAN-43 (29 Dec); KAN-19, 22, 23, 42, 47, 49 (31 Dec) |
| Pull request open → merged | #35: 46 min; #36: 3 h 30 min; #37: 13 h 44 min |
| WIP on 31 Dec | In Progress 2 (KAN-45, KAN-46); Review 1 (KAN-44): within the limits |

KAN-19, 22 and 23 were moved from Backlog to Done after their code was already merged with KAN-47, so they have no recorded start and no cycle time.

KAN-49 was moved from Ready to Done at 16:32 on 31 Dec, one minute before its merge (16:33), and was never in In Progress or Review. It is the fifth card moved to Done early (see PI-3).

After this reading, KAN-46 was moved to Done on 31 Dec at 17:46 (started 28 Dec 15:09, cycle time 3 d 3 h). It is a preparation task without a pull request.
