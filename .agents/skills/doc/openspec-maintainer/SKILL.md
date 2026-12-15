---
name: openspec-maintainer
description: Maintain openspec directory as the normative behavior contract by editing capability specs directly; use for prompts like "Add a requirement for ..." or "Update the capability for ...".
---

## Task preconditions

You MUST NOT generate a spec change if even one of the preconditions is not met.

### Identify target capability

Decide whether the request targets a **technical** capability or a **business** capability per `openspec/AGENTS.md`.

#### Technical

Extract the capability name from the request.
Replace placeholder `{capability}` with the given name.
Check that `openspec/specs/{module}/{capability}/spec.md` exists, or that a new technical capability is explicitly being requested.

#### Business

Extract the entity name from the request.
Replace placeholder `{capability}` with snake case of the given name, e.g. `CatalogSubset` → `catalog-subset`.

## Task steps

### Edit the capability spec directly

Add, change, or remove `### Requirement:` or `#### Scenario:` entries directly in `openspec/specs/{module}/{capability}/spec.md` — a wording fix and a behavior change are both made this way, in place, with no separate draft step.
Apply only the category section below that matches `{capability}`.

### Edit a build capability

A capability with the `-build` suffix is technology-specific by design; its whole purpose is to pin that module's current build management and tooling as a requirement.
Keep requirements and scenarios focused on the build system already in use.
Do not add business-domain requirements or scenarios.

### Edit a container capability

A capability with the `-container` suffix is technology-specific by design; its whole purpose is to pin that module's current container management and tooling as a requirement.
Keep requirements and scenarios focused on container packaging and runtime already in use.
Do not add business-domain requirements or scenarios.

### Edit a generator capability

A capability with the `-generator` suffix is technology-specific by design; its whole purpose is to pin that module's current code-generation tooling as a requirement.
Keep requirements and scenarios focused on the code-generation tooling already in use.
Do not add business-domain requirements or scenarios.

### Edit a language capability

A capability with the `-language` suffix is technology-specific by design; its whole purpose is to pin that module's current programming language tooling as a requirement.
Keep requirements and scenarios focused on the language toolchain already in use.
Do not add business-domain requirements or scenarios.

### Edit a platform capability

A capability with the `-platform` suffix is technology-specific by design; its whole purpose is to pin that module's current technology stack as a requirement.
Keep requirements and scenarios focused on declared platform dependencies and stack constraints.
Do not add business-domain requirements or scenarios.

### Edit a business capability

All other capabilities define business requirements and scenarios, e.g. a capability with the `-api-{entity}` suffix defines endpoints for a domain entity.

In an entity capability each domain property gets exactly one property-definition `#### Scenario:` under the entity requirement.
Do not split type assignment or constraints into separate scenarios for the same property.

When a change registers a domain event that updates sibling state in the same transaction, add scenarios only for the properties, relations, and lifecycle transitions that actually emit that event.

Identify the emitters across the involved entities, then write one scenario per emitting change.
Name the scenario after the change and the sibling effect, for example:

- changing `cancelled` propagates to product permissions in the same transaction
- changing `price` recalculates `Sale.priceTotal` in the same transaction
- attaching an invoice on a sale cancels product permissions without cancelling the sale
- creating a product recalculates `Sale.priceTotal` in the same transaction
- deleting a product recalculates `Sale.priceTotal` in the same transaction

Keep the property-definition scenario and the change-effect scenario separate.
Add at most one handler-effect scenario that describes what the event does when published, distinct from the per-emitter scenarios.

Do not add scenarios for properties or transitions that do not emit events.

## Task output

Report which capability was changed, its category (technical or business), and a one-line summary of the change.
