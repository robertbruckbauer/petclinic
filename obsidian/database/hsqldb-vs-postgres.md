---
category: database
related:
  - liquibase-migration-conventions.md
status: current
updated: 2026-12-16
---

# HyperSQL vs. PostgreSQL

Which stage uses which engine is defined in `openspec/specs/backend/backend-database/spec.md`.
The same Liquibase changelog must stay portable across both engines: changesets use Liquibase's abstract column types rather than engine-specific SQL.
Any behavior that differs between the two engines belongs as a row in `arc42/11-risks-and-debts/risks.adoc`'s risk table when discovered.
