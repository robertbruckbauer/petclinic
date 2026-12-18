---
category: building
related:
  - asciidoctor-plantuml-diagrams.md
  - MOC.md
status: current
updated: 2026-12-16
---

# AsciiDoc path attributes: IDE vs Pages mismatch

GitHub Pages serves the `pages/` directory.
Absolute filesystem xref targets (for example `C:/.../arc42/09-.../0001.html`) cannot work on that host.

| Attribute | IDE (`.asciidoctorconfig`) | `./gradlew pages` |
|---|---|---|
| `relfilesuffix` | `.adoc` (open peer AsciiDoc in preview) | default `.html` (`outfilesuffix`) |

Do **not** redefine `:projectdir:`, `:projectname:`, `:relfileprefix:`, or `:relfilesuffix:` in individual asciidoc files (see root and `arc42` AGENTS checklists).
Do **not** use absolute paths in xrefs — they break on GitHub Pages even when they work locally in an IDE preview.
