---
type: index
related:
  - building/moc.md
  - database/moc.md
  - domain/moc.md
  - security/moc.md
  - testing/moc.md
status: current
updated: 2026-12-17
---

# Obsidian knowledge graph — vault index

Entry point into this vault.
Each category has its own map of contents (MOC) linking and briefly describing its notes — this page only links the MOCs, it does not duplicate their content.

This graph records **deviations from implementation guides and workarounds** only.
Expected behaviour lives in `openspec/`, `doc/backend`, `doc/migrate`, and `arc42` — do not restate it here.
See root `AGENTS.md` for documentation roles and truth-model precedence.

- [building/moc.md](building/moc.md) — programming pitfalls, workarounds for known errors, third-party library guidance.
- [database/moc.md](database/moc.md) — database pitfalls, schema migration guidance.
- [domain/moc.md](domain/moc.md) — exceptions in the domain model and domain entity pitfalls.
- [security/moc.md](security/moc.md) — security-adjacent pitfalls.
- [testing/moc.md](testing/moc.md) — test-pyramid guidance, testing pitfalls.

New notes are added to their category's MOC in the same change that adds the note — see the `obsidian-maintainer` skill.
