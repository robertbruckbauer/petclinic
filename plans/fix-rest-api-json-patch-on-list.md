# Fix REST API JSON Patch on List element collections

**Issued:** 2026-12-16

Enable RFC 6902 JSON Patch index add/remove on bag `List` `@ElementCollection` properties under `spring.jpa.open-in-view=false`, without turning OSIV on globally.

## Goal

- Make Spring Data REST `PATCH` with `Content-Type: application/json-patch+json` succeed for index `add` (`/-`) and `remove` (`/{index}`) on a bag `List<String>` element collection.
- Keep `spring.jpa.open-in-view=false` for all other requests (merge-patch, GET, GraphQL, etc.).
- Prove behaviour with happy-path RestApi tests.
- Document the pitfall so future sessions do not re-enable global OSIV or re-register the interceptor incorrectly.

## Preconditions

JSON Patch index ops require a `List`. A `SortedSet` / `PersistentSet` fails with `ClassCastException` on remove and cannot append via `/-`.

If the target property is not already a bag `List<String>` (no `@OrderColumn`), change it first. Shape for an entity property `allLabel` on `Sale` (adapt names as needed):

```java
@ElementCollection(fetch = FetchType.EAGER)
@CollectionTable(
        name = "sale_label",
        joinColumns = @JoinColumn(name = "id"))
@Column(name = "label")
@Getter
@JsonProperty
private List<String> allLabel;
```

```java
// constructors
this.allLabel = new ArrayList<>();
```

```java
@JsonProperty
public void setAllLabel(final @Nullable List<String> allLabel) {
    this.allLabel = dedupeAllLabel(allLabel);
}

@JsonIgnore
public Sale addAllLabel(final String... text) {
    for (final var label : text) {
        if (!this.allLabel.contains(label)) {
            this.allLabel.add(label);
        }
    }
    return this;
}

private static List<String> dedupeAllLabel(final @Nullable List<String> allLabel) {
    if (allLabel == null || allLabel.isEmpty()) {
        return new ArrayList<>();
    }
    return new ArrayList<>(new LinkedHashSet<>(allLabel));
}
```

```java
// isEqual — copy bag lists (Hibernate PersistentBag equals pitfall)
Objects.equals(
        this.allLabel == null ? null : List.copyOf(this.allLabel),
        that.allLabel == null ? null : List.copyOf(that.allLabel))
```

```java
// merge
this.allLabel = dedupeAllLabel(that.allLabel);
```

Uniqueness: write-path dedupe (first occurrence wins) plus a Liquibase unique constraint on `(id, label)` in a follow-up changeSet **without** `preConditions` (those belong only on the initial `createTable`).

Order is not part of the contract — assert membership/size only, never index order or `.first()` / `.last()`.

Platform setting that must stay false:

```properties
spring.jpa.open-in-view=false
```

## Problem

### Symptom

With a bag `List` element collection and `spring.jpa.open-in-view=false`:

```http
PATCH /api/sale/{id}
Content-Type: application/json-patch+json

[{ "op": "add", "path": "/allLabel/-", "value": "wholesale" }]
```

returns `400` (`HttpMessageNotReadableException`) caused by:

```text
org.hibernate.LazyInitializationException: Cannot lazily initialize collection (no session)
```

Essential stack frames:

```text
org.hibernate.collection.spi.AbstractPersistentCollection.initialize
org.springframework.data.rest.webmvc.json.patch.SpelPath$TypedSpelPath.addValue
org.springframework.data.rest.webmvc.json.patch.AddOperation.perform
org.springframework.data.rest.webmvc.config.JsonPatchHandler.applyPatch
org.springframework.data.rest.webmvc.config.PersistentEntityResourceHandlerMethodArgumentResolver.readPatch
```

(For remove: `SpelPath$TypedSpelPath.removeFrom` instead of `addValue`.)

Merge-patch replace of the whole array already works — it goes through `DomainObjectReader` / the entity setter, not in-place `List` mutation on a Hibernate persistent collection after the load transaction ends:

```java
mockMvc.perform(patch(API_SALE + "/{id}", SALE_ID)
                .content(JsonJpaBuilder.of(Sale.class)
                        .setArray(QSale.sale.allLabel, "wholesale")
                        .writeJson())
                .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());
```

### Why List alone is not enough

Spring Data REST applies RFC 6902 via `SpelPath`, which mutates the live collection with `List.add` / `List.remove`.
That mutation needs an open persistence context even when the collection was EAGER-fetched: Hibernate still ties the `PersistentBag` to a session.

With OSIV off, the repository load transaction closes before patch apply finishes → LIE.

### Why a servlet `Filter` is a poor fit here

RestApi tests use `@AutoConfigureMockMvc(addFilters = false)` (security filters off):

```java
@AutoConfigureMockMvc(addFilters = false)
class SaleRestApiTest { ... }
```

A `FilterRegistrationBean` / `OpenEntityManagerInViewFilter` would not run under that MockMvc setup.
Prefer a Spring MVC `HandlerInterceptor` so production and RestApi tests share the same path.

### Why `WebMvcConfigurer#addInterceptors` alone is not enough

