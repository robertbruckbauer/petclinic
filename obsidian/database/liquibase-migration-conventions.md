---
category: database
related:
  - relational-model-overview.md
status: current
updated: 2026-12-16
---

# Liquibase migration conventions

Schema changes are managed entirely through Liquibase changesets under `lib/backend-data/src/main/resources/liquibase/v1/`, one file per table, referenced from `changelog.xml` in order.
There is no manual schema management outside Liquibase — the schema in any environment is whatever the changelog produces.
Engine-per-stage roles are in `openspec/specs/backend/backend-database/spec.md`.

Adding a new entity adds a new changeset file with a `preCondition` guarding `tableExists`; adding a property to an existing entity adds a new changeset without preconditions. Implementation baseline: `doc/backend/json-jpa-entity.adoc` (used by `json-jpa-entity-creator` and `json-jpa-entity-property-adder`).
