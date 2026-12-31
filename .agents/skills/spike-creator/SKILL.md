---
name: spike-creator
description: Grill a constraint, decision or assumption, draft a description, and create a GitHub issue labeled spike after approval; use for prompts like "Create a spike for ...".
---

## Task preconditions

You MUST NOT create a GitHub issue if even one of the preconditions is not met.

You MUST NOT create a GitHub issue if the draft contains an **Unresolved** section.

### Identify spike context

Extract the spike idea and a short working title derived from that context.
Replace placeholder `{spike}` with the working title (kebab-case for the draft file name).

## Task steps
### Determine context

A **spike** addresses uncertainty in the solution space by experimentally verifying or falsifying an implementation hypothesis.

The solution space is constrained by:

- `arc42/` — architectural constraints, decisions, and solution strategies.
- `openapi/` — authoritative external contracts.
- `openspec/` — normative requirements and scenarios.

The experiment is guided by:

- `.agents/skills/` — skills acting as playbooks for agents.
- `doc/` — guides acting as building blocks for the experimental implementation.

A **spike** outlines an experimental approach without prescribing implementation details.
It's purpose is to reduce architectural uncertainty through reproducible evidence.

Start a relentless interview using the `grilling` skill to sharpen the problem statement, architectural hypothesis, and desired experimental outcome.
Surface ambiguities, assumptions, contradictions, edge cases, dependencies, and scope boundaries that could affect the experiment.
Challenge the following:

- What problem or architectural uncertainty motivates the spike?
- Which architectural constraint or decision must be verified?
- Why is the existing architectural evidence insufficient?
- What is the preferred solution to be experimentally verified?
- Which credible alternatives should be considered for comparison, where applicable?
- Under which conditions is the architectural hypothesis verified?
- Under which conditions is the architectural hypothesis falsified?
- Which measurements, observations, or tests provide sufficient evidence?
- Which conditions would render the experiment inconclusive?

Do not invent architectural constraints, decisions, preferred solutions, alternatives, or requirements.

### Draft the issue

Write the draft in English.

Write the draft with these level 2 sections only:

#### Problem

Define the experimental scope, relevant dependencies, evaluation methods, and expected evidence.
Include credible alternatives and comparison criteria where applicable.

#### Outcome

The experiment MUST identify the building blocks required for a subsequent implementation.
Structure building blocks as separate level 3 sections without numbering.
Allow each building block to contain its own structured content.

Where applicable, identify:

- **Base artefacts** — required abstractions and reusable behavior.
- **Extension points** — well-defined isolation for business logic.
- **Test artefacts** — required test strategies, reusable test infrastructure, and verification mechanisms.
- **Configuration** — required configuration mechanisms, defaults, and environmental constraints.
- **Components** — required reusable components, their responsibilities, boundaries, and interactions.
- **Dependencies** — required reusable dependencies.
- **Implementation skills** — required skills acting as playbooks.
- **Implementation guides** — existing guides acting as guardrails.

For each identified building block, distinguish between:

- Existing and reusable.
- Existing but requiring adaptation.
- Missing and requiring creation.

The experiment MUST result in one of the following conclusions:

- **Verified** — the evidence supports the architectural hypothesis under the defined conditions.
- **Falsified** — the evidence contradicts the architectural hypothesis under the defined conditions.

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
- Label `spike`

## Task output

Report the issue title, number, and URL.
