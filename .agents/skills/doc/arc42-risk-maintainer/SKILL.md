---
name: arc42-risk-maintainer
description: 'Add or update a row in the risk register of arc42 chapter 11; use for prompts like "Record a risk about ..." or "Update the mitigation for risk ...".'
---

## Task preconditions

You MUST NOT modify the risk register edit if even one of the preconditions is not met.

### Identify target risk

Extract the risk's name from the request.
Check the risk register in `arc42/11-risks-and-debts/risks.adoc`'s table for an existing row with the same or an equivalent name.
If one exists, this is an update to that row, not a new one.

## Task steps

See `arc42/AGENTS.md` on how a document is produced or updated.

### Create or update a risk

The root cause of a risk is an **issue**.
Add a risk on request or through a calling skill such as `arc42-overview-maintainer`.
Name should make the issue obvious.
Mitigation should state how to resolve the issue.
Do not invent compensating ADRs or cross-cutting concepts.
ADR `xref`s may be used when they add clarity.

The following table shows some examples:

| Issue | Severity | Score guidance | Why |
| --- | --- | --- | --- |
| Product or quality goal without confirming ADR | Very high | `9 (3 × 3)` | Strategic importance; an unbacked goal leaves architecture undirected |
| ADR without evidencing cross-cutting concept | High | `6 (2 × 3)` | Large impact; decision without a shared design idea is hard to apply consistently |
| Cross-cutting concept without implementation guides & skills | Low | `2 (1 × 2)` | Usually delayed writing, or experiments during implementation take longer than planned |

For risks outside this table, continue with a relentless interview with the `grilling` skill to clarify the issue, estimate likelihood and impact for the risk score and identify a risk mitigation.

### Update the risk register

The risk register in `arc42/11-risks-and-debts/risks.adoc` holds risks in the level 2 section `Risks` in a table with columns `Risk | Score | Mitigation`:

- **Risk** — the risk's name.
- **Score** — risk score displayed as `{score} ({likelihood} × {impact})`, e.g. `3 (1 × 3)`.
- **Mitigation** — risk mitigation.

Risks use **no numbering** — a risk is identified only by its name in the Risk column.

Keep the table ordered by **Score** descending (highest score first). After every change, sort the table.

There is no separate file per risk — everything lives in this one table.

### Remove a risk

A risk may be removed when its issue is resolved.
Do **not** remove a risk automatically.
Always grill the user with the `grilling` skill on whether they really think the risk is gone.
Remove the risk row only if the user confirms; otherwise leave it.
Do not keep a history.

## Validation checklist

- [ ] Risk name makes the issue obvious
- [ ] Mitigation states how to resolve the issue
- [ ] Row lives only in `arc42/11-risks-and-debts/risks.adoc`
- [ ] Table rows are ordered by the score in descending order
- [ ] A risk was removed only after user confirmation via grilling
- [ ] Complies with `arc42/AGENTS.md` on how a document is produced or updated

## Task output

Report the risk's name, its score, and mitigation.
When a risk was removed, report that and the confirmation.
