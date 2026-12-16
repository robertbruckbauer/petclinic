# Refactor petclinic v2

Align existing clinic/basis entities and tests to current guides, close OpenSpec retail and platform gaps, consolidate Liquibase into `v2` as a migration restart, harden migrate, and purge/harvest Obsidian for deviations and workarounds only.

Each phase ends with a comprehensive summary; the user must commit to continue before the next phase starts.

## Checklist

- [ ] Phase 0 — Obsidian purge + crystal harvest
- [ ] Phase 1 — Tech-pin and shared fixes + AGENTS naming align
- [ ] Phase 2 — Align existing entities to current guides
- [ ] Phase 3 — `JsonJpaDomainObjectReader` merge-patch fix
- [ ] Phase 4 — Retail entities (Location, Contact, Sale, Product, Invoice)
- [ ] Phase 5 — Liquibase v2 consolidation (migration restart)
- [ ] Phase 6 — Migrate harden / optional Testcontainers
- [ ] Phase 7 — Close-out

## Framing

- `openspec/` — problem space (requirements and scenarios).
- `doc/` — target design that shapes code and tests.
- `obsidian/` — deviations and workarounds only.

Code and tests remain ground truth.
Do not copy requirements/scenarios into Obsidian, and do not restate `doc/backend` solutions there.
Put durable facts in code, specs, or guides; use `plans/` only as transient working notes (never xref from durable docs).

**Implementation skills are the mandatory playbook** for implementation tasks.
For every create/update of entities, relations, embeddings, collections, REST/GraphQL/query controllers, within-TX handlers, and related tests or service docs, read and follow the matching skill under `.agents/skills/backend/` (and migrate skills if/when they exist) **before** writing code.
Skills point at the `doc/backend` (or `doc/migrate`) guides; do not invent alternate patterns when a skill covers the work.
Use sanity-checker skills after substantive batches.
Free-form coding without the skill is only for gaps no skill covers (for example `JsonJpaDomainObjectReader` wiring) — then still follow OpenSpec + guides and record any true workaround in Obsidian.

**Naming source of truth:** root `AGENTS.md` artifact tables for `app/backend` and `app/migrate`.
Required names and locations:

| Module | Artifact | Name | Path |
|---|---|---|---|
| `app/backend` | Runner | `BackendRunner.java` | `src/main/java/esy/backend/` |
| `app/backend` | Runner test | `BackendRunnerTest.java` | `src/test/java/esy/backend/` |
| `app/backend` | Runner test set | `BackendTestset.java` | `src/main/java/esy/backend/` |
| `app/migrate` | Runner | `MigrateRunner.java` | `src/main/java/esy/migrate/` |

Do not rename these to `Server*` or move them out of those packages.
If OpenSpec, skills, guides, or code disagree, change them to match this table (OpenSpec first when the conflict is normative).

Clinic/basis OpenSpec behaviour largely matches, but repositories, controllers, and especially tests still follow an older shape than the current `doc/backend` guides.
Retail APIs and several tech pins are missing.
Align existing artifacts first so new retail work copies the current pattern.

### Phase completion vs phase exit

**In-phase bar (before asking to continue):** if the phase changed implementation files (Java, Liquibase, GraphQL schemas, build scripts that affect the app, test sources, etc.), run `./gradlew format` and `./gradlew check` so **all tests pass**.
Do not ask the user to continue on a red build.

**Exit criteria for every phase:** the user’s **commitment to continue** after reviewing a comprehensive end-of-phase summary.
Do not start the next phase until that go-ahead.
A stop, pause, or change of scope is a valid outcome.

### End-of-phase summary (required)

Present one summary per finished phase that is enough for a go/no-go decision.
Include:

- **Phase goal** — what this phase set out to do (one or two sentences).
- **Done** — concrete outcomes (entities, tests reshaped, notes removed/ported, Liquibase v2, etc.).
- **Changed files** — grouped list (or counts by area if very large): production, tests, Liquibase, docs/Obsidian, build.
- **Verification** — `./gradlew format` / `./gradlew check` result; call out failures fixed or still open.
  For doc-only phases, state that check was not required or was run anyway.
