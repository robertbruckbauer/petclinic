#!/usr/bin/env bash
# Uninstalls the petclinic-gateway Helm release (keeps the namespace).

uninstall_gateway_release() {
  : "${NAMESPACE:?NAMESPACE is required}"
  : "${RELEASE:?RELEASE is required}"

  echo "Uninstalling Helm release ${RELEASE} from namespace ${NAMESPACE} ..."
  helm uninstall "${RELEASE}" --namespace "${NAMESPACE}" --ignore-not-found
  echo "Done. Release ${RELEASE} was uninstalled from namespace ${NAMESPACE}."
}
