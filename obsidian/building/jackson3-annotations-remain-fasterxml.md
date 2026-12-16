---
category: building
related:
  - asciidoctor-plantuml-diagrams.md
  - moc.md
status: current
updated: 2026-12-16
---

# Jackson 3 still pulls `jackson-annotations` under the Jackson 2 group id

Seeing `com.fasterxml.jackson.core:jackson-annotations` (2.x) next to `tools.jackson.core:jackson-databind` (3.x) is **expected**, not a second Jackson 2 runtime.

Jackson 3 moved databind/core to the `tools.jackson.*` coordinates.
Annotations stayed on `com.fasterxml.jackson.core:jackson-annotations` (and the `com.fasterxml.jackson.annotation` packages) so existing `@Json*` usage keeps working.

`lib/backend-api` declares `tools.jackson.core:jackson-databind` (see `openspec/specs/backend/backend-platform/spec.md`).
Do not “fix” the annotations jar by forcing a full Jackson 2 stack or excluding it without a replacement.
