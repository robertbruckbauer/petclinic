---
name: story-creator
description: Grill a story idea, draft a problem-space description, and create a GitHub issue labeled story after approval; use for prompts like "Create a story for ...".
---

## Task preconditions

You MUST NOT create a GitHub issue if even one of the preconditions is not met.

You MUST NOT create a GitHub issue if the draft contains an **Unresolved** section.

### Identify story context

A **Story** describes a **problem** in the problem space of the domain.
It claims that a solution will be chosen later within the current solution space defined by:

- architecture — `arc42/`
- specifications — `openspec/`
- implementation guides — `doc/`

A story must **never** describe the solution.

Extract the story idea and a short working title derived from that context.
Replace placeholder `{story}` with the working title (kebab-case for the draft file name).

## Task steps

### Determine context

Start a relentless interview to sharpen the design with the `grilling` skill, e.g. ambiguities, contradictions, edge cases, and scope boundaries that could affect the problem statement.

Refuse to encode design choices, APIs, schemas, class names, or guide/skill changes as the story body — those belong in planning and implementation.

### Draft the issue

Write the draft with these sections only:

- **Problem:** Why is this needed, who is affected, and what domain problem must be resolved? Include a brief summary where helpful. Stay in the problem space.
- **Outcome:** Requirements expressed as observable, testable conditions for the domain problem (acceptance of the problem being solved), not steps or designs for how to build it. Include non-functional requirements and dependencies only when known.
- **Out of scope:** Explicit boundaries, if known.
- **Unresolved:** Include this section only when unresolved questions remain that require answers before planning. Omit the section entirely when there are none — absence means the story is ready for `story-planner`.

When the story is the **first of a kind** for a feature that will likely need a new implementation guide (and matching skill updates), add a short plain-text note plus a checklist that planning should consider capturing that feature in guides and skills. Put the checklist after the Outcome bullets and keep it separate. Do not add a section header for it. Do not prescribe the solution in that note.

Write the draft in English.

### Confirm before creating

Show the draft.
Confirm the GitHub repository (default: current `origin`) with the user.
Obtain explicit approval before creating the issue.

### Create the issue

Create a GitHub issue with `gh issue create`:

- Title from the working title
- Body from the approved draft
- Label `story`

## Task output

Report the issue title, number, and URL.
