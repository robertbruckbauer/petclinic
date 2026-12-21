---
category: building
related:
  - MOC.md
status: current
updated: 2026-12-20
---

# Renovate shell image tracking

The regex custom manager in [renovate-config.js](../../.github/renovate-config.js) tracks `POSTGRES_IMAGE` in [env.sh](../../k8s/local/env.sh), capturing both its tag and pinned digest. Keep both captures when changing the declaration so Renovate can update the image reference.
