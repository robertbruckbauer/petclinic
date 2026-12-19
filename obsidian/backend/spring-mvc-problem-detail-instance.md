---
category: backend
related:
  - MOC.md
status: current
updated: 2026-12-19
---

# Spring MVC problem detail instance

Spring MVC 7.1 no longer populates `ProblemDetail.instance` automatically from the request URI.
`EndpointRestControllerAdvice` fills a missing instance from the servlet request while preserving an explicitly set instance.
