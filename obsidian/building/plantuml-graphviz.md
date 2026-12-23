---
category: building
related:
  - asciidoctor-plantuml-diagrams.md
  - MOC.md
status: current
updated: 2026-12-23
---

# PlantUML can report missing Graphviz without failing the pages task

The `pages` task can succeed even when a PlantUML diagram logs an error because Graphviz `dot` is unavailable.
The bundled PlantUML also provides the Smetana layout engine via `!pragma layout smetana`; both current C4 diagrams rendered with it in a standalone test using an invalid `GRAPHVIZ_DOT` path.
Verify rendered diagrams when changing layout engines.
