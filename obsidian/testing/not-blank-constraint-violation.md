---
category: testing
related:
  - unique-constraint-save-and-flush.md
  - json-escape-vs-path-builder-whitespace.md
  - moc.md
status: current
updated: 2026-12-16
---

# Blank `@NotBlank` fields fail Bean Validation, not the DB NOT NULL check

When a property is `@NotBlank`, Hibernate runs Bean Validation on flush.
Persisting `null` or `""` therefore throws `jakarta.validation.ConstraintViolationException` from `saveAndFlush`, not `DataIntegrityViolationException` from the Liquibase `nullable="false"` column.

Use `@NullAndEmptySource` when asserting that blank values cannot be persisted.
