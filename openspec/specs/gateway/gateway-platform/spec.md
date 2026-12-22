# gateway-platform

Normative technology and dependency requirements for the gateway module.

### Requirement: The gateway SHALL use the centrally managed Spring Boot platform

The gateway applies the Spring Boot and Spring dependency-management plugins. Their versions are managed centrally rather than declared in the gateway module.

#### Scenario: application modules use the centrally managed Spring Boot version
- **GIVEN** the root settings and application module build descriptors are inspected
- **WHEN** Spring Boot plugin versions are resolved for `backend`, `migrate`, and `gateway`
- **THEN** they use the single version configured in `settings.gradle`
- **AND** the gateway declares no local Spring Boot plugin version or BOM

### Requirement: The gateway SHALL depend on `gateway-retail`

The `gateway-retail` library provides the retail adapter and generated server interfaces.
It uses the shared API and DTO types from `backend-api`.

#### Scenario: gateway declares `gateway-retail`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its project dependencies are listed
- **THEN** they include `project(':lib:gateway-retail')`
- **AND** `backend-api` is available through that library

### Requirement: The gateway SHALL NOT depend on `backend-data`

The gateway communicates with the backend over its service API rather than depending on the backend implementation module.

#### Scenario: gateway runtime dependency graph excludes `backend-data`
- **GIVEN** the gateway runtime dependency graph is resolved
- **WHEN** its project dependencies are inspected
- **THEN** neither a direct nor a transitive dependency on `backend-data` is present

### Requirement: The gateway SHALL declare a dependency to Lombok

Project Lombok is a Java library that aims to reduce boilerplate code by generating it automatically at compile time using annotations.

#### Scenario: gateway declares `org.projectlombok:lombok`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.projectlombok:lombok`

#### Scenario: gateway configures Lombok as an annotation processor
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its `annotationProcessor` configuration is listed
- **THEN** it includes `org.projectlombok:lombok`

### Requirement: The gateway SHALL declare a dependency to Spring Boot Starter Tomcat

Spring Boot Starter Tomcat embeds the Tomcat servlet container used to run the gateway web stack.

#### Scenario: gateway declares `org.springframework.boot:spring-boot-starter-tomcat`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-tomcat`

### Requirement: The gateway SHALL declare a dependency to Spring Boot Starter Jackson

Spring Boot Starter Jackson configures Jackson JSON support for HTTP payloads in the gateway.

#### Scenario: gateway declares `org.springframework.boot:spring-boot-starter-jackson`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-jackson`

### Requirement: The gateway SHALL declare a dependency to Spring Boot Starter WebMVC

Spring Boot Starter WebMVC provides Spring MVC for building REST controllers and web endpoints.

#### Scenario: gateway declares `org.springframework.boot:spring-boot-starter-webmvc`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-webmvc`

### Requirement: The gateway SHALL declare a dependency to Spring Boot Starter Validation

Spring Boot Starter Validation provides request validation for the generated API interfaces and DTOs.

#### Scenario: gateway declares `org.springframework.boot:spring-boot-starter-validation`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-validation`

### Requirement: The gateway SHALL declare a dependency to Spring Boot Starter Actuator

Spring Boot Starter Actuator exposes production-ready health, metrics, and operational endpoints.

#### Scenario: gateway declares `org.springframework.boot:spring-boot-starter-actuator`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-actuator`

### Requirement: The gateway SHALL declare a test dependency to Spring Boot Starter Test

Spring Boot Starter Test provides the Spring test support used by gateway tests.

#### Scenario: gateway declares `org.springframework.boot:spring-boot-starter-test`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its test dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-test` with `testImplementation` scope

### Requirement: The gateway SHALL declare a test dependency to JUnit Jupiter

JUnit Jupiter is the JUnit 5 programming and extension model used to author and run unit tests for the gateway with the JUnit Platform Launcher.

#### Scenario: gateway declares `org.junit.jupiter:junit-jupiter`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its test dependencies are listed
- **THEN** they include `org.junit.jupiter:junit-jupiter` with `testImplementation` scope

### Requirement: The gateway SHALL declare a test dependency to the JUnit Platform Launcher

The JUnit Platform Launcher runs the gateway's JUnit tests.

#### Scenario: gateway declares `org.junit.platform:junit-platform-launcher`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its test runtime dependencies are listed
- **THEN** they include `org.junit.platform:junit-platform-launcher` with `testRuntimeOnly` scope

### Requirement: The gateway SHALL declare a test dependency to Mockito

Mockito JUnit Jupiter integrates Mockito mocks with the JUnit Jupiter extension model for unit tests.

#### Scenario: gateway declares `org.mockito:mockito-junit-jupiter`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its test dependencies are listed
- **THEN** they include `org.mockito:mockito-junit-jupiter` with `testImplementation` scope

### Requirement: The gateway SHALL declare a test dependency to Playwright

Playwright automates browser interactions in gateway tests.

#### Scenario: gateway declares `com.microsoft.playwright:playwright`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its test dependencies are listed
- **THEN** they include `com.microsoft.playwright:playwright` with `testImplementation` scope
