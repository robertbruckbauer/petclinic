---
category: building
related:
  - asciidoctor-plantuml-diagrams.md
status: current
updated: 2026-12-08
---

# AsciiDoc path attributes for GitHub Pages and IDE preview

GitHub Pages serves the `pages/` directory (`publish_dir: pages`). Rendered docs live under `/html/arc42/...` and `/html/doc/...`. Absolute filesystem xref targets (for example `C:/.../arc42/09-.../0001.html`) cannot work on that host.

## Attributes

| Attribute | IDE (`.asciidoctorconfig`) | `./gradlew pages` |
|---|---|---|
| `projectdir` | repository root (`{asciidoctorconfigdir}`) | absolute repository root (includes of `lib/...`, etc.) |
| `projectname` | `petclinic` (product identity for arc42 prose) | same hard attribute |
| `relfilesuffix` | `.adoc` (open peer AsciiDoc in preview) | default `.html` (`outfilesuffix`) |
| `relfileprefix` | empty | empty (`pages/html/` mirrors source relatives) |

Do **not** redefine `:projectdir:`, `:projectname:`, `:relfileprefix:`, or `:relfilesuffix:` in individual asciidoc files.
Do **not** use absolute path in xrefs.
In `arc42/`, refer to the project as `{projectname}`; sentence-initial wording is `The project {projectname} …`.

## Hyperlinked hops

- From the arc42 book (`index.adoc`, basedir `arc42/`): `xref:09-architecture-decisions/NNNN-....adoc[...]`.
- Between standalone ADR pages: `xref:NNNN-....adoc[...]`.
- Between sibling `doc/project/` guides: `xref:setup-java.adoc[...]`.

`arc42/index.adoc` includes only the ADR overview; numbered `NNNN-*.adoc` files are also `pages` sources so those xrefs resolve under `pages/html/arc42/09-architecture-decisions/`.

## Title-only hops (no xref / link / include)

Per `arc42/AGENTS.md` document linking chain evidence without hyperlinks:

- ADR → cross-cutting concept: bullet list of concept titles (or `None`).
- Concept → implementation guides: bullet list of guide titles (or `None`).
- Concept → implementation skills: bullet list of skill titles (or `None`).
