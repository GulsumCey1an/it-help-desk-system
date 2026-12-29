# External Dependencies and Licences

Direct dependencies on 29 Dec 2026. Exact versions are fixed in `backend/pom.xml` and `e2e/package.json`; Spring Boot manages the versions of its own libraries.

| Component | Version | Licence | Use |
|---|---|---|---|
| Spring Boot (web, actuator, jdbc) | 3.3.5 | Apache-2.0 | Application |
| H2 Database | 2.2.224 | MPL-2.0 or EPL-1.0 | Ticket database (`database` profile) and its tests |
| JUnit 5 (Jupiter) | 5.10.5 | EPL-2.0 | Tests only |
| JaCoCo Maven plugin | 0.8.12 | EPL-2.0 | Coverage gate, build only |
| playwright-core | 1.48.2 | Apache-2.0 | Browser journey, tests only |
| Eclipse Temurin JRE image | 21 | See the image page on Docker Hub | Container base image |

The web page uses no external JavaScript or CSS library. The project has no licence file of its own: it is course work and grants no licence for reuse.
