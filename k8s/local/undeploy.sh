#!/usr/bin/env bash
# Removes the local backend and gateway Helm releases.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "${SCRIPT_DIR}/env.sh"

if (($# != 0)); then
  echo "Usage: $0" >&2
  exit 2
fi

namespace="$(kubectl get namespace "${NAMESPACE}" --ignore-not-found -o name)"
if [[ -n "${namespace}" ]]; then
  helm uninstall "${BACKEND_RELEASE}" --namespace "${NAMESPACE}" --ignore-not-found
  kubectl -n "${NAMESPACE}" delete secret "${DATABASE_SECRET}" --ignore-not-found
  helm uninstall "${GATEWAY_RELEASE}" --namespace "${NAMESPACE}" --ignore-not-found

  remaining_releases="$(helm list --namespace "${NAMESPACE}" --short)"
  namespace_owner="$(kubectl get namespace "${NAMESPACE}" \
    -o 'jsonpath={.metadata.labels.petclinic-local-managed-by}')"
  if [[ -z "${remaining_releases}" && "${namespace_owner}" == "local-scripts" ]]; then
    kubectl delete namespace "${NAMESPACE}"
  fi
fi
