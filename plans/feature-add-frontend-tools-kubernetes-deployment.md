# Frontend tools kubernetes deployment

## 1. Objective and constraints

Deploy Swagger UI, HAL Explorer and GraphiQL independently in the local Petclinic k3s cluster. Swagger accesses the gateway; Explorer and GraphiQL access the backend directly.

- Use `swagger`, `explorer` and `graphiql` as artifact and directory names, preserving existing Petclinic image and release prefixes.
- Keep tool-specific implementation in `app/swagger`, `app/explorer` and `app/graphiql`; keep their Helm charts and local deployment scripts in `k8s`. Use a multi-stage Dockerfile per tool.
- Use existing Helm and Bash deployment conventions, local registry, namespace and version management.
- Retain Jib for backend and gateway. Do not introduce Gradle modules, Kustomize or Springdoc.
- Do not embed exploration interfaces in application containers or require runtime CDN access, Java or Node.js in tool images.
- Preserve authoritative OpenAPI contracts and existing API behavior.
- Support individual and collective deployment and removal on Windows 11 and Ubuntu through the existing Bash environment.

## 2. Target architecture

```mermaid
flowchart TD
    Browser --> Traefik
    subgraph k3s
      Traefik --> Swagger
      Traefik --> Explorer
      Traefik --> GraphiQL
      Traefik --> Gateway
      Traefik --> Backend
      Gateway --> Backend
    end
    Backend --> PostgreSQL
    Swagger -. browser API access .-> Gateway
    Explorer -. browser API access .-> Backend
    GraphiQL -. browser API access .-> Backend
```

Dashed connections represent browser requests through Traefik, not container-to-container calls. PostgreSQL and the local registry remain outside Kubernetes, managed by existing scripts.

| Host | Path | Destination |
|---|---|---|
| petclinic.localhost | /swagger | Swagger |
| petclinic.localhost | /explorer | Explorer |
| petclinic.localhost | /graphiql | GraphiQL |
| petclinic.localhost | /retail | Gateway |
| petclinic.localhost | /office | Gateway |
| petclinic.localhost | /api | Backend REST |
| petclinic.localhost | Existing GraphQL endpoint | Backend GraphQL |

Use relative API URLs and preserve existing ingress routing. The gateway has multiple independent contracts with distinct base paths, not a common `/api` endpoint. Restrict direct backend access and exploration tools to local development.

## 3. Phase 1 — Directory structure and naming

```text
app/
├── backend/                             # Existing
├── gateway/                             # Existing
├── migrate/                             # Existing
├── swagger/
│   ├── Dockerfile
│   ├── prepare.sh
│   ├── package.json
│   └── package-lock.json
├── explorer/
│   ├── Dockerfile
│   ├── prepare.sh
│   └── nginx.conf
└── graphiql/
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    ├── package-lock.json
    ├── vite.config.ts
    ├── tsconfig.json
    ├── index.html
    └── src/main.tsx

k8s/
├── helm/
│   ├── backend/                         # Existing
│   ├── gateway/                         # Existing
│   ├── swagger/
│   │   ├── Chart.yaml
│   │   ├── values.yaml
│   │   ├── values-local.yaml
│   │   └── templates/
│   │       ├── swagger-server.yaml
│   │       └── swagger-ingress.yaml
│   ├── explorer/
│   │   ├── Chart.yaml
│   │   ├── values.yaml
│   │   ├── values-local.yaml
│   │   └── templates/
│   │       ├── explorer-server.yaml
│   │       └── explorer-ingress.yaml
│   └── graphiql/
│       ├── Chart.yaml
│       ├── values.yaml
│       ├── values-local.yaml
│       └── templates/
│           ├── graphiql-server.yaml
│           └── graphiql-ingress.yaml
└── local/
    ├── env.sh                           # Extend
    ├── setup.sh                         # Unchanged
    ├── deploy.sh                        # Extend
    ├── undeploy.sh                      # Extend
    └── unsetup.sh                       # Unchanged
```

| Artifact | Image repository | Helm chart and release | Build context |
|---|---|---|---|
| swagger | petclinic/swagger | petclinic-swagger | Repository root (to include gateway contracts) |
| explorer | petclinic/explorer | petclinic-explorer | app/explorer |
| graphiql | petclinic/graphiql | petclinic-graphiql | app/graphiql |

