# CRT-2 — Thin gateway skeleton

Implement a runnable thin gateway that exposes OpenAPI sale operations and forwards them to the existing backend. OpenSpec decisions and the initial OpenAPI for create/query are already committed; this plan covers the remaining skeleton.

## Ticket outcomes (checklist)

- [x] Decision: gateway outward contracts are OpenAPI under `app/gateway/src/main/resources/openapi/` (not OpenSpec `-api-*`)
- [x] OpenSpec `gateway-generator` documents OpenAPI Generator (spring, interface-only)
- [x] OpenSpec `gateway-platform` requires Spring MVC / validation / nullable deps and Boot independence
- [x] OpenAPI for `createSale` and `queryAllSaleByPointOfSale`
- [x] OpenAPI for `cancelSale` → backend `PATCH /api/sale/{id}` setting `cancelled`
- [x] Gateway Maven: independent Spring Boot 4 BOM, runtime deps, OpenAPI Generator plugin
- [x] Runnable gateway: handwritten controllers implementing generated APIs, forwarding to backend
- [x] README command register updates if new run/build commands are added

## Out of scope

- Playwright (or any browser e2e) against the gateway
- mTLS gateway → backend
- Behavioral OpenSpec `gateway-api-*` scenarios (OpenAPI remains authoritative for outward ops)
- Expanding backend domain beyond what already exists (`cancelled` is already on `Sale` via CRT-24)
- Custom Mustache templates / dual generator implementations
- Separate adapter/service/facade layers beyond a thin `@RestController` unless complexity forces it

## Locked decisions

- **Contract location:** `app/gateway/src/main/resources/openapi/{domain}.yaml` (see [gateway-platform](../openspec/specs/gateway/gateway-platform/spec.md)).
- **Generator:** `org.openapitools:openapi-generator-maven-plugin` **7.27.0**, generator `spring`, library `spring-boot`, `interfaceOnly=true`, `skipDefaultInterface=true`, `useSpringBoot4=true`, `useJackson3=true`, `useJakartaEe=true`. Pin the exact plugin version in Maven; do not put the patch in OpenSpec.
- **Models:** generate external DTOs from OpenAPI; do **not** use `schemaMappings` onto `lib/backend-api` types by default.
- **Packages:** base `com.skidata` ([gateway-language](../openspec/specs/gateway/gateway-language/spec.md)). Suggested generated packages: `com.skidata.gateway.generated.api` / `com.skidata.gateway.generated.model` (adjust only if generation layout requires it).
- **Spring Boot:** gateway uses **Spring Boot 4** with its **own** version property/BOM import (start at 4.1.2 to match current backend coincidentally). Must **not** be forced to share root `spring-boot.version` with backend. See [gateway-platform](../openspec/specs/gateway/gateway-platform/spec.md).
- **Dependencies (runtime):** `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `org.openapitools:jackson-databind-nullable` (0.2.13 per generator Boot 4 template). Keep `crystal-playground-backend-api`. **MUST NOT** depend on `crystal-playground-backend-data` (direct or transitive).
- **Generator is build-time only** — not a runtime dependency.
- **Architecture:** handwritten `@RestController` implements generated API interface; maps external ↔ backend; invokes backend. No extra service layer for forwarding-only code.
- **Backend call mapping:**
  - `POST /sale` (`createSale`) → backend GraphQL `createSale` at `/api/graphql`
  - `cancelSale` (add to OpenAPI) → backend `PATCH /api/sale/{id}` with body setting `cancelled: true` (and honor backend ETag/`If-Match` if required by existing REST behavior)
  - `POST /sale/by-point-of-sale` → backend `POST /api/sale/by-point-of-sale`
- **Ports:** backend stays on **8080**; gateway on **8081** (already illustrated in `sale.yaml` servers).
- **Auth:** none for skeleton (backend sale APIs currently require no auth).

## Normative specs already in place (do not reinvent)

| Capability | Path |
|---|---|
| gateway-generator | [openspec/specs/gateway/gateway-generator/spec.md](../openspec/specs/gateway/gateway-generator/spec.md) |
| gateway-platform | [openspec/specs/gateway/gateway-platform/spec.md](../openspec/specs/gateway/gateway-platform/spec.md) |
| gateway-build / language | existing |
| Backend sale behavior | [openspec/specs/backend/backend-api-sale/spec.md](../openspec/specs/backend/backend-api-sale/spec.md) |

OpenSpec leads code: implement until `app/gateway` satisfies the gateway OpenSpecs above. Do **not** add operation-level OpenSpec scenarios for gateway routes.

## Architecture

```mermaid
flowchart LR
  Ext[External HTTP client]
  GenApi[Generated SaleApi + DTOs]
  Ctrl[Handwritten SaleController]
  Gql[Backend GraphQL /api/graphql]
  Rest[Backend REST /api/sale...]
  Ext --> GenApi
  GenApi --> Ctrl
  Ctrl -->|createSale| Gql
  Ctrl -->|cancelSale PATCH cancelled| Rest
  Ctrl -->|by-point-of-sale| Rest
```

```text
app/gateway/
├── pom.xml                          # own Boot BOM + deps + openapi-generator plugin
├── src/main/java/com/skidata/
│   ├── GatewayRunner.java           # Spring Boot entrypoint
│   └── gateway/sale/
│       └── SaleController.java      # implements generated API
└── src/main/resources/
    ├── application.properties       # server.port=8081, backend base URL
    └── openapi/sale.yaml            # extend with cancelSale
