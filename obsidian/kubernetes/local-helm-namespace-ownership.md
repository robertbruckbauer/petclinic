---
category: kubernetes
related:
  - MOC.md
status: current
updated: 2026-12-21
---

# Local Helm namespace ownership

Deleting the local namespace unconditionally after uninstalling a chart is unsafe: it may predate the deployment or still contain a sibling Helm release. Treat the namespace as shared infrastructure rather than a per-chart resource. See the [local k3s setup guide](../../doc/project/setup-k3s.adoc).
