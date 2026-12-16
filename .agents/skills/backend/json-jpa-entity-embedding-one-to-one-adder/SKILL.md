---
name: json-jpa-entity-embedding-one-to-one-adder
description: Add a mandatory or optional embedded type to an existing domain entity and update dependent artifacts; use for prompts like "Add a mandatory embedding of ..." or "Add an optional embedding of ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if the entity class exists.
Replace placeholder '{Entity}' with the given name.
Replace placeholder '{entity}' with kebab case of the given name.
Replace placeholder '{table}' with snake case of the given name.

### Identify embedding name

Extract the embedding name from the request.
Check if each name is a valid identifier for the programming languages Java, Typescript and SQL.
The role is the property name on the owning entity, not the embeddable type name.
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

### Determine embedding semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. embeddable fields, constraints, optionality, and reuse of the embedding type.

### Create or update embeddable fact sheet {Type}.adoc

Place under `lib/backend-api/src/main/java/com/skidata/api/{package}/`.
Add a short description for the embeddable type with its fields, constraints, and a one-line description.

### Create or update embeddable class {Type}.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baselines.
Place under `lib/backend-api/src/main/java/com/skidata/api/{package}/`.
Create an `@Embeddable` type with field annotations and unprefixed `@Column` names.
Initialize fields in the package-private constructor.
Annotate with `@EqualsAndHashCode`.
Add static operation `of(String, char)` only when requested.

### Create or update embeddable test class {Type}Test.java

Use `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baseline.
Place under `lib/backend-api/src/test/java/com/skidata/api/{package}/`.
Add `of` test, i.e. the happy path.
Add `ofConstraints` test if type has constraints.

### Update entity fact sheet {Entity}.adoc

Add a short description for the new embedding with its type, optionality, and a one-line description.

### Update Liquibase changeset {table}.xml

Use `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baseline.
Create a new change set without any preconditions.
Add one column per embeddable field named `{column}_{field}`.
Match nullability and defaults to mandatory or optional rules in the guide.
Do not create `*_id` foreign-key columns.

### Update entity class {Entity}.java

Use `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baseline.
Add property `{name}` of type `{Type}` and annotations.
For mandatory: non-null field, init `new {Type}()`.
For optional: `@Nullable` field, init `null`, add `@JsonSetter set{Name}`.
Update constructor initialization.
Update operation `isEqual`.
Update operation `merge`.
Update operation `withId` via `merge`.
Add or update operation `verify` only when requested.
Add or update operation `extraJson` only when requested.

### Update entity test class {Entity}Test.java

Use `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baseline.
Add `json{Name}` test.
Add `json{Name}Optional` test if optional.
Add `json{Name}Constraints` test if the embeddable has constraints.

### Update entity test data {table}.sql

Use `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baseline.
Update existing INSERT statements with `{column}_{field}` values.

### Update repository interface {Entity}Repository.java

No changes.

### Update repository test {Entity}RepositoryTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baselines.
Update existing tests with asserts for the new embedding when relevant.
Do not create a new test solely for the embedding.

### Update REST API controller class {Entity}RestController.java

No changes.

### Update REST API test {Entity}RestApiTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-controller.adoc` as the implementation baselines.
Update existing tests with asserts for the new embedding when relevant.
Add `patchApi{Entity}{Name}` test.

### Update GraphQL schema {Type}.gqls

Use `doc/backend/json-jpa-entity/embedding-one-to-one.adoc` as the implementation baseline.
Create or update `{Type}.gqls` with the GraphQL object type and an input type when mutations need nested create/update.
Do not add new queries in `Query.gqls`.

### Update GraphQL schema {Entity}.gqls

Add `{name}: {Type}` with `!` only when the embedding is mandatory.

### Update GraphQL controller class {Entity}GraphqlController.java

No changes.

### Update GraphQL test {Entity}GraphqlTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Update selection sets and asserts when the embedding is present.
Do not create a new test solely for the embedding.

### Update backend test set BackendTestset.java

If embedding is mandatory update existing test data with a default value.

## Validation checklist

- [ ] `./gradlew format` succeeds
- [ ] `./gradlew check` succeeds

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
