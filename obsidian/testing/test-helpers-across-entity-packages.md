---
category: testing
related: []
status: current
updated: 2026-12-23
---

# Test helpers across entity packages

Tests now live in packages matching their entity, so package-private test helpers are inaccessible when another entity's test reuses them. Importing the helper does not change Java package access; make cross-package helper classes and members public, or move shared fixtures to a dedicated test-support type.

ID fixtures are test-local: keep constants such as `SALE_ID` private or package-private to their test class and duplicate the fixture in another test class instead of exposing or importing it. This prevents fixture changes in one test class from becoming a hidden cross-test dependency.
