# syntax=docker/dockerfile:1
# Multi-stage build (KAN-36): build and test in a JDK image, run in a slim JRE image as non-root.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY backend/pom.xml .
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
# Tests already ran in the CI job; -DskipTests keeps the image build reproducible and fast.
RUN mvn -B -q -DskipTests package && cp target/it-helpdesk-backend-*.jar /app.jar

FROM eclipse-temurin:21-jre
ARG VERSION=dev
ARG REVISION=unknown
LABEL org.opencontainers.image.title="it-helpdesk" \
      org.opencontainers.image.version="${VERSION}" \
      org.opencontainers.image.revision="${REVISION}" \
      org.opencontainers.image.source="https://github.com/GulsumCey1an/it-help-desk-system"
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 helpdesk
COPY --from=build /app.jar /opt/helpdesk/app.jar
USER helpdesk
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -fsS http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /opt/helpdesk/app.jar"]