- **OpenSpec / guide alignment** — which capabilities or guides this phase satisfied or advanced; any intentional deferrals.
- **Deviations / workarounds** — Obsidian notes added, updated, or deferred; anything the user should accept as debt.
- **Risks and follow-ups** — migration restart impact, SDR upgrade re-copy, Testcontainers still optional, etc.
- **Next phase preview** — what the following phase will change, approximate scope, and what the user is committing to if they say continue.
- **Decision ask** — explicit prompt: continue to the next phase, pause, or adjust scope.

## Phase 0 — Obsidian purge and crystal harvest

Two sources for what belongs in this vault:

1. Purge petclinic notes that restate expected guide / OpenSpec / arc42 behaviour.
2. Harvest from sibling vault `C:/Checkouts/crystal/crystal-playground-first-try-jooq/obsidian` — same architecture and retail/SDR approach, with known differences (Maven vs Gradle; mandatory PostgreSQL + Testcontainers vs HyperSQL-default + optional Postgres; jOOQ schema-hash vs no jOOQ here).

Port only true deviations/workarounds.
Rewrite under `esy` package names.
Verify each claim against petclinic code before writing.
Do not invent notes for crystal-only tooling.

### Purge in this repo — remove (23)

- `domain/glossary`, `domain/owner`, `domain/pet`, `domain/vet`, `domain/visit`
- `architecture/patterns/cqrs-style-rest-graphql-split`
- `backend/spring-data-rest-conventions`, `backend/querydsl-repository-pattern`, `backend/entity-item-projection-pattern`
- `backend/controller-advice-error-mapping`, `backend/entity-lifecycle-logging`, `backend/graphql-batch-loading`
- `database/relational-model-overview`, `database/liquibase-migration-conventions`, `database/hsqldb-vs-postgres`, `database/test-data-initialization`
- `testing/test-pyramid`
- `building/gradle-module-conventions`, `building/github-actions-workflows`, `building/dependency-management-renovate`
- `context/backend-development`, `context/security`, `context/testing`

### Keep / trim / rewrite in this repo

- **Keep:** `obsidian/backend/log-level-configuration.md`, `obsidian/building/asciidoctor-plantuml-diagrams.md`
- **Trim:** `obsidian/building/asciidoctor-path-attributes.md` — IDE vs `./gradlew pages` attribute mismatch and absolute-xref Pages breakage only
- **Rewrite:** `obsidian/security/cors-configuration.md` — Private Network Access / `*.github.dev` pitfall only; link risks instead of copying auth content

### Harvest from crystal — port as new notes (adapt + verify)

| Crystal note | Petclinic note to create | Why it belongs |
|---|---|---|
| `backend/rest-merge-patch-skips-embeddable-setters.md` | `obsidian/backend/rest-merge-patch-skips-embeddable-setters.md` | Stock SDR deep-merges embeddables; `JsonJpaDomainObjectReader` + bean wiring + `MergePatchTest` + re-copy on SDR upgrade. Primary source for Phase 3. |
| `backend/json-patch-element-collections-need-list.md` | `obsidian/backend/json-patch-element-collections-need-list.md` | RFC 6902 index ops need `List`; `Set`/`SortedSet` → `ClassCastException`; with `open-in-view=false`, List index ops hit `LazyInitializationException`. Relevant for Sale labels/options and `plans/fix-rest-api-json-patch-on-list.md`. |
| `backend/element-collection-persist-bumps-version.md` | `obsidian/backend/element-collection-persist-bumps-version.md` | Non-empty `@ElementCollection` can leave `@Version` at `1` after first `saveAndFlush` — Sale `allLabel` test pitfall. |
| `backend/bidirectional-one-to-one-needs-cascade.md` | `obsidian/backend/bidirectional-one-to-one-needs-cascade.md` | Sale.invoice ↔ Invoice.sale: cascade + orphanRemoval on inverse to avoid `TransientPropertyValueException`. Not fully covered by guides. |
| `backend/querydsl-exclude-inverse-one-to-one.md` | `obsidian/backend/querydsl-exclude-inverse-one-to-one.md` | `@QueryType(NONE)` on inverse OneToOne avoids Q-class init cycle (Sale/Invoice). |
| `backend/querydsl-rest-nested-filter-params.md` | `obsidian/backend/querydsl-rest-nested-filter-params.md` | SDR drops dotted QueryDSL filters (e.g. `address.street`); no internal patch — pin with failure-path tests. |
| `backend/querydsl-rest-empty-filter-params.md` | `obsidian/backend/querydsl-rest-empty-filter-params.md` | Empty `?title=` is skipped (not IS NULL). |
| `backend/path-variable-needs-name.md` | `obsidian/backend/path-variable-needs-name.md` | No `-parameters` in this Gradle build either — explicit `@PathVariable("…")` / `@Argument("…")` names required. |
| `backend/isequal-copies-orderby-list.md` | `obsidian/backend/isequal-copies-orderby-list.md` | Compare `List.copyOf` for `@OrderBy` OneToMany bags in `isEqual` (Sale.allProduct). |
| `testing/unique-constraint-save-and-flush.md` | `obsidian/testing/unique-constraint-save-and-flush.md` | Unique violations often need `saveAndFlush` to surface. |
| `testing/not-blank-constraint-violation.md` | `obsidian/testing/not-blank-constraint-violation.md` | `@NotBlank` → `ConstraintViolationException`, not DB integrity exception. |
| `testing/json-escape-vs-path-builder-whitespace.md` | `obsidian/testing/json-escape-vs-path-builder-whitespace.md` | `"\\t"` in JSON text ≠ `JsonJpaBuilder` literals — use real `"\t"` / `"\n"`. |
| `building/jackson3-annotations-remain-fasterxml.md` | `obsidian/building/jackson3-annotations-remain-fasterxml.md` | Jackson 3 databind is `tools.jackson.*`; annotations stay `com.fasterxml.jackson.annotation`. |