Follow existing release-based Kubernetes naming. Configure Docker ignore rules to exclude unnecessary inputs without excluding gateway contracts.

## 4. Phase 2 — Swagger

Consume authoritative gateway contracts directly or reuse existing validated bundled artifacts. Preserve individual contracts and relative `servers` URLs, e.g. `/retail` and `/office`. Discover the contracts from existing metadata or authoritative entry files, not arbitrary referenced YAML fragments. Do not merge or duplicate contracts.

### Multi-stage Dockerfile

Illustrative implementation (resolve placeholders during implementation):

```dockerfile
FROM node:<version>-alpine AS build
WORKDIR /build
COPY app/swagger/package.json app/swagger/package-lock.json ./
RUN npm ci
COPY <gateway-openapi-directory>/ ./openapi/
COPY app/swagger/prepare.sh ./
RUN sh ./prepare.sh

FROM swaggerapi/swagger-ui:<version> AS runtime
ENV BASE_URL=/swagger
ENV VALIDATOR_URL=none
COPY --from=build /build/dist/specs/ /usr/share/nginx/html/specs/
COPY --from=build /build/dist/swagger-initializer.js /usr/share/nginx/html/swagger-initializer.js
```

The preparation script validates contracts, resolves or bundles external references where necessary, preserves base paths and generates the native Swagger UI `urls` configuration:

```javascript
urls: [
  { url: '/swagger/specs/retail.yaml', name: 'Retail' },
  { url: '/swagger/specs/office.yaml', name: 'Office' }
]
```

Verify the official image's static paths and startup scripts; use its supported configuration mechanism if it overwrites the initializer. Disable external validation. Keep generated files inside build stages. Adding a contract requires rebuilding the image, not another deployment.

Entry point: `http://petclinic.localhost/swagger/`.

## 5. Phase 3 — Explorer

Resolve the standalone HAL Explorer WebJar `org.webjars:hal-explorer` during the Docker build. Verify the artifact against a pinned checksum or trusted integrity mechanism.

```dockerfile
FROM alpine:<version> AS build
# renovate: datasource=maven depName=org.webjars:hal-explorer
ARG HAL_EXPLORER_VERSION=<version>
RUN apk add --no-cache curl unzip
WORKDIR /build
RUN curl --fail --location --retry 3 \
    "https://repo.maven.apache.org/maven2/org/webjars/hal-explorer/${HAL_EXPLORER_VERSION}/hal-explorer-${HAL_EXPLORER_VERSION}.jar" \
    --output hal-explorer.jar
# Add artifact integrity verification before extraction.
RUN unzip hal-explorer.jar -d extracted
COPY prepare.sh ./
RUN sh ./prepare.sh "${HAL_EXPLORER_VERSION}"

FROM nginx:<version>-alpine AS runtime
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist/ /usr/share/nginx/html/explorer/
```

The preparation script extracts frontend resources, excludes WebJar metadata, configures `/explorer/` as the base path and `/api` as the initial backend entry point using the selected version's supported mechanism, and checks required resources.

Configure Nginx to redirect `/explorer` to `/explorer/` and serve static files at that path. Enable SPA fallback only if required; missing assets must return errors. No Traefik path rewriting should be necessary.

Preserve HAL navigation, HAL-FORMS where supported, profiles, content negotiation and resource manipulation. Verify forwarded host/protocol/port handling and browser-accessible resource, association, pagination and profile links.

Entry point: `http://petclinic.localhost/explorer/`.

## 6. Phase 4 — GraphiQL

Maintain a minimal npm project with pinned compatible React, React DOM, GraphiQL, GraphiQL Toolkit, GraphQL, Vite and TypeScript dependencies. Commit the lockfile.

```tsx
import { createRoot } from 'react-dom/client';
import { GraphiQL } from 'graphiql';
import { createGraphiQLFetcher } from '@graphiql/toolkit';
import 'graphiql/style.css';

const fetcher = createGraphiQLFetcher({
    url: '<existing-backend-graphql-endpoint>',
});
createRoot(document.getElementById('root')!).render(
    <GraphiQL fetcher={fetcher} />
);
```

Determine the actual backend GraphQL endpoint from its configuration. Use a relative URL. Discover schema dynamically through introspection; do not copy schema files. Configure Vite `base: '/graphiql/'`.

