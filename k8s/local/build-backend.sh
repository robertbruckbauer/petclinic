#!/usr/bin/env bash
# Builds and pushes the local petclinic/backend image to localhost:5000.

_BUILD_SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
K8S_DIR="${K8S_DIR:-$(cd "${_BUILD_SCRIPT_DIR}/.." && pwd)}"
# shellcheck source=../build.sh
source "${K8S_DIR}/build.sh"

build_backend() {
  GRADLE_PROJECT="${BACKEND_GRADLE_PROJECT}"
  IMAGE="${BACKEND_IMAGE}"
  build_and_push
}
