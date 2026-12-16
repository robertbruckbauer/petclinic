---
category: backend
type: moc
related:
  - ../index.md
status: current
updated: 2026-12-16
---

# Backend — map of contents

- [log-level-configuration.md](log-level-configuration.md) — log levels are static; Actuator `/loggers` is not exposed.
- [rest-merge-patch-skips-embeddable-setters.md](rest-merge-patch-skips-embeddable-setters.md) — stock SDR deep-merges embeddables; `JsonJpaDomainObjectReader` workaround.
- [json-patch-element-collections-need-list.md](json-patch-element-collections-need-list.md) — JSON Patch index ops need `List`; Set/SortedSet and OIV=false pitfalls.
- [querydsl-rest-nested-filter-params.md](querydsl-rest-nested-filter-params.md) — nested `address.*` Contact filters work here; pinned by `FilteringRestApiTest`.
- [querydsl-rest-empty-filter-params.md](querydsl-rest-empty-filter-params.md) — empty filter params are skipped, not IS NULL.
- [rest-put-skips-linked-associations.md](rest-put-skips-linked-associations.md) — PUT on an existing entity leaves linked associations (Sale.allProduct) and setter-registered events untouched.
- [path-variable-needs-name.md](path-variable-needs-name.md) — explicit `@PathVariable` / `@Argument` names required without `-parameters`.
- [one-to-one-inverse-needs-cascade.md](one-to-one-inverse-needs-cascade.md) — `Sale.invoice` inverse needs cascade/orphanRemoval for sale delete; PUT/PATCH keep the invoice.
- [querydsl-exclude-inverse-one-to-one.md](querydsl-exclude-inverse-one-to-one.md) — `@QueryType(NONE)` on `Sale.invoice` avoids circular Q-class references.
