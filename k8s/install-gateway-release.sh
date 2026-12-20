#!/usr/bin/env bash
# Installs or upgrades the petclinic-gateway Helm release.

install_gateway_release() {
  : "${NAMESPACE:?NAMESPACE is required}"
  : "${CHART:?CHART is required}"
  : "${VALUES_FILE:?VALUES_FILE is required}"
  : "${RELEASE:?RELEASE is required}"

  echo "Ensuring namespace ${NAMESPACE} ..."
  kubectl get namespace "${NAMESPACE}" || kubectl create namespace "${NAMESPACE}"

  echo "Installing/upgrading Helm release ${RELEASE} in namespace ${NAMESPACE} ..."
  echo "Using VALUES_FILE=${VALUES_FILE}"
  helm upgrade -f "${VALUES_FILE}" --install "${RELEASE}" "${CHART}" \
    --namespace "${NAMESPACE}" \
    --create-namespace \
    --set "image.tag=${IMAGE_TAG:-latest}"

  echo "Waiting for rollout ..."
  kubectl -n "${NAMESPACE}" rollout status "deploy/${RELEASE}"
  echo "Done. Release ${RELEASE} was installed in namespace ${NAMESPACE}."
}
