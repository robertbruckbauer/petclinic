---
category: testing
type: moc
related:
  - ../index.md
status: current
updated: 2026-12-18
---

# Testing — map of contents

- Definition of a test pyramide and test tooling patterns and conventions.

- [unique-constraint-save-and-flush.md](unique-constraint-save-and-flush.md) — unique violations need `saveAndFlush` on a business key.
- [not-blank-constraint-violation.md](not-blank-constraint-violation.md) — `@NotBlank` → `ConstraintViolationException`, not DB integrity.
- [json-escape-vs-path-builder-whitespace.md](json-escape-vs-path-builder-whitespace.md) — whitespace fixtures differ for JSON text vs `JsonJpaBuilder`.
- [rest-conflict-needs-explicit-check.md](rest-conflict-needs-explicit-check.md) — unique-constraint 409 never fires in transactional `@RestApiTest`; `InvoiceRestController` checks explicitly.
- [test-helpers-across-entity-packages.md](test-helpers-across-entity-packages.md) — package-private test helpers cannot be reused across entity test packages.
