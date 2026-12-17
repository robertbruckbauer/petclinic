---
name: json-jpa-before-tx-callback-creator
description: Add custom logic to a REST endpoint with a before-transaction callback in the controller that delegates to a service method; use for prompts like "Add before-transaction callback for entity with ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify the service

Extract the service class name from the request.
Check that the owning package and `{Entity}RestController` can be derived from it (`{Entity}Service` → `{Entity}` / `{Entity}RestController`).
Replace placeholder `{Service}` with the service class name.
Replace placeholder `{Entity}` with the entity name.
Replace placeholder `{service}` with the camelCase bean name.
Replace placeholder `{package}` with the app package that owns the controller.

### Identify the method name

Extract the service method name to call from the controller.
Check that the name is a valid Java method identifier.
Replace placeholder `{method}` with that name.

### Identify the before-transaction callback

Extract which callback to override from the request:

- `beforeCreateTransaction` for POST and PUT for create operations
- `beforeSaveTransaction` for PUT for update and PATCH operations
- `beforeDeleteTransaction` for DELETE operations

Default to `beforeSaveTransaction` when the request does not name one.
Replace placeholder `{beforeCallback}` with that method name.

## Task steps

### Determine callback semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. mutate the incoming entity, fail the request, or validate before the transaction, and which REST operation proofs the change.

### Create or update service class {Service}.java

Use `doc/backend/json-jpa-rest-controller.adoc` as the implementation baseline.
Create the class with `@Service` and `@RequiredArgsConstructor` when it does not exist.
Add method `{method}` that accepts the entity (and only further parameters when requested).

TIP: This callback runs in a separate `TransactionTemplate` before the controller transaction, on an **unverified** entity.

### Create the method for delegation on {Entity}RestController.java

Inject `{Service}` via the existing constructor.
Override `{beforeCallback}` to return `Optional.of` a `TransactionCallback<Void>` that calls `{service}.{method}(value)` and returns `null`.
Do not change other `@Handle*` behavior or logging.

### Update REST API test {Entity}RestApiTest.java

Add a test that triggers the REST operation matching `{beforeCallback}` with the new service delegation.
Assert the effect of `{method}` after the request succeeds (or the failure when the callback rejects).

### Update backend test set BackendTestset.java

No changes.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
