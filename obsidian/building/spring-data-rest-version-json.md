---
category: building
related:
  - jackson3-annotations-remain-fasterxml.md
  - ../testing/unique-constraint-save-and-flush.md
  - moc.md
status: current
updated: 2026-12-17
---

# Exposing the JPA version with a Jackson any-getter

Marking the inherited `@Version` field with `@JsonProperty` alone did not expose `version` in Spring Data REST responses; the caching REST API tests failed at `$.version`.
See the [version-id implementation guide](../../doc/backend/json-jpa-entity/version-id.adoc) for the serialization approach that preserves the JSON field and ETag behavior.
`applyExtraJson()` puts `version` on the payload before calling the overridable `extraJson` hook, which lets entities add derived or transformed fields without changing the shared serialization path.
