# Gateway Retail API

Add the retail API described by the provided [retail.yaml](../openapi/retail.yaml) to the existing gateway and forward its operations to the backend.
Each specification is processed for DTOs by OpenAPI Generator.
The retail specification is also processed for server interfaces in the retail gateway library.

**Status:** Implementation tasks are complete. Phase 6 retains two outstanding verification items.

## Constraints

- **Build tool is Gradle.**
- **Spring Boot is 4.2.1, following the master branch; do not change it in this work.**
- **The gateway skeleton already exists; do not recreate it.**
- **One consistent Spring Boot version for `app:backend`, `app:migrate` and `app:gateway`,** managed centrally in `settings.gradle` (`pluginManagement` plugin version).
  No module declares its own Boot version, BOM import or version property.
- **OpenAPI Generator is 7.27**, version configured centrally in `buildSrc/build.gradle`.
- **The OpenAPI specification is provided in `openapi/retail.yaml`; do not create a replacement contract. Treat it as authoritative for DTO fields and constraints.**

## Ticket outcomes (checklist)

- [x] OpenSpec capabilities `gateway-api-order`, `gateway-build`, `gateway-container`, `gateway-language`, `gateway-platform`, and `gateway-generator` have requirements and scenarios
- [x] Decision: outward contracts are OpenAPI files in top-level `openapi/` (not OpenSpec `-api-*`)
- [x] `openapi/retail.yaml` operations generated as DTOs and server interfaces
- [x] DTOs generated into `lib/backend-api` under base package `esy.dto`
- [x] Existing `app:gateway` integrates `lib:gateway-retail`, which runs generator pass 2
- [x] Handwritten retail controller implementing the generated API and forwarding to the backend
- [x] Generated Order input DTOs are used by the gateway and replace corresponding input value types in the backend app packages
- [x] Existing backend persistence and query behavior remains unchanged; the `createSale` and by-point-of-sale response shapes use the generated DTOs
- [x] `attachInvoice` is exposed as `POST /retail/sale/{saleId}/invoice` and delegates to the existing backend mutation
- [x] Arc42 goal, solution strategy, and gateway contract/generation decision updated after implementation
- [x] README command register updated if new developer commands are added

## Out of scope

- Updating Spring Boot (constraint)
- Playwright (or any browser e2e) against the gateway
- mTLS gateway → backend
- Changing backend persistence or query behavior
- Backend response-shape changes outside the `createSale` and `attachInvoice` GraphQL mutations and by-point-of-sale REST query
- Duplicating OpenAPI schema field definitions in OpenSpec prose
- Adding a new `app/deploy` composition entry for the gateway; retain its existing image build configuration
- Custom Mustache templates / dual generator implementations
- Separate adapter/service/facade layers beyond a thin `@RestController`

## Locked decisions

- **Contract location:** use the provided top-level `openapi/retail.yaml`, shared by `lib:backend-api` for DTOs and `lib:gateway-retail` for server interfaces.
- **Operations:** implement `createSale`, `attachInvoice`, `cancelSale`, and `queryAllSaleByPointOfSale` exactly as defined in `openapi/retail.yaml`; the backend create-sale and by-point-of-sale responses use the corresponding generated payload DTOs.
- **Generator version:** Gradle plugin `org.openapi.generator` is provided by the OpenAPI Generator dependency declared once in `buildSrc/build.gradle`.
  Modules apply it without a version.
  Do not put the patch version in OpenSpec.
- **Generator options:** generator `spring`, library `spring-boot`, `useSpringBoot4=true`, `useJackson3=true`, `useJakartaEe=true`, `useJspecify=true`, `openApiNullable=false`, `annotationLibrary=none`, `documentationProvider=none` (no swagger-annotations dependency).
  Also set `generateJsonIncludeAnnotations=false` and `generateJsonSetterNullsAnnotations=false`.
  Nullable schema properties use plain nullable Java references; omitted and explicit `null` are treated identically.
