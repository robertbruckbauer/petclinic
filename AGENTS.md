# Agent Instructions

## Development

The best code is the code never written.
Ask the following questions:
- **Does this need to exist at all?**
Skip it (YAGNI principle).
- **Already in this codebase?**
Reuse it.
- **Native platform feature covers it?**
Use it.
- **Already-installed dependency solves it?**
Use it.

## Documentation

This repository has distinct documentation approaches with a clear separation of concerns:

- **`arc42/`** — bird's-eye architecture facts for stakeholders, and staff new to the project.
- **`doc/backend/`** — target design implementation guides for the backend resource server; shapes code and tests.
- **`doc/gateway/`** — target design implementation guides for the gateway server; shapes code and tests.
- **`doc/migrate/`** — target design implementation guides for the database migration job; shapes code and tests.
- **`doc/project/`** — development and maintenance guides.
- **`doc/service/`** — API reference documentation.
- **`openapi/`** — authoritative contracts for externally exposed gateway APIs.
- **`openspec/`** — normative requirements and scenarios as the problem space; solution open except where ADRs already decided (for example Gradle).
- **`obsidian/`** — explanatory knowledge graph with focus on deviations from guides and workarounds maintained only by AI agents through its maintenance skills — never by direct human edit.

No `doc/`, `openspec/`, or `obsidian/` artifact references a file under `plans/` directly — a plan is a transient working document for a single change, not part of the durable documentation graph. A fact from a plan that needs to persist is written directly into the artifact instead.

This repository has a `README.md` acting as a command register for developers.
Update the command register on changes in the tooling.

## Truth model and precedence

This repository has distinct artifacts that can describe the same current-state fact. When two of them disagree, resolve in this order:

1. Code and tests — the ground truth.
2. `arc42/` — the bird's-eye view.
3. `doc/` — the target design that shapes code and tests.
4. `openapi/` — authoritative external contracts.
5. `openspec/` — the normative requirements and scenarios.
6. `obsidian/` — explanatory knowledge graph.

## Instructions

At the end of each successful request you MUST:

1. Format all files touched by any skill invoked.
2. Run the tests created or updated by any skill invoked and confirm they pass.
3. Invoke the `obsidian-maintainer` skill and update the knowledge graph.
4. Invoke the `consistency-checker` skill and report the result.

At the end of each request you MUST:
- Show a list of applied skills.
- Show a list of changed files.

## Checklists

For skill files (.agents/skills/**/SKILL.md):
- [ ] Has markdown front matter
- [ ] Has an empty line before and after a section heading
- [ ] Has non-empty unquoted `description` field
- [ ] Has `name` field matching the skill directory name
- [ ] Skill directory name is lower case with hyphens
- [ ] Borrowed skills contain a `CREDITS.md`

For asciidoc files (*.adoc)
- [ ] Has an empty line before and after a section heading
- [ ] Has a newline after each sentence in a paragraph.
- [ ] No line breaks within a sentence in a paragraph.
- [ ] Use `xref` directives when linking another asciidoc file.
- [ ] Use document-relative path in `xref` directives; do not redefine `:relfileprefix:` or `:relfilesuffix:` in the file.
- [ ] Use base path variable `{projectdir}` for `include` directives; do not redefine it in the file.

For Java files (*.java)
- [ ] Local variables use `final` and `var`.
- [ ] Method parameters use `final`.
- [ ] Local variables with a collection type use the `all` prefix followed by the domain term in the singular.
- [ ] Class properties with a collection type use the `all` prefix followed by the domain term in the singular.
- [ ] Packages are `@NullMarked`; annotate `@Nullable` when null is allowed.

For GraphQL schema files (*.gqls):
- [ ] Follow examples from the implementation guides if available.
- [ ] Keep style consistent with existing code.
- [ ] File name matches the entity class name.

For Liquibase script files (*.xml):
- [ ] Follow examples from the implementation guides if available.
- [ ] Keep style consistent with existing code.
- [ ] File name matches the table name.

## Repository Structure

