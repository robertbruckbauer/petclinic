---
category: backend
related:
  - spring-data-rest-conventions.md
status: current
updated: 2026-12-15
---

# Controller advice error mapping

`EndpointRestControllerAdvice` (`lib/backend-data/src/main/java/esy/EndpointRestControllerAdvice.java`) is the single `@RestControllerAdvice` shared by every entity's REST controller. Specific handlers live on the advice itself (for example `ETagDoesntMatchException` → `412 Precondition Failed`, with a message telling the caller to reload); broader `RuntimeException` → status mapping is delegated to `EndpointExceptionResolver` in the same package. Controllers do not catch and translate their own exceptions. This is the concrete mechanism behind `openspec/specs/backend/backend-api-conventions/spec.md`'s "Errors use a consistent shape and error code mapping" requirement: adding a new entity does not mean re-deciding what status a stale write or a not-found lookup returns.

Implementation baseline: `doc/backend/endpoint.adoc`.
