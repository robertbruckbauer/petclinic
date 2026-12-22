---
category: gateway
related:
  - openapi-generator-support-files.md
status: current
updated: 2026-12-22
---

# OpenAPI DTO builders are single-use

The generated DTO builders clear their instance after `build()`.
Calling a setter afterward throws, and a second `build()` returns `null`; obtain a fresh builder for each DTO.
