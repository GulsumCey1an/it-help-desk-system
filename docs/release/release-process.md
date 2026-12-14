# Release and Integration Policy (KAN-37)

Owner: Furkan Üstüncan. Version 1.0 — 14 Dec 2026.

## 1. Integration policy for `main`
| Rule | How it is enforced |
|---|---|
| Every feature/bug-fix change reaches `main` through a pull request | Branch protection (to be enabled by the repository owner, see §4) |
| At least **1 approving review by a member other than the author** | Branch protection "Require a pull request before merging → 1 approval"; until enabled: team policy, checked at each coordination meeting |
| CI job `test-and-coverage` must be green | Branch protection "Require status checks to pass" |
| No force pushes, no deletion of `main` | Branch protection defaults |
| Emergency exception | Only for a broken `main`; documented in the PR and followed by a review within 24 h |

Observed before this policy: PR #3, #4, #9, #10 were merged by their author without review (process improvement PI-1).

## 2. Pipeline gates (`.github/workflows/ci.yml`)
1. `test-and-coverage`: `mvn verify` = compile → unit, service, integration and acceptance tests → JaCoCo report → **coverage gate** (`com.helpdesk.domain` and `com.helpdesk.service` ≥ 80 % lines, build fails otherwise) → jar.
2. `ui-journey`: starts the jar, browser journey test. Runs only if (1) passed.
3. `docker-image`: builds the image, runs it, waits for `healthy`, smoke-tests the API. Runs only if (1) passed. Pushes `ghcr.io/gulsumcey1an/it-help-desk-system:sha-<commit>` from `main` and `:<tag>` from release tags.
4. `release`: only for `v*` tags and only if (1)–(3) passed; creates a GitHub release with the jar.

A failing step stops every step that depends on it. Evidence: run 49279024642 (D-08) failed in (1) and (2)–(3) were skipped.

## 3. Versioning and release steps
Semantic versions `MAJOR.MINOR.PATCH`; `0.x` until the final acceptance. The version in `backend/pom.xml` is the version of the next release (0.4.0 = week-4 increment).

1. All PRs for the release reviewed and merged; CI on `main` green.
2. `git tag -a v0.4.0 -m "Week-4 increment: <Jira keys>" <commit on main>` and `git push origin v0.4.0`.
3. The tag pipeline publishes the GitHub release and the image `:v0.4.0`.
4. Record tag, commit, CI run and Jira keys in `docs/README.md` (evidence index).
5. Bump `pom.xml` to the next version in the next PR.

## 4. Branch protection — action for the repository owner (Gülsüm)
Only the owner (admin) can enable it: GitHub → repository → **Settings → Branches → Add branch ruleset** (or *Add rule*) for `main`:
- Require a pull request before merging, required approvals **1**
- Require status checks to pass: **test-and-coverage**
- Block force pushes

Status on 14 Dec 2026: **not enabled** (Furkan's account has no admin rights).