target/generated-sources/openapi/    # uncommitted
```

## Tasks

1. [x] **Extend OpenAPI** [`app/gateway/src/main/resources/openapi/sale.yaml`](../app/gateway/src/main/resources/openapi/sale.yaml)
   - Add `cancelSale` (suggested: `POST /sale/{id}/cancel` or `PATCH /sale/{id}` with cancelled — pick one consistent REST shape; document mapping to backend `PATCH /api/sale/{id}` with `{"cancelled": true}`).
   - Keep `createSale` and `queryAllSaleByPointOfSale` as-is unless generation forces schema tweaks.
   - Do **not** duplicate backend behavioral rules in OpenSpec.

2. [x] **Wire `app/gateway/pom.xml`**
   - Own `spring-boot.version` (4.1.2 initially) + import `spring-boot-dependencies` for the gateway module (independent of root backend BOM coupling).
   - Add runtime deps required by [gateway-platform](../openspec/specs/gateway/gateway-platform/spec.md).
   - Add `openapi-generator-maven-plugin` 7.27.0 per [gateway-generator](../openspec/specs/gateway/gateway-generator/spec.md) and the locked decisions above (packages under `com.skidata…`).
   - `spring-boot-maven-plugin` with main class `com.skidata.GatewayRunner`.
   - Verify `mvn -pl app/gateway -am dependency:tree` has **no** `crystal-playground-backend-data`.

3. [x] **Generate and compile smoke**
   - `mvn -pl app/gateway -am clean generate-sources compile`
   - Confirm generated API interface methods for the three operations and models under `target/generated-sources`.
   - Fix OpenAPI or config options if generation/compilation fails (Boot 4 / Jackson 3 / nullable). Register `JsonNullable` module if required at runtime.

4. [x] **Runnable skeleton**
   - `GatewayRunner` + minimal `application.properties` (`server.port=8081`, backend base URL default `http://localhost:8080`).
   - `SaleController` implements generated API:
     - `createSale` — HTTP client POST GraphQL mutation to backend; map request/response DTOs.
     - `cancelSale` — HTTP client PATCH sale with `cancelled: true`; propagate id; handle 404/412 reasonably for a skeleton.
     - `queryAllSaleByPointOfSale` — HTTP client POST JSON to backend jOOQ endpoint; map payload.
   - Prefer Spring’s HTTP client facilities already on the Boot 4 classpath; add the smallest client dependency needed (do not pull GraphQL server stack).
   - Keep mapping in the controller unless it becomes large enough to extract.

5. [x] **Minimal verification (not Playwright)**
   - At least: module compiles; optional thin test or README curl examples proving the three routes are mapped (MockWebServer / `@SpringBootTest` with mocked backend is acceptable; full Testcontainers backend is optional for skeleton).
   - Manual check path: backend on 8080 + gateway on 8081.

6. [x] **README**
   - Add/update command register entries for generating sources, running the gateway, and example curls for the three operations (only if tooling/commands changed).

7. [x] **Docs hygiene (required by AGENTS.md)**
   - Run `obsidian-maintainer` / `consistency-checker` after implementation.
   - Do not reference this plan from openspec/obsidian/doc.

## Implementation notes

### createSale → GraphQL

Backend schema: `createSale(input: CreateSaleInput!): CreateSalePayload!` in `lib/backend-data` GraphQL resources. Endpoint: `POST /api/graphql`. Reuse the same input field names as OpenAPI/`CreateSaleInput` where possible. Select a minimal payload selection set matching the OpenAPI response schemas (`sale`, `customer`, `pointOfSale`).

### cancelSale → PATCH

`Sale.cancelled` is mandatory boolean, default `false` ([backend-api-sale](../openspec/specs/backend/backend-api-sale/spec.md)). Spring Data REST: `PATCH /api/sale/{id}`. Skeleton may send a JSON merge patch / partial body with `cancelled: true`. If backend requires `If-Match`/`ETag` for writes, either fetch ETag first or document the limitation in README for the skeleton — prefer a working happy path.

### by-point-of-sale → jOOQ REST

Backend: `POST /api/sale/by-point-of-sale` with optional `pointOfSaleExternalId` / `invoiceStatus` (`0`/`1`). Response `allRow[]` with `pointOfSale`, `invoiceStatus`, `saleCount`, `totalAmount`.

### Generator config starting point

Configure the plugin from the locked decisions and [gateway-generator](../openspec/specs/gateway/gateway-generator/spec.md). Verify:

- `generateSupportingFiles=false` does not break compilation
- nullable / Jackson 3 annotation options against actual `sale.yaml`
- `addCompileSourceRoot=true` (no build-helper unless needed)

Do not commit generated Java sources.

## Suggested commits (optional split)

1. OpenAPI `cancelSale` (+ tiny description tweaks)
2. Gateway POM: Boot BOM + deps + generator; green `generate-sources`/`compile`
3. Runner + controller forwarding + README curls

Message style: `CRT-2: …` (match existing jj/git subjects).

## Done when

- [x] `sale.yaml` documents all three ticket operations
- [x] `mvn -pl app/gateway -am clean compile` succeeds with generation
- [x] Gateway starts on 8081 and forwards the three ops to backend 8080
- [x] OpenSpecs `gateway-generator` and `gateway-platform` are satisfied by the module
- [x] No `backend-data` on the gateway dependency tree
- [x] README updated if commands were added
- [x] Obsidian/consistency pass completed for the change set