Also use crystal’s merge-patch note (and `plans/fix-merge-patch-for-embeddables.md`) as the implementation checklist for Phase 3 — package `esy.rest`, not `com.skidata.rest`.

### Harvest from crystal — skip (wrong stack or already target design)

- **Skip (Maven / jOOQ / k8s / gateway):** `building/maven-build-system`, `backend/jooq-liquibase-schema-hash`, all `kubernetes/*`, all `gateway/*`, `building/gateway-docker-build-context`.
- **Skip (expected design already in guides/skills):** `rest-delete-by-id-skips-domain-events` (already `doc/backend/json-jpa-rest-repository.adoc` + code), `endpoint-aware-api-path-constants`, `query-controller-base-path-aware`, `backend-api-vs-backend-data`, `architecture/app-and-lib-modules`, `domain/all-prefix-for-collections`, `domain/entity-owns-its-package`, `graphql-controller-owns-transaction`, `verify-before-save`, batch-mapping notes that restate GraphQL guides.
- **Adapt later, do not copy as-is:** `testing/database-testcontainers-shared-config` — crystal’s shared `@ServiceConnection` Postgres is useful for Phase 6’s *optional* Testcontainers path, but this project keeps HyperSQL as `@SpringBootTest` default; rewrite to that difference, do not require Postgres for every test.

### After purge + harvest

- Rewrite each category `moc.md` and `obsidian/index.md` blurbs to “deviations and workarounds only”.
- Empty categories keep their MOC (eight categories required) with no note bullets.
- Fix `related:` on survivors; link harvested notes to each other where crystal did (e.g. merge-patch ↔ element-collection version bump).
- Follow `obsidian-maintainer` frontmatter/date rules; every new note’s claim must be verified against petclinic code (or marked for verification when the code lands later).
- Prefer: port DomainObjectReader / QueryDSL / Jackson / binding / JsonJpaBuilder / constraint notes in Phase 0; port Sale/Invoice-specific notes (cascade, QueryType, OrderBy `isEqual`, ElementCollection version) when those entities land in Phase 4.
  Do not add notes that only restate the Phase 2 test-guide rules (`@Order` removal, no GraphQL mocks, RepositoryTest scope).

Phase exit: end-of-phase summary (notes removed/kept/ported, MOC/index state, deferred crystal notes) → user commits to continue.

## Phase 1 — Cheap tech-pin, shared fixes, and AGENTS naming

