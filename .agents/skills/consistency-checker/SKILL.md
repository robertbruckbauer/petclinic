---
name: consistency-checker
description: Structurally and cross-artifact validate arc42, OpenSpec, Obsidian, ADRs, and risks; use for prompts like "Check documentation consistency" or "Run a consistency pass".
---

## Task preconditions

Before applying repository conventions, read [AGENTS.md](../../../AGENTS.md).
Do not edit documentation artifacts if even one precondition below is unmet.

### Identify check scope

Follow [AGENTS.md](../../../AGENTS.md) for the repository truth model and artifact roles.
Extract any documentation categories (arc42, openspec, obsidian, skills, guides) from the request.
When none are named, run all check categories in Task steps.

## Task steps

### Check structural rules for arc42/

Follow [arc42/AGENTS.md](../../../arc42/AGENTS.md).

### Check structural rules for openspec/

Follow [openspec/AGENTS.md](../../../openspec/AGENTS.md).

### Check structural rules for doc/

Follow [doc/AGENTS.md](../../../doc/AGENTS.md).

### Check structural rules for obsidian/

Follow [obsidian/AGENTS.md](../../../obsidian/AGENTS.md).

## Validation checklist

- [ ] No note under `obsidian/` restates a discussion from an ADR under `arc42/`.
- [ ] No note under `obsidian/` restates an issue that is already tracked in the risk register under `arc42/`.
- [ ] No note under `obsidian/` restates an gap that is already tracked in the debt register under `arc42/`.
- [ ] No note under `obsidian/` documents a normal behaviour from an implementation guide under `doc/`.
- [ ] No file under `plans/` is referenced from any documentation artifact.
- [ ] No hard-coded product package path (e.g. `esy.`) appears in `.agents/skills/`.
- [ ] No hard-coded product package path (e.g. `esy.`) appears in `doc/`, except inside live `include::` directives.

## Task output

A findings list grouped by documentation category, each entry naming the file(s) and the specific rule violated. An empty list for a category is reported as "checked, no issues" — not omitted.
