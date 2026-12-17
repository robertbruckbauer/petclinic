---
name: json-jpa-enum-creator
description: Create a new backend domain enum and artifacts; use for prompts like "Create an enum ... in package ...".
---

## Task preconditions

You MUST NOT generate code if even one of the preconditions is not met.

### Identify target enum

Extract the enum name from the request.
Check if name is a valid identifier for the programming languages Java and SQL.
Check that NO enum class with this name already exists.
Replace placeholder `{Enum}` with the given name.

### Identify target domain package

Extract the domain package name from the request.
Check if name is a valid identifier for the programming languages Java and SQL.
Check that a package directory with this name exists.
Replace placeholder `{package}` with the given name.

## Task steps

### Create enum fact sheet {Enum}.adoc

Add a short description of the main purpose of the enum.

### Create enum class {Enum}.java

Annotate with `@RequiredArgsConstructor`.
Implement values with a code derived from the text; use the first letter if they are unique.
Implement property `text` with type `String`.

### Create enum test class {Enum}Test.java

Implement a test which verifies the text.

### Create GraphQL schema {Enum}.gqls

Add a GraphQL type for the enum.

### Update backend test set BackendTestset.java

No changes.

## Validation checklist

- [ ] Format all files touched by this skill
- [ ] Run the tests created or updated by this skill and confirm they pass

## Task output

Report the created enum name, package, and the list of new artifact paths.
