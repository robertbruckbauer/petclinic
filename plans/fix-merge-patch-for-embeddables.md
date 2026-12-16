# CRT-29: Fix merge-patch for embeddables

## Overview

Add `com.skidata.rest.JsonJpaDomainObjectReader` (fork of SDR `DomainObjectReader`) and wire it into Spring Data REST so merge-patch treats `@Embeddable` value objects (for example `Price`) as replaceable wholes: nested JSON stays on the root `ObjectNode`, `readerForUpdating` calls the owner setter (for example `Product.setPrice`), and domain side effects registered in that setter run.

## Constraints

- Do not add `spring-data-keyvalue` as a dependency.
- Full fork of `DomainObjectReader` is required: the methods that need the `isEntity`+id patch (`doMerge`, PUT merge via private `MergingPropertyHandler`) are package-private / private in SDR, so a thin override in `com.skidata.rest` cannot reuse the unpatched parent merge path. A minimal override is only realistic if SDR opens those methods (or the subclass lives in SDR’s package and still reimplements a large chunk of PUT merge).

## Todos

- [ ] Add `JsonJpaDomainObjectReader` with minimal `isEntity`+`hasId` condition change only
- [ ] Add focused `MergePatchTest`: embeddable owner-setter case plus simple scalar merge-patch cases (String, numeric) using the same `reader.read` harness (no upstream SDR suite; no `spring-data-keyvalue`)
- [ ] Wire `PersistentEntityResourceHandlerMethodArgumentResolver` to use `JsonJpaDomainObjectReader` via a distinct bean name + removal of the stock bean definition
- [ ] Document `JsonJpaDomainObjectReader` in `json-jpa-rest-controller.adoc` and `obsidian/backend`
- [ ] Run `MergePatchTest` and Product price merge-patch / repository cases

## Root cause: why `setPrice` never runs on merge-patch

### What the client sends

`ProductRestApiTest` / HAL Explorer PATCH with `Content-Type: application/merge-patch+json` and a body like:

```json
{ "price": { "value": 12.50, "currency": "EUR" } }
```

`Product.price` is an `@Embedded` [`Price`](lib/backend-api/src/main/java/com/skidata/api/shared/Price.java): an `@Embeddable` value object with `value` (`BigDecimal`) and `currency` (`Currency`). It has **no setters**—only getters, a package constructor, and `Price.of(...)`. Domain side effects live on the owner:

```java
public Product setPrice(final Price price) {
    this.price = price;
    if (this.sale != null) {
        registerEvent(new SaleTotalPriceEvent(this.sale.getId()));
    }
    return this;
}
```

[`JsonJpaEntity`](lib/backend-api/src/main/java/com/skidata/rest/JsonJpaEntity.java) sets Spring Data `@AccessType(PROPERTY)` so REST is supposed to write through setters. That only helps for properties Jackson actually assigns on `Product`.

### What Spring Data REST does

Merge-patch is applied by `DomainObjectReader.doMerge` (SDR 5.1.2), not by a plain Jackson update of the root alone:

```mermaid
flowchart TD
  patch["PATCH merge-patch+json"] --> dor["DomainObjectReader.doMerge"]
  dor --> check{"property.isEntity() and existing value present?"}
  check -->|yes Price embeddable| deep["Recursive doMerge into existing Price instance"]
  deep --> strip["Remove price node from ObjectNode"]
  strip --> jackson["mapper.readerForUpdating Product"]
  jackson --> noSetter["price node gone: setPrice never called"]
  check -->|no scalar amount| leave["Leave node in ObjectNode"]
  leave --> jackson2["mapper.readerForUpdating Product"]
  jackson2 --> setter["setAmount runs and registerEvent"]
```

Critical branch in stock `DomainObjectReader.doMerge`:

```java
if (property.isEntity()) {
    i.remove();                              // drop "price" from JSON
    execute(() -> doMerge(objectNode, it, mapper)); // mutate existing Price
}
// then:
return mapper.readerForUpdating(target).readValue(root);
```

For `Price`:

1. Spring Data JPA treats `@Embeddable` as a managed type, so `PersistentProperty.isEntity()` is **true** (misnomer: “mapped type”, not only `@Entity` with an id).
2. The existing managed `Price` instance is non-null, so the reader recursively merges `{value, currency}` **into that same instance** (Jackson field access on `Price`; no `Price` setters).
3. The `price` field is **removed** from the root `ObjectNode` before `readerForUpdating(Product)`.
4. Therefore `Product.setPrice` is never invoked → no `SaleTotalPriceEvent` → `Sale.priceTotal` stays stale.

Scalars such as `amount` are not `isEntity()`, stay in the JSON, and go through `setAmount`, which does register the event.

Linkable associations are skipped earlier via `Associations.isLinkableAssociation` and are not this bug.

### Desired behavior after the patch

