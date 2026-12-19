---
name: spike-creator
description: Grill a spike idea, draft a description, and create a GitHub issue labeled spike after approval; use for prompts like "Create a spike for ...".
---

## Task preconditions

You MUST NOT create a GitHub issue if even one of the preconditions is not met.

You MUST NOT create a GitHub issue if the draft contains an **Unresolved** section.

### Identify spike context

A **Spike** states a **problem** and a **preferred solution** that this spike will verify.
The experiment may succeed or fail.
A failed spike is not completed and must not be merged into `main`.

Extract the spike idea and a short working title derived from that context.
Replace placeholder `{spike}` with the working title (kebab-case for the draft file name).

## Task steps

### Determine context

Always out of scope for a spike:

- execute or modify the load test as the goal of the spike (using an existing load test as an evaluation tool is allowed)
- durable changes to `arc42/`, `openspec/`, `.agents/skills/`, `doc/`, and `obsidian/` as the spike outcome itself
- merging an unfinished or failed experiment into `main`

Start a relentless interview to sharpen the design with the `grilling` skill.
Take in account the current solution space throughout the whole discussion:

- architecture — `arc42/`
- specifications — `openspec/`
- implementation guides — `doc/`

Drive the grill on these points until each is sharp enough to draft:

- **What is the problem?** Who is affected, and what fails or is blocked today?
- **Why is it new?** Why does the current architecture, specs, and guides not already provide a solution — gap, conflict, or unproven path?
- **What is the preferred solution?** The concrete approach this spike will try and verify (not a blank exploration).
- **What are other solutions to compare with?** Credible alternatives from the current solution space or adjacent practice, so the experiment can falsify or rank the preferred one.

Surface ambiguities, contradictions, edge cases, and scope boundaries that could affect the experiment.
Do not invent a preferred solution or alternatives the user did not state or approve.
Identify gaps and constraints.
Make assumptions explicit; do not invent requirements.

### Draft the issue

Write the draft in English.

Write the draft with these sections only:

#### Problem

What domain or delivery problem motivates the spike? Who is affected?

#### Outcome

The concrete approach this spike will try and verify with observable, testable conditions that mean the preferred solution is verified (or clearly falsified). Include non-functional requirements and dependencies only when known.

#### Out of scope

Explicit boundaries, if known.
Blank note "None" otherwise.

#### Unresolved

Include this section only when unresolved questions remain that require answers before the experiment. Omit the section entirely when there are none — absence means the spike is ready for the experiment.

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
