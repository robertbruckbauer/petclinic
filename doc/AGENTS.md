# Agent instructions for `doc/`

## Role of this directory

`doc/` holds the design approach for the implementation — the target design.
It shapes code and tests and makes the solution reproducible for AI agents.

## How a document is produced or updated

### backend

Implementation guides for the backend resource server — proven patterns down to code, class, and annotation level, applied primarily through a skill.
Edited primarily by a human with AI support; source edits as examples are allowed.

### migrate

Implementation guides for the database migration job.
Edited primarily by a human with AI support; source edits as examples are allowed.

### project

Development and maintenance guides for repository tooling.
Edited primarily by a human with AI support.

### service

Technical reference of what the implementation provides — not requirements; outside the truth model (a rendering of code/tests; mismatch means regenerate).
Edited only by AI agents through maintenance skills — never by direct human edit.

`{entity}-restapi.adoc` is derived from generated Asciidoc snippets, entity/repository/controller types and annotations, and the aggregate's Liquibase changesets.

`{entity}-graphql.adoc` is derived from the GraphQL schema, entity/repository/controller types and annotations, and custom scalars/enums (not built-in scalars).
