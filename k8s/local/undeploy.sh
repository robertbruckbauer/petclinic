#!/usr/bin/env bash
# Local orchestrator: uninstall backend and gateway Helm releases.
# See doc/project/setup-k3s.adoc.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"
source "${K8S_DIR}/uninstall-backend-release.sh"
source "${K8S_DIR}/uninstall-gateway-release.sh"

RELEASE="${BACKEND_RELEASE}"
uninstall_backend_release

RELEASE="${GATEWAY_RELEASE}"
uninstall_gateway_release

echo "Local Helm releases removed (${BACKEND_RELEASE}, ${GATEWAY_RELEASE}) in namespace ${NAMESPACE}."
