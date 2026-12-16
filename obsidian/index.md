---
type: index
related:
  - architecture/moc.md
  - backend/moc.md
  - building/moc.md
  - context/moc.md
  - database/moc.md
  - domain/moc.md
  - security/moc.md
  - testing/moc.md
status: current
updated: 2026-12-16
---

# Obsidian knowledge graph — vault index

Entry point into this vault.
Each of the eight categories has its own map of contents (MOC) linking and briefly describing its notes — this page only links the eight MOCs, it does not duplicate their content.

This graph records **deviations from implementation guides and workarounds** only.
Expected behaviour lives in `openspec/`, `doc/backend`, `doc/migrate`, and `arc42` — do not restate it here.
See root `AGENTS.md` for documentation roles and truth-model precedence.

- [domain/moc.md](domain/moc.md) — domain deviations and workarounds (none currently).
- [architecture/moc.md](architecture/moc.md) — architecture deviations and workarounds (none currently); decisions and risks live in `arc42`.
- [backend/moc.md](backend/moc.md) — backend SDR/GraphQL/runtime pitfalls and third-party workarounds.
- [security/moc.md](security/moc.md) — security-adjacent pitfalls that guides do not already prescribe.
- [database/moc.md](database/moc.md) — database deviations and workarounds (none currently).
- [testing/moc.md](testing/moc.md) — test-fixture and assertion pitfalls.
- [building/moc.md](building/moc.md) — build and docs-tooling pitfalls.
- [context/moc.md](context/moc.md) — curated entry points (none currently under the deviations-only role).

New notes are added to their category's MOC in the same change that adds the note — see the `obsidian-maintainer` skill.
