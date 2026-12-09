---
name: skill-creator
description: Create a new skill under .agents/skills using the structure already established there; use for prompts like "Create a skill for ..." or "Add a skill that ...".
---

## Task preconditions

You MUST NOT generate a skill file if even one of the preconditions is not met.

### Identify target skill name

Extract the skill's purpose from the request and derive a name.
Check the name is lower-case with hyphens only, following the naming shapes below.
Check that NO skill directory `.agents/skills/{skill-name}` already exists.
Replace placeholder `{skill-name}` with the derived name.

### Detect a borrowed skill

A skill is **borrowed** when its directory contains a sibling `CREDITS.md` beside `SKILL.md`.
That file marks content taken from an author outside this project.
Do not rewrite the body; leave it as is.

## Task steps

### Create the skill directory and file

Create `.agents/skills/{skill-name}/SKILL.md`.

### Author the front matter

```yaml
---
name: {skill-name}
description: {one sentence describing what the skill does}; use for prompts like "..." or "...".
---
```

- `name` must equal the directory name exactly.
- `description` is non-empty and unquoted.

### Author "Task preconditions"

Open with the fixed line used by every sampled skill that has this section:

> You MUST NOT generate code if even one of the preconditions is not met.

Adapt the verb if the skill doesn't generate code, e.g. "You MUST NOT generate a skill file if ...".

Add one `###` subsection per extracted input: extract the value from the request, validate it, define its placeholder substitution.

### Author "Task steps"

One `###` subsection per artifact touched.

Each subsection:
- Names the concrete file via its placeholder, e.g. `Create entity class {Entity}.java`.
- Points to the implementation baseline, if one exists.
- States what to add/change as short imperative sentences, not prose paragraphs.
- Applies YAGNI explicitly for optional behavior: "Add operation `X` only when requested."

### Author an optional "Validation checklist"

Do not restate conditions already covered by Task preconditions or Task steps.
Add `- [ ]` items only for verification steps that prove the result, e.g. linting or formatting checks, or running tests when the skill changes code.
Omit that section if no verification steps are available.

### Author an "Task output"

State exactly what summary the skill must produce at the end — don't leave the report format implicit.

## Validation checklist

- [ ] Section order is: front matter → Task preconditions → Task steps → Validation checklist (optional) → Task output
- [ ] No section is left empty

## Task output

Report the path of the created or updated `SKILL.md`.
