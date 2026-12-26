# IT Help Desk and Service Request Workflow
Software Engineering 2026 Fall semester project: a small help desk for a university IT unit, developed with Kanban, TDD and CI/CD.

Team: Gülsüm Ceylan · Furkan Üstüncan · Hatice Nur Filizoğlu · Rümeysa Keten

## What it does
Requesters submit and track tickets. A supervisor classifies and assigns them, and technicians start and resolve them. Response deadlines depend on priority, and every state change is recorded in an audit trail.

## Quick start
Requires Docker 24+ with Compose.
```bash
git clone https://github.com/GulsumCey1an/it-help-desk-system.git
cd it-help-desk-system
IMAGE=ghcr.io/gulsumcey1an/it-help-desk-system:v0.4.0 docker compose up -d
```
Open http://localhost:8080 and choose a synthetic user under "Acting as":

| User | Role |
|---|---|
| Elif Demir, Can Aksoy | Requester |
| Selin Kara | Supervisor |
| Mert Yildiz, Deniz Acar | Technician |

Running from source, health check and rollback: [setup and rollback guide](docs/release/setup-and-rollback-guide.md).

## Known limitations
- Tickets are kept in memory; a restart restores the synthetic demo data. The H2/JDBC adapter is tested but not yet used by the running application.
- Start, resolve, close, reopen and the dashboard counts are available through the API but not yet in the web page.
- Identity is simulated with an `X-User-Id` header; there is no real login.

## Documentation
All project evidence is linked from the [evidence index](docs/README.md).
