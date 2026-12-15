---
category: backend
related:
  - spring-data-rest-conventions.md
  - graphql-batch-loading.md
status: current
updated: 2026-12-15
---

# Controller advice error mapping

REST and GraphQL share one exception→status map: `EndpointExceptionResolver`. Controllers do not catch and translate their own exceptions. Adding a new entity does not mean re-deciding what status a stale write or a not-found lookup returns.

- **REST:** `EndpointRestControllerAdvice` is the single `@RestControllerAdvice`. Specific handlers live on the advice itself (for example `ETagDoesntMatchException` → `412 Precondition Failed`, with a message telling the caller to reload); broader `RuntimeException` → status mapping is delegated to `EndpointExceptionResolver`.
- **GraphQL:** `GraphqlExceptionResolverAdapter` is the single `DataFetcherExceptionResolverAdapter`. It calls the same resolver, then maps the HTTP status to a GraphQL `ErrorType` and puts the numeric status in the error `extensions` (`status`). Wired via `GraphqlConfiguration`.

Implementation baseline (REST): `doc/backend/endpoint.adoc`.
