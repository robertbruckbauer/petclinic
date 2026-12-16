---
name: json-jpa-collection-list-of-string-adder
description: Add a List-typed String collection on an existing backend entity and update dependent artifacts; use for prompts like "Add list collection ... of String ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if the entity class exists.
Replace placeholder `{Entity}` with the given name.
Replace placeholder `{entity}` with lowercase of the given name.
Replace placeholder `{table}` with snake case of the given name.

### Identify collection name

Extract the collection name from the request.
Check if name is a valid identifier for the programming languages Java, Typescript and SQL.
Replace placeholder `{Name}` with the given name.
Replace placeholder `{name}` with camel case of the given name.
Replace placeholder `{column}` with snake case of the given name.

### Confirm List of String

This skill only implements bag `List<String>` collections (no `@OrderColumn`).
If the user wants `Set` / `SortedSet` of String, stop and use `json-jpa-collection-set-of-string-adder` instead.

## Task steps

### Determine property semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. optionality, constraints, fetch strategy, and uniqueness/dedupe (first-wins).

Do not interview List vs Set — this skill is List-only.

### Follow the guide

Use `doc/backend/json-jpa-entity/collection-list-of-string.adoc` as the normative implementation guide for every artifact below.
Also use `doc/backend/json-jpa-entity.adoc` as the baseline where the guide defers to it.

### Update entity fact sheet `{Entity}.adoc`

Add a short description for the new collection as a unique list of strings (bag; order not guaranteed; duplicates not retained).

### Create Liquibase changeset `{table}_{column}.xml`

Create join table `{table}_{column}` with:

- A column with name `id` of type `UUID` (not null) referencing the parent entity's primary key.
- A column with name `{column}` of type `VARCHAR(512)` (not null).
- Foreign key `fk_{table}_{column}_id` from `{table}_{column}.id` to `{table}.id`.
- Unique constraint `uk_{table}_{column}_id_{column}` on `(id, {column})` in a follow-up changeSet without `preConditions`.

Add a `preCondition` only on the initial `createTable` changeSet (table does not already exist).
Include the new script in `changelog.xml` directly after `{table}.xml`.
Refresh `LiquibaseSchemaHash` per the jOOQ/Liquibase workflow.

### Update entity class `{Entity}.java`

Add property `all{Name}` of type `List<String>` with `@ElementCollection`, `@CollectionTable`, `@Column`, `@Getter`, `@JsonProperty`.
Initialize with `new ArrayList<>()` in constructors.
Update `merge` to assign a deduped list (`LinkedHashSet` first-wins then `ArrayList`).
Update `isEqual` to compare `List.copyOf(this.all{Name})` with `List.copyOf(that.all{Name})`.
Add operation `@JsonIgnore add{Name}({Type})`, returning `this`.
Add operation `@JsonIgnore remove{Name}({Type})`, returning `this`.

### Update entity test class `{Entity}Test.java`

Add `json{Name}` asserting size, membership, and that duplicate inputs are not retained.
Do not assert sort order.

### Update entity test data `{table}.sql`

Add fixture rows for the collection when needed by Rest/Graphql/repository tests.

### Update repository test `{Entity}RepositoryTest.java`

Update existing tests with asserts for the new collection (membership, not order).

### Update REST API test `{Entity}RestApiTest.java`

Include the collection in POST/PUT.
Add `patchApi{Entity}{Name}` for merge-patch full-array replace.
Do not add RestApi tests for RFC 6902 JSON Patch add/remove.

### Update GraphQL schema `{Entity}.gqls`

Add `all{Name}: [String!]!` on type `{Entity}`.
Do not add new queries in `Query.gqls`.

### Update GraphQL test `{Entity}GraphqlTest.java`

Include the collection in selection sets; assert size/membership without fixed order.

### Update backend test set BackendTestset.java

If collection is mandatory update existing test data with a default value.

## Validation checklist

- [ ] `./gradlew format` succeeds
- [ ] `./gradlew check` succeeds

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
