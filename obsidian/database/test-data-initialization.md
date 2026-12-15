---
category: database
related:
  - moc.md
status: current
updated: 2026-12-15
---

# Test data initialization

`ServerTestset` seeds a running server with representative Owner/Pet/Vet/Visit data for manual exploration — separate from the unit-level test fixtures each backend test class builds for itself. This is the one place "what does a freshly started demo system contain" is decided; individual entity tests do not rely on it being present.