```dockerfile
FROM node:<version>-alpine AS build
WORKDIR /build
COPY package.json package-lock.json ./
RUN npm ci
COPY index.html vite.config.ts tsconfig.json ./
COPY src/ ./src/
RUN npm run build

FROM nginx:<version>-alpine AS runtime
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist/ /usr/share/nginx/html/graphiql/
```

Configure Nginx to redirect `/graphiql` to `/graphiql/` and serve static assets locally. No Node.js installation is needed on the workstation or runtime image.

Entry point: `http://petclinic.localhost/graphiql/`.

## 7. Phase 5 — Helm charts

Use existing gateway and backend charts as authoritative implementation references. Each new chart has exactly two manifest templates:

| Artifact | Server manifest | Ingress manifest |
|---|---|---|
| swagger | swagger-server.yaml | swagger-ingress.yaml |
| explorer | explorer-server.yaml | explorer-ingress.yaml |
| graphiql | graphiql-server.yaml | graphiql-ingress.yaml |

The server manifest contains Deployment and Service separated by `---`. The ingress manifest contains the Ingress resource. Do not introduce generic filenames, subcharts or shared template abstractions.

Reuse existing values structure, labels, selectors, conditional ingress rendering, resource naming and chart metadata conventions. Align chart and application versions with `VERSION` and existing version checks.

| Setting | Swagger | Explorer | GraphiQL |
|---|---|---|---|
| Container port | 8080 | 80 | 80 |
| Ingress path | /swagger | /explorer | /graphiql |
| Probe path | /swagger/ | /explorer/ | /graphiql/ |
| Replicas | 1 | 1 | 1 |
| Service | ClusterIP | ClusterIP | ClusterIP |
| Strategy | RollingUpdate | RollingUpdate | RollingUpdate |
| CPU request / limit | 25m / 200m | 25m / 200m | 25m / 200m |
| Memory request / limit | 32Mi / 128Mi | 32Mi / 128Mi | 32Mi / 128Mi |

Resource settings are initial estimates. Probes check the UI, not the target API. No host networking is required. Preserve existing ingress class conventions and verify route precedence.

Default values use `petclinic/<artifact>` and `IfNotPresent`; local values use `localhost:5000/petclinic/<artifact>` and `Always`, consistent with existing charts. The deployment script supplies the version-derived tag.

## 8. Phase 6 — Integrate local scripts

Extend existing `k8s/local` scripts rather than creating another lifecycle mechanism.

### env.sh

For each artifact define image name/reference, chart directory, local values file, release, Dockerfile and build context. Reuse existing shared variables (`BASE_DIR`, `K8S_DIR`, `REGISTRY_PORT`, `NAMESPACE`, `IMAGE_TAG`) after checking actual names.

```bash
SWAGGER_IMAGE_NAME="petclinic/swagger"
SWAGGER_IMAGE="localhost:${REGISTRY_PORT}/${SWAGGER_IMAGE_NAME}:${IMAGE_TAG}"
SWAGGER_CHART="${K8S_DIR}/helm/swagger"
SWAGGER_VALUES="${SWAGGER_CHART}/values-local.yaml"
SWAGGER_RELEASE="petclinic-swagger"
SWAGGER_DOCKERFILE="${BASE_DIR}/app/swagger/Dockerfile"
SWAGGER_CONTEXT="${BASE_DIR}"
```

Apply equivalent variables to Explorer and GraphiQL with Dockerfiles at `${BASE_DIR}/app/explorer/Dockerfile` and `${BASE_DIR}/app/graphiql/Dockerfile`, and build contexts `${BASE_DIR}/app/explorer` and `${BASE_DIR}/app/graphiql`. Preserve registry `localhost:5000`, namespace `petclinic` and tag derived from `VERSION`.

### setup.sh and unsetup.sh

No functional changes. Retain registry and PostgreSQL lifecycle.

### deploy.sh

| Argument | Scope |
|---|---|
| None | backend, gateway, swagger, explorer, graphiql |
| backend / gateway | Selected application |
| swagger / explorer / graphiql | Selected tool |
| tools | All three tools |

Validate arguments before side effects. Deploy application components first for collective deployment. Preserve namespace creation and backend-only datasource secret handling.

Retain existing Jib build-and-push logic for backend and gateway. Add Dockerfile build dispatch for tools:

```bash
build_docker_and_push() {
  docker build --file "${DOCKERFILE}" --tag "${IMAGE}" "${BUILD_CONTEXT}"
  docker push "${IMAGE}"
}
```