- **Two passes per specification, same generator settings:**

  | Pass | Module | Generates | `globalProperties` | Extra options |
  |---|---|---|---|---|
  | 1 DTOs | `lib:backend-api` | models only | `models=""`, `apis="false"` | — |
  | 2 server | `lib:gateway-retail` | API interfaces only | `apis=""`, `models="false"` | `interfaceOnly=true`, `skipDefaultInterface=true` |

  Both passes use the same `inputSpec`, `modelPackage` and `configOptions` (except the pass-2 extras), so the generated API interfaces import exactly the DTO classes pass 1 placed in `backend-api`.
  Pass 2 does **not** generate models; there is a single copy of every DTO.
- **Shared generator configuration:** implemented by the `OpenApiGenerator` utility class in `buildSrc/src/main/java/OpenApiGenerator.java`, not an `ext` map or a custom Gradle plugin.
  The OpenAPI Generator Gradle plugin dependency is declared in `buildSrc/build.gradle`; the root `build.gradle` declares `org.openapi.generator` with `apply false`, and the modules that generate sources apply it without a version.
  `registerDto(project)` selects YAML specs under the root `openapi/` directory; `registerApi(project, specPattern)` selects the API-pass specs explicitly.
  For each selected spec, the helper registers a `generateOpenapi{Dto|Api}{Domain}` task and an aggregate `generateOpenapi{Dto|Api}` task.
  It configures the `spring` generator with the `spring-boot` library, process worker isolation, output cleanup, shared config options and the pass-specific global properties above.
  The helper attaches generated `src/main/java` to the main source set and makes `compileJava` depend on the per-spec generation task.
  Its ignore list excludes `src/main/java/org/openapitools/**`, `src/main/resources/**`, `src/test/**`, `pom.xml` and `README.md`; it does not set `supportingFiles=false`.
- **DTO packages:** base package **`esy.dto`**, one sub-package per spec: `esy.dto.{domain}` (here `esy.dto.retail`).
  Entities stay under `esy.api.*`; the package boundary is the only separation between OpenAPI DTOs and JPA entities.
  No DTO extends or references an entity and vice versa; no `schemaMappings`/`importMappings` onto entity types.
- **Generated input DTOs:** use the generated `esy.dto.retail` input DTOs in the gateway and replace the matching app-package input value types for the backend `createSale` mutation and by-point-of-sale query, including the nested create-sale input types.
  Replace the app-package input value types with the generated `CreateSaleInput`, `CreateSaleCustomerInput`, `CreateSalePointOfSaleInput`, `CreateSaleProductInput`, and `QuerySaleByPointOfSaleInput` types.
  Remove the replaced app-package classes when no longer referenced. Align the GraphQL SDL input type names and the gateway's variable declaration with the generated DTO names; preserve the input fields and operation behavior.
  Use the generated `AttachInvoiceInput` and `AttachInvoiceRecipientInput` DTOs in the backend mutation and at the gateway boundary. Keep `orderId` as a separate GraphQL argument because it comes from the REST path and is not part of the OpenAPI body DTO.
  Use plain nullable Java references, not `JsonNullable`; treat omitted and explicit `null` equivalently and apply contract defaults where required.
- **Generated response DTOs:** use `CreateSalePayload` as the `createSale` GraphQL mutation response and `QuerySaleByPointOfSalePayload` as the by-point-of-sale REST response.
  `CreateSalePayload` exposes `saleId`, `contactId`, and `pointOfSaleId`; `CancelSalePayload` exposes only its identifier. There is no separate `Order`, `Contact`, or `Location` DTO schema.
  The backend and gateway `attachInvoice` response uses `AttachInvoicePayload`, with the sale identifier in `saleId` and the recipient contact identifier in `recipientId`.
  Update the corresponding response schemas and tests to expose the contract-aligned shape while preserving the existing persistence and query behavior.
- **API packages:** generated interfaces in `esy.gateway.api.{domain}`; handwritten controllers in `esy.gateway.{domain}`.
- **Generated sources:** written to `build/generated/openapi/{dto|api}/{domain}/src/main/java` under each module's build directory, added to `sourceSets.main.java` by `OpenApiGenerator`, with `compileJava` depending on the corresponding generation task.
  Never committed.
  Spotless targets only `src/**`, so generated code is not formatted or linted.
  Exclude `esy/dto/**` from the JaCoCo report in `backend-api`.
