---
category: gateway
type: moc
related:
  - ../index.md
status: current
updated: 2026-12-22
---

# Gateway — map of contents

- Gateway related implementation patterns and conventions.

- [OpenAPI Generator support files](openapi-generator-support-files.md) — filter default Spring support outputs from generated sources.
- [OpenAPI Generator worker isolation](openapi-generator-worker-isolation.md) — avoid Gradle daemon Metaspace accumulation at the cost of per-task JVM startup.
- [OpenAPI DTO builders are single-use](openapi-builder-single-use.md) — create a fresh builder for each DTO.
- [RestClient construction](restclient-construction.md) — provide the builder bean missing from the gateway's web starter.
