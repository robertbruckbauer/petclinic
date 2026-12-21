# CRT-2 — Gateway Order API

Add the Order API described by the provided [order.yaml](../openapi/order.yaml) to the existing gateway and forward its operations to the backend.
Each specification is processed twice by OpenAPI Generator: one pass for the DTOs, one pass for the server interfaces.

## Constraints

- **Build tool is Gradle.**
- **Spring Boot is 4.2.1, following the master branch; do not change it in this work.**
- **The gateway skeleton already exists; do not recreate it.**
- **One consistent Spring Boot version for `app:backend`, `app:migrate` and `app:gateway`,** managed centrally in `settings.gradle` (`pluginManagement` plugin version).
  No module declares its own Boot version, BOM import or version property.
- **OpenAPI Generator is 7.27**, version configured centrally in `settings.gradle` (`pluginManagement` plugin version).
- **The OpenAPI specification is provided in `openapi/order.yaml`; do not create a replacement contract. Treat it as authoritative for DTO fields and constraints. Add `If-Match` as a header parameter for `cancelOrder`.**
- **Backend delegation constraint:** preserve the behavior of existing backend REST/GraphQL operations. The only permitted backend changes are replacing their app-package input value types with the corresponding OpenAPI-generated DTOs, plus the mechanical type, import, and accessor updates needed to use those DTOs.

## Ticket outcomes (checklist)

- [ ] OpenSpec capabilities `gateway-api-order`, `gateway-build`, `gateway-container`, `gateway-language`, `gateway-platform`, and `gateway-generator` have requirements and scenarios
- [ ] Decision: outward contracts are OpenAPI files in top-level `openapi/` (not OpenSpec `-api-*`)
- [ ] `openapi/order.yaml` operations generated as DTOs and server interfaces
- [ ] DTOs generated into `lib/backend-api` under base package `esy.dto`
- [ ] Existing `app:gateway` wired to generator pass 2
- [ ] Handwritten Order controller implementing the generated API and forwarding to the backend
- [ ] Generated Order input DTOs are used by the gateway and replace corresponding input value types in the backend app packages
- [ ] Existing backend REST/GraphQL behavior and schemas remain unchanged
- [ ] Arc42 goal, solution strategy, and gateway contract/generation decision updated after implementation
- [ ] README command register updated if new developer commands are added

## Out of scope

- Updating Spring Boot (constraint)
- Playwright (or any browser e2e) against the gateway
- mTLS gateway → backend
- Changing backend REST/GraphQL behavior or schemas; replacing app-package input value types with generated DTOs and making only the mechanical changes needed to use them is allowed
- Duplicating OpenAPI schema field definitions in OpenSpec prose
- Adding a new `app/deploy` composition entry for the gateway; retain its existing image build configuration
- Custom Mustache templates / dual generator implementations
- Separate adapter/service/facade layers beyond a thin `@RestController`

## Locked decisions

- **Contract location:** use the provided top-level `openapi/order.yaml`, shared by `lib:backend-api` for DTOs and `app:gateway` for server interfaces.
  Add `If-Match` as a `cancelOrder` header parameter.
- **Operations:** implement `createOrder`, `cancelOrder`, and `queryAllOrderByPointOfSale` exactly as defined in `openapi/order.yaml`.
- **Generator version:** Gradle plugin `org.openapi.generator` declared once in `settings.gradle` `pluginManagement { plugins { … version '7.27.0' } }`, next to the Spring Boot and Spotless plugins.
  Modules apply it without a version.
  Do not put the patch version in OpenSpec.
- **Generator options:** generator `spring`, library `spring-boot`, `useSpringBoot4=true`, `useJackson3=true`, `useJakartaEe=true`, `openApiNullable=false`, `annotationLibrary=none`, `documentationProvider=none` (no swagger-annotations dependency).
  Nullable schema properties use plain nullable Java references; omitted and explicit `null` are treated identically.
- **Two passes per specification, same generator settings:**

  | Pass | Module | Generates | `globalProperties` | Extra options |
  |---|---|---|---|---|
  | 1 DTOs | `lib:backend-api` | models only | `models=""`, `supportingFiles=false` | — |
  | 2 server | `app:gateway` | API interfaces only | `apis=""`, `supportingFiles=false` | `interfaceOnly=true`, `skipDefaultInterface=true` |

  Both passes use the same `inputSpec`, `modelPackage` and `configOptions` (except the pass-2 extras), so the generated API interfaces import exactly the DTO classes pass 1 placed in `backend-api`.
  Pass 2 does **not** generate models; there is a single copy of every DTO.
