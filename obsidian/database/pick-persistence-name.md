---
category: database
related: []
status: current
updated: 2026-12-17
---

# Pick persistence name

`Pick` is the domain/API name, but its JPA mapping, database table, and Liquibase changeset remain named `enum`. Renaming the Java type does not imply a storage migration; keep the existing table and changeset identifiers unless a database migration is explicitly intended.
