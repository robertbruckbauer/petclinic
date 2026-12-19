# migrate-platform

Normative technology and dependency requirements for the migrate module.

### Requirement: migrate SHALL declare a dependency to backend-data

The `backend-data` library provides the Liquibase changelog and persistence stack that the migrate module uses to run database schema and data changes.

#### Scenario: migrate declares backend-data
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `project(':lib:backend-data')`

#### Scenario: migrate receives backend-api transitively through backend-data
- **GIVEN** the `migrate` module depends on `backend-data`
- **WHEN** its resolved dependency tree is inspected
- **THEN** `backend-api` is present as a transitive dependency through `backend-data`

#### Scenario: migrate does not declare the REST/GraphQL/security stack itself
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they do not include Spring Boot starters for webmvc, data-rest, graphql, or security

### Requirement: migrate SHALL declare a dependency to Lombok

Project Lombok is a Java library that aims to reduce boilerplate code by generating it automatically at compile time using annotations.

#### Scenario: migrate declares org.projectlombok:lombok
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.projectlombok:lombok`

#### Scenario: migrate configures org.projectlombok:lombok as an annotation processor
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** the Gradle `annotationProcessor` configuration is listed
- **THEN** it includes `org.projectlombok:lombok`

### Requirement: migrate SHALL declare runtime JDBC drivers for HyperSQL and PostgreSQL

The migrate runner declares both supported JDBC drivers so the chosen datasource can be selected by environment.

#### Scenario: migrate declares org.hsqldb:hsqldb with runtime scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.hsqldb:hsqldb` with `runtimeOnly` scope

#### Scenario: migrate declares org.postgresql:postgresql with runtime scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.postgresql:postgresql` with `runtimeOnly` scope

### Requirement: migrate SHALL declare test dependencies for JUnit and Mockito

JUnit Jupiter and Mockito support unit tests for the migrate module with the JUnit Platform Launcher.

#### Scenario: migrate declares org.junit.jupiter:junit-jupiter with test scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.junit.jupiter:junit-jupiter` with `testImplementation` scope

#### Scenario: migrate declares org.junit.platform:junit-platform-launcher with test scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.junit.platform:junit-platform-launcher` with `testRuntimeOnly` scope

#### Scenario: migrate declares org.mockito:mockito-junit-jupiter with test scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.mockito:mockito-junit-jupiter` with `testImplementation` scope

#### Scenario: migrate declares org.springframework.boot:spring-boot-starter-test with test scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-test` with `testImplementation` scope

#### Scenario: migrate declares com.microsoft.playwright:playwright with test scope
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `com.microsoft.playwright:playwright` with `testImplementation` scope

### Requirement: migrate is a standalone runner, not a Spring Boot application

`migrate`'s entry point creates no Spring application context.
It reads five required environment variables (`DATABASE_SCHEMA`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_LIQUIBASE_CHANGE_LOG`), creates the target schema if it does not already exist, then applies the changelog directly through the Liquibase Java API.

#### Scenario: A missing required variable stops the run before any database connection is attempted
- **GIVEN** `migrate` is started without one of its required environment variables set
- **WHEN** it runs
- **THEN** it reports which variable is missing and does not attempt to connect to any database

#### Scenario: A successful run creates the schema when missing and applies the changelog
- **GIVEN** all five required environment variables are set and the datasource is reachable
- **WHEN** `MigrateRunner` runs
- **THEN** it executes `CREATE SCHEMA IF NOT EXISTS` for `DATABASE_SCHEMA` and then applies `SPRING_LIQUIBASE_CHANGE_LOG` through Liquibase
