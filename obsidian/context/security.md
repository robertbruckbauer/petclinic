---
category: context
related:
  - backend-development.md
  - testing.md
status: current
updated: 2026-12-08
---

# Entry point: security

Minimum reading order for an agent asked anything touching authentication/authorization/CORS:

1. The risk table in `arc42/11-risks-and-debts/risks.adoc` — the authorization/JWT row tracks that no authentication or authorization is enforced by the backend today; that is a tracked risk, not an oversight.
2. `obsidian/security/cors-configuration.md` — the one piece of access-control-adjacent code that does exist today.

Roles, scopes, and JWT validation are not specified anywhere in this repository today. If asked to implement JWT/roles: stop and ask the user for the requirements rather than guessing an authorization model.