1. Set `BP_JVM_VERSION` to `25.*` in `app/backend/build.gradle` to match `openspec/specs/backend/backend-language/spec.md` and `openspec/specs/backend/backend-container/spec.md`.
2. Apply `setScale(2, HALF_UP)` in `lib/backend-api/src/main/java/esy/api/shared/Price.java` `of(...)`; extend `PriceTest` per `openspec/specs/backend/backend-api-shared/spec.md`.
3. **Align runner naming to `AGENTS.md` `app/backend` / `app/migrate` tables** (do not change those tables to match old `Server*` names):
   - Rename `esy.ServerRunner` → `esy.backend.BackendRunner` (`app/backend/src/main/java/esy/backend/BackendRunner.java`).
   - Rename `esy.ServerRunnerTest` → `esy.backend.BackendRunnerTest` (`app/backend/src/test/java/esy/backend/BackendRunnerTest.java`).
   - Rename `esy.ServerTestset` → `esy.backend.BackendTestset` (`app/backend/src/main/java/esy/backend/BackendTestset.java`).
   - Keep `esy.migrate.MigrateRunner` (already matches); ensure Jib/mainClass and OpenSpec scenarios keep that FQCN.
   - Because `BackendRunner` lives under `esy.backend`, set `@SpringBootApplication(scanBasePackages = "esy")` (or equivalent) so components under `esy.app`, `esy.rest`, etc. still load.
   - Update references in skills (e.g. `ServerTestset` → `BackendTestset`), README/command register, build/Jib `mainClass` if set, and any docs.
   - **OpenSpec:** if any capability names `ServerRunner` / `ServerTestset` or a non-`esy.backend` backend entrypoint, change it to `BackendRunner` / `BackendTestset` / `esy.backend` (and keep migrate as `esy.migrate.MigrateRunner`). Add a short backend-language or backend-platform scenario for the backend entrypoint name/package if missing and needed for the pin.
   - Leave root `AGENTS.md` `app/backend` / `app/migrate` rows as the authoritative patterns.

In-phase bar: `./gradlew check` green.
Phase exit: end-of-phase summary → user commits to continue.

## Phase 2 — Align existing entities to current guides

Refactor production and test artifacts for **Owner, Pet, Vet, Visit**, and basis entities that share the same outdated patterns (**Enum, Ping** where applicable), so they match `doc/backend/` (entity, repository, REST, GraphQL, change-handler guides and column/relation fragments).
Use `json-jpa-entities-sanity-checker` and the REST/GraphQL sanity checkers after each entity.
Crystal’s Sale/Contact tests are a shape reference; do not copy Maven/Postgres assumptions.

### Production code

- Repositories, REST/GraphQL controllers, and related advice: match guide annotations, `API_*` / `EndpointAware` constants, `@BasePathAwareController`, builder/mapper usage, and lifecycle hooks.
- Drop leftover patterns that guides replaced (hard-coded `/api/...` literals, JSON text-block fixtures in production helpers if any).
- Keep OpenSpec behaviour unchanged; this phase is target-design alignment, not new requirements.

### `{Entity}RestApiTest` — independent tests, no fixed order

Current clinic RestApiTests use `@TestMethodOrder(MethodOrderer.OrderAnnotation.class)` and many `@Order(...)` methods that assume a shared mutable sequence.

Target design (`doc/backend/json-jpa-rest-controller.adoc`):

- Annotate with `@RestApiTest` (not a hand-rolled `@SpringBootTest` stack).
  Keep `@RestApiTest` free of side effects (no RestDocs, no MockMvc rebuild).
- **Keep** Spring REST Docs on each `{Entity}RestApiTest` explicitly: `@ExtendWith(RestDocumentationExtension.class)` plus `@BeforeEach` MockMvc setup with `documentationConfiguration` and `alwaysDo(document("{method-name}", …))` so `doc/service/` Asciidoctor includes keep working.
  Do not introduce an `AbstractRestApiTest` base class for that.
- **Do not** use `@Order` / `TestMethodOrder` — tests must not depend on execution sequence.
- Each test builds its own state; changes must not persist between tests (`@Transactional` / `@Rollback` via the meta-annotation).
- Seed with `@Sql` on the test method (and only the fixtures that method needs).
- Build request bodies with `JsonJpaBuilder` + Querydsl Q-paths + `.writeJson()`; association URIs via `setPath`; paths via `API_*` constants and URI templates.
- No JSON text blocks with hard-coded property name strings.

### `{Entity}GraphqlTest` — real database, no repository mocks

Current Owner/Pet/Vet/Visit GraphQL tests use `@MockitoBean` repositories and `fromJson` fixtures.

Target design (`doc/backend/json-jpa-graphql-controller.adoc`):

