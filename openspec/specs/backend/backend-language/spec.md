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

#### Scenario: root build sets Java source and target compatibility to 25
- **GIVEN** the root build descriptor is inspected
- **WHEN** Java plugin configuration for subprojects is listed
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
