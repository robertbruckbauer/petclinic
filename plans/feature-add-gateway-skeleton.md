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
- **The OpenAPI specification is provided in `openapi/order.yaml`; do not create a replacement contract. Add `If-Match` as a header parameter for `cancelOrder`.**

## Ticket outcomes (checklist)

- [ ] OpenSpec capability `gateway-generator` created
- [ ] Decision: outward contracts are OpenAPI files in top-level `openapi/` (not OpenSpec `-api-*`)
- [ ] `openapi/order.yaml` operations generated as DTOs and server interfaces
- [ ] DTOs generated into `lib/backend-api` under base package `esy.dto`
- [ ] Existing `app:gateway` wired to generator pass 2
- [ ] Handwritten Order controller implementing the generated API and forwarding to the backend
- [ ] README command register updated if new developer commands are added

## Out of scope

- Updating Spring Boot (constraint)
- Playwright (or any browser e2e) against the gateway
- mTLS gateway → backend
- Behavioral OpenSpec `gateway-api-*` scenarios (OpenAPI remains authoritative for outward operations)
- Container image (`jib`/`bootBuildImage`) and `app/deploy` compose entry for the gateway
- Custom Mustache templates / dual generator implementations
- Separate adapter/service/facade layers beyond a thin `@RestController`

## Locked decisions

- **Contract location:** use the provided top-level `openapi/order.yaml`, shared by `lib:backend-api` for DTOs and `app:gateway` for server interfaces.
  Add `If-Match` as a `cancelOrder` header parameter.
- **Operations:** implement `createOrder`, `cancelOrder`, and `queryAllOrderByPointOfSale` exactly as defined in `openapi/order.yaml`.
- **Generator version:** Gradle plugin `org.openapi.generator` declared once in `settings.gradle` `pluginManagement { plugins { … version '7.27.0' } }`, next to the Spring Boot and Spotless plugins.
  Modules apply it without a version.
  Do not put the patch version in OpenSpec.
- **Generator options:** generator `spring`, library `spring-boot`, `useSpringBoot4=true`, `useJackson3=true`, `useJakartaEe=true`, `openApiNullable=true`, `annotationLibrary=none`, `documentationProvider=none` (no swagger-annotations dependency).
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
- **API packages:** generated interfaces in `esy.gateway.api.{domain}`; handwritten controllers in `esy.gateway.{domain}`.
- **Generated sources:** written to `build/generated/openapi/{pass}` per module, added to `sourceSets.main.java`, `compileJava` depends on the generate task.
  Never committed.
  Spotless targets only `src/**`, so generated code is not formatted or linted.
  Exclude `esy/dto/**` from the JaCoCo report in `backend-api`.
- **Central dependency versions:** `org.openapitools:jackson-databind-nullable` (0.2.13 per generator Boot 4 template; not in the Boot BOM) is declared once as a library in the `extraLibs` version catalog in `settings.gradle`, next to `playwright`.
- **`lib:backend-api` additions:** `api(extraLibs.jacksonDatabindNullable)`.
  Jackson 3 databind and Hibernate Validator are already `api` there.
  `backend-api` still pulls no Spring Boot starter; update the [backend-platform](../openspec/specs/backend/backend-platform/spec.md) dependency list scenario accordingly.
- **Gateway dependencies (runtime):** `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `extraLibs.jacksonDatabindNullable`, `project(':lib:backend-api')`.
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
  Rest[Backend GraphQL and REST APIs]
  Spec --> P1 --> Dto
  Spec --> P2 --> Api
  Api -.imports.-> Dto
  Ext --> Api
  Api --> Ctrl
  Ctrl --> Rest
```

## Phases and tasks

### Phase 1 — OpenSpec (leads code)

Use the `openspec-maintainer` skill.
The gateway skeleton already has its build, language, and platform setup; document only the new generator requirement.

