---
name: json-jpa-entity-cross-table-mutator
description: Add a GraphQL mutation that persists multiple independent entities in one transaction without entity FKs; use for prompts like "Create a cross-table mutation ..." or "Add a GraphQL mutation that creates ... with ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify primary entity

Extract the primary entity name from the request (the entity the mutation creates).
Check that the entity class already exists.
Replace placeholder `{Entity}` with the given name.
Replace placeholder `{entity}` with camelCase of the given name.
Replace placeholder `{package}` with the app package that already owns that entity's GraphQL controller (e.g. `sale`).

### Identify related entity roles

Extract each related entity role from the request (e.g. the role customer of type Contact).
Check that each related entity class already exists.
For each role, replace `{Role}` with the role name in PascalCase (e.g. `Customer`).
For each role, replace `{role}` with camelCase (e.g. `customer`).
For each role, replace `{RoleEntity}` with the related entity type name (e.g. `Contact`).
For each role, replace `{rolePackage}` with the app package that owns the related repository (e.g. `contact`).

### Identify mutation name

Extract the mutation field name from the request, or default to `create{Entity}`.
Replace placeholder `{mutation}` with that name (e.g. `createSale`).

## Task steps

### Determine mutation semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. create-only vs upsert, resolve-by-id rules, and failure cases.

### Update GraphQL schema {Entity}.gqls

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baseline.

Update `Mutation.gqls`.
Add `{mutation}(input: Create{Entity}Input!): Create{Entity}Payload!` to `type Mutation`.
Add `input Create{Entity}Input` with primary create fields and each `{role}: Create{Entity}{Role}Input!`.
Add `input Create{Entity}{Role}Input` with optional `id: ID` and fields required when creating the related entity.
Add `type Create{Entity}Payload` with `{entity}: {Entity}!` and `{role}: {RoleEntity}!` for each role.
Name role input types with business context (e.g. `CreateSaleCustomerInput`).
Do not add queries.
Do not add other types.

### Create input record Create{Entity}Input.java

Use a record.
Non-null GraphQL input fields need no nullability annotation under `@NullMarked`; mark nullable components with `@Nullable`.

### Create input record Create{Entity}{Role}Input.java

Use a record.
Non-null GraphQL input fields need no nullability annotation under `@NullMarked`; mark nullable components with `@Nullable`.

### Create payload record Create{Entity}Payload.java

Use a record.

### Create service class {Entity}Service.java

Annotate class with `@Service`.
Annotate class with `@RequiredArgsConstructor`.
Inject `{Entity}Repository` and each `{RoleEntity}Repository`.
Add method `{mutation}(Create{Entity}Input input)`.
Do not annotate the service method with `@Transactional` — the GraphQL controller owns the transaction boundary.
Resolve or create each related entity before creating the primary entity.
Return `Create{Entity}Payload`.
Fail with exception when related entities are not found.
Fail with exception when unique constraint would be violated.
Fail with exception when not-null constraint would be violated.

### Create service test class {Entity}ServiceTest.java

Annotate with  `@ExtendWith(MockitoExtension.class)`.
Annotate with `@InjectMocks`.
Use mocked Repositories.

### Update GraphQL controller class {Entity}GraphqlController.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baseline.

Inject class `{Entity}Service`.
Create method `{mutation}(@Argument("input") Create{Entity}Input input)` that delegates to `{entity}Service.{mutation}(input)`.
Annotate method with `@MutationMapping`.
Annotate method with `@Transactional` so the GraphQL surface steers the transaction boundary.

### Update GraphQL test class {Entity}GraphqlTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-graphql-controller.adoc` as the implementation baseline.

Add `{Entity}Service` into the `@GraphQlTest` context.
Use mocked Repositories.
Add a test for the happy path of the mutation with all roles set.
Expect tests for edge cases and failures in {Entity}ServiceTest.java. 

### Update entity class {Entity}.java

No changes.

### Update related entity class {RoleEntity}.java

No changes.

### Update Liquibase changeset

No changes.

### Update repository interface {Entity}Repository.java

No changes.

### Update related repository interface {RoleEntity}Repository.java

No changes.

### Update REST API controller class {Entity}RestController.java

No changes.

### Update backend test set BackendTestset.java

No changes.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