- **Shared generator configuration:** defined once in the root `build.gradle` (an `ext` map plus a small helper registering a `GenerateTask` per spec file), mirroring `ext.VERSION`.
  A buildSrc plugin only if the root script gets unwieldy.
- **DTO packages:** base package **`esy.dto`**, one sub-package per spec: `esy.dto.{domain}` (here `esy.dto.order`).
  Entities stay under `esy.api.*`; the package boundary is the only separation between OpenAPI DTOs and JPA entities.
  No DTO extends or references an entity and vice versa; no `schemaMappings`/`importMappings` onto entity types.
- **Generated input DTOs:** use the generated `esy.dto.order` input DTOs in the gateway and replace the matching app-package input value types for the backend `createSale` mutation and by-point-of-sale query, including the nested create-sale input types.
  Replace `CreateSaleInput`, `CreateSaleCustomerInput`, `CreateSalePointOfSaleInput`, `CreateSaleProductInput`, and `QuerySaleByPointOfSaleInput` with `CreateOrderInput`, `CreateOrderCustomerInput`, `CreateOrderPointOfSaleInput`, `CreateOrderProductInput`, and `QueryOrderByPointOfSaleInput`, respectively.
  Remove the replaced app-package classes when no longer referenced. Limit backend edits to the type, import, and accessor changes required for this replacement; preserve existing controller and service behavior and leave the GraphQL schema unchanged.
  Use plain nullable Java references, not `JsonNullable`; treat omitted and explicit `null` equivalently and apply contract defaults where required.
- **API packages:** generated interfaces in `esy.gateway.api.{domain}`; handwritten controllers in `esy.gateway.{domain}`.
- **Generated sources:** written to `build/generated/openapi/{pass}` per module, added to `sourceSets.main.java`, `compileJava` depends on the generate task.
  Never committed.
  Spotless targets only `src/**`, so generated code is not formatted or linted.
  Exclude `esy/dto/**` from the JaCoCo report in `backend-api`.
- **`lib:backend-api` additions:** Jackson 3 databind and Hibernate Validator are already `api` there.
  `backend-api` still pulls no Spring Boot starter; update the [backend-platform](../openspec/specs/backend/backend-platform/spec.md) dependency list scenario accordingly.
- **Gateway dependencies (runtime):** `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `project(':lib:backend-api')`.
  **MUST NOT** depend on `lib:backend-data` (direct or transitive).
  The generator is build-time only.
- **Gateway Boot setup:** use the existing `app:gateway` Boot configuration; versions are inherited from `settings.gradle`.
- **Architecture:** handwritten `@RestController` implements the generated API interface, calls the backend with Spring's `RestClient` (in the webmvc starter), and maps between DTO and backend JSON.
  No service layer for forwarding-only code.
- **Backend call mapping:**
  - `createOrder` → backend GraphQL mutation `createSale`
  - `cancelOrder` → backend `PATCH /api/sale/{id}` with `{"cancelled": true}` and `application/merge-patch+json`; pass the incoming `If-Match` header through unchanged
  - `queryAllOrderByPointOfSale` → backend `POST /api/sale/by-point-of-sale`
- **Auth:** none.
- **Java conventions:** handwritten gateway code follows the AGENTS.md Java checklist (`final`/`var`, `@NullMarked` packages, `all` prefix for collections).
  Generated code is exempt.

## Architecture

```mermaid
flowchart LR
  Spec[openapi/order.yaml]
  P1[Pass 1: DTOs]
  P2[Pass 2: server interfaces]
  Dto[lib/backend-api esy.dto.order]
  Api[app/gateway esy.gateway.api.order]
  Ctrl[Handwritten OrderController]
  Ext[External HTTP client]
  Rest[Existing Backend GraphQL and REST APIs]
  Spec --> P1 --> Dto
  Spec --> P2 --> Api
  Api -.imports.-> Dto
  Ext --> Api
  Api --> Ctrl
  Ctrl -.uses generated input DTOs.-> Rest
