# backend-language

Normative language and runtime requirements for the backend modules in a multi-module setup.

### Requirement: The backend module SHALL use Java 25

The backend modules are implemented and run on Java 25 as its required language and runtime version.

#### Scenario: backend build and runtime use Java 25
- **GIVEN** the module is built or started
- **WHEN** the language and runtime version in use are inspected
- **THEN** they are Java 25

#### Scenario: backend-api build and runtime use Java 25
- **GIVEN** the module is built or started
- **WHEN** the language and runtime version in use are inspected
- **THEN** they are Java 25

#### Scenario: backend-data build and runtime use Java 25
- **GIVEN** the module is built or started
- **WHEN** the language and runtime version in use are inspected
- **THEN** they are Java 25

#### Scenario: Gradle build sets Java source and target compatibility to Java 25
- **GIVEN** the Gradle Java build configuration is inspected
- **WHEN** source and target compatibility are listed
- **THEN** `java.sourceCompatibility` and `java.targetCompatibility` are `JavaVersion.VERSION_25`

### Requirement: The backend modules SHALL use the base package path esy

The backend modules place their Java types under the `esy` package path.

#### Scenario: backend sources use base package path esy
- **GIVEN** the module's Java sources are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path esy

#### Scenario: backend-api sources use base package path esy
- **GIVEN** the module's Java sources are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path esy

#### Scenario: backend-data sources use base package path esy
- **GIVEN** the module's Java sources are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path esy

### Requirement: The backend runnable entrypoint SHALL be BackendRunner in package esy.backend

The `app/backend` module exposes a Spring Boot application entrypoint named `BackendRunner` under package `esy.backend`, with a companion `BackendTestset` seed runner in the same package.
This matches the artifact naming in root `AGENTS.md` for `app/backend`.

#### Scenario: backend main class is BackendRunner
- **GIVEN** the `app/backend` main sources are inspected
- **WHEN** the Spring Boot application entrypoint is identified
- **THEN** it is `esy.backend.BackendRunner`

#### Scenario: backend demo seed runner is BackendTestset
- **GIVEN** the `app/backend` main sources are inspected
- **WHEN** the CommandLineRunner used to seed demo data is identified
- **THEN** it is `esy.backend.BackendTestset`

#### Scenario: backend entrypoint scans the esy base package
- **GIVEN** `BackendRunner` is annotated as a Spring Boot application
- **WHEN** component scanning is configured
- **THEN** it includes the base package path `esy` so types under `esy.backend` and sibling packages are loaded
