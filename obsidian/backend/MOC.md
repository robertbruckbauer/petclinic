---
category: backend
type: moc
related:
  - ../index.md
status: current
updated: 2026-12-19
---

# Backend — map of contents

- Backend related implementation patterns and conventions.

- [jackson3-annotations-remain-fasterxml.md](jackson3-annotations-remain-fasterxml.md) — Jackson 3 databind with FasterXML annotations is expected.
- [spring-data-rest-version-json.md](spring-data-rest-version-json.md) — retain the JSON extension hook while exposing the JPA version.
- [json-patch-element-collections-need-list.md](json-patch-element-collections-need-list.md) — JSON Patch collection-index behavior and Hibernate session pitfalls.
- [log-level-configuration.md](log-level-configuration.md) — runtime log verbosity is configured statically.
- [one-to-one-inverse-needs-cascade.md](one-to-one-inverse-needs-cascade.md) — inverse one-to-one cascade and orphan-removal behavior.
- [path-variable-needs-name.md](path-variable-needs-name.md) — explicit Spring MVC and GraphQL parameter names are required.
- [querydsl-exclude-inverse-one-to-one.md](querydsl-exclude-inverse-one-to-one.md) — excluding an inverse relation avoids a QueryDSL Q-class cycle.
- [querydsl-rest-empty-filter-params.md](querydsl-rest-empty-filter-params.md) — empty QueryDSL REST filters are skipped, not treated as null.
- [querydsl-rest-nested-filter-params.md](querydsl-rest-nested-filter-params.md) — nested QueryDSL REST filters are ignored.
- [rest-merge-patch-skips-embeddable-setters.md](rest-merge-patch-skips-embeddable-setters.md) — custom reader preserves owner setter behavior for embedded merge-patch.
- [rest-put-skips-linked-associations.md](rest-put-skips-linked-associations.md) — REST PUT does not replace linkable associations.
- [spring-mvc-problem-detail-instance.md](spring-mvc-problem-detail-instance.md) — preserve the request URI in problem details.
