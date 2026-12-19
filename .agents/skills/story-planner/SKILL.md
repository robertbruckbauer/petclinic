---
name: story-planner
description: Plan implementation from a GitHub spike or story issue as a three-phase markdown plan within arc42, openspec, and doc; use for prompts like "Plan issue 42" or "Plan this story".
---

## Task preconditions

You MUST NOT write a plan if even one of the preconditions is not met.

### Identify the issue

Starting point is always an existing GitHub issue.
Do not start from a free-form idea, an unlabeled issue, or an implementation plan that is not backed by a persistent GitHub issue.

For a **spike* (created by `spike-creator` skill) or **story** (created by `story-creator` skill), require:

- **Problem**
- **Outcome**
- **Out of scope** (when present)
- **Unresolved** (must be absent — if present, refuse and stop)

Extract the issue number, title, URL, labels, and description body with the GitHub MCP `issue_read` tool.
Replace placeholder `{number}` with the issue number.
Replace placeholder `{title}` with the kebab-case issue slug.
Replace placeholder `{issue}` with the issue description body.

## Task steps

### Determine context

Start a relentless interview to sharpen the design with the `grilling` skill when ambiguities, contradictions, edge cases, or scope boundaries in `{issue}` could change the phase split or acceptance criteria.
Consider all technical means the solution space provides currently.
Stay aligned with `arc42/`, `openspec/`, and `doc/`; do not invent a parallel architecture.

### Write the plan file

Write `plans/{number}-{title}.md` (kebab-case `{title}`).
Open with a starting-point link to the GitHub issue and a short **Phases** summary listing Phase 1, Phase 2, and Phase 3.
State that work stops after each phase until that phase is accepted.
Derive phase content from `{issue}` — do not invent new outcome or out of scope items.

### Author Phase 1 — requirements

Add a `# Phase 1: Requirements` section.
Limit the phase to normative business requirements and scenarios under `openspec/` via `openspec-maintainer`.
List the target capability `spec.md` paths.
Summarize property, relation, API, and same-transaction event scenarios to add or change, mapped from **Outcome**.
Do not include code, Liquibase, GraphQL schema files, implementation guides, skills, or tests in Phase 1.
End with a Phase 1 close-out that runs `obsidian-maintainer` and `consistency-checker`, then stops for acceptance.

### Author Phase 2 — implementation guides

Add a `# Phase 2: Implementation guides` section.
Include this phase only when `{issue}` (or Phase 1 gaps) needs new or updated `doc/` guardrails (for example new JPA column types or embeddable field patterns).
If no guide work is needed, state that Phase 2 is a no-op and why.
Create or update implementation guides only — for example under `doc/backend/json-jpa-entity/`.
Do not add or change skills in Phase 2 unless `{issue}` explicitly requests skill updates.
Do not include business code, Liquibase, GraphQL schema, or tests in Phase 2.
End with a Phase 2 close-out that runs `obsidian-maintainer` and `consistency-checker`, then stops for acceptance.

### Author Phase 3 — implement the business case

Add a `# Phase 3: Implement the business case` section.
Require implementation to follow the accepted Phase 1 openspec and the guardrails in existing skills plus any Phase 2 guides.
List concrete artifacts to create or update (entities, converters, handlers, Liquibase, GraphQL, tests).
Name the existing skills to invoke; do not create skills here unless Phase 2 was explicitly authorized to add them and they already exist.
Carry **Out of scope** from `{issue}` into the plan when present.
For a spike, state that a failed verification must not be merged into `main`, and that a successful spike may feed a follow-up story via `story-creator`.
End with a Phase 3 close-out that runs `obsidian-maintainer` and `consistency-checker`.

### Confirm the plan

Show the plan path and the three-phase summary.
Obtain explicit approval before executing any phase.

## Task output

Report the issue title, number, and URL.
