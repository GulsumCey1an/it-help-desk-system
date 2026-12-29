# syntax=docker/dockerfile:1
# Runtime image (KAN-36). The image packages the jar that CI has already built and tested
# ("build once, deploy the tested artifact"; see D-09). Local use: run `mvn -B package` in backend/ first.
FROM eclipse-temurin:21-jre
ARG VERSION=dev
ARG REVISION=unknown
LABEL org.opencontainers.image.title="it-helpdesk" \
      org.opencontainers.image.version="${VERSION}" \
      org.opencontainers.image.revision="${REVISION}" \
      org.opencontainers.image.source="https://github.com/GulsumCey1an/it-help-desk-system"
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 helpdesk \
    && mkdir /data && chown helpdesk /data
COPY backend/target/it-helpdesk-backend-*.jar /opt/helpdesk/app.jar
USER helpdesk
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75" HELPDESK_DATA_DIR=/data
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -fsS http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /opt/helpdesk/app.jar"]
