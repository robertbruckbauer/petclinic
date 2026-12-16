---
name: json-jpa-entity-embedding-one-to-many-adder
description: Add a collection of embedded types to an existing domain entity and update dependent artifacts; use for prompts like "Add collection of Option ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if the entity class exists.
Replace placeholder '{Entity}' with the given name.
Replace placeholder '{entity}' with kebab case of the given name.
Replace placeholder '{table}' with snake case of the given name.

### Identify embedding collection name

Extract the embedding name from the request.
Check if each name is a valid identifier for the programming languages Java, Typescript and SQL.
The name identifies the collection on the owning entity (property `all{Name}`), not the embeddable type name.
Replace placeholder '{Name}' with the given name.
Replace placeholder '{name}' with camel case of the given name.
Replace placeholder '{column}' with snake case of the given name.

### Identify embeddable type

Extract the embeddable type from the request.
Replace placeholder '{Type}' with the given type.
Replace placeholder '{type}' with camel case of the given type.

### Identify embeddable package

Ask whether the embeddable is reusable across entities or owned by this entity only.
Reusable embeddables use package `com.skidata.api.shared`.
Entity-specific embeddables use the owning entity's package `com.skidata.api.{entity}`.
Replace placeholder '{package}' with the chosen package path leaf (`shared` or the entity package leaf).

## Task steps

### Determine embedding collection semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. embeddable fields, constraints, fetch strategy, `Comparable` ordering for `SortedSet`, and reuse of the embedding type.

### Create or update embeddable fact sheet {Type}.adoc

Place under `lib/backend-api/src/main/java/com/skidata/api/{package}/`.
Add a short description for the embeddable type with its fields, constraints, and a one-line description.

### Create or update embeddable class {Type}.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baselines.
Place under `lib/backend-api/src/main/java/com/skidata/api/{package}/`.
Create an `@Embeddable` type with field annotations and unprefixed `@Column` names.
The type **must** implement `Comparable<{Type}>` with a total order so it can be stored in `SortedSet`.
Annotate with `@EqualsAndHashCode`.
Initialize fields in the package-private constructor.
Add static operation `of(String, char)` only when requested.

### Create or update embeddable test class {Type}Test.java

Use `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baseline.
Place under `lib/backend-api/src/test/java/com/skidata/api/{package}/`.
Add tests for `compareTo` ordering and equality consistency with `SortedSet`.
Add `of` test, i.e. the happy path.
Add `ofConstraints` test if type has constraints.

### Update entity fact sheet {Entity}.adoc

Add a short description for the new embedding collection with its name, element type, and a one-line description.

### Create Liquibase changeset {table}_{column}.xml

Use `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baseline.
Create join table `{table}_{column}` with:
- A column with name `id` of type `UUID` (not null) referencing the parent entity's primary key.
- One column per embeddable field using the unprefixed field name and matching Liquibase type (not null when the field is mandatory).
Add the foreign key constraint `fk_{table}_{column}_id` from `{table}_{column}.id` to `{table}.id`.
Add a `preCondition` element that checks `tableExists tableName="{table}_{column}"`.
Include the new script `{table}_{column}.xml` in `changelog.xml` directly after the existing file `{table}.xml`.

### Update entity class {Entity}.java

Use `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baseline.
Add property `all{Name}` of type `SortedSet<@Valid {Type}>`.
Annotate property with `@ElementCollection`.
Annotate property with `@CollectionTable(name = "{table}_{column}")`.
Annotate type argument with `@Valid` (not on the container field).
Initialize with `new TreeSet<>()` in constructors.
Update operation `isEqual`.
Update operation `merge` to copy with `new TreeSet<>(that.all{Name})`.
Add operation `@JsonIgnore add{Name}({Type})`, returning `this`.
Add operation `@JsonIgnore remove{Name}({Type})`, returning `this`.
Add or update operation `verify` only when requested.
Add or update operation `extraJson` only when requested as it may have negative impact on the performance if collections are involved.

### Update entity test class {Entity}Test.java

Use `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baseline.
Update existing tests with asserts for the new collection when relevant.
Add `json{Name}` test.

Add `json{Name}Empty` test.
Add `json{Name}Constraints` test if the embeddable has constraints.

### Update entity test data {table}.sql

Use `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baseline.
Add INSERT statements into `{table}_{column}`.

### Update repository interface {Entity}Repository.java

No changes.

### Update repository test {Entity}RepositoryTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baselines.
Update existing tests with asserts for the new collection when relevant.
Do not create a new test solely for the collection.

### Update REST API controller class {Entity}RestController.java

No changes.

### Update REST API test {Entity}RestApiTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-controller.adoc` as the implementation baselines.
Update existing tests with asserts for the new collection when relevant.
Add `patchApi{Entity}{Name}` test.

### Update GraphQL schema {Type}.gqls

Use `doc/backend/json-jpa-entity/embedding-one-to-many.adoc` as the implementation baseline.
Create or update `{Type}.gqls` with the GraphQL object type and an input type when mutations need nested create.
Do not add new queries in `Query.gqls`.

### Update GraphQL schema {Entity}.gqls

Add `all{Name}: [{Type}!]!` to GraphQL type `{Entity}` in `{Entity}.gqls`.

### Update GraphQL controller class {Entity}GraphqlController.java

No changes.

### Update GraphQL test {Entity}GraphqlTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Update selection sets and asserts when the collection is present.
Do not create a new test solely for the collection.

### Update backend test set BackendTestset.java

If collection is mandatory update existing test data with a default value.

## Validation checklist

- [ ] `./gradlew format` succeeds
- [ ] `./gradlew check` succeeds

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
