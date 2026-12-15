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

This repository has six documentation approaches with a clear separation of concerns:

- **`arc42`** — bird's-eye architecture facts for stakeholders, and staff new to the project.
- **`doc/backend`** — implementation guides for the backend resource server.
- **`doc/project`** — development and maintenance guides.
- **`doc/service`** — API reference documentation.
- **`openspec`** — the normative, implementable behavior contract for the backend.
- **`obsidian`** — the knowledge graph maintained exclusively by AI agents — never by direct human edit.

No `doc`, `openspec`, or `obsidian` artifact references a file under `plans/` directly — a plan is a transient working document for a single change, not part of the durable documentation graph. A fact from a plan that needs to persist is written directly into the artifact instead.

This repository has a `README.md` acting as a command register for developers.
Update the command register on changes in the tooling.

## Truth model and precedence

This repository has five artifacts that can describe the same current-state fact. When two of them disagree, resolve in this order:

1. Code and tests — the ground truth.
2. `arc42` — the bird's-eye view.
3. `doc/backend` — the implementation guides for the backend resource server.
4. `openspec` — the normative contract.
5. `obsidian` — the explanatory knowledge graph written only by AI agents through its maintenance skills — never by direct human edit.

## Instructions

At the end of each successful request you MUST:
1. Run `./gradlew format`, and report the result.
2. Run `./gradlew check`, and report the result.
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
- [ ] Borrowed skill contains `CREDITS.md`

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
│   ├── backend        # Backend implementation skills
│   ├── doc            # Documentation maintenance skills
│   └── project        # Project maintenance skills
├── app                # Delivery artifacts
│   ├── backend        # Source for backend resource server
│   ├── deploy         # Source for deployments
│   └── migrate        # Source for database migration job
├── arc42              # Bird's-eye architecture view
├── buildSrc           # Source for build management
├── doc                # Documentation
│   ├── backend        # Implementation guides
│   ├── project        # Development and maintenance guides
│   └── service        # Reference documentation
├── obsidian           # Knowledge graph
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

### `openspec`

| Artifact | Pattern | Location |
|---|---|---|
| OpenSpec capability spec | `spec.md` | `openspec/specs/backend/{capability}/` |

### `obsidian`

| Artifact | Pattern | Location |
|---|---|---|
| Knowledge note | `{topic}.md` | `obsidian/{category}/` |
| Category map of contents | `moc.md` | `obsidian/{category}/` |
| Vault index | `index.md` | `obsidian/` |

### `arc42`

| Artifact | Pattern | Location |
|---|---|---|
| Assemble document | `index.adoc` | `arc42/` |
| Chapter folder | `{NN}-{title}/` | `arc42/` |
| ADR | `{NNNN}-{title}.adoc` | `arc42/09-architecture-decisions/` |
| ADR index | `overview.adoc` | `arc42/09-architecture-decisions/` |
| Risks table | `risks.adoc` | `arc42/11-risks-and-debts/` |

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
| Liquibase changeset | `{table}.xml` | `src/main/resources/liquibase/v1/` |
| Repository interface | `{Entity}Repository.java` | `src/main/java/esy/app/{package}/` |
| Repository test | `{Entity}RepositoryTest.java` | `src/test/java/esy/app/{package}/` |
| REST API controller class | `{Entity}RestController.java` | `src/main/java/esy/app/{package}/` |
| REST API controller advice | `{Entity}RestControllerAdvice.java` | `src/main/java/esy/app/{package}/` |
| REST API test | `{Entity}RestApiTest.java` | `src/test/java/esy/app/{package}/` |
| GraphQL schema | `{Entity}.gqls` | `src/main/resources/graphql/` |
| GraphQL controller class | `{Entity}GraphqlController.java` | `src/main/java/esy/app/{package}/` |
| GraphQL test | `{Entity}GraphqlTest.java` | `src/test/java/esy/app/{package}/` |

### `app/backend`

| Artifact | Pattern | Location |
|---|---|---|
| Server runner | `ServerRunner.java` | `src/main/java/esy/` |
| Server runner test | `ServerRunnerTest.java` | `src/test/java/esy/app/` |
| Server test set | `ServerTestset.java` | `src/main/java/esy/` |
