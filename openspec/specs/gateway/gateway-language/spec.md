# gateway-language

Normative language and entrypoint requirements for the gateway module.

### Requirement: The gateway module SHALL use Java 25

The gateway module is implemented and run on Java 25 as its required language and runtime version.

#### Scenario: gateway build and runtime use Java 25
- **GIVEN** the gateway is built or started
- **WHEN** its language and runtime versions are inspected
- **THEN** they are Java 25

#### Scenario: Gradle build sets gateway Java source and target compatibility to Java 25
- **GIVEN** the Gradle Java build configuration is inspected
- **WHEN** gateway source and target compatibility are listed
- **THEN** `java.sourceCompatibility` and `java.targetCompatibility` are `JavaVersion.VERSION_25`

### Requirement: The gateway module SHALL use the base package path esy

The gateway module places its Java types under the esy package path.

#### Scenario: gateway sources use base package path `esy`
- **GIVEN** gateway-owned Java sources are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path esy

### Requirement: The gateway runnable entrypoint SHALL be GatewayRunner in package esy.gateway

The `app/gateway` module exposes a Spring Boot application entrypoint named `GatewayRunner` under package `esy.gateway`.

#### Scenario: gateway main class is GatewayRunner
- **GIVEN** the gateway main sources are inspected
- **WHEN** the Spring Boot application entrypoint is identified
- **THEN** it is `esy.gateway.GatewayRunner`

#### Scenario: gateway entrypoint scans the gateway package
- **GIVEN** `GatewayRunner` is annotated as a Spring Boot application
- **WHEN** component scanning is configured
- **THEN** it includes `esy.gateway`
