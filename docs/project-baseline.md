# IT Help Desk and Service Request Workflow
**Draft for team review — 2026-12-07.** This document records a proposed baseline, not evidence of earlier implementation.

## Scope
A university IT help desk (simulated client, pending confirmation). Requesters submit and track tickets; technicians classify, assign and resolve them; a service manager monitors progress and deadlines. Core capabilities: ticket creation/tracking, classification, assignment, controlled status transitions, resolution/reopening and dashboard. External email and automatic diagnosis are deferred.

## Proposed stack
Java, Spring Boot, Maven, JUnit 5, relational database, Docker and GitHub Actions. Validate versions and feasibility before adoption.

## Kanban policies
Backlog → Ready → In Progress → Review → Done. Proposed limits: Ready 4, In Progress 3, Review 2. Ready requires acceptance criteria and dependencies identified. In Progress starts cycle time; blocked items remain counted in WIP with reason and owner. Review requires implementation and tests; Done requires peer review, passing CI, acceptance criteria and updated documentation. Measure throughput weekly, cycle time from first In Progress to Done, age from first In Progress to now, and active WIP daily. Review breaches and bottlenecks weekly.

## Evidence baseline
Jira project KAN contains existing product backlog items KAN-4 through KAN-27 (excluding KAN-17). KAN-28 tracks evidence recovery and the mandatory week-three progress report. The shared Git repository was created on December 7; earlier work and contributions must be corroborated by authentic existing materials. No historical tests, meetings or commits are claimed here.

## Delivery checkpoints
- Immediate: confirm client/role-player, initial requirements, existing evidence, stack and team policies; prepare week-three report.
- December 8–13: tested core workflow, CI checks, approved rule-change and regression evidence.
- December 14–20: integration, acceptance and NFR checks, deployment and recovery rehearsal.
- December 21–31: final release, evidence index, client acceptance and individual defense preparation.

## Required team verification
Every member contributes requirements, implementation, tests and peer review. Record AI assistance and substantive corrections. Store student IDs and other personal information only in private course submissions. Maintain an evidence index linking genuine revisions, Jira items, test outputs, feedback and release tags.
