# CRT-1 — Fix REST API filtering for nested properties

**Issued:** 2026-12-16

Work around a Spring Data REST regression that silently drops nested QueryDSL filter query parameters (e.g. `?address.street=Haupt`), so Spring Data REST + QueryDSL collection filtering works for embedded paths the same way it already works for top-level string properties.

**Status:** Keep this plan as a **ready solution** if product needs nested property filters **before** Spring Data REST ships an upstream fix. The codebase currently stays lean (stock SDR only) and pins the gap with failure-path tests in `ContactRestApiFilteringTest` — implement this plan only when nested queries become necessary earlier than upstream support.

## Goal

- Restore nested filter parameters such as `GET /api/contact?address.street=…`, `address.zip`, `address.city`, `address.country` without changing the public query-param shape (keep dotted paths).
- Keep the existing GH-2572 intent for **top-level** filters: only Jackson-visible properties are filterable; `@JsonProperty` renames still map to persistent names.
- Prove behaviour with `ContactRestApiFilteringTest` against `Contact` / embedded `Address` and shared `contact.sql` fixtures (move nested cases from the unsupported failure-path MethodSource into the happy path once this workaround is applied).
- Document the pitfall and workaround in the knowledge graph (agents only) so future sessions do not re-discover the silent “returns all rows” failure mode.

## Problem

### Upstream defect

Spring Data REST 5.1.x (Boot 4.1.2 → `spring-data-rest-webmvc` 5.1.2) builds QueryDSL predicates in package-private

`org.springframework.data.rest.webmvc.config.QuerydslAwareRootResourceInformationHandlerMethodArgumentResolver`.

Before calling `QuerydslPredicateBuilder`, it runs `filterByJacksonVisibility`:

- Looks up each request-parameter **key as a whole** in `MappedJacksonProperties` (top-level Jackson field names only).
- A nested key such as `address.street` is never a map key → the entry is **discarded**.
- The predicate becomes empty → the collection endpoint returns **every row** with `200 OK` (no 400, no warning).

