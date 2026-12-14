# Usability Evaluation (NFR-02, elicitation E-3) — 14 December 2026

| Item | Value |
|---|---|
| Date / place | 14 Dec 2026, ≈ 16:00–16:20, XR Lab, Manisa Celal Bayar University |
| Participants | 3 students who are **not** members of the team (names kept by the team; available on request) |
| Facilitator | Gülsüm Ceylan |
| System | Working increment of the integration branch stack (web UI, synthetic data) |
| Tasks | T1 submit a ticket as requester; T2 find the ticket and its status; T3 view the supervisor ticket list with priorities |
| Instrument | 8-question post-task questionnaire (Turkish); answers summarised by the facilitator |
| Evidence | Photo `2026-12-14-usability-session.png`; answers below |

## Answers (summary of the group's responses)
| # | Question | Answer |
|---|---|---|
| 1 | Could you understand how to use the app the first time? | Yes; the interface is simple and could be used without help. |
| 2 | Was creating a support ticket easy? | Yes; the form fields were clear and the ticket was created quickly. |
| 3 | Could you find your ticket and its current status? | Yes, through "My tickets". |
| 4 | Were menus, buttons and texts clear? | Generally yes. Suggestion: show ticket statuses with more distinct colours. |
| 5 | Were ticket counts and priority information in the management view clear? | Yes; pending and urgent tickets could be told apart. *(Note: the dashboard with counts, SR-14, is not built yet; participants evaluated the supervisor ticket list with priority and status badges.)* |
| 6 | Any problems? | No important problem. Suggestion: a more prominent success message after a ticket is created. |
| 7 | Would you use the app for IT problems at the university? | Yes; useful to report problems and follow their resolution. |
| 8 | Usability score (1–5) | **4 / 5** — usable and clear; small visual improvements possible. |

## Result against NFR-02
NFR-02 asks that ≥ 2 of 3 non-team participants complete submit-and-find-status in ≤ 3 minutes without assistance at the first attempt.
- **Completion without assistance:** reported yes for all three (answers 1–3) → criterion met.
- **Time ≤ 3 min:** task times were **not measured** with a timer in this session → this part is **not verified**.
- **Verdict: partially verified.** Next session (KAN-42 follow-up) will record per-participant task times.

## Findings → backlog
| Finding | Action |
|---|---|
| Status colours could be more distinct | UI improvement item (Hatice/Gülsüm, deferrable) |
| Success feedback after submission could be more prominent | UI improvement item (Gülsüm) |
| Management view with counts expected | Confirms SR-14 dashboard priority (KAN-25/26, incl. overdue count requested by the client) |