- Annotate with `@GraphqlTest` (`@SpringBootTest` + GraphQlTester + transactional rollback).
- **Do not mock repositories** — hit the real persistence stack and Liquibase schema.
- Seed with `@Sql` per method; assert outcomes against the database (e.g. `repository.count()`, `findOne(...)`) as in the guide examples.
- Build documents with `GraphqlBuilder` + Q-paths; no GraphQL text blocks with hard-coded field names.

### `{Entity}RepositoryTest` — persistence capabilities only

Current repository tests often use ad-hoc `@SpringBootTest`, `Entity.fromJson(...)` text blocks, and CRUD-style coverage without the guide’s constraint/event focus.

Target design (`doc/backend/json-jpa-rest-repository.adoc`, `doc/backend/json-jpa-change-handler.adoc`):

- Annotate with `@RepositoryTest`.
- Fixtures via `JsonJpaBuilder` + Q-paths; relations from `@Sql` keys attached with setters after `build()`.
- Shape targets **basic database-related capabilities**: empty/find, save/persist + `saveAndFlush`, unique constraints (`DataIntegrityViolationException`), not-null / Bean Validation (`ConstraintViolationException`), and **domain-event sibling effects** where the entity has them.
- Do not turn RepositoryTest into a second RestApiTest or GraphQL suite.

### SQL fixtures

- Add or reshape `src/test/resources/sql/{entity}.sql` (and dependency chains such as owner → pet) so each Rest/GraphQL/Repository method can `@Sql` what it needs without relying on prior test methods.

### Phase 2 quality bar (before summary)

- No `@Order` / `TestMethodOrder` on RestApiTests for these entities.
- No `@MockitoBean` repositories on GraphqlTests for these entities.
- All three test types use the shared `@RestApiTest` / `@GraphqlTest` / `@RepositoryTest` annotations and guide fixture style.
- **All tests pass** (`./gradlew check`).

Phase exit: end-of-phase summary (include before/after test shape: no `@Order`, GraphQL on DB, RepositoryTest scope) → user commits to continue.

## Phase 3 — Platform prerequisite: merge-patch for embeddables

Required by `openspec/specs/backend/backend-platform/spec.md` before Product/Sale `Price` PATCH side effects work.

Sources: crystal note `rest-merge-patch-skips-embeddable-setters.md` (working recipe) and `plans/fix-merge-patch-for-embeddables.md` (old `com.skidata` paths — implement under `esy`).

### Steps

- Add `JsonJpaDomainObjectReader` (fork of SDR `DomainObjectReader`) with the `isEntity` + `hasIdentifierProperty` change so embeddables are not deep-merged in place.
- Wire as crystal does: `domainObjectReader` bean → `jsonJpaPersistentEntityArgumentResolver`, plus `BeanDefinitionRegistryPostProcessor` removing stock `persistentEntityArgumentResolver` (`allow-bean-definition-overriding=false`; same-named `@Primary` fails).
- Add focused `MergePatchTest` (embeddable owner-setter + scalar cases; Hibernate metadata without live DB; mock `ResourceMappings`); no `spring-data-keyvalue`.
- Update target design in `doc/backend/json-jpa-rest-controller.adoc` (or endpoint guide) — not OpenSpec duplication.
- Obsidian: ensure harvested `rest-merge-patch-skips-embeddable-setters.md` matches the landed `esy` wiring; note “re-copy upstream on `spring-data-rest` upgrade”.

In-phase bar: **all tests pass** (`./gradlew check`), including `MergePatchTest`.
Phase exit: end-of-phase summary → user commits to continue.

## Phase 4 — Retail entities (FK order)

Packages: `esy.api.retail` / `esy.app.retail`.

Specs: `openspec/specs/backend/backend-api-{location,contact,sale,product,invoice}/spec.md`.

Guides: `doc/backend/json-jpa-entity.adoc` plus column/embedding/relation fragments, `doc/backend/database.adoc`, `doc/backend/endpoint.adoc`, REST/GraphQL/query/change-handler guides.
Use the matching backend skills.

Liquibase for new retail tables may still land under `v1/` (or as incremental changesets) during this phase — Phase 5 folds clinic + retail into `v2/` as a clean create baseline and restarts migration.