Tracked upstream as [spring-projects/spring-data-rest#2579](https://github.com/spring-projects/spring-data-rest/issues/2579); proposed fix [PR #2581](https://github.com/spring-projects/spring-data-rest/pull/2581) (segment-by-segment Jackson resolution) was not available in the dependency line used here.

### Why QueryDSL / binders are not the bug

- `QuerydslPredicateBuilder` and `QuerydslBindings.getPropertyPath(...)` already resolve dotted paths.
- Repositories already bind `String.class` via `stringEqOrLikeIgnoreCaseBinding` on `JsonJpaQueryRepository`.
- Top-level filters (`?name=…`, `?title=…`) work with the stock resolver; only nested keys fail.

### Observed symptom (Contact)

With enriched `contact.sql` (distinct `address_*` per row), stock SDR:

| Request | Expected | Actual (stock) |
|---|---|---|
| `GET /api/contact?address.street=Haupt` | Max only | all 3 contacts |
| `GET /api/contact?name=Muster` | Max + Mia | Max + Mia (OK) |

## Decisions (locked)

| Decision | Choice | Rationale |
|---|---|---|
| Approach | Application-level workaround, not wait for upstream merge | Nested filters required when product cannot wait for SDR |
| Mechanism | Custom `RootResourceInformationHandlerMethodArgumentResolver` subclass, registered `@Primary` | Stock `QuerydslAware…` is package-private; cannot patch in place; `@Primary` wins `getBean(Class)` used by SDR config |
| Public API | Keep dotted params (`address.street`) | Matches Spring Data property-path docs; avoid flat aliases that change the contract |
| Top-level behaviour | Preserve Jackson visibility + rename mapping | Same gate as GH-2572 for non-dotted keys |
| Nested behaviour | If the **first** path segment is Jackson-visible on the domain type, forward `persistentRootName + remainder` | Embeddables (e.g. `Address`) are often not `PersistentEntity`s, so full segment-by-segment `MappedJacksonProperties` (as in PR #2581) would reject valid `address.*` filters |
| Location | `esy.rest.NestedPathAwareQuerydslRootResourceInformationHandlerMethodArgumentResolver` | Same module as other REST platform types; wired from `EndpointConfiguration` |
| Scope | Platform-wide for all QueryDSL-exported repositories | One bean; Contact is the proving ground, not a Contact-only hack |
| Out of scope | Forking/shading `spring-data-rest-webmvc`; changing JSON shape (`@JsonUnwrapped`); flat query aliases | Heavier or changes the public filter API |

## Architecture

```mermaid
sequenceDiagram
  participant Client
  participant SDR as RepositoryRestHandler
  participant Resolver as NestedPathAwareResolver
  participant Jackson as MappedJacksonProperties
  participant Qdsl as QuerydslPredicateBuilder
  participant Repo as ContactRepository

  Client->>SDR: GET /api/contact?address.street=Haupt
  SDR->>Resolver: postProcess(QuerydslPredicate, params)
  Resolver->>Jackson: getPersistentProperty("address")
  Jackson-->>Resolver: PersistentProperty address
  Note over Resolver: forward key address.street
  Resolver->>Qdsl: getPredicate(type, params, bindings)
  Qdsl->>Repo: findAll(predicate)
  Repo-->>Client: Max Mustermann only
```

### Filter algorithm (`filterByJacksonVisibility`)

For each request parameter key:

1. If `MappedJacksonProperties` for the domain type is null → forward the map unchanged (same as stock).
2. **No dot** → `getPersistentProperty(key)`; if present, put under `property.getName()` (honours `@JsonProperty` renames).
3. **Has dot** → resolve first segment only; if that root property is visible, put under `rootProperty.getName() + key.substring(dot)` (e.g. Jackson alias `addr` + `.street` → `address.street` when persistent name is `address`).
4. Otherwise drop the parameter (hidden / unknown root).

Paging (`page`/`size`) and sorting (`sort`) are not Jackson entity properties and are handled by other argument resolvers; they are simply absent from the filtered QueryDSL map (same as stock).

## Implementation steps

### 1. Custom resolver class

**File:** `lib/backend-data/src/main/java/esy/rest/NestedPathAwareQuerydslRootResourceInformationHandlerMethodArgumentResolver.java`

- Extend public `RootResourceInformationHandlerMethodArgumentResolver`.
- Mirror stock Querydsl-aware `postProcess`: require `@QuerydslPredicate`, resolve `QuerydslPredicateExecutor`, build predicate, wrap with `QuerydslRepositoryInvokerAdapter`.
- Constructor dependencies (aligned with SDR’s `repoRequestArgumentResolver` bean):
  - `Repositories`
  - `RepositoryInvokerFactory`
  - `ResourceMetadataHandlerMethodArgumentResolver`
  - `ConversionService` (for `QuerydslPredicateBuilder`)
  - `QuerydslBindingsFactory`
  - `PersistentEntities` + `ObjectMapper` → `jacksonPropertiesLookup` via `MappedJacksonProperties.forSerialization`
- Implement nested-aware `filterByJacksonVisibility` as above.
- Class-level Javadoc must cite spring-data-rest#2579 and state why this exists.

Java style: `@NullMarked` package rules, `final` parameters, `var` locals.

### 2. Register `@Primary` bean

**File:** `lib/backend-data/src/main/java/esy/EndpointConfiguration.java`

```java
@Bean
@Primary
public RootResourceInformationHandlerMethodArgumentResolver nestedPathAwareRepoRequestArgumentResolver(
        Repositories repositories,
        ResourceMetadataHandlerMethodArgumentResolver resourceMetadataHandlerMethodArgumentResolver,
        @Qualifier("repositoryInvokerFactory") RepositoryInvokerFactory repositoryInvokerFactory,
        @Qualifier("mvcConversionService") ConversionService conversionService,
        QuerydslBindingsFactory querydslBindingsFactory,
        PersistentEntities persistentEntities,
        ObjectMapper objectMapper) {
    return new NestedPathAwareQuerydslRootResourceInformationHandlerMethodArgumentResolver(...);
}
```

Notes:

- Bean name must **differ** from SDR’s `repoRequestArgumentResolver` to avoid definition-override fights; `@Primary` ensures `getBean(RootResourceInformationHandlerMethodArgumentResolver.class)` returns this instance.
- Qualifiers match SDR wiring (`repositoryInvokerFactory`, `mvcConversionService`).
- Use `tools.jackson.databind.ObjectMapper` (Boot 4 / Jackson 3), consistent with `MappedJacksonProperties` in SDR 5.1.2.

### 3. Fixtures for nested discrimination

**File:** `lib/backend-data/src/test/resources/sql/contact.sql`

Enrich the three shared contacts with distinct `address_*` (and titles as required by other tests). Do **not** add a separate filtering-only SQL file. Update any assertions that previously expected absent title/address on Max (e.g. `ContactRestApiTest.getApiContactById`).

### 4. Feature tests

**File:** `lib/backend-data/src/test/java/esy/rest/FilteringRestApiTest.java`

Same stack as `ContactRestApiPagingTest` / `ContactRestApiSortingTest`.

When applying this workaround:

1. Remove `getApiContactFilterByNestedPropertyUnsupported` (failure-path canary).
2. Add nested `address.*` cases to `getApiContactFilterByProperty` happy path with filtered expected names.
3. Keep top-level name/title and `stringEqOrLikeIgnoreCaseBinding` coverage.

Without the resolver workaround, nested cases fail with `$.content.length()` = 3 instead of 1 — that failure is the regression signal if the `@Primary` bean is removed or upstream behaviour changes.

### 5. Knowledge graph (agents)

- Update `obsidian/backend/querydsl-rest-nested-filter-params.md` to describe the `@Primary` nested-path-aware resolver (and link from `backend/MOC.md`).
- Do not reference this plan file from durable docs (`doc/`, `openspec/`, `obsidian/`).

## Security / behaviour limits (accepted)

| Topic | Behaviour |
|---|---|
| Nested `@JsonIgnore` leaf | First-segment gate only; a hidden nested leaf under a visible root may still reach QueryDSL (stricter segment-by-segment visibility is PR #2581; embeddables break that approach without richer mapping) |
| Unknown nested root | Dropped (same as unknown top-level) |
| `@JsonProperty` on root of nested path | First segment remapped to persistent name; remainder kept |
| Removing `@Primary` | Silent return of unfiltered collections for nested params |

## Verification

```text
mvn -pl lib/backend-data -am test "-Dtest=FilteringRestApiTest,ContactRestApiTest#getApiContactById" "-Dsurefire.failIfNoSpecifiedTests=false"
```

Expect:

- All `ContactRestApiFilteringTest` nested `address.*` cases green.
- Top-level name/title and binder cases still green.
- `ContactRestApiTest.getApiContactById` matches seeded fixture fields.

Optional regression check: temporarily disable the `@Primary` bean and confirm nested cases fail again (documents dependency on the workaround).

## Exit criteria

- [ ] `NestedPathAwareQuerydslRootResourceInformationHandlerMethodArgumentResolver` present and documented against #2579
- [ ] `@Primary` bean registered in `EndpointConfiguration`
- [ ] `ContactRestApiFilteringTest` covers nested `address.*` filters on the happy path and passes
- [ ] Shared `contact.sql` supports nested discrimination; dependent Contact assertions updated
- [ ] Obsidian note describes the workaround (not “unsupported only”)
- [ ] No durable documentation links into `plans/`

## Follow-up (not this change)

- Revisit when Spring Data REST merges nested-path Jackson filtering (#2581 or successor): prefer deleting the workaround and relying on stock SDR if behaviour is equivalent for `@Embedded` types.
- If product needs full nested `@JsonIgnore` enforcement, extend the workaround toward segment-by-segment resolution that still works for embeddables (e.g. walk `PersistentProperty` type graph without requiring a `PersistentEntity` per embeddable).
