# Agent instructions for `doc/`

## Role of this directory

`doc/` holds the design approach for the implementation — the target design.
It shapes code and tests and makes the solution reproducible for AI agents.

## How a document is produced or updated

Implementation guides are product-agnostic.
Requirements and scenarios from `openspec/` provide all information needed to resolve the full package and directory names.
Examples are illustrative patterns, so readers can adapt the pattern to their requirements and domain.

They MUST NOT hard-code product-specific names, packages, modules or other classifier.
Use relative package and directory names.
Use placeholder for domain-specific names, e.g. 

- `{Entity}` with the pascal-case name of an entity
- `{name}` with the camel-case name of a property, embedding, collection or relation
- `{table}` with the snake-case name of a table

They MAY hard-code product-specific names, packages, modules or other classifier, when

- `include` directives pull code fragments (path prefixed with `{projectdir}`)
- `listing` and `source` blocks show example code including callouts and prose related to the code.

### backend

Implementation guides for the backend resource server — proven patterns down to code, class, and annotation level, applied primarily through a skill.
Edited primarily by a human with AI support; source edits as examples are allowed.

### gateway

Implementation guides for gateway servers and their external API adapters.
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