Extend the existing target case statement to select image, chart, values, release, Dockerfile and context; call the appropriate build function and reuse Helm installation and rollout verification:

```bash
helm upgrade --install "${RELEASE}" "${CHART}" \
  -f "${VALUES_FILE}" --namespace "${NAMESPACE}" \
  --set-string "image.tag=${IMAGE_TAG}"
kubectl -n "${NAMESPACE}" rollout status "deploy/${RELEASE}"
```

Ensure rebuilt images with unchanged version tags trigger rollout: `Always` alone does not restart Pods. Prefer a registry image digest passed into Helm and included in the Pod template annotation (or deploy by immutable digest); alternatively explicitly restart the rollout. Verify the running image matches the newly published image. Report relevant standalone entry points.

### undeploy.sh

Support the same target selection. Remove tools before applications during collective removal. Reuse Helm uninstall with idempotent handling. Remove datasource secret only when removing backend. Preserve namespace ownership checks and delete the namespace only when no releases remain and the scripts own it. Removing tools must preserve application services and their secret.

## 9. Phase 7 — Remove embedded interfaces

Remove embedded Swagger or Springdoc if present in gateway; retain OpenAPI contracts and implementation. Remove `org.springframework.data:spring-data-rest-hal-explorer` if present in backend and disable integrated GraphiQL:

```yaml
spring:
  graphql:
    graphiql:
      enabled: false
```

Retain Spring Data REST, HAL, HAL-FORMS where configured, profiles, Spring GraphQL queries and mutations, local introspection and Spring Data JPA. Verify old `/api/explorer` and `/api/graphiql` no longer serve embedded interfaces. Preserve existing API endpoints and contracts.

## 10. Phase 8 — README command register

Document the existing script-based workflow, compatible with Runme, IntelliJ IDEA, VS Code, Windows 11 and Ubuntu. Do not introduce competing direct Docker or Helm deployment workflows.

```bash
bash ./k8s/local/setup.sh
bash ./k8s/local/deploy.sh
bash ./k8s/local/deploy.sh backend
bash ./k8s/local/deploy.sh gateway
bash ./k8s/local/deploy.sh swagger
bash ./k8s/local/deploy.sh explorer
bash ./k8s/local/deploy.sh graphiql
bash ./k8s/local/deploy.sh tools
helm list --namespace petclinic
kubectl -n petclinic get deployments,services,ingresses
bash ./k8s/local/undeploy.sh swagger
bash ./k8s/local/undeploy.sh explorer
bash ./k8s/local/undeploy.sh graphiql
bash ./k8s/local/undeploy.sh tools
bash ./k8s/local/undeploy.sh
bash ./k8s/local/unsetup.sh
```

Document the three UI URLs and existing application health endpoints.

## 11. Phase 9 — Testing

Reuse existing test infrastructure and naming conventions. List test intentions, not method names. Use Playwright black-box smoke tests for deployment and connectivity; do not duplicate API or repository tests.

### Swagger

- Entry point and all required frontend assets load.
- All authoritative contracts are selectable and external references resolve.
- Each contract retains its distinct base path; Retail uses `/retail`, Office uses `/office`.
- An exemplary read reaches gateway, not backend directly.
- No external CDN or validation service is required.

### Explorer

- Entry point and assets load under `/explorer/`.
- Backend REST entry point, exemplary HAL navigation and profile discovery work.
- Generated links are browser-accessible; requests reach backend directly.
- No external CDN is required.

### GraphiQL

- Entry point and assets load under `/graphiql/`.
- Introspection succeeds; queries and mutations are discoverable.
- An exemplary query reaches backend directly.
- No external CDN is required.

### Container and Helm validation

- All multi-stage builds succeed with pinned dependencies; runtime images lack unnecessary build tools, Java and Node.js.
- Explorer and GraphiQL build from their `app/` directories independently of application modules; Swagger builds from the repository root to include authoritative gateway contracts.
- Generated assets are not committed.
- Each chart passes `helm lint` and renders with default and local values.
- Each server manifest contains Deployment and Service; each ingress manifest contains Ingress and uses artifact-specific filenames.
- Names, selectors, ports, ingress paths, registry and chart versions are consistent.

### Script lifecycle

