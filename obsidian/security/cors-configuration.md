---
category: security
related:
  - moc.md
status: current
updated: 2026-12-16
---

# CORS must keep Private Network Access and `*.github.dev` origins

`Cors` (consumed by `SecurityConfiguration`) enables Private Network Access and allows `*.github.dev` (and localhost / `*.cardsplus.info`) origins.
Dropping PNA or the github.dev pattern breaks browser calls from Codespaces / github.dev into a local or private-network backend (devcontainer-style setups).

Target design for the full CORS helper lives in `doc/backend/endpoint.adoc`.
Auth gaps are tracked in `arc42/11-risks-and-debts/risks.adoc` — do not duplicate them here.
