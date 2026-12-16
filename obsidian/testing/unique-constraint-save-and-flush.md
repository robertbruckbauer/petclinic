---
category: testing
related:
  - not-blank-constraint-violation.md
  - moc.md
status: current
updated: 2026-12-16
---

# Unique-constraint tests need `saveAndFlush` on a business key

In a `@Transactional` repository test, a unique-constraint violation is only visible if the INSERT hits the database during the test method.
Use `saveAndFlush` (not plain `save`) so Hibernate flushes before the assertion; otherwise the failure may never surface before rollback.

Do not seed a duplicate primary-key `id` and call `save` to provoke the violation.
Spring Data treats a non-null `@Version` as “not new”, so `save` merges and issues an UPDATE.
Seed an existing business-key value via `@Sql` and save a new entity that collides on that column; expect `DataIntegrityViolationException`.