```
.
├── .agents/skills
│   ├── doc            # Documentation maintenance skills
│   ├── backend        # Backend implementation skills
│   ├── migrate        # Migrate implementation skills
│   └── project        # Project maintenance skills
├── app                # Delivery artifacts
│   ├── backend        # Source for backend resource server
│   ├── migrate        # Source for database migration job
│   └── gateway        # Source for gateway server
├── arc42              # Bird's-eye architecture view
├── buildSrc           # Source for build management
├── doc                # Documentation
│   ├── backend        # Implementation guides
│   ├── gateway        # Gateway implementation guides
│   ├── migrate        # Implementation guides
│   ├── project        # Development and maintenance guides
│   └── service        # Reference documentation
├── k8s                # Helm charts and local k3s scripts
├── obsidian           # Knowledge graph
├── openapi            # Authoritative contracts
├── openspec           # Normative specifications
├── lib                # Shared libraries
│   ├── backend-api    # Source for backend api types
│   └── backend-data   # Source for backend operations
├── pages              # Source for GitHub pages
├── plans              # Implementation plans (not durable)
├── AGENTS.md          # Instructions for agents
├── gradle.properties  # Configuration for gradle
├── HUMANS.md          # Instructions for humans
├── README.md          # Command register
├── settings.gradle    # Configuration for gradle
└── VERSION            # Version of this application
```

## Artifact locations

### `openapi`

| Artifact | Pattern | Location |
|---|---|---|
| OpenAPI contract | `{contract}.yaml` | `openapi/` |

### `openspec`

| Artifact | Pattern | Location |
|---|---|---|
| OpenSpec capability spec | `spec.md` | `openspec/specs/{module}/{capability}/` |

### `obsidian`

| Artifact | Pattern | Location |
|---|---|---|
| Knowledge note | `{topic}.md` | `obsidian/{category}/` |
| Category map of contents | `MOC.md` | `obsidian/{category}/` |
| Vault index | `index.md` | `obsidian/` |

### `arc42`

| Artifact | Pattern | Location |
|---|---|---|
| Assemble document | `index.adoc` | `arc42/` |
| Chapter folder | `{NN}-{title}/` | `arc42/` |
| ADR | `{NNNN}-{title}.adoc` | `arc42/09-architecture-decisions/` |
| ADR index | `overview.adoc` | `arc42/09-architecture-decisions/` |
| Risks table | `risks.adoc` | `arc42/11-risks-and-debts/` |
| Debts table | `debts.adoc` | `arc42/11-risks-and-debts/` |

### `doc`

| Artifact | Pattern | Location |
|---|---|---|
| REST API documentation | `{entity}-restapi.adoc` | `service/` |
| REST API documentation template | `service/template/spring-restapi.adoc` |
| GraphQL API documentation | `{entity}-graphql.adoc` | `service/` |
| GraphQL API documentation template | `service/template/spring-graphql.adoc` |
| Database specification | `backend/database.adoc` |
| Endpoint specification | `backend/endpoint.adoc` |

### `lib/backend-api`

| Artifact | Pattern | Location |
|---|---|---|
| Entity fact sheet | `{Entity}.adoc` | `src/main/java/esy/api/{package}/` |
| Entity class | `{Entity}.java` | `src/main/java/esy/api/{package}/` |
| Entity test | `{Entity}Test.java` | `src/test/java/esy/api/{package}/` |

### `lib/backend-data`

| Artifact | Pattern | Location |
|---|---|---|
| Liquibase changeset | `{table}.xml` | `src/main/resources/liquibase/v2/` |
| Repository interface | `{Entity}Repository.java` | `src/main/java/esy/backend/{package}/` |
| Repository test | `{Entity}RepositoryTest.java` | `src/test/java/esy/backend/{package}/` |
| REST API controller class | `{Entity}RestController.java` | `src/main/java/esy/backend/{package}/` |
| REST API test | `{Entity}RestApiTest.java` | `src/test/java/esy/backend/{package}/` |
| GraphQL schema | `{Entity}.gqls` | `src/main/resources/graphql/` |
| GraphQL controller class | `{Entity}GraphqlController.java` | `src/main/java/esy/backend/{package}/` |
| GraphQL test | `{Entity}GraphqlTest.java` | `src/test/java/esy/backend/{package}/` |

### `app/backend`

| Artifact | Pattern | Location |
|---|---|---|
| Runner | `BackendRunner.java` | `src/main/java/esy/backend/` |
| Runner test | `BackendRunnerTest.java` | `src/test/java/esy/backend/` |
| Runner test set | `BackendTestset.java` | `src/main/java/esy/backend/` |

### `app/migrate`

| Artifact | Pattern | Location |
|---|---|---|
| Runner | `MigrateRunner.java` | `src/main/java/esy/migrate/` |
| Runner test | `MigrateRunnerTest.java` | `src/test/java/esy/migrate/` |

### `app/gateway`

| Artifact | Pattern | Location |
|---|---|---|
| Runner | `GatewayRunner.java` | `src/main/java/esy/gateway/` |
| Runner test | `GatewayRunnerTest.java` | `src/test/java/esy/gateway/` |
