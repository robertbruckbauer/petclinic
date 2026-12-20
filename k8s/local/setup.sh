#!/usr/bin/env bash
# Starts the local Docker image registry and the Petclinic Postgres database.
# See doc/project/setup-k3s.adoc.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"

docker start "${REGISTRY_NAME}" 2>/dev/null || docker run --name "${REGISTRY_NAME}" \
  -p "${REGISTRY_PORT}:5000" \
  -d "${REGISTRY_IMAGE}"

echo "Waiting for local registry ..."
until curl -sf "http://127.0.0.1:${REGISTRY_PORT}/v2/" >/dev/null 2>&1; do
  sleep 1
done

docker start "${POSTGRES_NAME}" 2>/dev/null || docker run --name "${POSTGRES_NAME}" \
  -e "POSTGRES_DB=${POSTGRES_DB}" \
  -e "POSTGRES_USER=${POSTGRES_USER}" \
  -e "POSTGRES_PASSWORD=${POSTGRES_PASSWORD}" \
  -p "${POSTGRES_PORT}:5432" \
  -d "${POSTGRES_IMAGE}" \
  postgres -c wal_level=logical

echo "Waiting for Postgres ..."
until docker exec "${POSTGRES_NAME}" pg_isready -U "${POSTGRES_USER}" -d "${POSTGRES_DB}" >/dev/null 2>&1; do
  sleep 1
done

echo "Local setup ready (registry :${REGISTRY_PORT}, postgres :${POSTGRES_PORT})."
