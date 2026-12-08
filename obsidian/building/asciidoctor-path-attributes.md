---
category: building
related:
  - asciidoctor-plantuml-diagrams.md
status: current
updated: 2026-12-08
---

# AsciiDoc path attributes: `{projectdir}` and `{relrootdir}` are both the repository root

Root `.asciidoctorconfig` and the single Gradle `pages` task set `projectdir` and `relrootdir` to the repository root. Hard Gradle attributes override soft file attributes when `./gradlew pages` runs.

Do **not** redefine `:projectdir:` or `:relrootdir:` in a document (for example `:projectdir: ..` in `arc42/index.adoc`).
A relative value is resolved against the nested include's directory, so `include::{projectdir}/lib/...` from `arc42/12-glossary/` becomes `arc42/lib/...` and fails.
IDE preview follows the document soft attribute and breaks; `./gradlew pages` can still succeed because Gradle locks absolute root attributes.

Convention:

- Link another AsciiDoc file with `xref:{relrootdir}/...` from the repository root (for example `xref:{relrootdir}/arc42/09-architecture-decisions/0001-multi-module-repository.adoc[...]` or `xref:{relrootdir}/doc/project/setup-java.adoc[...]`).
- Include any repository file with `include::{projectdir}/...` from the repository root (doc fragments, entity fact sheets under `lib/`, Java snippets, and so on).
- Do not introduce a separate `includedir` attribute.