1. [ ] **gateway-generator** — OpenAPI Generator `spring`, interface-only; two passes with identical settings; version centrally configured in `settings.gradle`; DTOs under `esy.dto`, separate from entities.
2. [ ] Update [backend-platform](../openspec/specs/backend/backend-platform/spec.md) (new `backend-api` dependency, generated `esy.dto` package) and, if it lists `backend-api` packages, [backend-language](../openspec/specs/backend/backend-language/spec.md).
   Check `migrate-platform` for a Boot-version scenario that must stay consistent.

Do **not** add operation-level OpenSpec scenarios for gateway routes.

### Phase 2 — Contract

3. [ ] Update `openapi/order.yaml` to include `If-Match` as a `cancelOrder` header parameter; validate that the contract's operations and schemas align with the intended gateway behavior.

### Phase 3 — Build wiring

4. [ ] **`settings.gradle`**: add `id 'org.openapi.generator' version '7.27.0'` to `pluginManagement.plugins`; add `jackson-databind-nullable` to `extraLibs`.
   Do not change the Spring Boot plugin version.
5. [ ] **Root `build.gradle`**: shared option map and helper that registers a `GenerateTask` per `openapi/*.yaml` and pass (`generateOpenapiDto`, `generateOpenapiApi`).
6. [ ] **Pass 1 in `lib:backend-api`**: apply plugin, register DTO task, add output dir to `sourceSets.main.java`, `compileJava.dependsOn`, add `jackson-databind-nullable`, exclude `esy/dto/**` from JaCoCo.
7. [ ] **Existing `app/gateway/build.gradle`**: add pass-2 generation without replacing the existing module setup.
8. [ ] **Generate and compile smoke**: `./gradlew :app:gateway:clean :app:gateway:compileJava`.
    - DTOs only under `lib/backend-api/build/generated/openapi` (`esy.dto.order`).
    - API interfaces only under `app/gateway/build/generated/openapi` (`esy.gateway.api.order`), importing the `esy.dto.order` classes.
    - Fix OpenAPI or options if Boot 4 / Jackson 3 / nullable generation fails; register the `JsonNullable` module at runtime if required.
    - `./gradlew :app:gateway:dependencies --configuration runtimeClasspath` shows **no** `backend-data`.
    - Boot version resolved in `backend`, `migrate` and `gateway` is identical (4.2.1).

### Phase 4 — Gateway operations

9. [ ] Add an Order controller to the existing gateway, implementing the generated API and using `RestClient` for backend calls; forward `cancelOrder`'s `If-Match` header unchanged.
10. [ ] Map backend GraphQL and REST responses to the DTOs defined in `openapi/order.yaml`; propagate documented error statuses.

### Phase 5 — Verification (no Playwright)

11. [ ] Test with `MockRestServiceServer` (or MockWebServer) that all three operations map to the specified backend calls and methods, including unchanged `If-Match` forwarding for `cancelOrder`.
12. [ ] Manual check the Order endpoints through the running gateway against the backend.

### Phase 6 — Docs and hygiene

13. [ ] README command register: document any new source-generation command and the existing gateway run command if needed.
14. [ ] `./gradlew format`, `./gradlew check`, then `obsidian-maintainer` and `consistency-checker`.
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

- [ ] OpenSpec `gateway-generator` and related backend dependency requirements are satisfied
- [ ] `openapi/order.yaml` is used as the contract for all gateway operations
- [ ] `./gradlew :app:gateway:clean :app:gateway:compileJava` succeeds with both generator passes
- [ ] DTOs exist only in `backend-api` (`esy.dto.order`); gateway API interfaces import them
- [ ] Spring Boot and OpenAPI Generator versions are declared only in `settings.gradle`; one Boot version across `backend`, `migrate`, `gateway`
- [ ] Existing gateway forwards all three Order operations to the backend
- [ ] No `backend-data` on the gateway dependency tree; `backend-api` still has no Spring Boot starter
- [ ] README updated where new commands need documenting
- [ ] `format`, `check`, obsidian and consistency passes completed
