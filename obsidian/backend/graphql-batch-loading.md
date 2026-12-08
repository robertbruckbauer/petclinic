---
category: backend
related:
  - ../../arc42/09-architecture-decisions/0010-domain-model-api-triad.adoc
  - ../architecture/patterns/cqrs-style-rest-graphql-split.md
status: current
updated: 2026-12-08
---

# GraphQL batch loading for relations

Every GraphQL controller (e.g. `OwnerGraphqlController`, `PetGraphqlController`) declares its top-level queries with `@QueryMapping` and its relation fields with `@BatchMapping`, not `@SchemaMapping` resolved one-by-one. `@BatchMapping` lets Spring GraphQL collect all the parent ids from one query response and resolve the relation (e.g. every owner's `allPet`) in a single batched call, avoiding an N+1 query pattern when a client asks for a collection plus a nested relation.

This is the concrete mechanism behind `openspec/specs/backend/backend-api-conventions/spec.md`'s "Relations are resolved with batch loading" requirement. Implementation baseline: `doc/backend/json-jpa-graphql-controller.adoc`.