```mermaid
flowchart LR
  Location --> Sale
  Contact --> Sale
  Sale --> Product
  Sale --> Invoice
  Contact --> Invoice
  PriceEmb[Price_embed] --> Product
  PriceEmb --> Sale
  AddressEmb[Address_embed] --> Contact
  Reader[JsonJpaDomainObjectReader] --> Product
```

### 4a Location

- Skill: `json-jpa-entity-creator`, then property adder.
- Unique `externalId`; REST `/api/location`; GraphQL `countLocation`, `locationById`.
- Full artifact set (entity, fact sheet, liquibase, repo, REST, GraphQL, tests) already matching Phase 2 test shapes.
- Seed via `BackendTestset` if guides/skills require.

### 4b Contact

- Skills: entity-creator; embedding-one-to-one for optional `Address` (shared); property adders.
- Unique `name`; REST `/api/contact`; GraphQL `countContact`, `allContactByTitle`, `contactById`, `contactByName`.
- After Contact (and its SQL fixtures) exist, port crystal feature RestApi tests into `lib/backend-data/src/test/java/esy/rest` (adapt packages to `esy`, use `API_CONTACT` / `ContactRepository` / `contact.sql`):
  - `FilteringRestApiTest` from crystal `com.skidata.rest.FilteringRestApiTest`
  - `PagingRestApiTest` from crystal `com.skidata.rest.PagingRestApiTest`
  - `SortingRestApiTest` from crystal `com.skidata.rest.SortingRestApiTest`
  - `CachingRestApiTest` from crystal `com.skidata.rest.VersionRestApiTest` (rename so it is not confused with the `/version` REST API)

### 4c Sale + Product + within-TX totals

Sale depends on Contact, Location, Product, optional Invoice.
Product belongs to Sale.
`SaleTotalPriceEvent` and membership/amount/price changes recalculate `priceTotal` in the same TX.

1. Create Sale then Product with `json-jpa-entity-creator` (minimal, then enrich).
2. Sale: scalars (`externalId`, `cancelled`, derived `priceTotal`); embed `Price` if required; `allLabel` via set-of-string adder; `allOption` via embedding-one-to-many (`Option`); many-to-one `customer` → Contact, `pointOfSale` → Location; one-to-many `allProduct`; optional one-to-one `invoice`.
3. Product: `rank`, `amount`, `externalId`; embed `price` and `priceLocal`; many-to-one `sale`.
4. `json-jpa-within-tx-callback-creator` for `SaleTotalPriceEvent` / `SaleChangeHandler` covering create/delete product, amount/price changes, and product membership changes.
5. REST for both; Product GraphQL type only (no root Product queries); Sale GraphQL `countSale`, `saleById`, `createSale` (customer + POS + products in one TX) via cross-table mutator / GraphQL controller guide as fits.
6. Sale Query API: `POST /api/sale/by-point-of-sale` using `doc/backend/json-jpa-query-controller.adoc` and `doc/backend/json-jpa-query-repository.adoc` — summary by POS, invoice presence, filters.
7. Prove merge-patch on Product `price` fires total recalculation (depends on Phase 3).

### 4d Invoice

- Entity-creator; relations to Sale and recipient Contact.
- REST `/api/invoice`; GraphQL type only plus mutation `attachInvoice`; removing sale from invoice unsupported per spec.
- Wire Sale ↔ Invoice consistency with guides/skills only (no invented behaviour).

### 4e Service docs and sanity

After each entity (or once retail is green): `rest-api-service-documentation-creator`, `graphql-api-service-documentation-creator`, then REST/GraphQL sanity checkers.
Run `json-jpa-entities-sanity-checker` across retail.

In-phase bar for Phase 4 (and each retail sub-batch that changes implementation): **all tests pass** (`./gradlew check`).
Phase exit (per sub-batch or whole phase): end-of-phase summary → user commits to continue.

## Phase 5 — Liquibase v2 consolidation (migration restart)

Collapse the incremental Liquibase history under `lib/backend-data/src/main/resources/liquibase/v1` (and any retail scripts added during Phase 4) into a fresh baseline at `lib/backend-data/src/main/resources/liquibase/v2`.

Example of what consolidation means: `v1/owner.xml` today has `changeSet id="1"` `createTable` plus `id="2"` `addColumn` for `title` — v2’s `owner.xml` must be a **single** initial `createTable` (plus constraints/indexes in that same baseline changeset) that already includes `title` and every other column the entity needs.

