# Provides shared environment variables for local deploy-related script operations.

K8S_LOCAL_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
K8S_DIR="$(cd "${K8S_LOCAL_DIR}/.." && pwd)"
BASE_DIR="$(cd "${K8S_DIR}/.." && pwd)"

IMAGE_TAG="$(tr -d '[:space:]' < "${BASE_DIR}/VERSION")"

NAMESPACE="petclinic"
DATABASE_SECRET="petclinic-backend-datasource"

REGISTRY_NAME="petclinic-registry"
REGISTRY_IMAGE="registry:2"
REGISTRY_PORT="5000"

BACKEND_IMAGE_NAME="petclinic/backend"
BACKEND_IMAGE="localhost:${REGISTRY_PORT}/${BACKEND_IMAGE_NAME}:${IMAGE_TAG}"
BACKEND_CHART="${K8S_DIR}/helm/backend"
BACKEND_VALUES="${BACKEND_CHART}/values-local.yaml"
BACKEND_RELEASE="petclinic-backend"
BACKEND_GRADLE_PROJECT=":app:backend"

GATEWAY_IMAGE_NAME="petclinic/gateway"
GATEWAY_IMAGE="localhost:${REGISTRY_PORT}/${GATEWAY_IMAGE_NAME}:${IMAGE_TAG}"
GATEWAY_CHART="${K8S_DIR}/helm/gateway"
GATEWAY_VALUES="${GATEWAY_CHART}/values-local.yaml"
GATEWAY_RELEASE="petclinic-gateway"
GATEWAY_GRADLE_PROJECT=":app:gateway"

POSTGRES_NAME="petclinic-postgres"
POSTGRES_IMAGE="postgres:18@sha256:5bf055c7e002b432aea71501b03b09c53097f68e4456a87529efb48637fae579"
POSTGRES_DB="petclinic"
POSTGRES_USER="petclinic"
POSTGRES_PASSWORD="petclinic"
POSTGRES_PORT="5432"
