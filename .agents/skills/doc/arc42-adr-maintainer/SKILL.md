---
name: arc42-adr-maintainer
description: 'Create or update an architecture decision record and link it from arc42 chapter 9; use for prompts like "Record a decision about ..." or "Update ADR ...".'
---

## Task preconditions

You MUST NOT generate an ADR if even one of the preconditions is not met.

### Identify target decision

Extract the decision's short title from the request.
For a new ADR, find the next unused number in `arc42/09-architecture-decisions/` and check no existing ADR already covers the same decision (if one does, this is an update, not a new ADR).
Replace placeholder `{NNNN}-{title}` with the derived file name `arc42/09-architecture-decisions/{NNNN}-{title}.adoc`.

For a **new** ADR grill against these identification criteria — an ADR should hold for all of them:

1. **Important, expensive, large-scale, or risky** — We need an ADR for important, expensive, large-scale, or risky architectural changes.
2. **Stakeholder understanding** — Removing an ADR would change a stakeholder's understanding of the architecture.
3. **Cost of change** — Changing an existing ADR would lead to expensive or risky architectural changes.
4. **Strategic** — Removing or changing an ADR is a strategic change.

If the topic fails the criteria, stop: keep it as a solution strategy, cross-cutting concept, risk, or debt instead of an ADR.

## Structure template

Every ADR MUST follow this section order and metadata table.
Keep this template as the source of truth when creating or updating ADRs.

- level 1 section: `ADR {NNNN}: {Title}`
- Metadata table (immediately after the title):

| Field | Value |
| --- | --- |
| Status | `proposed` \| `rejected` \| `accepted` \| `superseded` |
| Created at | `YYYY-MM-DD` |
| Updated at | `YYYY-MM-DD` |
| Decided by | list of people |

- level 2 section: `Context and problem statement` — why the decision is needed and what problem must be solved
- level 2 section: `Considered options` — every serious option, including the chosen one; each option is a level 3 section with a plain title (no `Option A:` / `Option B:` prefixes); option-local trade-offs belong here
- level 2 section: `Decision` — which option was chosen and why; for `proposed`, record open questions or intended direction; for `rejected`, state the explicit decision against the ADR's suggestion
- level 3 section under Decision: `Consequences` — decision-level outcomes as flat prose or bullets; no Advantages / Constraints subheadings; do not list concepts here
- level 3 section under Decision: `Cross-cutting concepts` — one or more cross-cutting concept **titles** as plain bullets (no `xref`, no `link`, no `include`). If none exist yet, the section body is exactly `None` and a risk is recorded for the issue via `arc42-risk-maintainer` (high risk: large impact)

Peer ADR cross-references use sibling-relative xrefs, e.g. `xref:0007-gateway-anti-corruption-layer.adoc[ADR 0007]`.

### Status meanings

| Status | Meaning |
| --- | --- |
| `proposed` | Decision is under discussion; not yet accepted |
| `accepted` | Decision is in force |
| `rejected` | Explicit decision against doing what the ADR suggests |
| `superseded` | Replaced by a later ADR (link to the replacement) |

### Metadata rules

- **Status**: exactly one of the values above (lowercase).
- **Created at** / **Updated at**: ISO dates (`YYYY-MM-DD`). On create, both are today. On update, set **Updated at** to today; leave **Created at** unchanged (derive from git history when migrating older files).
- **Decided by**: list of people involved (authors / deciders). Derive from context or git history when unknown.

## Task steps

See `arc42/AGENTS.md` on how a document is produced or updated.

### Write or update the ADR body

One AsciiDoc file per decision under `arc42/09-architecture-decisions/`, following the structure template above.

### Update the ADR overview

Update the ADR's row in `arc42/09-architecture-decisions/overview.adoc`'s decision index.
Columns: `ADR | Title | Status`.
ADR column xref (from overview included in the book): `xref:09-architecture-decisions/{NNNN}-{title}.adoc[{NNNN}]`.
Title is the ADR document title (e.g. `ADR 0001: Self-Contained System`).

Full content (including Created at, Updated at, Decided by) stays in the ADR file itself, never duplicated into the overview.

### Update the documentation index

Chapter 9 in `arc42/index.adoc` includes only `09-architecture-decisions/overview.adoc`.
Do not wire individual ADRs..

### Evidence every ADR with cross-cutting concepts

Every ADR MUST have a level 3 `Cross-cutting concepts` section under `Decision`.
A cross-cutting concept describes a design idea without diving deep into implementation.
List concept **titles** as plain bullets under `Cross-cutting concepts` (no `xref`, no `link`, no `include`); several titles are allowed.
Put concept titles only under `Cross-cutting concepts`, not under `Consequences`.

If the ADR has no cross-cutting concept yet, put `None` as the only body text of `Cross-cutting concepts` and record a risk for the issue via `arc42-risk-maintainer` (high risk: large impact).

### Link general → specific from the ADR

This ADR sits on the **document linking chain** defined in `arc42/AGENTS.md`.

1. Goal → ADR (xref from product or quality goals; confirm those goals after this ADR)
2. ADR → cross-cutting concept (title bullets only)
3. Cross-cutting concept → implementation guides & skills (title bullets only on the concept)

When business requirements imply an important design idea, add a cross-cutting concept file for that idea and list its title on the ADR.
After creating or updating an ADR, ensure product and quality goals that it confirms gain a goal → ADR xref (`xref:09-architecture-decisions/{NNNN}-{title}.adoc[...]`).

### Refer the ADR from `obsidian/` notes

The ADR lives only under `arc42/09-architecture-decisions/`.
Any `obsidian/` note that discusses the same decision must link to the ADR rather than restate the decision.

### Cross-link a superseding decision

If this ADR supersedes an earlier one, set the earlier ADR's status to `superseded`, update its **Updated at**, and point to the new ADR in Decision or Consequences.

## Validation checklist

- [ ] Document starts with level 1 section `ADR {NNNN}: {Title}`, then the metadata table
- [ ] Status is one of `proposed`, `rejected`, `accepted`, `superseded`
- [ ] Metadata table has columns `Status`, `Created at`, `Updated at`, `Decided by` in that order
- [ ] Section order is: Context and problem statement → Considered options (with option level 3 sections) → Decision → Consequences → Cross-cutting concepts
- [ ] `Cross-cutting concepts` lists ≥1 concept title as a plain bullet, or is exactly `None` with a risk via `arc42-risk-maintainer`
- [ ] Concept titles appear under `Cross-cutting concepts`, not under `Consequences`; no `xref`/`link`/`include` to concepts
- [ ] Confirming product or quality goals reference this ADR when applicable
- [ ] `overview.adoc` index row matches this ADR's Title and Status
- [ ] Complies with `arc42/AGENTS.md` § How a document is produced or updated

## Task output

Report the ADR's path, its status, whether chapter 9's index was updated, which cross-cutting concept(s) evidence it (or which risk was recorded), and which `obsidian/` notes (if any) were updated to link to it instead of restating it.
