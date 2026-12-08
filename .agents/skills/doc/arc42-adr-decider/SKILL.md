---
name: arc42-adr-decider
description: 'Change the status and Decided by metadata of an architecture decision record; use for prompts like "Accept ADR ..." or "Mark ADR ... as superseded".'
---

## Task preconditions

You MUST NOT change an ADR's status if even one of the preconditions is not met.

### Identify target ADR

Extract the ADR number and/or title from the request.
Resolve it to exactly one file `arc42/09-architecture-decisions/{NNNN}-{title}.adoc`.
If the ADR cannot be identified uniquely, stop and ask which ADR to decide.

## Allowed Status values

Only these lowercase values are valid (same set as `arc42-adr-maintainer`):

| Status | Meaning |
| --- | --- |
| `proposed` | Decision is under discussion; not yet accepted |
| `accepted` | Decision is in force |
| `rejected` | Explicit decision against doing what the ADR suggests |
| `superseded` | Replaced by a later ADR (link to the replacement) |

## Task steps

See `arc42/AGENTS.md` on how a document is produced or updated.

### Grill for Status and Decided by

Use the `grilling` skill until both are settled:

1. **Status** — must be exactly one value from Allowed Status values above.
2. **Decided by** — one or more deciders. Prefer stakeholder **Name** values from `arc42/01-introduction-and-goals/stakeholder.adoc` (roles are more stable when the organisation changes). Real person names are allowed when a role is not enough.

Offer the stakeholder name list and the status table in the grill round so the user can pick without guessing spellings.
Do not invent a status or a decider; wait for answers.

When Status is `superseded`, also grill which later ADR replaces this one (required for the body update below).

### Update the ADR metadata table

In `arc42/09-architecture-decisions/{NNNN}-{title}.adoc`:

- Set **Status** to the grilled value.
- Set **Decided by** to the grilled decider list.
- Set **Updated at** to today (`YYYY-MM-DD`).
- Leave **Created at** unchanged.

When Status is `superseded`, point to the replacement ADR in sections Decision or Consequences.

### Rewrite the Decision section for the new Status

Do **not** leave Decision prose that still reflects the old Status.
After changing Status, edit the `== Decision` body so its wording matches the new Status:

- **`accepted`** — state the choice as in force (imperative or declarative). Remove tentative phrasing such as `Proposed direction:`.
- **`proposed`** — keep or restore tentative phrasing (e.g. `Proposed direction:`) when moving back from another status.
- **`rejected`** — state that the ADR’s suggested option is rejected / not chosen.
- **`superseded`** — state that a later ADR replaces this one and xref that ADR.

Leave Consequences and Cross-cutting concepts unchanged unless the new Status requires a replacement or the user asked for it.

### Update the decision index

Set the Status column for this ADR's row in `arc42/09-architecture-decisions/overview.adoc` to the same value.

## Validation checklist

- [ ] Target ADR file was uniquely identified before editing
- [ ] Status is one of `proposed`, `rejected`, `accepted`, `superseded`
- [ ] **Updated at** is today
- [ ] **Created at** unchanged
- [ ] Wording in section `Decision` matches the new status; no leftover phrasing from the previous status
- [ ] Status in `overview.adoc` table matches the Status column in ADR metadata table
- [ ] If `superseded`, the text in section `Decision` points to the replacement ADR
- [ ] Complies with `arc42/AGENTS.md` on how a document is produced or updated

## Task output

Report the ADR path, old → new Status, Decided by, whether Decision prose was rewritten, and whether `overview.adoc` was updated.
