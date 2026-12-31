---
name: story-creator
description: Grill a story idea, draft a problem-space description, and create a GitHub issue labeled story after approval; use for prompts like "Create a story for ...".
---

## Task preconditions

You MUST NOT create a GitHub issue if even one of the preconditions is not met.

You MUST NOT create a GitHub issue if the draft contains an **Unresolved** section.

### Identify story context

Extract the story idea and a short working title derived from that context.
Replace placeholder `{story}` with the working title (kebab-case for the draft file name).

## Task steps

### Determine context

A story addresses a problem in the domain's problem space.
The solution space is limited by

- `arc42/` - constraints, deccisions, solution strategies
- `openapi/` - authoritative external contracts.
- `openspec/` - normative requirements and scenarios.

A **story** describes an implementation approach.
The solution is guided through

- `.agents/skills/` - skills acting as playbooks for agents.
- `doc/` - guides acting as building blocks for the implementation.

Start a relentless interview using the `grilling` skill to sharpen the problem statement and desired outcome.
Challenge ambiguities, assumptions, contradictions, edge cases, dependencies, and scope boundaries that could affect the story.
Inspect existing skills to verify their applicability.

### Draft the issue

Write the draft in English.

Write the draft with these level 2 sections only:

#### Problem

Why is this needed, who is affected, and what domain problem must be resolved?
Include a brief summary where helpful.
Stay in the problem space. 
Do not prescribe implementation details.

#### Outcome

Provide an actionable, logically ordered list of prompts invoking existing skills from `.agents/skills/`.
Structure prompts as separate level 3 sections without numbering.
Allow each prompt to contain its own structured content.

Each prompt MUST:

- Identify exactly one existing skill.
- State the objective and expected outcome.
- Provide the relevant story-specific context and constraints.
- Be sufficiently self-contained for an implementing agent to execute the skill.

Never invent skills or assume capabilities they do not provide.

Do not duplicate instructions already defined by skills or guides.

Do not prescribe implementation details from the guides.

The prompts collectively MUST:

- Cover the complete desired outcome.
- Respect authoritative constraints, contracts, and requirements.
- Account for dependencies between skills.
- Cover all applicable implementation, testing, validation, and documentation activities.

**The outcome orchestrates the implementation. Skills and guides govern its execution.**

#### Out of scope

State explicit scope boundaries.

Write "None" if no explicit boundaries have been identified.

#### Unresolved

List unresolved requirements, ambiguities, contradictions, and activities for which no applicable skill exists.

Write "None" if no unresolved items remain.

### Confirm before creating

Show the draft.
Confirm the GitHub repository (default: current `origin`) with the user.
Obtain explicit approval before creating the issue.

### Create the issue

Use the GitHub MCP `issue_write` tool:

- Title from the working title
- Body from the approved draft
- Label `story`

## Task output

Report the issue title, number, and URL.