```

## Phases and tasks

### Phase 1 — Requirements and scenarios

Use the `openspec-maintainer` skill. Create or update `openspec/specs/gateway/{capability}/spec.md` for each capability below before implementation:

1. [x] **`gateway-api-order`** — Define `openapi/order.yaml` as the YAML OpenAPI contract. Add scenarios that verify:
   - the contract file is YAML
   - `createSale` is exposed as `POST /order`
   - `cancelSale` is exposed as `POST /order/{id}/cancel`
   - `cancelSale` uses and forwards the `If-Match` header unchanged
   - `by-point-of-sale` is exposed as `POST /order/by-point-of-sale`
   Use [backend-api-sale](../openspec/specs/backend/backend-api-sale/spec.md) as the API scenario example; keep DTO field definitions in the OpenAPI contract.
2. [x] **`gateway-build`** — Define gateway build requirements and scenarios for Gradle, the root `VERSION`, and Spotless, following [backend-build](../openspec/specs/backend/backend-build/spec.md).
3. [x] **`gateway-container`** — Define requirements and scenarios for the existing executable jar, Buildpacks, and Jib image paths, following [backend-container](../openspec/specs/backend/backend-container/spec.md). This documents the existing gateway build configuration.
4. [x] **`gateway-language`** — Define requirements and scenarios for Java 25, the `esy.gateway` package, and `GatewayRunner`, following [backend-language](../openspec/specs/backend/backend-language/spec.md).
5. [x] **`gateway-platform`** — Define Spring Boot and dependency requirements and scenarios, including use of `backend-api` and no dependency on `backend-data`, following [backend-platform](../openspec/specs/backend/backend-platform/spec.md).
6. [x] **`gateway-generator`** — Define OpenAPI Generator requirements and scenarios for the two-pass split: DTO models in `backend-api`, server stubs in `gateway`, generated from the same contract with aligned settings.
7. [x] Review [backend-platform](../openspec/specs/backend/backend-platform/spec.md) and [backend-language](../openspec/specs/backend/backend-language/spec.md) for changes needed by generated DTOs in `backend-api`; check [migrate-platform](../openspec/specs/migrate/migrate-platform/spec.md) for a Spring Boot version scenario that must remain consistent.

### Phase 2 — Contract

8. [x] Update `openapi/order.yaml` to include `If-Match` as a `cancelOrder` header parameter.
   Validate that the contract's operations and schemas align with the gateway behavior and backend input shapes without duplicating its field definitions here.

### Phase 3 — Build wiring

9. [x] **`settings.gradle`**: add `id 'org.openapi.generator' version '7.27.0'` to `pluginManagement.plugins`.
   Do not change the Spring Boot plugin version.
10. [x] **Root `build.gradle`**: shared option map and helper that registers a `GenerateTask` per `openapi/*.yaml` and pass (`generateOpenapiDtoOrder`, `generateOpenapiApiOrder`).
11. [x] **Pass 1 in `lib:backend-api`**: apply plugin, register DTO task, add output dir to `sourceSets.main.java`, `compileJava.dependsOn`, exclude `esy/dto/**` from JaCoCo.
12. [x] **Existing `app/gateway/build.gradle`**: add pass-2 generation without replacing the existing module setup.
13. [x] **Generate and compile smoke**: `./gradlew :app:gateway:clean :app:gateway:compileJava`.
    - DTOs only under `lib/backend-api/build/generated/openapi` (`esy.dto.order`).
    - API interfaces only under `app/gateway/build/generated/openapi` (`esy.gateway.api.order`), importing the `esy.dto.order` classes.
    - Confirm nullable schema properties generate as plain nullable Java references, without `JsonNullable` wrappers or a nullable-module runtime dependency.
    - `./gradlew :app:gateway:dependencies --configuration runtimeClasspath` shows **no** `backend-data`.
    - Boot version resolved in `backend`, `migrate` and `gateway` is identical (4.2.1).

### Phase 4 — Gateway operations

14. [ ] Add an Order controller to the existing gateway, implementing the generated API and using `RestClient` for backend calls; forward `cancelOrder`'s `If-Match` header unchanged.
15. [ ] Map backend GraphQL and REST responses to the response DTOs defined in `openapi/order.yaml`, exposing only contract-defined fields; propagate documented error statuses.
16. [ ] Replace app-package `CreateSaleInput`, `CreateSaleCustomerInput`, `CreateSalePointOfSaleInput`, `CreateSaleProductInput`, and `QuerySaleByPointOfSaleInput` with their corresponding generated DTOs. Remove the replaced classes when unused; limit related backend edits to required type, import, accessor, and affected-test updates, preserving behavior and schemas.
17. [ ] Use the generated Order input DTOs in the gateway controller when sending the backend GraphQL mutation variables and REST request bodies; do not map them back to the removed app-package input types.

### Phase 5 — Arc42 documentation

After implementing the gateway operations, update the bird's-eye architecture documentation. Keep it strategic; do not duplicate OpenAPI schema fields or add implementation-level detail.

18. [ ] Add the goal in `arc42/01-introduction-and-goals/goals.adoc` that OpenAPI defines the contract for the surface to external systems, exposed through the gateway as an anti-corruption layer.
19. [ ] Update `arc42/04-solution-strategy/spec-driven-development-and-delivery.adoc` and `arc42/04-solution-strategy/multi-module-repository.adoc` to reflect the contract-driven gateway and shared DTO/server-stub generation strategy.
20. [ ] Create and accept `arc42/09-architecture-decisions/0015-gateway-openapi-contract-generation.adoc`, recording the architectural decision for the OpenAPI contract and shared DTO/server-stub generation, including alternatives and consequences; update `arc42/09-architecture-decisions/overview.adoc` and link the new goal to this ADR. Keep it at bird's-eye level and distinct from ADR 0007's broader gateway decision. Use `arc42-adr-maintainer` and `arc42-adr-decider`.

### Phase 6 — Verification (no Playwright)

21. [ ] Test generated DTO binding at the backend `createSale` and by-point-of-sale inputs and at the gateway; retain existing behavior for omitted/null filters and contract defaults.
22. [ ] Test with `MockRestServiceServer` (or MockWebServer) that all three gateway operations use the specified backend calls and methods, expose only contract-defined response fields, and forward `If-Match` unchanged for `cancelOrder`.
23. [ ] Manual check the Order endpoints through the running gateway against the backend.

### Phase 7 — Docs and hygiene

24. [x] README command register: document any new source-generation command and the existing gateway run command if needed.
25. [ ] `./gradlew format`, `./gradlew check`, then `obsidian-maintainer` and `consistency-checker`.
    Do not reference this plan from openspec/obsidian/doc.

## Implementation notes

### Why two passes

Generating models in the gateway would put DTOs inside a deployable app and force every future consumer to copy them.
Generating them once into `backend-api` makes `esy.dto.*` a shared library, and the interface pass only needs the identical `modelPackage` to reference them.
Identical settings matter: a differing option (nullable handling, Jackson 3, annotation library) would change generated signatures and break the import.

## Suggested commits (optional split)

1. OpenSpec `gateway-*`
2. Generator plugin + pass 1 in `backend-api` using `openapi/order.yaml`
3. Pass 2 in the existing `app:gateway`, green compile
4. Order controller + tests + documentation

Message style: `CRT-2: …` (match existing subjects).

## Done when

- [ ] OpenSpec `gateway-api-order`, `gateway-build`, `gateway-container`, `gateway-language`, `gateway-platform`, and `gateway-generator` requirements and scenarios are satisfied
- [ ] `openapi/order.yaml` is used as the contract for all gateway operations
- [ ] The gateway and backend app packages use the generated Order input DTOs; obsolete app-package input classes are removed
- [ ] Existing backend REST/GraphQL behavior and schemas remain unchanged apart from the input-type replacement and required mechanical adaptations
- [ ] Arc42 goal, strategy, and ADR updated after implementation
- [ ] `./gradlew :app:gateway:clean :app:gateway:compileJava` succeeds with both generator passes
- [ ] DTOs exist only in `backend-api` (`esy.dto.order`); gateway API interfaces import them
- [ ] Spring Boot and OpenAPI Generator versions are declared only in `settings.gradle`; one Boot version across `backend`, `migrate`, `gateway`
- [ ] Existing gateway forwards all three Order operations to the backend
- [ ] No `backend-data` on the gateway dependency tree; `backend-api` still has no Spring Boot starter
- [ ] README updated where new commands need documenting
- [ ] `format`, `check`, obsidian and consistency passes completed
