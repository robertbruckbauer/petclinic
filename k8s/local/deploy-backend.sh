#!/usr/bin/env bash
# Local orchestrator: build backend image, ensure datasource secret, install Helm release.
# See doc/project/setup-k3s.adoc.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"
source "${SCRIPT_DIR}/build-backend.sh"
source "${K8S_DIR}/create-secrets.sh"
source "${K8S_DIR}/install-backend-release.sh"

build_backend

echo "Ensuring namespace ${NAMESPACE} ..."
kubectl get namespace "${NAMESPACE}" || kubectl create namespace "${NAMESPACE}"

SPRING_DATASOURCE_PASSWORD="${POSTGRES_PASSWORD}"
ensure_secrets

CHART="${BACKEND_CHART}"
VALUES_FILE="${BACKEND_VALUES}"
RELEASE="${BACKEND_RELEASE}"
install_backend_release

echo "Backend REST Explorer: http://127.0.0.1:8080/api/explorer"
echo "Backend GraphQL: http://127.0.0.1:8080/api/graphiql"
