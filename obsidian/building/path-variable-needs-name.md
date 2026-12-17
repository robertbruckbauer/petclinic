---
category: building
related:
  - moc.md
status: current
updated: 2026-12-17
---

# Binding annotations must name the argument explicitly

Bare `@PathVariable int code` or `@Argument UUID id` asks Spring to bind using the Java parameter name.
Without the compiler `-parameters` flag, reflection only exposes synthetic names such as `arg0`.

For MVC that fails the request with `ResponseStatusException: 400 BAD_REQUEST` before the controller body runs.
For Spring GraphQL, schema mapping inspection fails while building `graphQlSource`, so the GraphQL ApplicationContext cannot load (`IllegalArgumentException: Name for argument of type [...] not specified`).

This project does not enable `-parameters` in Gradle.
The required fix is an explicit binding name: `@PathVariable("code") int code`, `@Argument("id") UUID id`.
Do not add `-parameters` for this.
