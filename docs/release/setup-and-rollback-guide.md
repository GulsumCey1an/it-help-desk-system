# Setup, Health Check and Rollback Guide (KAN-38)

Audience: a team member or instructor who did not write the code. Status: written 14 Dec 2026; **independent setup attempt performed 26–27 Dec 2026 (Rümeysa Keten) and rollback rehearsal v0.5.0 → v0.4.0 performed 28 Dec 2026 (Furkan Üstüncan)** — see §5. Updated 28 Dec with their findings.

## 1. Prerequisites
Option A (container): Docker 24+ with Compose. Option B (jar from source): Java 21 and Maven 3.9. **Option C (released jar, simplest): Java 21 or newer only.**

## 2. Start a released version
```bash
git clone https://github.com/GulsumCey1an/it-help-desk-system.git
cd it-help-desk-system
# A: released image (after the first release tag exists)
IMAGE=ghcr.io/gulsumcey1an/it-help-desk-system:v1.0.0 docker compose up -d
# A': build locally from the checked-out revision (jar first, see Dockerfile)
(cd backend && mvn -B -DskipTests package) && docker compose up -d --build
# B: jar
cd backend && mvn -B clean verify && java -jar target/it-helpdesk-backend-1.0.0.jar
```
**C: released jar (no Maven, no Docker)** — download the jar from the release page and start it from the folder that holds it:
```bash
mkdir -p ~/helpdesk && cd ~/helpdesk
curl -LO https://github.com/GulsumCey1an/it-help-desk-system/releases/download/v1.0.0/it-helpdesk-backend-1.0.0.jar
java -jar it-helpdesk-backend-1.0.0.jar
```
**IntelliJ IDEA:** open `backend/pom.xml` as a Maven project and run `HelpDeskApplication`. If the first build fails with `release version 5 not supported`, the Maven dependencies were not loaded yet: use *Maven → Reload project* (found in the independent setup attempt, 26 Dec).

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
Without Docker (released jars): stop the running version with **Ctrl+C** (port 8080 must be free), then start the previous jar **from the folder that holds it** (`java -jar it-helpdesk-backend-<previous>.jar`; running it from another folder gives `Unable to access jarfile`). Check `/actuator/info` for the version.

**Storage:** Docker Compose starts the `database` profile and keeps tickets in the volume `helpdesk-data`. A jar keeps tickets in memory; to keep them, set the profile and a folder first:
```bash
SPRING_PROFILES_ACTIVE=database HELPDESK_DATA_DIR=./data java -jar it-helpdesk-backend-1.0.0.jar
```
```powershell
$env:SPRING_PROFILES_ACTIVE="database"; $env:HELPDESK_DATA_DIR="./data"; java -jar it-helpdesk-backend-1.0.0.jar
```

**Data compatibility:** v1.0.0 creates the tables if they are missing and changes no older data. Releases before v1.0.0 ignore the volume: after a rollback they show the demo data in memory, and the stored tickets are available again when v1.0.0 is started. A later schema change must ship with a migration script and a backward-compatible step, because replacing the image does not reverse a database migration.

**Reset procedure:** `docker compose down -v` deletes the stored tickets; the next start creates the synthetic demo data. `docker compose restart helpdesk` keeps the tickets.

## 5. Records (fill in when performed)
| Date | Activity | Person (not the author) | Result / problems | Improvement made |
|---|---|---|---|---|
| 26–27 Dec 2026 | Independent setup attempt (KAN-38): Windows, IntelliJ IDEA 2024.1.1, Java 22; `main` (de13965) from IntelliJ, then released jar v0.4.0 with `java -jar` | Rümeysa Keten | Started; `/actuator/health` UP, `/actuator/info` version 0.4.0. First build failed with `release version 5 not supported` until the Maven project was reloaded | IntelliJ note and released-jar option (C) added to §1–2 |
| 28 Dec 2026 | Rollback rehearsal v0.5.0 → v0.4.0 (KAN-38): macOS, released jars, `java -jar` | Furkan Üstüncan (author of the guide; the rehearsal checks the procedure, the independent attempt is the row above) | 15:01:44 v0.5.0: info `0.5.0`, health UP, `POST /api/tickets/escalations` 200. 15:04:26 after rollback: info `0.4.0`, health UP, escalation endpoint 405 (feature absent, so the previous version really runs). ≈ 3 min. First start of v0.4.0 failed with `Unable to access jarfile` (wrong folder) | Jar rollback steps added to §4 |
