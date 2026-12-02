FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY LibraryManagementSystem/LibraryMS/pom.xml .
COPY LibraryManagementSystem/LibraryMS/src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
# Bump CACHEBUST so SnapDeploy does not reuse a stale runtime layer.
ARG CACHEBUST=snapdeploy-health-v4
RUN echo "cachebust:${CACHEBUST}" > /tmp/cachebust \
    && rm -f /tmp/cachebust \
    && groupadd --system app && useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && mkdir -p /app/uploads/profile-pictures /app/backup \
    && chown -R app:app /app
COPY --from=build /app/target/*.jar /app/app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
COPY LibraryManagementSystem/LibraryMS/seed-uploads/ /app/uploads/profile-pictures/
RUN chmod +x /app/docker-entrypoint.sh && chown -R app:app /app
# SnapDeploy injects PORT; keep 8080 as the documented Spring Boot default.
ENV APP_BROWSER_OPEN_ON_START=false \
    SPRING_PROFILES_ACTIVE=cloud \
    PORT=8080 \
    SERVER_PORT=8080
USER app
EXPOSE 8080
ENTRYPOINT ["/app/docker-entrypoint.sh"]
