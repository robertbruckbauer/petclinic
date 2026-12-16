---
category: context
related:
  - security.md
  - testing.md
status: current
updated: 2026-12-16
---

# Entry point: backend development

Minimum reading order for an agent changing backend code (entities, repositories, REST/GraphQL controllers):

1. The relevant `.agents/skills/backend/*/SKILL.md` for the change shape (`json-jpa-entity-creator`, `json-jpa-entity-property-adder`, relation adders, etc.) — these already encode the concrete implementation baselines (`doc/backend/*.adoc`) to follow. Migrate implementation skills and guides live under `.agents/skills/migrate` and `doc/migrate`.
2. `obsidian/backend/` notes relevant to the change: `spring-data-rest-conventions.md`, `querydsl-repository-pattern.md`, `entity-item-projection-pattern.md`, `controller-advice-error-mapping.md`, `graphql-batch-loading.md` — pick only the ones touching the change, not all five.
3. The relevant `openspec/specs/backend/backend-api-{entity}/spec.md` for the entity being changed — confirm the change doesn't contradict the normative contract; if it does, that's an OpenSpec change first (`openspec-maintainer`), not a silent behavior drift.

Do not start from `arc42` for this task — it's bird's-eye and won't have the detail needed to write code.
