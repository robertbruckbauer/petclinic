---
category: kubernetes
related:
  - MOC.md
status: current
updated: 2026-12-20
---

# Gateway and backend Ingress routing

The gateway and backend Ingresses share `petclinic.localhost`. The gateway handles `/`, while the backend's more-specific `/api` prefix routes REST, GraphQL, and explorer requests to the backend Service. Keep the backend path specific so it takes precedence over the gateway catch-all.

The routes are configured in [gateway-ingress.yaml](../../k8s/helm/gateway/templates/gateway-ingress.yaml) and [backend-ingress.yaml](../../k8s/helm/backend/templates/backend-ingress.yaml).
