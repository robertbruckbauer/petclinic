# Agent instructions for `obsidian/`

## Role of this directory

`obsidian/` is the explanatory knowledge graph maintained exclusively by AI agents, with focus on deviations from the implementation guides and workarounds used to fix them.
Agents look up known problems to avoid, and the notes make it possible to find workarounds that can be removed after third-party library updates when those libraries were the root cause.
Knowledge is organized in categories via links, MOCs, and a central `index.md`.

Do not restate expected behaviour from `openspec/`, `doc/`, or `arc42`.

## How a document is produced or updated

Name types by simple name; do not append a source file path when the name already identifies the type.

Use `lib/` or `app/` before the module name only when it is necessary to state it as a directory. In all other cases just use the module name — it is unique in this project.
