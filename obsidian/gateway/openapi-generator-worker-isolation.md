---
category: gateway
related:
  - openapi-generator-support-files.md
status: current
updated: 2026-12-22
---

# OpenAPI Generator worker isolation

`OpenApiGenerator` uses process isolation because classloader isolation accumulates generator classes in the Gradle daemon's Metaspace. Process isolation avoids that accumulation but starts a separate JVM for each generation task.
