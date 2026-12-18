---
type: index
related:
  - domain/moc.md
  - architecture/moc.md
  - backend/moc.md
  - database/moc.md
  - gateway/moc.md
  - security/moc.md
  - testing/moc.md
  - building/moc.md
  - kubernetes/moc.md
status: current
updated: 2026-12-18
---

# Obsidian knowledge graph — vault index

Entry point into this vault.
Each category has its own map of contents (MOC) linking and briefly describing its notes — this page only links the category MOCs, it does not duplicate their content.

This graph records **deviations from implementation guides and workarounds** only.
Expected behaviour lives in `openspec/`, `doc/backend`, `doc/migrate`, and `arc42` — do not restate it here.
See root `AGENTS.md` for documentation roles and truth-model precedence.

- [domain/moc.md](domain/moc.md) — core entities and their relationships.
- [architecture/moc.md](architecture/moc.md) — cross-cutting structural patterns and conventions.
- [backend/moc.md](backend/moc.md) — backend related implementation patterns and conventions.
- [database/moc.md](database/moc.md) — database related implementation patterns and conventions.
- [gateway/moc.md](gateway/moc.md) — gateway related implementation patterns and conventions.
- [security/moc.md](security/moc.md) — security and data protection patterns and conventions.
- [testing/moc.md](testing/moc.md) — definition of a test pyramide and test tooling patterns and conventions.
- [building/moc.md](building/moc.md) — definition of a CI/CD pipeline and build tooling patterns and conventions.
- [kubernetes/moc.md](kubernetes/moc.md) — cluster packaging, Helm, Ingress, and deploy conventions under `k8s/`.

New notes are added to their category's MOC in the same change that adds the note — see the `obsidian-maintainer` skill.
