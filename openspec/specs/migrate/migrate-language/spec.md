# migrate-language

Normative language and runtime requirements for the migrate module in a multi-module setup.

### Requirement: The migrate module SHALL use Java 25

The migrate module is implemented and run on Java 25 as its required language and runtime version.

#### Scenario: migrate build and runtime use Java 25
- **GIVEN** the module is built or started
- **WHEN** the language and runtime version in use are inspected
- **THEN** they are Java 25

### Requirement: The migrate module SHALL use the base package path esy

The migrate module places its Java types under the `esy` package path.

#### Scenario: migrate sources use base package path esy
- **GIVEN** the module's Java sources are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path esy