Spring Data REST serves repositories through `RepositoryRestHandlerMapping`.
Interceptors registered only via `WebMvcConfigurer` are not reliably attached to that mapping.
Register a **`MappedInterceptor` `@Bean`** so `AbstractHandlerMapping.detectMappedInterceptors` picks it up for SDR as well.

## Decisions (locked)

| Decision | Choice | Rationale |
|---|---|---|
| Scope of open EM | Only `Content-Type: application/json-patch+json` | Narrowest fix; merge-patch and reads stay OSIV-free |
| Mechanism | `HandlerInterceptor` wrapping `OpenEntityManagerInViewInterceptor` | Reuse Spring’s bind/unbind; avoid hand-rolled EM lifecycle |
| Registration | `@Bean MappedInterceptor(null, …)` from `EndpointConfiguration` | Visible to SDR handler mapping; path pattern `null` = all paths, gated by Content-Type |
| Global OSIV | Do **not** set `spring.jpa.open-in-view=true` | Explicit product/platform choice remains false |
| Collection type | Bag `List` (no `@OrderColumn`) | Required by `SpelPath`; uniqueness via dedupe + DB |
| Set / SortedSet | Out of scope | Clients keep merge-patch full-array replace |
| Test style | Happy-path `200` + length/membership | Order not guaranteed for bag List |

## Architecture

```mermaid
sequenceDiagram
  participant Client
  participant MappedInterceptor
  participant JsonPatchOEIV as JsonPatchOpenEntityManagerInterceptor
  participant OEIV as OpenEntityManagerInViewInterceptor
  participant SDR as RepositoryEntityController
  participant Patch as JsonPatchHandler / SpelPath
  participant EM as EntityManager

  Client->>MappedInterceptor: PATCH Content-Type json-patch+json
  MappedInterceptor->>JsonPatchOEIV: preHandle
  JsonPatchOEIV->>OEIV: preHandle (bind EM to thread)
  OEIV->>EM: open + bind
  MappedInterceptor->>SDR: patchItemResource
  SDR->>Patch: apply add /allLabel/- or remove /allLabel/0
  Patch->>EM: mutate PersistentBag (session open)
  SDR->>EM: save
  MappedInterceptor->>JsonPatchOEIV: afterCompletion
  JsonPatchOEIV->>OEIV: afterCompletion (unbind + close)
```

## Implementation steps

### 1. Add `JsonPatchOpenEntityManagerInterceptor`

Create `lib/backend-data/src/main/java/esy/JsonPatchOpenEntityManagerInterceptor.java`:

```java
package esy;

import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.http.MediaType;
import org.springframework.orm.jpa.support.OpenEntityManagerInViewInterceptor;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Opens a JPA {@link jakarta.persistence.EntityManager} for the request only when the
 * client sends {@code Content-Type: application/json-patch+json}.
 * <p>
 * RFC 6902 index add/remove mutates a persistent {@link java.util.List} during patch apply.
 * With {@code spring.jpa.open-in-view=false} that mutation otherwise fails with
 * {@link org.hibernate.LazyInitializationException}. Merge-patch and other requests stay
 * free of a request-scoped persistence context.
 * <p>
 * Registered as a {@link org.springframework.web.servlet.handler.MappedInterceptor} bean so
 * Spring Data REST's handler mapping detects it.
 */
public final class JsonPatchOpenEntityManagerInterceptor implements HandlerInterceptor {

    private static final String ACTIVE_ATTRIBUTE =
            JsonPatchOpenEntityManagerInterceptor.class.getName() + ".ACTIVE";

    private static final MediaType JSON_PATCH = MediaType.parseMediaType("application/json-patch+json");

    private final OpenEntityManagerInViewInterceptor delegate;

    public JsonPatchOpenEntityManagerInterceptor(final EntityManagerFactory entityManagerFactory) {
        this.delegate = new OpenEntityManagerInViewInterceptor();
        this.delegate.setEntityManagerFactory(entityManagerFactory);
    }

    @Override
    public boolean preHandle(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final Object handler) {
        if (!isJsonPatch(request)) {
            return true;
        }
        request.setAttribute(ACTIVE_ATTRIBUTE, Boolean.TRUE);
        this.delegate.preHandle(new ServletWebRequest(request));
        return true;
    }

    @Override
    public void afterCompletion(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final Object handler,
            final @Nullable Exception ex) {
        if (!Boolean.TRUE.equals(request.getAttribute(ACTIVE_ATTRIBUTE))) {
            return;
        }
        this.delegate.afterCompletion(new ServletWebRequest(request), ex);
        request.removeAttribute(ACTIVE_ATTRIBUTE);
    }

    private static boolean isJsonPatch(final HttpServletRequest request) {
        final var contentType = request.getContentType();
        if (contentType == null || contentType.isBlank()) {
            return false;
        }
        try {
            return JSON_PATCH.isCompatibleWith(MediaType.parseMediaType(contentType));
        } catch (final IllegalArgumentException ignored) {
            return false;
        }
    }
}
```

Package is `@NullMarked`; use `final` / `var` per AGENTS checklist.

