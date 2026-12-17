---
name: json-jpa-entity-relation-one-to-many-adder
description: Add a one-to-many (or 1:n) relation between existing entities and update dependent artifacts; use for prompts like "Add a one-to-many relation ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if the entity class exists.
Replace placeholder '{Entity}' with the given name.
Replace placeholder '{entity}' with kebab case of the given name.
Replace placeholder '{table}' with snake case of the given name.

### Identify relation name

Extract the relation name from the request.
Check if each name is a valid identifier for the programming languages Java, Typescript and SQL.
Replace placeholder '{Name}' with the given name.
Replace placeholder '{name}' with camel case of the given name.
Replace placeholder '{column}' with snake case of the given name.

### Identify relation type

Extract the relation type from the request.
Check if the entity class exists.
Replace placeholder '{Type}' with the given type.
Replace placeholder '{type}' with camel case of the given type.
Replace placeholder '{otherTable}' with snake case of the given type.

### Identify relation on the other side

Check if the identified relation type has a `@ManyToOne` relation for this entity.

## Task steps

### Determine property semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. optionality, constraints, ordering and fetch strategy.

### Update entity fact sheet {Entity}.adoc

Add a short description for the new relation with its type, constraints, and a one-line description.

### Update Liquibase changesets

No changes.

### Update entity class {Entity}.java

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Add property with name `all{Name}` of type `Type` and annotations.
Initialize `all{Name}` in both constructors.
Update operation `isEqual`.
Update operation `withId`.
Add or update operation `verify` only when requested.
Add or update operation `extraJson` only when requested as it may have negative impact on the performance if relations are involved.
Add operations `addAll{Name}` and `removeAll{Name}` when the relation is uni-directional; they are optional for a bi-directional relation.

### Update entity test class {Entity}Test.java

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Update existing tests with asserts for the new relation.

### Update entity test data {table}.sql

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
If relation is mandatory update existing INSERT statements for both sides.

### Update repository interface {Entity}Repository.java

No changes.

### Update repository test {Entity}RepositoryTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baselines.
If relation is mandatory update existing test data with a default value.
Update existing tests with asserts for the new relation.
Do not create a new test for the relation.

### Update REST API controller class {Entity}RestController.java

No changes.

### Update REST API test {Entity}RestApiTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-controller.adoc` as the implementation baselines.
If relation is mandatory update existing test data with a default value.
Update existing tests with asserts for the new relation.

### Update GraphQL schema {Entity}.gqls

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Add `all{Name}: [{Type}]` to GraphQL type `{Entity}` in `{Entity}.gqls` with correct nullability.
Do not add new queries in `Query.gqls`.

### Update GraphQL controller class {Entity}GraphqlController.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Add method `all{Name}` for batch loading.

### Update GraphQL test {Entity}GraphqlTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Update existing tests with asserts for the new relation.
Do not create a new test solely for the relation.

### Update backend test set BackendTestset.java

No changes.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