For nested JSON on an `@Embeddable` (no identifier), **do not** deep-merge and **do not** strip the node. Leave `price` on the `ObjectNode` so `readerForUpdating(Product)` deserializes a new `Price` and calls `setPrice`, which registers the domain event. Keep deep-merge only for true identifier-bearing mapped types (aligned with Oliver Drotbohm’s guidance on tightening `isEntity()` merge guards).

---

## Implementation

### 1. Add forked reader (minimal diff)

**Constraint:** Keep the fork as close to upstream as possible so SDR upgrades are a mechanical re-copy + re-apply of a tiny patch.

Add [`lib/backend-data/src/main/java/com/skidata/rest/JsonJpaDomainObjectReader.java`](lib/backend-data/src/main/java/com/skidata/rest/JsonJpaDomainObjectReader.java) as a near-verbatim copy of SDR 5.1.2 `org.springframework.data.rest.webmvc.json.DomainObjectReader` (Jackson 3 / `tools.jackson`), renamed to `JsonJpaDomainObjectReader` in package `com.skidata.rest`.

**Practical shape that works with SDR’s typed constructor:** let the class `extends DomainObjectReader`, call `super(entities, associationLinks)`, and keep a private `entities` / `associationLinks` field pair for the fork’s own methods (same as stock). Override / reimplement the merge entry points that contain the nested `isEntity()` sites so the patched condition is actually executed (stock package-private methods on `DomainObjectReader` are not overridable from `com.skidata.rest` in a useful way if left uncopied).

**Allowed divergence from upstream (keep this list short):**

1. Class rename + package + `extends DomainObjectReader` + class-level javadoc noting fork source version and the intentional behavioral change.
2. At each nested-object `if (property.isEntity())` site (merge-patch `doMerge` and the PUT nested-object helper), change **only the condition** to:

```java
if (property.isEntity() && hasIdentifierProperty(property.getType())) {
    i.remove();
    execute(() -> doMerge(objectNode, it, mapper));
}
```

3. Add one private helper at the end of the class (do not extract/refactor the `i.remove()` / `doMerge` body—that would widen the diff from upstream):

```java
private boolean hasIdentifierProperty(final Class<?> type) {
    return entities.getPersistentEntity(type)
            .map(PersistentEntity::hasIdProperty)
            .orElse(false);
}
```

Do **not** introduce `deepMergeNestedObjectIfApplicable` / call-site restructuring; that would make upstream merges harder for little gain.

#### `hasIdentifierProperty` in detail

1. `entities.getPersistentEntity(type)` — looks up Spring Data’s mapping metadata for the nested property’s Java type (`Price`, `Sale`, `Address`, …). Returns `Optional.empty()` if the type is not a known persistent type in the mapping context.
2. `PersistentEntity.hasIdProperty()` — true only if that metadata declares an id property (typically `@Id` / Spring Data `@Id`). This is the same API stock `DomainObjectReader` already uses when retaining id/version on PUT.
3. `.orElse(false)` — if there is no `PersistentEntity` for the type, treat it as **not** identifier-bearing → **do not** deep-merge → leave the JSON object node for `readerForUpdating` / owner setter.

**How this classifies types in this codebase**

| Nested type | `property.isEntity()` | `hasIdentifierProperty` | Merge-patch behavior after patch |
|---|---|---|---|
| `Price` (`@Embeddable`) | true | false (no `@Id`) | Keep `price` node → `Product.setPrice(new Price…)` |
| `Address` / `Option` / `Permission` (`@Embeddable`) | true | false | Keep node → owner setter / Jackson assign if present |
| `Sale` / `Contact` / … (`@Entity` with `@Id`) | true | true | Unchanged deep-merge (or already skipped when linkable association) |
| Non-persistent POJO | false / no PE | false | No deep-merge branch |

**Why not `@Embeddable` annotation checks or `JpaPersistentProperty.isEmbeddable()`**

- `DomainObjectReader` only sees commons `PersistentProperty` (no `isEmbeddable()` on that API).
- An id-based guard stays store-agnostic and matches Oliver Drotbohm’s stated direction: only recursively merge mapped types that expose an identifier; value objects / embeddables without id are replaced as wholes.
- Avoids a hard dependency on casting to `JpaPersistentProperty` inside the REST reader.

**Interaction with linkable associations**

Unchanged: earlier in `doMerge`, `associationLinks.isLinkableAssociation(property)` still skips nested handling for association links. `hasIdentifierProperty` only refines the `property.isEntity()` branch for non-linkable nested objects (embeddables and similar).

**Failure mode if the helper were wrong**

- Always `true` → regress to today’s bug (`setPrice` skipped).
- Always `false` → never deep-merge nested id-bearing types in that branch (usually fine here because real associations are linkable and skipped earlier); still verify PUT paths that use the other `isEntity()` call site.

### 2. Focused unit test (no upstream suite)

