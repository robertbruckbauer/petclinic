---
name: json-jpa-entity-creator
description: Create a new domain entity and all required artifacts for the backend implementation; use for prompts like "Create an entity ... in package ..." or "Verify implementation for entity ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if name is a valid identifier for the programming languages Java, Typescript and SQL.
Check that NO entity class with this name already exists.
Replace placeholder `{Entity}` with the given name.
Replace placeholder `{entity}` with kebab case of the given name.
Replace placeholder '{table}' with snake case of the given name.

### Identify target domain package

Extract the domain package name from the request.
Check if name is a valid identifier for the programming languages Java, Typescript and SQL.
Check that a package directory with this name exists.
Replace placeholder `{package}` with the given name.

## Task steps

### Create entity fact sheet {Entity}.adoc

Add a short description of the main purpose of the entity.

### Create Liquibase changeset {entity}.xml

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Create a new change set with:
- A column with name `id` of type `UUID` (not null).
- A column with name `version` of type `BIGINT` (not null).
Add a `preCondition` element that checks `tableExists tableName="{entity}"`.
Include the new file `{entity}.xml` in `changelog.xml` at the end of the list.

### Create entity class {Entity}.java

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Annotate class with `@Entity`.
Annotate class with `@Table(name = "{entity}")`.
Add package-visible constructors.
Add property `id` property following `doc/backend/json-jpa-entity/version-id.adoc`.
Add property `version` property following `doc/backend/json-jpa-entity/version-id.adoc`.
Add operation `isEqual`.
Add operation `withId`.
Add operation `verify` only when requested.
Add operation `extraJson` only when requested as it may have negative impact on the performance if relations are involved.

### Create entity test class {Entity}Test.java

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Implement tests from the test approach example only.

### Create entity test data {table}.sql

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Create INSERT statements with samples.

### Create repository interface {Entity}Repository.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baseline.
Add a matching `API_*` constant on `EndpointAware` as `API_PATH + "/{entity}"` and use it instead of a hard-coded path literal.

### Create repository test {Entity}RepositoryTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baselines.
Add `find{Entity}NoElement` test.
Add `find{Entity}` test.
Add `save{Entity}` test.
Add `save{Entity}UniqueConstraint` test for all unique constraints.
Add `save{Entity}NotNullConstraint` test for all not-null contraints.

### Create REST API controller class {Entity}RestController.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-controller.adoc` as the implementation baselines.
Annotate with `@RepositoryEventHandler`.
Annotate with `@BasePathAwareController`.

### Create REST API test {Entity}RestApiTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-controller.adoc` as the implementation baselines.
Add `getApi{Entity}NoElement` test.
Add `getApi{Entity}` test.
Add `getApi{Entity}ById` test.
Add `getApi{Entity}ByIdNotFound` test.
Add `postApi{Entity}` test.
Add `putApi{Entity}` test.
Add `patchApi{Entity}` tests for all properties.
Add `patchApi{Entity}` tests for all collections.
Add `patchApi{Entity}` tests for all relations.
Add `delete{Entity}` test.
Add `delete{Entity}NotFound` test.

### Create GraphQL schema {Entity}.gqls

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Update `Query.gqls`.
Add `count{Entity}: Int!`.
Add `{entity}ById(id: ID!): {Entity}`.
Do not add relation fields to the `{Entity}` type; selectable relations may impact performance and are added only when explicitly requested.
Do not add other queries without explicitly requested.
Do not add mutations without explicitly requested.

### Create GraphQL controller class {Entity}GraphqlController.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.

### Create GraphQL test {Entity}GraphqlTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.

### Update backend test set BackendTestset.java

Add seed data for `{Entity}`.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
