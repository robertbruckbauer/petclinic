---
name: openspec-maintainer
description: 'Maintain openspec/ as the normative behavior contract by editing capability specs directly; use for prompts like "Add a requirement for ..." or "Update the OpenSpec capability for ...".'
---

## Task preconditions

You MUST NOT generate a spec change if even one of the preconditions is not met.

### Identify target capability

Extract the capability name from the request (e.g. `backend-api-conventions`, `backend-api-owner`).
Check that `openspec/specs/backend/{capability}/spec.md` exists, or that a new capability is explicitly being requested.
Replace placeholder `{capability}` with the given name.

For Owner/Pet/Vet/Visit/Enum, REST and GraphQL requirements live in `backend-api-<entity>` (e.g. `backend-api-owner` for the owner entity).

### Structure REST endpoint requirements by entity and operation

A capability's `## REST Requirements` gets one `### Requirement:` per HTTP operation, titled with its verb and path (e.g. "`GET /api/owner` lists owners", "`POST /api/owner` creates an owner", "`PATCH /api/owner/{id}` partially updates an owner") — never one blanket "Full CRUD at ..." requirement bundling every verb. Cover every operation the entity actually exposes (collection `GET`, item `GET`, item-selection `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, and any relation sub-resource `GET`), regardless of whether a shipped client currently calls it.

Source from that entity's `*-restapi.adoc` under `doc/service/` as the starting point, and its controller/repository under `lib/backend-data` as the final reference where the two disagree — RESTDocs can lag behind the code (an operation that was added, removed, or changed status codes without a doc update).

### Structure GraphQL operation requirements by entity and operation

A capability's `## GraphQL Requirements` gets one `### Requirement:` per named query operation (e.g. "`allOwner` query", "`ownerById` query", "`ownerByName` query"), not one requirement bundling every query for that entity.

Source from that entity's `*-graphql.adoc` under `doc/service/` as the starting point, and its GraphQL controller and schema (`.gqls`) under `lib/backend-data` as the final reference where the two disagree — RESTDocs can lag behind the code (a documented query that no longer exists, or a real one that was never documented).

### Check precedence before editing

Precedence when artifacts disagree about a current-state fact: code and tests, then `arc42`, then `doc/backend`, then `openspec`, then `obsidian`. If the request would make `openspec` contradict `arc42` or `doc/backend` about current-state fact, stop and reconcile toward those first — do not let this skill silently override them.

## Task steps

### Edit the capability spec directly

Add, change, or remove `### Requirement:`/`#### Scenario:` entries directly in `openspec/specs/backend/{capability}/spec.md` — a wording fix and a behavior change are both made this way, in place, with no separate draft/staging step. Keep the `### Requirement:` / `#### Scenario:` format already used in every capability spec.

### Keep the capability technology-independent

Do not add technology stack details to a requirement. Add operation-specific scenarios only when requested; do not speculatively cover every edge case a capability could have.

### Flag an untracked forward-looking gap

If the requested requirement describes a target ahead of what's implemented, only accept it when the request also points to (or creates) an ADR under `arc42/09-architecture-decisions/` + a row in `arc42/11-risks-and-debts/risks.adoc`'s risk table tracking the gap — otherwise stop and ask for one.

## Validation checklist

- [ ] The capability spec still uses only `### Requirement:` / `#### Scenario:` (Given/When/Then) structure
- [ ] No Spring implementation detail was added to a requirement
- [ ] `## REST Requirements` has one requirement per HTTP operation (titled by verb + path), not a blanket "Full CRUD" bundle
- [ ] `## GraphQL Requirements` has one requirement per named query, not a bundle covering every query for that entity
- [ ] Any forward-looking (not-yet-implemented) requirement has a tracked ADR + a row in chapter 11's risk table
- [ ] No file under `plans/` is referenced from the spec

## Task output

Report which capability was changed and a one-line summary of the change, plus the ADR path / risk table row name if the change was forward-looking.
