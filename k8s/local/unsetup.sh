#!/usr/bin/env bash
# Stops and removes the local Docker registry and Petclinic Postgres containers.
# See doc/project/setup-k3s.adoc.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"

if (($# != 0)); then
  echo "Usage: $0" >&2
  exit 2
fi

docker rm -f "${REGISTRY_NAME}" 2>/dev/null || true
docker rm -f "${POSTGRES_NAME}" 2>/dev/null || true

echo "Local setup torn down (removed ${REGISTRY_NAME}, ${POSTGRES_NAME} if present)."
