#!/bin/sh

set -a
. /run/secrets/app_secrets
set +a

echo "Running server on port ${SERVER_PORT}. Realm type: ${REALM_TYPE}, id: ${REALM_ID}"
: "${JVM_OPTS:=-Xms1G -Xmx1G}"
echo "JVM opts: ${JVM_OPTS}"

TIMESTAMP=$(date +"%Y-%m-%d_%H-%M-%S")
HEAP_DUMP_PATH="/server/dumps/heapdump_${TIMESTAMP}.hprof"

set -f
# shellcheck disable=SC2086
set -- ${JVM_OPTS}

exec java \
    @jvm.options \
    -XX:HeapDumpPath="${HEAP_DUMP_PATH}" \
    "$@" \
    -jar paper.jar \
    --port "${SERVER_PORT}"