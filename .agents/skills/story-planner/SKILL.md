---
name: story-planner
description: Plan implementation from a GitHub spike or story issue as a three-phase markdown plan within arc42, openspec, and doc; use for prompts like "Plan issue 42" or "Plan this story".
---

## Task preconditions

You MUST NOT write a plan if even one of the preconditions is not met.

### Identify the issue

Starting point is always an existing GitHub issue.
Do not start from a free-form idea, an unlabeled issue, or an implementation plan that is not backed by a persistent GitHub issue.

Extract the issue number, title, URL, labels, and description body with the GitHub MCP `issue_read` tool.
Replace placeholder `{number}` with the issue number.
Replace placeholder `{title}` with the kebab-case issue slug.
Replace placeholder `{issue}` with the issue description body.

### Identify readiness

For a **spike* (created by `spike-creator` skill) or **story** (created by `story-creator` skill), require:

- **Problem**
- **Outcome**
- **Out of scope**
- **Unresolved** with "None" or similar placeholder indicating no unresolved questions.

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
Summarize property, relation, API, and same-transaction event scenarios to add or change, mapped from **Outcome**.
Do not include code, Liquibase files, GraphQL schema files, skills, guides, or tests in Phase 1.
End with a Phase 1 close-out that runs `obsidian-maintainer` and `consistency-checker`, then stops for acceptance.

### Author Phase 2 — skills and guides

Add a `# Phase 2: skills and guides` section.
Include this phase only when `{issue}` explicitly requests skill or guide updates.
If no work is needed, state that Phase 2 is a no-op and why.
Do not include code, Liquibase files, GraphQL schema files, or tests in Phase 2.
End with a Phase 2 close-out that runs `obsidian-maintainer` and `consistency-checker`, then stops for acceptance.

### Author Phase 3 — implement the business case

Add a `# Phase 3: Implement the business case` section.
Execute the plan.
End with a Phase 3 close-out that runs `obsidian-maintainer` and `consistency-checker`.

### Confirm the plan

Show the plan path and the three-phase summary.
Obtain explicit approval before executing any phase.

## Task output

Report the issue title, number, and URL.
