---
category: building
related:
  - querydsl-rest-nested-filter-params.md
  - moc.md
status: current
updated: 2026-12-17
---

# Empty QueryDSL REST filter params are skipped (not IS NULL)

Spring Data `QuerydslPredicateBuilder` drops a single empty query value via `isSingleElementCollectionWithEmptyItem` before any `QuerydslBindings` binder runs — treated as “param present, no value.”
So `GET /api/contact?title=` applies **no** title predicate and returns every row.

That is not “match SQL NULL / missing title.”
Do not expect `?title=` to select contacts without a title without a custom PredicateBuilder (or other non-stock approach).
