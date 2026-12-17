---
name: json-jpa-within-tx-callback-creator
description: Add same-transaction sibling logic via domain events and {Handler} that uses repositories; use for prompts like "Add within-transaction callback for entity with ..." or "On save of ... update ... in the same TX".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify the handler

Extract the aggregate entity from the request and derive `{Handler}` as `{Entity}ChangeHandler`.
Check that the app package for that entity exists.
Replace placeholder `{Entity}` with the entity name.
Replace placeholder `{Handler}` with `{Entity}ChangeHandler`.
Replace placeholder `{handler}` with the camelCase handler bean name.
Replace placeholder `{package}` with the app package that owns the handler (e.g. `sale`).

### Identify the method name

Extract the handler method name that performs the sibling update (private helper on `{Handler}`, e.g. `applyAllPermissionCancelled`).
Check that the name is a valid Java method identifier.
Replace placeholder `{method}` with that name.

### Identify the domain event

Extract the domain event type from the request (e.g. `SaleCancelledEvent`).
Check that the name is a valid Java type identifier.
Replace placeholder `{Event}` with that type name.
Replace placeholder `{event}` with the camelCase listener parameter name.

## Task steps

### Determine handler semantics

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. what transition registers `{Event}`, payload fields, which repositories `{Handler}` needs, and which repository save path proofs the change.

### Create event record `{Event}`.java

Create `{Event}.java` as a record in `backend-api`.
Ensure `{Entity}` registers `{Event}` via `registerEvent` on the agreed transition.

### Create or update handler class {Handler}.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-change-handler.adoc` as the implementation baselines.
Create `{Handler}.java` that implements `JsonJpaChangeHandler` in `backend-data` when it does not exist.
Add class annotation `@Component`.
Add class annotation `@RequiredArgsConstructor`.
Inject the repositories needed for `{method}`.

### Create the method for delegation on {Handler}.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-change-handler.adoc` as the implementation baselines.
Add `@EventListener` method that accepts `{Event}` and calls `{method}` with fields from `{event}`.

### Update repository test {Entity}RepositoryTest.java

Use `doc/backend/json-jpa-entity.adoc` and `doc/backend/json-jpa-change-handler.adoc` and `doc/backend/json-jpa-rest-repository.adoc` as the implementation baselines.
Add new or enhance an existing test that causes `{Entity}` to `registerEvent` and `saveAndFlush`.
Assert the sibling side effect of `{method}` in the same persistence outcome.

### Update backend test set BackendTestset.java

No changes.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the property name, entity, and the list of created or updated files.
Report implementations guides used.