### 2. Register as `MappedInterceptor` bean

In `lib/backend-data/src/main/java/esy/EndpointConfiguration.java`:

```java
/**
 * Registered as a {@link MappedInterceptor} bean so Spring Data REST's
 * {@code RepositoryRestHandlerMapping} picks it up (WebMvcConfigurer interceptors alone do not).
 */
@Bean
public MappedInterceptor jsonPatchOpenEntityManagerInterceptor(
        final EntityManagerFactory entityManagerFactory) {
    return new MappedInterceptor(
            null,
            new JsonPatchOpenEntityManagerInterceptor(entityManagerFactory));
}
```

Required imports:

```java
import jakarta.persistence.EntityManagerFactory;
import org.springframework.web.servlet.handler.MappedInterceptor;
```

Do **not** rely on `WebMvcConfigurer#addInterceptors` alone for this bean.
Do **not** register a second copy (participate counting in OEIV can mask bugs).

### 3. Pin with RestApi happy-path tests

In the entity’s `*RestApiTest` (fixtures must seed at least two distinct labels for the parent id), add:

```java
@Test
@Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
void patchApiSaleAllLabelJsonPatchAdd() throws Exception {
    assertEquals(2, saleRepository.findById(SALE_ID).orElseThrow().getAllLabel().size());
    mockMvc.perform(patch(API_SALE + "/{id}", SALE_ID)
                    .content("""
                            [
                              { "op": "add", "path": "/allLabel/-", "value": "wholesale" }
                            ]
                            """)
                    .contentType(MediaType.parseMediaType("application/json-patch+json"))
                    .accept(MediaType.APPLICATION_JSON))
            .andDo(print())
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(SALE_ID.toString()))
            .andExpect(jsonPath("$.allLabel").isArray())
            .andExpect(jsonPath("$.allLabel.length()").value(3))
            .andExpect(jsonPath("$.allLabel")
                    .value(org.hamcrest.Matchers.containsInAnyOrder("retail", "vip", "wholesale")));
}

@Test
@Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
void patchApiSaleAllLabelJsonPatchRemove() throws Exception {
    assertEquals(2, saleRepository.findById(SALE_ID).orElseThrow().getAllLabel().size());
    mockMvc.perform(patch(API_SALE + "/{id}", SALE_ID)
                    .content("""
                            [
                              { "op": "remove", "path": "/allLabel/0" }
                            ]
                            """)
                    .contentType(MediaType.parseMediaType("application/json-patch+json"))
                    .accept(MediaType.APPLICATION_JSON))
            .andDo(print())
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(SALE_ID.toString()))
            .andExpect(jsonPath("$.allLabel").isArray())
            .andExpect(jsonPath("$.allLabel.length()").value(1))
            .andExpect(jsonPath("$.allLabel[0]")
                    .value(org.hamcrest.Matchers.isOneOf("retail", "vip")));
}
```

Keep merge-patch full-array replace as a separate test. For remove, do not assert which label was at index `0` beyond “one of the original two remains” — bag order is not guaranteed.

### 4. Document

In `doc/backend/json-jpa-entity/collection-list-of-string.adoc`, after the JsonPatch RestApi guidance:

```asciidoc
With `spring.jpa.open-in-view=false`, JSON Patch index add/remove mutates a persistent `List` after the repository transaction would otherwise close.
`JsonPatchOpenEntityManagerInterceptor` (registered as a `MappedInterceptor` bean from `EndpointConfiguration`) opens an `EntityManager` only for `Content-Type: application/json-patch+json`.
Do not enable open-in-view globally for this.
```

In the List-of-String adder skill: do not recreate the interceptor when adding another List collection — it is platform-wide.

Obsidian backend note (agents only): JSON Patch index ops need `List`; EM open is Content-Type-scoped via `JsonPatchOpenEntityManagerInterceptor` + `MappedInterceptor` bean. Do not resurrect SortedSet-failure notes as current guidance once List + interceptor are in place.

## Verification

```sh
mise exec java@temurin-25 -- mvn -pl lib/backend-data -am test "-Dtest=SaleRestApiTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

Focus: JsonPatch add/remove happy path, and that merge-patch / non-patch tests still pass.
Always rebuild with `-am` so `backend-data` tests see the entity module that declares the `List` property.

## Out of scope

- Enabling `spring.jpa.open-in-view` globally.
- Adding `@OrderColumn` or treating bag order as API contract.
- JSON Patch support for `Set` / `SortedSet` element collections.
- Servlet `Filter`-based OEIV for this use case (breaks `addFilters = false` MockMvc).

## Checklist

- [ ] Target property is bag `List` (snippets in Preconditions) before expecting JsonPatch index ops to work
- [ ] `JsonPatchOpenEntityManagerInterceptor` opens EM only for `application/json-patch+json`
- [ ] Bean is `MappedInterceptor` from `EndpointConfiguration` (SDR-visible)
- [ ] `spring.jpa.open-in-view` remains `false`
- [ ] JsonPatch add/remove RestApi tests are happy-path (`200` + membership/size)
- [ ] Guide + skill + obsidian note mention the Content-Type-scoped interceptor
