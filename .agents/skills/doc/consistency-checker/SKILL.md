---
name: consistency-checker
description: Structurally and cross-artifact validate arc42, OpenSpec, Obsidian, ADRs, and risks; use for prompts like "Check documentation consistency" or "Run a consistency pass".
---

## Task preconditions

You MUST NOT edit documentation artifacts if even one of the preconditions is not met.

### Identify check scope

Extract any scoped systems (arc42, OpenSpec, Obsidian, ADRs, risks) from the request.
When none are named, run all check categories in Task steps.

## Task steps

### Check Obsidian structural rules

- Every knowledge note under `obsidian/` has frontmatter with `category`, `related`, `status`, `updated:`.
- `category` is one of the eight allowed categories; no ninth category directory exists.
- Every category has exactly one MOC at `obsidian/{category}/moc.md`, with frontmatter `category`, `type: moc`, `related`, `status`, `updated:`.
- The vault root `obsidian/index.md` exists, with frontmatter `type: index`, `related`, `status`, `updated:`, and links to all eight `moc.md` files.
- No `[[wikilink]]` syntax appears anywhere — only standard Markdown links.
- No orphan notes: every knowledge note is linked from its category's `moc.md`, and has at least one `related:` entry (frontmatter or body). No broken relative links anywhere, including in `moc.md`/`index.md`.
- A note with `status: stale` or `status: superseded` carries a one-line explanation and is not cited elsewhere as if it were current guidance; a `superseded` note keeps a link to whatever superseded it, and vice versa.

### Check OpenSpec structural rules

- Every `openspec/specs/**/spec.md` (including grouped paths such as `openspec/specs/backend/{capability}/spec.md`) uses only `### Requirement:` / `#### Scenario:` structure.
- No capability spec restates `arc42` content instead of linking to it.
- No capability spec restates `doc/backend` content instead of linking to it.
- No capability spec restates `doc/migrate` content instead of linking to it.
- No capability spec restates `doc/service` content instead of linking to it.

### Check arc42 structural rules

- All 12 standard chapter folders exist under `arc42/`, and `arc42/index.adoc` includes their fragments.
- Chapter 9's index table in `arc42/09-architecture-decisions/overview.adoc` lists every ADR actually present as `NNNN-*.adoc` beside it, and vice versa — no ADR missing from the index, no index row pointing at a missing file.
- Chapter 11's risk table in `arc42/11-risks-and-debts/risks.adoc` has no numbered risks, every row has a `Score` formatted as `{score} ({likelihood} × {impact})` with both factors in 1–3, and no risk exists as a duplicate file anywhere under `obsidian/`.
- No Obsidian note under `obsidian/` duplicates an ADR's content — a note discussing a decision links to `arc42/09-architecture-decisions/{NNNN}-{title}.adoc` rather than restating it.

### Check cross-artifact traceability

- Every OpenSpec requirement that describes a forward-looking (not-yet-implemented) target has a linked ADR + a row in chapter 11's risk table.
- Every ADR/risk links back to at least one arc42 chapter or OpenSpec capability it affects.
- Report, but do not silently resolve, any contradiction found between artifacts — report it in precedence order (code/tests, then arc42, then doc/backend or doc/migrate, then openspec, then obsidian) rather than picking a side.

## Validation checklist

- [ ] Findings are grouped by documentation system, each with a file path and a one-line reason
- [ ] No finding silently "fixes" a contradiction — it's reported for a human or the appropriate maintainer skill to resolve
- [ ] No file under `plans/` is referenced from any documentation artifact

## Task output

A findings list grouped by check category (Obsidian structure / OpenSpec structure / arc42 structure / cross-artifact traceability), each entry naming the file(s) and the specific rule violated. An empty list for a category is reported as "checked, no issues" — not omitted.
