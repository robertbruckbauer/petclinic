#!/usr/bin/env bash
# Local orchestrator: build gateway image, install Helm release (includes Ingress).
# See doc/project/setup-k3s.adoc.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"
source "${SCRIPT_DIR}/build-gateway.sh"
source "${K8S_DIR}/install-gateway-release.sh"

build_gateway

CHART="${GATEWAY_CHART}"
VALUES_FILE="${GATEWAY_VALUES}"
RELEASE="${GATEWAY_RELEASE}"
install_gateway_release

echo "Gateway via Ingress: http://petclinic.localhost"
echo "Gateway health: http://petclinic.localhost/actuator/health"
