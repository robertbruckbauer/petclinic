---
name: readme-maintainer
description: Maintain README.md as the Runme command register; use for prompts like "Add a command ... to the README" or "Update the README command register ...".
---

## Task preconditions

You MUST NOT edit the README if even one of the preconditions is not met.

### Confirm the command works from tooling

Extract the command (or cell change) from the request.
Check that the tooling it invokes already exists in this repository (for example a Maven goal that the reactor supports, or a configured plugin/script).
Refuse invented commands for tooling that is not present yet (for example Spotless, Docker Compose, Kubernetes, or Helm when those are not configured).

### Require shell-neutral cell bodies

Target shells are PowerShell 7, Git Bash (Windows), and bash on Ubuntu 24.
Each runnable cell body must be one shell-neutral invocation (typically a single `mvn …` line).
Use forward slashes in Maven `-pl` module paths.

## Task steps

### Edit README.md

Edit only `README.md` at the repository root.
Add or remove plain Runme cells, e.g. a fenced `sh` block with only the command body — no fence attributes (`name`, `interactive`, `id`, or other Runme JSON/HTML attributes) and no lifecycle identity metadata.
Create a `##` section only when adding the first real command for that topic.
Remove a `##` section when its last command is removed.
Never leave an empty section.
Do not narrate obvious commands — add a short note only for non-obvious parameters.
Keep the register KISS for experienced developers.

## Task output

List the cells added, changed, and removed.
