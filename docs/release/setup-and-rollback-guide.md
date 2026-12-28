# Setup, Health Check and Rollback Guide (KAN-38)

Audience: a team member or instructor who did not write the code. Status: **written 14 Dec 2026; the independent setup attempt and the rollback rehearsal have not been performed yet** — record them in §5.

## 1. Prerequisites
Option A (container): Docker 24+ with Compose. Option B (jar): Java 21 and Maven 3.9.

## 2. Start a released version
```bash
git clone https://github.com/GulsumCey1an/it-help-desk-system.git
cd it-help-desk-system
# A: released image (after the first release tag exists)
IMAGE=ghcr.io/gulsumcey1an/it-help-desk-system:v0.4.0 docker compose up -d
# A': build locally from the checked-out revision (jar first, see Dockerfile)
(cd backend && mvn -B -DskipTests package) && docker compose up -d --build
# B: jar
cd backend && mvn -B clean verify && java -jar target/it-helpdesk-backend-0.5.0.jar
```
Open http://localhost:8080 and choose a synthetic user under "Acting as". Data are synthetic; no configuration secrets are needed.

## 3. Health check / smoke test
```bash
curl -fsS http://localhost:8080/actuator/health      # {"status":"UP",...}
curl -fsS http://localhost:8080/actuator/info        # application name and version
curl -fsS -H 'X-User-Id: 20' http://localhost:8080/api/tickets   # supervisor list (demo tickets)
docker compose ps                                     # STATUS shows (healthy)
docker compose logs --tail 50 helpdesk                # rejected requests are logged as WARN without bodies
```

## 4. Rollback to the previous release
```bash
IMAGE=ghcr.io/gulsumcey1an/it-help-desk-system:<previous tag> docker compose up -d
curl -fsS http://localhost:8080/actuator/health && curl -fsS http://localhost:8080/actuator/info
```
**Data compatibility:** the current increment keeps tickets in memory; a restart or rollback resets them to the synthetic demo data, so there is no schema to migrate back. When relational persistence (KAN-40) is introduced, every schema change must ship with a migration script and a documented backward-compatible step, because replacing the image does not reverse a database migration.

**Reset procedure:** `docker compose restart helpdesk` recreates the synthetic demo data.

## 5. Records (fill in when performed)
| Date | Activity | Person (not the author) | Result / problems | Improvement made |
|---|---|---|---|---|
| — | Independent setup attempt | — | — | — |
| — | Rollback rehearsal v0.5.0 → v0.4.0 (KAN-38) | — | — | — |
