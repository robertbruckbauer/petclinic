# Agent instructions for `openspec/`

## Role of this directory

`openspec/` states normative requirements and scenarios as the problem to solve and technical choices for the backend (REST, GraphQL), gateway APIs, and migrate modules.
It describes the problem space and leaves the solution open — except for technical choices already decided by ADRs (for example build management such as Gradle).
A significant behavior change must not land in code before its `specs/` update.

## How a document is produced or updated

- A capability with the `-build` suffix is technology-specific by design, its whole purpose being to pin that module's current build management and tooling as a requirement.
- A capability with the `-container` suffix is technology-specific by design, its whole purpose being to pin that module's current container management and tooling as a requirement.
- A capability with the `-generator` suffix is technology-specific by design, its whole purpose being to pin that module's current code-generation tooling as a requirement.
- A capability with the `-language` suffix is technology-specific by design, its whole purpose being to pin that module's current programming language tooling as a requirement.
- A capability with the `-platform` suffix is technology-specific by design, its whole purpose being to pin that module's current technology stack as a requirement rather than abstract away from it.

All other capabilities define business requirements and scenarios, e.g. a capability with the `-api-{entity}` suffix defines endpoints for a domain entity.

Name types by simple name; do not append a source file path when the name already identifies the type.

Use `lib/` or `app/` before the module name only when it is necessary to state it as a directory. In all other cases just use the module name — it is unique in this project.
