#!/usr/bin/env bash
# Builds and deploys local charts, or one selected chart.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"

if (($# > 1)); then
  echo "Usage: $0 [backend|gateway]" >&2
  exit 2
fi

if (($# == 0)); then
  set -- backend gateway
fi

for chart_name in "$@"; do
  case "${chart_name}" in
    backend|gateway) ;;
    *)
      echo "Unknown chart '${chart_name}'. Choose backend or gateway." >&2
      exit 2
      ;;
  esac
done

ensure_namespace() {
  local namespace
  namespace="$(kubectl get namespace "${NAMESPACE}" --ignore-not-found -o name)"
  if [[ -z "${namespace}" ]]; then
    kubectl create namespace "${NAMESPACE}"
    kubectl label namespace "${NAMESPACE}" petclinic-local-managed-by=local-scripts
  fi
}

build_and_push() {
  local image_ref="${IMAGE%:*}"
  local image_tag="${IMAGE##*:}"

  echo "Building ${GRADLE_PROJECT} as ${IMAGE} ..."
  (
    cd "${REPO_ROOT}"
    SERVER_IMAGE="${image_ref}" SERVER_TAG="${image_tag}" \
      ./gradlew "${GRADLE_PROJECT}:jibDockerBuild" --no-daemon
  )
  docker push "${IMAGE}"
}

ensure_datasource_secret() {
  kubectl -n "${NAMESPACE}" create secret generic "${DATABASE_SECRET}" \
    --from-literal="SPRING_DATASOURCE_PASSWORD=${POSTGRES_PASSWORD}" \
    --dry-run=client -o yaml | kubectl apply -f -
}

install_release() {
  helm upgrade --install "${RELEASE}" "${CHART}" \
    -f "${VALUES_FILE}" \
    --namespace "${NAMESPACE}" \
    --set "image.tag=${IMAGE_TAG:-latest}"
  kubectl -n "${NAMESPACE}" rollout status "deploy/${RELEASE}"
}

for chart_name in "$@"; do
  ensure_namespace

  case "${chart_name}" in
    backend)
      GRADLE_PROJECT="${BACKEND_GRADLE_PROJECT}"
      IMAGE="${BACKEND_IMAGE}"
      CHART="${BACKEND_CHART}"
      VALUES_FILE="${BACKEND_VALUES}"
      RELEASE="${BACKEND_RELEASE}"
      build_and_push
      ensure_datasource_secret
      install_release
      ;;
    gateway)
      GRADLE_PROJECT="${GATEWAY_GRADLE_PROJECT}"
      IMAGE="${GATEWAY_IMAGE}"
      CHART="${GATEWAY_CHART}"
      VALUES_FILE="${GATEWAY_VALUES}"
      RELEASE="${GATEWAY_RELEASE}"
      build_and_push
      install_release
      ;;
  esac
done

echo "Gateway health: http://petclinic.localhost/actuator/health"
echo "Backend REST Explorer: http://petclinic.localhost/api/explorer"
echo "Backend GraphQL Explorer: http://petclinic.localhost/api/graphiql"
