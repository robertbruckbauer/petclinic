---
category: building
related:
  - MOC.md
status: current
updated: 2026-12-17
---

# Gradle Compose image lifecycle

`deployUp` invokes Docker Compose with `--no-build`. Its `mustRunAfter` rules do not make `buildImage` a dependency, so `./gradlew deployUp` expects the images to exist already; run `./gradlew buildImage` first.

`deployUp` honors `COMPOSE_FILE` or `-PcomposeFile`, but `deployDown` always invokes Compose without `-f` and does not read either selector. When starting with `compose-pg.yml`, use `docker compose -p petclinic -f compose-pg.yml down` to stop that Compose model.