Do **not** copy `DomainObjectReaderUnitTests` and do **not** add `spring-data-keyvalue` (or `KeyValueMappingContext`) as a test dependency.

Add [`lib/backend-data/src/test/java/com/skidata/rest/MergePatchTest.java`](lib/backend-data/src/test/java/com/skidata/rest/MergePatchTest.java):

- Do **not** use `@RepositoryTest` or `@RestApiTest` (that starts a database).
- Build JPA `PersistentEntities` from Hibernate metadata for the domain entity types (no live database).
- Construct `JsonJpaDomainObjectReader` (typed as `DomainObjectReader`) with those entities and `new Associations(mocked ResourceMappings, mock(RepositoryRestConfiguration.class))`.
- Register `JsonJpaDomainObjectReader` as the `domainObjectReader` bean and inject it into `jsonJpaPersistentEntityArgumentResolver`.
- Use a shared `JsonMapper` from `JsonJpaMapper.configure(JsonMapper.builder()).build()` (same Jackson defaults as the REST stack).
- Drive every case through `reader.read(InputStream, target, mapper)` — the same entry point Spring Data REST uses for merge-patch.

**Required cases**

1. **Embeddable / owner setter** — build a `Product` via `JsonJpaBuilder`, set an existing `Price`, merge-patch JSON for `price`, assert the resulting `Price` is **not the same instance** as before and carries the patched value/currency (replace path, not in-place embeddable mutation). Example name: `mergePatchNestedEmbeddableWithoutIdInvokesOwnerSetter`.
2. **String** — merge-patch a String property on a mapped entity (for example `Product.externalId`) and assert the new value.
3. **Numeric** — merge-patch numeric properties on a mapped entity (for example `Product.amount` / `Product.rank`) and assert the new values.

End-to-end proof remains `ProductRestApiTest#patchApiProductPrice` (Sale `priceTotal` recalculated after merge-patch).

### 3. Wire the fork into Spring Data REST

Stock SDR `DomainObjectReader` is not a standalone `@Bean`; `RepositoryRestMvcConfiguration.persistentEntityArgumentResolver` does `new DomainObjectReader(...)` and that resolver also builds `JsonPatchHandler` with the same reader.

Do **not** declare a same-named `@Primary` `persistentEntityArgumentResolver` bean. Boot defaults to `spring.main.allow-bean-definition-overriding=false`, so a duplicate name fails context startup; enabling overriding would let SDR’s later definition win when user config registers first.

In [`EndpointConfiguration`](lib/backend-data/src/main/java/com/skidata/EndpointConfiguration.java):

1. Declare a `@Bean` named `jsonJpaPersistentEntityArgumentResolver` of type `PersistentEntityResourceHandlerMethodArgumentResolver` that mirrors the stock factory method but constructs `new JsonJpaDomainObjectReader(entities, associationLinks)`.
2. Declare a static `@Bean` `BeanDefinitionRegistryPostProcessor` that removes the stock bean definition `persistentEntityArgumentResolver` after all configuration classes have registered definitions. Type lookup then resolves only the JsonJpa bean for both merge-patch and json-patch.

Mirror the stock constructor arguments (`defaultMessageConverters`, `repoRequestArgumentResolver`, `associationLinks`, `backendIdHandlerMethodArgumentResolver`, `entities`, entity lookups from `RepositoryRestConfiguration` / `Repositories`, `PersistentEntitiesBindContextFactory` with `defaultConversionService`).

### 4. Docs and knowledge graph

- Update [`doc/backend/json-jpa-rest-controller.adoc`](doc/backend/json-jpa-rest-controller.adoc): short note that stock SDR deep-merges embeddables in place, and that this project wires `JsonJpaDomainObjectReader` from `EndpointConfiguration` so owner setters run for nested types without an identifier.
- Add or update [`obsidian/backend/rest-merge-patch-skips-embeddable-setters.md`](obsidian/backend/rest-merge-patch-skips-embeddable-setters.md) with the root cause, the `hasIdentifierProperty` guard, and the wiring pattern (distinct bean name + remove stock definition). Link it from [`obsidian/backend/MOC.md`](obsidian/backend/MOC.md).

### 5. Verification

- `MergePatchTest` green for embeddable, String, and numeric cases.
- `ProductRestApiTest#patchApiProductPrice` asserts `Sale.priceTotal` recalculated (event via `setPrice`).
- `patchApiProductAmount` / `priceLocal` / unrelated PATCH ETags unchanged.
- `ProductRepositoryTest#saveProductPriceRecalculatesSalePriceTotal` unchanged (direct `setPrice`).

## Out of scope

- Changing `Price` to add setters or flattening embeddable columns.
- Upstream Spring Data REST PR (fork is local and version-pinned).
- Copying the full SDR `DomainObjectReaderUnitTests` suite or adding `spring-data-keyvalue`.
