---
category: building
related:
  - rest-merge-patch-skips-embeddable-setters.md
  - moc.md
status: current
updated: 2026-12-17
---

# JSON Patch index ops need a List element collection

Spring Data REST applies RFC 6902 (`application/json-patch+json`) through `SpelPath`, which implements index `add` / `remove` against the parent collection as a `java.util.List` (`List.add` / `List.remove`, including append at `/-`).

## `SortedSet`

Index `remove` (and any path that treats the parent as a list) fails with `ClassCastException`: `SpelPath` assigns the parent collection to a `List` local, and a Hibernate `PersistentSortedSet` / `TreeSet` is not a `List`.

## `Set`

Same root cause as `SortedSet` for index ops: the runtime collection is a `PersistentSet` / `HashSet`, not a `List`.
`SpelPath.removeFrom` still casts the parent to `List` → `ClassCastException`.
Index `add` at `/-` also requires `parent instanceof List` to append in place; a `Set` never takes that branch.

## `List`

The collection type matches what `SpelPath` expects, so the failure is not a cast.
Index `add` / `remove` mutate the live Hibernate `PersistentBag`.
With `spring.jpa.open-in-view=false` (this project), that mutation runs after the repository load transaction has closed, so Hibernate throws `LazyInitializationException` (no session) when touching the persistent collection.
