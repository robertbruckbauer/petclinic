---
category: gateway
related: []
status: current
updated: 2026-12-22
---

# OpenAPI Generator support files

The OpenAPI Generator `supportingFiles` global property selects filenames; setting it to `false` does not disable the Spring generator's default support files. Model-only generation can still emit Spring application and API support classes, so retain the ignore patterns in [OpenApiGenerator](../../buildSrc/src/main/java/OpenApiGenerator.java) when adding contracts.
