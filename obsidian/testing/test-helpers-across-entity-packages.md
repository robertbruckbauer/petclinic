---
category: testing
related: []
status: current
updated: 2026-12-17
---

# Test helpers across entity packages

Tests now live in packages matching their entity, so package-private test helpers are inaccessible when another entity's test reuses them. Importing the helper does not change Java package access; make cross-package helper classes and members public, or move shared fixtures to a dedicated test-support type.
