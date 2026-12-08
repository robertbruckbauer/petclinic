---
name: arc42-debt-maintainer
description: 'Add or update a row in the debt register of arc42 chapter 11; use for prompts like "Record a debt about ...".'
---

## Task preconditions

You MUST NOT modify the debt register edit if even one of the preconditions is not met.

### Identify target debt

Extract the debt's name from the request.
Check the debt register in `arc42/11-risks-and-debts/debts.adoc`'s table for an existing row with the same or an equivalent name.
If one exists, this is an update to that row, not a new one.

## Task steps

See `arc42/AGENTS.md` on how a document is produced or updated.

### Create or update a debt

The root cause of a debt is a **gap**.
Add a debt on request or through a calling skill such as `arc42-overview-maintainer`.
Name should make the gap obvious.
Description should state what is owed and the intended fix direction.
Do not invent compensating ADRs or cross-cutting concepts.
ADR `xref`s may be used when they add clarity.

The following table shows some examples:

| Gap | Description |
| --- | --- |
| `Strategy "<title>" inconsistent with document linking chain` | what clashes (strategy claim vs goal or ADR), and whether to adjust the strategy or the goal or ADR |

For debts outside this table, continue with a relentless interview with the `grilling` skill to clarify the gap.

### Update the debt register

The debt register in `arc42/11-risks-and-debts/debts.adoc` holds debts in the level 2 section `Debts` in a table with columns `Debt | Description`:

- **Debt** — the debt's name.
- **Description** — debt description.

Debts use **no numbering** — a debt is identified only by its name in the Debt column.

There is no separate file per debt — everything lives in this one table.

### Remove a debt

A debt may be removed when the gap is closed.
Do **not** remove a debt automatically.
Always grill the user with the `grilling` skill on whether they really think the debt is gone.
Remove the debt row only if the user confirms; otherwise leave it.
Do not keep a history.

## Validation checklist

- [ ] Debt name makes the gap obvious
- [ ] Description states what is owed and the intended fix direction
- [ ] Row lives only in `arc42/11-risks-and-debts/debts.adoc`
- [ ] A debt was removed only after user confirmation via grilling
- [ ] Complies with `arc42/AGENTS.md` on how a document is produced or updated

## Task output

Report the debt's name, and description.
When a debt was removed, report that and the confirmation.
