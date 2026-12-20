#!/usr/bin/env bash

ensure_datasource_secret() {
  : "${NAMESPACE:?NAMESPACE is required}"
  : "${SPRING_DATASOURCE_PASSWORD:?SPRING_DATASOURCE_PASSWORD is required}"
  local secret_name="${DATABASE_SECRET:-petclinic-backend-datasource}"
  echo "Ensuring Secret ${secret_name} in namespace ${NAMESPACE} ..."
  kubectl -n "${NAMESPACE}" create secret generic "${secret_name}" \
    --from-literal="SPRING_DATASOURCE_PASSWORD=${SPRING_DATASOURCE_PASSWORD}" \
    --dry-run=client -o yaml | kubectl apply -f -
}

# Local secrets via shell → Kubernetes Secret.
# Replace with a vault/provider integration when that path exists.
ensure_secrets() {
  ensure_datasource_secret
}