- Existing backend and gateway commands remain functional.
- Individual, tools-only and collective deployment/removal work.
- Images are pushed to existing registry; unchanged version rebuilds deploy updated contents.
- Removing tools preserves backend, gateway, PostgreSQL and datasource secret.
- Namespace ownership and cleanup rules remain effective.
- Invalid targets fail before infrastructure changes; repeated operations are safe.
- Embedded UI endpoints are removed without changing API behavior.

## 12. Phase 10 — Dependency and version management

Extend Renovate for Docker base/runtime images, npm packages and lockfiles, and HAL Explorer Maven artifact via annotated custom manager. Coordinate integrity checksum updates with WebJar version updates. Group GraphiQL, GraphQL and React dependencies where compatibility requires it. Run container builds and smoke tests after updates.

Integrate all three charts into existing version checking/updating tasks; extend discovery if needed. Keep repository `VERSION` authoritative for Petclinic image tags. Do not introduce separate application version files.

## 13. Phase 11 — Documentation, guides and skills

Update `doc/project/setup-k3s.adoc` and the README command register. Keep arc42 at bird's-eye level; detailed implementation knowledge belongs in the existing knowledge graph.

| arc42 chapter | Update |
|---|---|
| 3 Context and Scope | Gateway and backend API surfaces |
| 4 Solution Strategy | Standalone exploration infrastructure |
| 5 Building Block View | Independent tools |
| 6 Runtime View | Browser access through ingress |
| 7 Deployment View | Helm releases and local Docker infrastructure |
| 8 Crosscutting Concepts | Multi-stage builds and contract provisioning |
| 9 Architecture Decisions | Separation of interfaces from application runtimes |

Extend implementation guides and existing AI agent skills for Dockerfile builds, Helm chart conventions (artifact-specific server and ingress manifests), script lifecycle, OpenAPI contract provisioning, static frontend packaging, version and dependency management, Playwright smoke tests and architecture maintenance. Avoid redundant skills. All maintained architectural knowledge must be updated by AI agents with the help of corresponding skills.

## 14. Definition of done

- [ ] Three independent tool implementations exist under `app/` with consistent artifact names and multi-stage Dockerfiles; their Helm charts and local lifecycle scripts remain under `k8s/`.
- [ ] No dedicated Gradle modules, Kustomize, Springdoc or embedded exploration interfaces are introduced or retained.
- [ ] Swagger accesses gateway contracts independently with their original base paths; Explorer and GraphiQL access backend directly.
- [ ] Runtime assets are self-contained; dependencies are pinned and managed by Renovate.
- [ ] Three Helm charts follow existing conventions, each with `<artifact>-server.yaml` (Deployment and Service) and `<artifact>-ingress.yaml` (Ingress).
- [ ] Default/local values, version management, registry and namespace conventions are preserved.
- [ ] Existing scripts support individual and collective deployment/removal; setup and unsetup remain unchanged.
- [ ] Rebuilt images deploy reliably; removal preserves unrelated services and secrets.
- [ ] All three UIs work at `petclinic.localhost` under their designated paths.
- [ ] Direct backend ingress is restricted to local development.
- [ ] Helm validation, container builds, Playwright smoke tests and lifecycle tests pass.
- [ ] Existing API and repository tests remain functional without duplicated coverage.
- [ ] README, setup documentation, architecture knowledge, implementation guides and skills are updated.

## 15. Assumptions and verification requirements

Repository reference: https://github.com/robertbruckbauer/petclinic/tree/master/k8s

This plan consolidates the preceding design and corrections. The existing script, registry, Helm and version conventions described in the earlier review are the integration baseline. The repository has not been re-read in this file-generation step, modified or tested against a running cluster.

Verify exact gateway/backend template properties, script variable names, authoritative OpenAPI directory and contract discovery, backend REST and GraphQL endpoints, ingress precedence, Swagger image startup behavior, HAL Explorer configuration and integrity verification, GraphiQL package compatibility and Gradle chart-version discovery. Dockerfile versions and endpoint/source placeholders are intentionally unresolved; examples are not executable as-is.

Design defaults retained from the preceding plan: single hostname, tool implementations under `app/` with Helm charts under `k8s/helm/`, existing Petclinic naming prefixes, `tools` group argument, no-argument deployment of all five components, selective undeployment, digest-based rollout preference and initial resource limits. Confirm these defaults against existing repository conventions before implementation.
