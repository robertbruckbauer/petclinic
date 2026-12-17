---
name: json-jpa-entity-property-adder
description: Add or remove a property on an existing domain entity and update dependent artifacts; use for prompts like "Add property ... to entity ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if the entity class exists.
Replace placeholder '{Entity}' with the given name.
Replace placeholder '{entity}' with kebab case of the given name.
Replace placeholder '{table}' with snake case nof the given nameame.

### Identify property name

Extract the property name from the request.
Check if name is a valid identifier for the programming languages Java, Typescript and SQL.
Replace placeholder '{Name}' with the given name.
Replace placeholder '{name}' with camel case of the given name.
Replace placeholder '{column}' with snake case of the given name.

### Identify property type

Extract the property type from the request.
For an enum type, check if the implementation guide `doc/backend/json-jpa-entity/column-enum.adoc` exists.
For other types, check if the implementation guide `doc/backend/json-jpa-entity/column-{type}.adoc` exists.
Replace placeholder '{Type}' with the given type.
Replace placeholder '{type}' with the lower-case guide stem, e.g. `string`, `int`, ….

## Task steps

### Determine property semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. optionality and constraints.

### Update entity fact sheet {Entity}.adoc

Add a short description for the new property with its type, constraints, and a one-line description.

### Update Liquibase changeset {table}.xml

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Add a new column with name `{column}`.
Match nullability, default values and constraints to the implementation guide.
Add uniqueness constraints only if requested.

Do not create a new changeset if this table was introduces in the same branch and is not yet merged.
A new changeset has no preconditions.

### Update entity class {Entity}.java

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Add property with name `{name}` of type `{Type}` and annotations.
Update constructor initialization.
Update operation `isEqual`.
Update operation `withId`.
Add or update operation `verify` only when requested.
Add or update operation `extraJson` only when requested as it may have negative impact on the performance if relations are involved.
Add operation `set{Name}` only when requested.

### Update entity test class {Entity}Test.java

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
Update existing tests with asserts for the new property.
Add `json{Name}` test.
Add `json{Name}Contraints` test if property has constraints.

### Update entity test data {table}.sql

Use `doc/backend/json-jpa-entity.adoc` as the implementation baseline.
If property is mandatory update existing INSERT statements with a default value.

### Update repository interface {Entity}Repository.java

No changes.

### Update repository test {Entity}RepositoryTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baselines.
Update existing tests with asserts for the new property.
Do not create a new test for the relation.

### Update REST API controller class {Entity}RestController.java

No changes.

### Update REST API test {Entity}RestApiTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-rest-controller.adoc` as the implementation baselines.
Update existing tests with asserts for the new property.
Add `patchApi{Entity}{Name}` test.

### Update GraphQL schema {Entity}.gqls

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Add `{name}: {Type}` to GraphQL type `{Entity}` in `{Entity}.gqls` with correct nullability.
Do not add new queries in `Query.gqls`.

### Update GraphQL controller class {Entity}GraphqlController.java

No changes.

### Update GraphQL test {Entity}GraphqlTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baselines.
Update existing tests with asserts for the new property.
Do not create a new test solely for the property.

### Update backend test set BackendTestset.java

If property is mandatory update existing test data with a default value.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