### Steps

- Create `liquibase/v2/` with one script per table (file name still matches the table), each containing one initial create changeset that reflects the **final** schema after Phases 2–4 (clinic + retail + collection/join tables).
- Fold every later `addColumn` / `addUniqueConstraint` / similar incremental change into that create changeset; do not carry forward a chain of amend changesets in v2.
- Keep FK include order (referenced tables before dependents) — same rule as crystal’s liquibase-include note / `doc/backend/database.adoc`.
- Point `lib/backend-data/src/main/resources/liquibase/changelog.xml` at `v2/*` only; stop including `v1/*` (remove or leave `v1/` unused — not part of the active changelog).
- Treat this as a **Liquibase migration restart**: existing databases that already ran `v1` must be recreated or wiped (`DATABASECHANGELOG` / schema drop) so migrate and embedded Liquibase apply `v2` from scratch.
  HyperSQL test DBs already recreate; Postgres via compose/migrate and any long-lived local DBs need an explicit reset.
- Align `BackendTestset` / test `@Sql` fixtures with the v2 column set if anything drifted.
- Do not invent a new Obsidian note for “how Liquibase works”; only note a workaround if the restart procedure itself is a non-obvious ops pitfall after verification.

### Phase 5 quality bar (before summary)

- Active changelog includes only `v2`.
- No table’s active history is a multi-changeset amend chain.
- Fresh migrate succeeds on empty schema.
- **All tests pass** (`./gradlew check`).

Phase exit: end-of-phase summary (emphasize migration restart / DB wipe implications) → user commits to continue.

## Phase 6 — Migrate and database soft gaps

- **Migrate:** make `MigrateRunner.main` public; set Jib `container.mainClass` if needed; non-zero exit on failure; add `app/migrate` tests for missing-env and successful update (`openspec/specs/migrate/migrate-platform/spec.md`, `openspec/specs/migrate/migrate-container/spec.md`).
  `doc/migrate` and migrate skills are still `.gitkeep` — follow OpenSpec and backend Liquibase conventions; do not invent a migrate guide unless blocked.
  Run against the v2 changelog from Phase 5.
- **Optional Testcontainers Postgres path** for `@SpringBootTest` per `openspec/specs/backend/backend-database/spec.md`: adapt crystal’s shared `DatabaseTest` `@ServiceConnection` pattern, but keep HyperSQL as the default and document the difference if an Obsidian note is warranted.
  Add dependency and one profile/test proving the same changelog on Postgres.

In-phase bar: **all tests pass** (`./gradlew check`), including any new migrate / Testcontainers tests.
Phase exit: end-of-phase summary → user commits to continue (or to final close-out).

## Phase 7 — Close-out (every successful batch)

- `./gradlew format` then `./gradlew check` when implementation changed.
- `obsidian-maintainer`: note only if a new deviation/workaround appeared; otherwise “no note warranted”.
- `consistency-checker` report.
- Applied skills list and changed files list (per root AGENTS).
- Final comprehensive summary of the whole plan; exit is the user’s acceptance that work is complete (or commitment to a follow-up).

## Out of scope

- Changing OpenSpec requirements/scenarios (problem space stays; code catches up).
- Filling empty `doc/migrate` / migrate skills unless implementation is blocked.
- Gateway work in `plans/add-gateway-skeleton.md` — not in the current OpenSpec set.
- Changing clinic OpenSpec behaviour that already matches; Phase 2 only realigns implementation/tests to current guides.

## Suggested execution batches

Each numbered item ends with a summary and waits for the user’s commitment to continue before the next item.

1. Phase 0 Obsidian purge + crystal harvest (defer Sale/Invoice-specific notes until those entities exist)
2. Phase 1 tech pins
3. Phase 2 align Owner → Pet → Vet → Visit (then Enum/Ping); RestApi/Graphql/Repository test reshape
4. Phase 3 DomainObjectReader
5. Location + Contact; then port Filtering/Paging/Sorting/Caching RestApi tests under `esy.rest`
6. Sale + Product + events + Query API
7. Invoice + attachInvoice
8. Service docs
9. Phase 5 Liquibase v2 consolidation + migration restart
10. Phase 6 migrate harden / optional Testcontainers
11. Final close-out summary
