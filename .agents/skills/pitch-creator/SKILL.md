---
name: pitch-creator
description: 'Create a PowerPoint slide deck from PowerShell + PowerPoint COM automation using the Gofore slide master; use for prompts like "Create a pitch ..." or "Build slides for a pitch ...".'
---

## Task preconditions

You MUST NOT create or rebuild a pitch if even one of the preconditions is not met.

### Confirm the Gofore slide master is available locally

The normative slide master is described on the Gofore Wiki page [PowerPoint & Word templates](https://gofore.atlassian.net/wiki/x/t1ToNQ).
Expect a local copy of the `.potx` (typically under the user's Downloads or another path the user names).
Locate the `.potx` on disk before any COM work.
Refuse to invent a blank presentation or a non-Gofore template when the Gofore master is required.
If the file is missing, stop and ask the user to obtain the template from the Wiki page above and provide the local path.

### Obtain pitch title and planned date

Ask for a **pitch title** (short, human-readable) and a **planned date** for the presentation (calendar date of the talk or release).
Do not invent either value.
From the answers, derive:

| Placeholder | Rule | Example |
|---|---|---|
| `{PitchTitle}` | Title as given (may include spaces) | `first look` |
| `{PitchSlug}` | Lower-case kebab-case of the title (letters/digits only; spaces → `-`) | `first-look` |
| `{PitchDate}` | `yyyyMMdd` from the planned date | `20261123` |
| `{PitchDir}` | `pitch/{PitchDate}-{PitchSlug}` relative to the pitch-hosting repo root | `pitch/20261123-first-look-architecture` |
| `{DeckName}` | `{PitchSlug}.pptx` | `first-look-architecture.pptx` |
| `{TemplatePath}` | Absolute path to the local `.potx` | `C:\Users\…\Downloads\template_2026_V1.potx` |

Refuse to proceed if title or date is ambiguous.

### Confirm PowerPoint COM can run

Target host is Windows with Microsoft PowerPoint installed.
Scripts are PowerShell 5.1+ (`#Requires -Version 5.1`).
If PowerPoint holds a lock on `{DeckName}`, kill `POWERPNT` only when rebuilding, then re-run.

## Task steps

### Create the pitch directory and source files

Create `{PitchDir}/` if it does not exist.
Place all sources and the built deck in that same directory:

- `{PitchDir}/build-pptx.ps1` — COM builder (source of truth for slides)
- `{PitchDir}/build-pptx.plan.md` — durable slide spine and card copy for agents
- `{PitchDir}/{DeckName}` — output next to the sources (never a separate `out/` tree)
- Optional assets in `{PitchDir}/` (PNG diagrams, `.adoc` PlantUML sources, etc.)

Do not write the `.pptx` outside `{PitchDir}`.

### Scaffold `build-pptx.ps1`

Baseline approach: PowerShell drives PowerPoint via COM (`PowerPoint.Application`), opens `{TemplatePath}`, builds slides from custom layouts, saves `{DeckName}` beside the script (`Join-Path $PSScriptRoot '{DeckName}'`).

Use the Gofore palette and typography established in existing pitches:

| Token | Hex | Role |
|---|---|---|
| `$Dark` | `#3B3F41` | Titles, borders |
| `$Yellow` | `#FFD631` | Accents, chips, aggregate highlight |
| `$Mid` | `#71787D` | Body muted, hyperlinks |
| `$Light` | `#F5F5F5` | Cards |
| `$PaleY` | `#FFF3C4` | Secondary highlight (e.g. “missing” column) |
| `$White` | `#FFFFFF` | Diagram boxes |

Prefer layout **`Title only`** for content slides.
Share helpers rather than copy-pasting COM boilerplate: `In`, `RGB`, `Add-SlideFromLayout`, `Set-TitleText`, `Set-Notes`, `Add-Chip`, `Add-Card` / `Add-CardGrid`, `Set-HyperlinkByLabel` (use `-Last` for footer reference labels), `Add-CenteredPicture`, `Add-Appear`.
Add diagram helpers only when a slide needs them (YAGNI).

Rebuild loop:

1. Edit `build-pptx.ps1` and `build-pptx.plan.md`.
2. Stop PowerPoint if `{DeckName}` is locked.
3. Run `powershell -NoProfile -ExecutionPolicy Bypass -File "{PitchDir}/build-pptx.ps1"`.
4. Confirm slide count and output path in the script log.

### Maintain `build-pptx.plan.md`

Keep a full slide spine table (`#`, title, chip, layout) and short §§ for slides whose card bodies matter.
Update the spine on every structural change (add/remove/reorder/rename).
No documentation outside `{PitchDir}` should deep-link into a transient Cursor plan under `plans/` — durable facts go into `build-pptx.plan.md`.

### Author slide content conventions

- Slides are **self-contained**: no “see next slide” / cross-slide references in column copy (reorder-safe).
- Prefer concise card titles; put detail in the body.
- Hyperlinks: Mid color + underline via `Set-HyperlinkByLabel`; put explicit footer labels when the same string appears earlier in the body (link the last occurrence).
- Evidence / screenshot slides: title + centered picture only (no chip unless requested).
- Prefer editable code blocks over screenshots for code fragments; keep lean PNG or SVG only when a diagram cannot be text. Use shared helpers such as `Add-CodeFragment` / `Add-CodeBlock` (Consolas, editable in PowerPoint) for trees, SQL, and other copy-pasteable fragments.
- **Slide face language: English.** Titles, cards, quotes, bullets, and any other on-slide body copy stay English.
- **Speaker notes language: German.** Translate notes into German so a native German speaker can present from them. Do not put German on the slide face unless the user explicitly asks. Keep technical terms (API names, product names, pattern names) as used on the face when needed.
- **Notes add, never repeat.** Do not rephrase the slide body in notes. Notes only carry extra speaker-only information (timing, honesty gaps, audience prompts, ADR ids, demo cues). If there is nothing extra, leave notes empty.
- **Exception — compact face / full notes:** when the user asks for a scannable face plus the full briefing in notes, put the complete German source in notes and keep the face tight.
- **Prefer full words over abbreviations** on the slide face and in notes (e.g. write “documentation”, not “docs”). Keep established technical acronyms that the audience already knows (API, REST, ADR, …).
- Speaker notes carry speaker-only detail; do not put personal names on slides unless requested.

A pitch may sketch the **target architecture** even when the linked prototype (or arc42 draft) does not fully implement it yet.
Be **tolerant** of that gap: do not water down slide titles, cards, or diagrams into “scaffold only” / “not wired yet” wording just because the playground is incomplete.

**On the slide face:** describe the intended solution as the audience should understand it (modules, patterns, delivery model, scaling story).
**In speaker notes only:** note prototype or documentation deviations the speaker must stay honest about (e.g. empty `app/gateway`, Liquibase still in the backend, OpenTelemetry not wired).

Cite and build on ADRs whose status is **`accepted`** or **`proposed`**.
Treat `proposed` as part of the look into the future — valid pitch material, not a defect.
On the slide face, present the decision content; put the ADR id/status in speaker notes when useful for the speaker.
Do **not** cite ADRs that are `rejected` or `superseded` unless the user explicitly asks to contrast them.

When the slide’s **purpose** is explicitly status or evidence (e.g. “What the prototype already proves”), be strict with facts from the implementattion and refer only ADR with status **`accepted`**.

### Grill content before large copy changes

For non-trivial wording (new sections, scaling claims, normative lists), grill the user in short rounds before rewriting many cards.
Lock titles and bodies in a plan, then implement.

## Validation checklist

- [ ] Local `.potx` from the Gofore Wiki [PowerPoint & Word templates](https://gofore.atlassian.net/wiki/x/t1ToNQ) was used (`{TemplatePath}` exists)
- [ ] `{PitchTitle}` and planned date were obtained from the user; `{PitchDir}` matches `pitch/{yyyyMMdd}-{slug}`
- [ ] `{DeckName}` equals `{PitchSlug}.pptx` and lives in `{PitchDir}` next to `build-pptx.ps1`
- [ ] `build-pptx.plan.md` spine matches the built deck
- [ ] Rebuild succeeds without leaving a locked primary file unresolved

## Task output

Report `{PitchDir}`, `{DeckName}`, `{TemplatePath}`, slide count, and a one-line summary of what was added or changed.
List changed files under `{PitchDir}`.
