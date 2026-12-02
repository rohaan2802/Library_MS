#!/bin/sh
set -eu
if [ -n "${SPRING_DATASOURCE_URL:-}" ]; then
  case "$SPRING_DATASOURCE_URL" in
    mysql://*) export SPRING_DATASOURCE_URL="jdbc:mysql://${SPRING_DATASOURCE_URL#mysql://}" ;;
    jdbc:mysql://*) ;;
    *) echo "invalid datasource URL" >&2; exit 1 ;;
  esac
fi
# Flags on the command line so a stale/dashboard JAVA_TOOL_OPTIONS cannot
# under-size the heap or drop SerialGC on SnapDeploy free (512 MB).
# MaxRAMPercentage=60 leaves headroom for metaspace + Tomcat stacks.
exec java \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=60.0 \
  -XX:+UseSerialGC \
  -Xss512k \
  -XX:ReservedCodeCacheSize=48m \
  -XX:MaxMetaspaceSize=192m \
  -Djava.awt.headless=true \
  -jar /app/app.jar
