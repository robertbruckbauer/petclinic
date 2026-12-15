---
category: backend
related:
  - spring-data-rest-conventions.md
  - controller-advice-error-mapping.md
status: current
updated: 2026-12-15
---

# Entity lifecycle logging

The REST event handlers for Owner, Pet, Vet, and Visit extend `JsonJpaRestControllerBase`, which logs their repository lifecycle events.
Enum and Ping use separate controllers and do not have handlers extending that base class.
Do not assume the shared lifecycle logging applies to every entity.

Implementation baseline: `doc/backend/json-jpa-rest-controller.adoc`.
