#!/usr/bin/env bash
set -euo pipefail

if ! command -v mvn >/dev/null 2>&1; then
  echo "mvn not found" >&2
  exit 1
fi

if ! command -v curl >/dev/null 2>&1; then
  echo "curl not found" >&2
  exit 1
fi

PORT=${PORT:-8081}
DB_URL=${DB_URL:-}
DB_USER=${DB_USER:-${PGUSER:-taskuser}}
DB_PASSWORD=${DB_PASSWORD:-${PGPASSWORD:-taskpass}}
SPRING_DOCKER_COMPOSE_ENABLED=${SPRING_DOCKER_COMPOSE_ENABLED:-false}

tcp_check() {
  local host=$1
  local port=$2
  (echo >/dev/tcp/${host}/${port}) >/dev/null 2>&1
}

if [ -z "${DB_URL}" ] && [ -n "${PGHOST:-}" ] && [ -n "${PGPORT:-}" ]; then
  DB_URL=jdbc:postgresql://${PGHOST}:${PGPORT}/taskdb
fi

if [ -z "${DB_URL}" ]; then
  if tcp_check localhost 5433; then
    DB_URL=jdbc:postgresql://localhost:5433/taskdb
  elif tcp_check localhost 5432; then
    DB_URL=jdbc:postgresql://localhost:5432/taskdb
  else
    echo "PostgreSQL is not reachable on localhost:5433 or localhost:5432." >&2
    echo "Start the database or export DB_URL to the correct host/port." >&2
    exit 1
  fi
fi

export DB_URL DB_USER DB_PASSWORD SPRING_DOCKER_COMPOSE_ENABLED

mvn -q -DskipTests package

mvn -q -Dspring-boot.run.arguments="--server.port=${PORT}" spring-boot:run &
APP_PID=$!

cleanup() {
  kill "${APP_PID}" 2>/dev/null || true
}
trap cleanup EXIT

for _ in {1..30}; do
  if curl -fsS "http://localhost:${PORT}/actuator/health" >/dev/null; then
    echo "Health OK"
    exit 0
  fi
  sleep 1
done

echo "Health check failed" >&2
exit 1