- **`lib:backend-api` additions:** Jackson 3 databind and Hibernate Validator are already `api` there.
  `backend-api` still pulls no Spring Boot starter; update the [backend-platform](../openspec/specs/backend/backend-platform/spec.md) dependency list scenario accordingly.
- **Gateway dependencies (runtime):** `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, and `project(':lib:gateway-retail')`, which provides `backend-api`.
  **MUST NOT** depend on `lib:backend-data` (direct or transitive).
  The generator is build-time only.
- **Gateway Boot setup:** use the existing `app:gateway` Boot configuration; versions are inherited from `settings.gradle`.
- **Architecture:** handwritten `@RestController` implements the generated API interface, calls the backend with Spring's `RestClient` (in the webmvc starter), and maps between DTO and backend JSON.
  No service layer for forwarding-only code.
- **Backend call mapping:**
  - `createSale` → backend GraphQL mutation `createSale`
  - `attachInvoice` → existing backend GraphQL mutation `attachInvoice`, using the route's sale identifier as `orderId`
  - `cancelSale` → backend `PATCH /api/sale/{id}` with `{"cancelled": true}` and `application/merge-patch+json`, then return the cancelled sale's identifier
  - `queryAllSaleByPointOfSale` → backend `POST /api/sale/by-point-of-sale`
  - For GraphQL mutations, inspect the response's `errors` array before reading `data`; map the first error's integral `extensions.status` to the gateway response status, and fail explicitly if that status is missing or invalid.
- **Auth:** none.
- **Java conventions:** handwritten gateway code follows the AGENTS.md Java checklist (`final`/`var`, `@NullMarked` packages, `all` prefix for collections).
  Generated code is exempt.

## Architecture

```mermaid
flowchart LR
  Spec[openapi/retail.yaml]
  Generator[buildSrc OpenApiGenerator]
  P1[Pass 1: DTOs]
  P2[Pass 2: server interfaces]
  Dto[lib/backend-api esy.dto.retail]
  Api[lib/gateway-retail esy.gateway.api.retail]
  Ctrl[Handwritten RetailController]
  Ext[External HTTP client]
  Rest[Existing Backend GraphQL and REST APIs]
  Spec --> Generator
  Generator --> P1 --> Dto
  Generator --> P2 --> Api
  Api -.imports.-> Dto
  Ext --> Api
  Api --> Ctrl
  Ctrl -.uses generated input DTOs.-> Rest
