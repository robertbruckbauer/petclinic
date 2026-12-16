# migrate-container

Normative container packaging and runtime requirements for the migrate module.

### Requirement: migrate SHALL produce a container image via Jib

`migrate` builds a container image via Jib (`jibDockerBuild`).
It ships as a plain Java `main` class — `bootJar` is disabled.

#### Scenario: migrate disables bootJar
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** `bootJar` is listed
- **THEN** it is disabled

#### Scenario: migrate enables Jib image build
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** the Jib configuration is listed
- **THEN** it builds from an Eclipse Temurin JRE Alpine base image for the project Java version and tags with the root `VERSION` value

#### Scenario: migrate buildImage depends on jibDockerBuild
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** the `buildImage` task is listed
- **THEN** it depends on `jibDockerBuild`

#### Scenario: migrate's image runs a plain main class
- **GIVEN** the `migrate` container image
- **WHEN** it is run
- **THEN** it executes `esy.migrate.MigrateRunner.main`, with no embedded web server and no Spring application context started
