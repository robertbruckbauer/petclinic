# Provides shared environment variables for local deploy-related script operations.

LOCAL_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
K8S_DIR="$(cd "${LOCAL_DIR}/.." && pwd)"
REPO_ROOT="$(cd "${K8S_DIR}/.." && pwd)"

NAMESPACE="petclinic"
DATABASE_SECRET="petclinic-backend-datasource"

REGISTRY="localhost:5000"
REGISTRY_PORT="5000"
IMAGE_TAG="$(tr -d '[:space:]' < "${REPO_ROOT}/VERSION")"

BACKEND_IMAGE_NAME="petclinic/backend"
BACKEND_IMAGE="${REGISTRY}/${BACKEND_IMAGE_NAME}:${IMAGE_TAG}"
BACKEND_CHART="${K8S_DIR}/helm/backend"
BACKEND_VALUES="${BACKEND_CHART}/values-local.yaml"
BACKEND_RELEASE="petclinic-backend"
BACKEND_GRADLE_PROJECT=":app:backend"

GATEWAY_IMAGE_NAME="petclinic/gateway"
GATEWAY_IMAGE="${REGISTRY}/${GATEWAY_IMAGE_NAME}:${IMAGE_TAG}"
GATEWAY_CHART="${K8S_DIR}/helm/gateway"
GATEWAY_VALUES="${GATEWAY_CHART}/values-local.yaml"
GATEWAY_RELEASE="petclinic-gateway"
GATEWAY_GRADLE_PROJECT=":app:gateway"

REGISTRY_NAME="petclinic-registry"
REGISTRY_IMAGE="registry:2"

POSTGRES_NAME="petclinic-postgres"
POSTGRES_IMAGE="postgres:18@sha256:5bf055c7e002b432aea71501b03b09c53097f68e4456a87529efb48637fae579"
POSTGRES_DB="petclinic"
POSTGRES_USER="petclinic"
POSTGRES_PASSWORD="petclinic"
POSTGRES_PORT="5432"