```

## Phases and tasks

### Phase 1 — Requirements and scenarios

Use the `openspec-maintainer` skill. Create or update `openspec/specs/gateway/{capability}/spec.md` for each capability below before implementation:

1. [x] **`gateway-api-order`** — Define `openapi/retail.yaml` as the YAML OpenAPI contract. Add scenarios that verify:
   - the contract file is YAML
   - `createSale` is exposed as `POST /retail/sale`
   - `cancelSale` is exposed as `POST /retail/sale/{saleId}/cancel`
   - `by-point-of-sale` is exposed as `POST /retail/sale/by-point-of-sale`
   Use [backend-api-sale](../openspec/specs/backend/backend-api-sale/spec.md) as the API scenario example; keep DTO field definitions in the OpenAPI contract.
2. [x] **`gateway-build`** — Define gateway build requirements and scenarios for Gradle, the root `VERSION`, and Spotless, following [backend-build](../openspec/specs/backend/backend-build/spec.md).
3. [x] **`gateway-container`** — Define requirements and scenarios for the existing executable jar, Buildpacks, and Jib image paths, following [backend-container](../openspec/specs/backend/backend-container/spec.md). This documents the existing gateway build configuration.
4. [x] **`gateway-language`** — Define requirements and scenarios for Java 25, the `esy.gateway` package, and `GatewayRunner`, following [backend-language](../openspec/specs/backend/backend-language/spec.md).
5. [x] **`gateway-platform`** — Define Spring Boot and dependency requirements and scenarios, including use of `backend-api` and no dependency on `backend-data`, following [backend-platform](../openspec/specs/backend/backend-platform/spec.md).
6. [x] **`gateway-generator`** — Define OpenAPI Generator requirements and scenarios for the two-pass split: DTO models in `backend-api`, server stubs in `gateway-retail`, generated from the same contract with aligned settings.
7. [x] Review [backend-platform](../openspec/specs/backend/backend-platform/spec.md) and [backend-language](../openspec/specs/backend/backend-language/spec.md) for changes needed by generated DTOs in `backend-api`; check [migrate-platform](../openspec/specs/migrate/migrate-platform/spec.md) for a Spring Boot version scenario that must remain consistent.

### Phase 2 — Contract

8. [x] Update `openapi/retail.yaml` with the retail gateway routes and schemas.
   Validate that the contract's operations and schemas align with the gateway behavior and backend input shapes without duplicating its field definitions here.

### Phase 3 — Build wiring

9. [x] **`buildSrc/build.gradle`**: declare the OpenAPI Generator Gradle plugin dependency; retain the root `build.gradle` plugin declaration with `apply false`.
   Do not change the Spring Boot plugin version.
10. [x] **`buildSrc/src/main/java/OpenApiGenerator.java`**: centralize the generator options and register per-spec `GenerateTask`s plus aggregate `generateOpenapiDto` and `generateOpenapiApi` tasks.
    `registerDto(project)` selects YAML files from the root `openapi/`; `registerApi(project, 'retail.yaml')` selects the retail API pass.
    Per-spec tasks use the spec basename suffix (`generateOpenapiDtoRetail`, `generateOpenapiApiRetail`), store output under `build/generated/openapi/{dto|api}/{domain}`, attach generated Java to the main source set and wire it to `compileJava`.
11. [x] **Pass 1 in `lib:backend-api`**: apply `org.openapi.generator` without a version, call `OpenApiGenerator.registerDto(project)`, and exclude `esy/dto/**` from JaCoCo.
12. [x] **Pass 2 in `lib/gateway-retail/build.gradle`**: apply `org.openapi.generator` without a version and call `OpenApiGenerator.registerApi(project, 'retail.yaml')`; the existing gateway integrates the library.
13. [x] **Generate and compile smoke**: `./gradlew :app:gateway:clean :app:gateway:compileJava`.
    - DTOs only under `lib/backend-api/build/generated/openapi/dto/retail/src/main/java` (`esy.dto.retail`).
    - API interfaces only under `lib/gateway-retail/build/generated/openapi/api/retail/src/main/java` (`esy.gateway.api.retail`), importing the `esy.dto.retail` classes.
    - Confirm nullable schema properties generate as plain nullable Java references, without `JsonNullable` wrappers or a nullable-module runtime dependency.
    - `./gradlew generateOpenapiDto` and `./gradlew generateOpenapiApi` invoke the aggregate generation tasks.
    - `./gradlew :app:gateway:dependencies --configuration runtimeClasspath` shows **no** `backend-data`.
    - Boot version resolved in `backend`, `migrate` and `gateway` is identical (4.2.1).

### Phase 4 — Gateway operations

14. [x] Add a retail controller to the gateway library, implementing the generated API and using `RestClient` for backend calls; delegate `attachInvoice` to the existing backend mutation.
15. [x] Map backend GraphQL and REST responses to the response DTOs defined in `openapi/retail.yaml`, exposing only contract-defined fields; map GraphQL errors through `errors[0].extensions.status` and propagate backend error statuses.
16. [x] Use shared generated DTOs for the backend `attachInvoice` mutation; pass the sale identifier as a separate GraphQL argument. Replace the app-package input and output value types for `createSale` and by-point-of-sale with their corresponding generated DTOs. Remove replaced classes when unused; update GraphQL/REST schema declarations and focused tests while preserving persistence and query behavior.
17. [x] Use the generated Order input and response DTOs, including `AttachInvoiceInput` and `AttachInvoicePayload`, at the gateway boundary; do not map them back to app-package types.

### Phase 5 — Arc42 documentation

After implementing the gateway operations, update the bird's-eye architecture documentation. Keep it strategic; do not duplicate OpenAPI schema fields or add implementation-level detail.

18. [x] Add the goal in `arc42/01-introduction-and-goals/goals.adoc` that OpenAPI defines the contract for the surface to external systems, exposed through the gateway as an anti-corruption layer.
19. [x] Update `arc42/04-solution-strategy/spec-driven-development-and-delivery.adoc` and `arc42/04-solution-strategy/multi-module-repository.adoc` to reflect the contract-driven gateway and shared DTO/server-stub strategy: the backend maps results to shared DTOs, while gateway-local DTOs would require mapping serialized backend domain objects in the gateway.
20. [x] Create and accept `arc42/09-architecture-decisions/0015-gateway-openapi-contract-generation.adoc`, recording the architectural decision for the OpenAPI contract and shared DTO/server-stub generation, including alternatives and consequences; update `arc42/09-architecture-decisions/overview.adoc` and link the new goal to this ADR. Keep it at bird's-eye level and distinct from ADR 0007's broader gateway decision. Use `arc42-adr-maintainer` and `arc42-adr-decider`.

### Phase 6 — Verification (no Playwright)

21. [x] Test generated DTO binding at the backend `createSale` and by-point-of-sale inputs and at the gateway; retain existing behavior for omitted/null filters and contract defaults.
22. [ ] Add gateway tests for `cancelSale` delegation and GraphQL error handling; verify backend calls and methods, contract-defined response fields, propagation of `errors[0].extensions.status`, and explicit failure when the status is absent or invalid.
23. [ ] Manually check the retail endpoints through the running gateway against the backend.

### Phase 7 — README and verification

24. [x] README command register: document any new source-generation command and the existing gateway run command if needed.
25. [x] `./gradlew format` and `./gradlew check`.
    Do not reference this plan from openspec/obsidian/doc.

## Implementation notes

### Why two passes

Generating models in the gateway would put DTOs inside a deployable app and force every future consumer to copy them.
With shared generated types, the backend maps its results to the shared DTOs and the gateway can return those DTOs without another mapping.
Gateway-local generated types would instead require the gateway to map serialized backend domain objects to its local DTOs.
Generating the shared types once into `backend-api` makes `esy.dto.*` a reusable library, and the interface pass only needs the identical `modelPackage` to reference them.
Identical settings matter: a differing option (nullable handling, Jackson 3, annotation library) would change generated signatures and break the import.

## Definition of done

- [x] OpenSpec `gateway-api-order`, `gateway-build`, `gateway-container`, `gateway-language`, `gateway-platform`, and `gateway-generator` requirements and scenarios are satisfied
- [x] `openapi/retail.yaml` is used as the contract for all gateway operations
- [x] The gateway and backend app packages use the generated Order input and response DTOs; obsolete app-package value classes are removed
- [x] Backend persistence and query behavior is unchanged; the `createSale` and by-point-of-sale response schemas use the generated payload DTOs
- [x] Arc42 goal, strategy, and ADR updated after implementation
- [x] `./gradlew :app:gateway:clean :app:gateway:compileJava` succeeds with both generator passes
- [x] DTOs exist only in `backend-api` (`esy.dto.retail`); gateway API interfaces import them
- [x] Spring Boot is declared only in `settings.gradle`, with one Boot version across `backend`, `migrate`, and `gateway`; OpenAPI Generator is declared only in `buildSrc/build.gradle`
- [x] Existing gateway forwards all four retail operations to the backend
- [x] No `backend-data` on the gateway dependency tree; `backend-api` still has no Spring Boot starter
- [x] README updated where new commands need documenting
- [x] `format` and `check` pass
- [ ] Gateway cancellation and GraphQL error-handling tests in Phase 6 pass
- [ ] Manual gateway-to-backend retail endpoint check in Phase 6 is complete
