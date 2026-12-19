---
name: json-jpa-entities-sanity-checker
description: Sanity-check domain entities and related backend artifacts; use for prompts like "Check domain entities" or targeted sanity updates such as adding missing entity tests.
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify scope

Extract any scoped entity names or packages from the request.
When none are named, check all domain entities under `lib/backend-api` and related backend artifacts.

## Task steps

### Verify fact sheets

Compare entity fact sheets with entity implementation.

### Verify Liquibase changes

Use `doc/backend/endpoint.adoc` as the implementation baseline.
Check database models against entity definitions.

### Verify domain entity changes

Use `doc/backend/endpoint.adoc` as the implementation baseline.
Check coverage with tests.

### Verify REST endpoints changes

Use `doc/backend/endpoint.adoc` as the implementation baseline.
Check response models against entity definitions.
Check coverage with tests.

### Verify GraphQL operations changes

Use `doc/backend/endpoint.adoc` as the implementation baseline.
Check schema files against entity definitions.
Check coverage with tests.

### Update backend test set BackendTestset.java

No changes.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report which entities and artifact kinds were checked, which gaps were found, and which files were changed (if any).
