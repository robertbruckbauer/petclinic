---
category: security
related:
  - ../../arc42/11-risks-and-debts/risks.adoc
status: current
updated: 2026-12-15
---

# CORS configuration

CORS is implemented in `lib/backend-api/src/main/java/esy/auth/Cors.java`, a small static-helper class consumed by `SecurityConfiguration` (`lib/backend-data/src/main/java/esy/SecurityConfiguration.java`)'s `http.cors(Customizer.withDefaults())`. It fixes: allowed origins (`localhost` variants, `*.cardsplus.info`, `*.github.dev`), credentials allowed, a fixed header/method allowlist, a 3600s max age, and Private Network Access enabled (needed for local development across network boundaries, e.g. devcontainers — see the class's own Javadoc links for background).

This is the *only* access-control-adjacent code in the backend today — CORS is a browser-enforced boundary, not a substitute for authentication. The backend enforces no authentication or authorization (`SecurityConfiguration` only enables CORS, disables CSRF and sets stateless sessions); see the authorization row in the risk table in `arc42/11-risks-and-debts/risks.adoc`, and `doc/backend/endpoint.adoc` for the implementation guide covering this same configuration.
