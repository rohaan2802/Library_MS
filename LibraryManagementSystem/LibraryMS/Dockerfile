FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
ARG CACHEBUST=snapdeploy-health-v4
RUN echo "cachebust:${CACHEBUST}" > /tmp/cachebust \
    && rm -f /tmp/cachebust \
    && groupadd --system app && useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && mkdir -p /app/uploads/profile-pictures /app/backup \
    && chown -R app:app /app
COPY --from=build /app/target/*.jar /app/app.jar
COPY seed-uploads/ /app/uploads/profile-pictures/
RUN chown -R app:app /app/uploads
ENV APP_BROWSER_OPEN_ON_START=false \
    SPRING_PROFILES_ACTIVE=cloud \
    PORT=8080 \
    SERVER_PORT=8080 \
    JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=60.0 -XX:+UseSerialGC -Xss512k -XX:ReservedCodeCacheSize=48m -XX:MaxMetaspaceSize=192m -Djava.awt.headless=true"
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=60.0", "-XX:+UseSerialGC", "-Xss512k", "-XX:ReservedCodeCacheSize=48m", "-XX:MaxMetaspaceSize=192m", "-Djava.awt.headless=true", "-jar", "/app/app.jar"]
