# backend-platform

Normative technology and dependency requirements for the backend modules.

### Requirement: Module dependency direction is one-way, from libraries up to the runnable application

Owned libraries and third-party libraries sit below the runnable application: dependencies point upward only.
`backend-api` depends on no other module in this repository.
`backend-data` depends on `backend-api` (a compile-time `api` dependency, so `backend-api`'s types are visible to anything depending on `backend-data`).
`backend` depends on `backend-data` only — it is not depended on by `backend-api` or `backend-data`.

#### Scenario: backend-api builds without the web/data/security stack
- **GIVEN** `backend-api`'s build file
- **WHEN** its dependencies are resolved
- **THEN** it pulls in no Spring Boot starter, no Liquibase, and no database driver — only Spring Framework core, Spring HATEOAS, Spring Data Commons, QueryDSL, GraphQL-Java, JSpecify, Jakarta Persistence/Transaction, Hibernate Validator, and Jackson Databind

### Requirement: backend-api SHALL declare a dependency to Lombok

Project Lombok is a Java library that aims to reduce boilerplate code by generating it automatically at compile time using annotations.

#### Scenario: backend-api declares org.projectlombok:lombok
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.projectlombok:lombok`

#### Scenario: backend-api configures org.projectlombok:lombok as an annotation processor
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** the Gradle `annotationProcessor` configuration is listed
- **THEN** it includes `org.projectlombok:lombok`

### Requirement: backend-api SHALL declare a dependency to JSpecify

JSpecify provides standard nullness annotations used by shared domain and API types.

#### Scenario: backend-api declares org.jspecify:jspecify
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.jspecify:jspecify`

### Requirement: backend-api SHALL declare a dependency to Spring Core

Spring Core provides the foundational Spring Framework utilities used by shared domain and API types without pulling in a full Spring Boot web stack.

#### Scenario: backend-api declares org.springframework:spring-core
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework:spring-core`

### Requirement: backend-api SHALL declare a dependency to Spring HATEOAS

Spring HATEOAS supplies hypermedia types used by shared API item and collection models.

#### Scenario: backend-api declares org.springframework.hateoas:spring-hateoas
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.hateoas:spring-hateoas`

### Requirement: backend-api SHALL declare a dependency to Spring Data Commons

Spring Data Commons supplies annotations for domain events used by aggregate roots.

#### Scenario: backend-api declares org.springframework.data:spring-data-commons
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.data:spring-data-commons`

### Requirement: backend-api SHALL declare a dependency to Querydsl

Querydsl JPA enables type-safe query construction against JPA entities with generated Q-Types.

#### Scenario: backend-api declares io.github.openfeign.querydsl:querydsl-core
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `io.github.openfeign.querydsl:querydsl-core`

#### Scenario: backend-api declares io.github.openfeign.querydsl:querydsl-jpa
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `io.github.openfeign.querydsl:querydsl-jpa`

#### Scenario: backend-api configures io.github.openfeign.querydsl:querydsl-apt as an annotation processor
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** the Gradle `annotationProcessor` configuration is listed
- **THEN** it includes `io.github.openfeign.querydsl:querydsl-apt` with classifier `jakarta`

### Requirement: backend-api SHALL declare a dependency to GraphQL

GraphQL provides the schema and runtime types used to model GraphQL contracts in the shared API layer.

#### Scenario: backend-api declares com.graphql-java:graphql-java
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `com.graphql-java:graphql-java`

### Requirement: backend-api SHALL declare a dependency to Jakarta Persistence API

The Jakarta Persistence API defines the entity and persistence annotations used by shared domain types and by the Querydsl JPA annotation processor.

#### Scenario: backend-api declares jakarta.persistence:jakarta.persistence-api
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `jakarta.persistence:jakarta.persistence-api`

#### Scenario: backend-api configures jakarta.persistence:jakarta.persistence-api as an annotation processor path
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** the Gradle `annotationProcessor` configuration is listed
- **THEN** it includes `jakarta.persistence:jakarta.persistence-api`

### Requirement: backend-api SHALL declare a dependency to Jakarta Transactions API

The Jakarta Transactions API supplies the standard transaction annotations and types referenced by shared domain and API contracts.

#### Scenario: backend-api declares jakarta.transaction:jakarta.transaction-api
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `jakarta.transaction:jakarta.transaction-api`

### Requirement: backend-api SHALL declare a dependency to Hibernate Validator

Hibernate Validator is the Bean Validation implementation used to express and evaluate validation constraints on shared domain and API types.
Tomcat Embed EL provides a Jakarta Expression Language implementation so Hibernate Validator can evaluate constraint message expressions in tests.

#### Scenario: backend-api declares org.hibernate.validator:hibernate-validator
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.hibernate.validator:hibernate-validator`

#### Scenario: backend-api declares org.apache.tomcat.embed:tomcat-embed-el with test scope
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.apache.tomcat.embed:tomcat-embed-el` with `testImplementation` scope

### Requirement: backend-api SHALL declare a dependency to Jackson Databind

Jackson Databind provides JSON serialization and deserialization for shared API payload types.

#### Scenario: backend-api declares tools.jackson.core:jackson-databind
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `tools.jackson.core:jackson-databind`

### Requirement: backend-api SHALL declare a dependency to JUnit

JUnit Jupiter is the JUnit 5 programming and extension model used to author and run unit tests for the shared API module with the JUnit Platform Launcher.

#### Scenario: backend-api declares org.junit.jupiter:junit-jupiter with test scope
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.junit.jupiter:junit-jupiter` with `testImplementation` scope

#### Scenario: backend-api declares org.junit.platform:junit-platform-launcher with test scope
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.junit.platform:junit-platform-launcher` with `testRuntimeOnly` scope

### Requirement: backend-api SHALL declare a dependency to Mockito

JUnit Jupiter integrates Mockito mocks with the JUnit Jupiter extension model for unit tests.

#### Scenario: backend-api declares org.mockito:mockito-junit-jupiter with test scope
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.mockito:mockito-junit-jupiter` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to backend-api

The `backend-api` library provides the shared domain and API types that `backend-data` implements against for persistence and web behavior.

#### Scenario: backend-data declares backend-api
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `project(':lib:backend-api')` as an `api` dependency

### Requirement: backend-data SHALL declare a dependency to Lombok

Project Lombok is a Java library that aims to reduce boilerplate code by generating it automatically at compile time using annotations.

#### Scenario: backend-data declares org.projectlombok:lombok
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.projectlombok:lombok`

#### Scenario: backend-data configures org.projectlombok:lombok as an annotation processor
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** the Gradle `annotationProcessor` configuration is listed
- **THEN** it includes `org.projectlombok:lombok`

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Tomcat

Spring Boot Starter Tomcat embeds the Tomcat servlet container used to run the persistence and web stack.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-tomcat
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-tomcat`

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Jackson

Spring Boot Starter Jackson configures Jackson JSON support for HTTP payloads in the data module.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-jackson
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-jackson`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-jackson-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-jackson-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter WebMVC

Spring Boot Starter WebMVC provides Spring MVC for building REST controllers and web endpoints.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-webmvc
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-webmvc`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-webmvc-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-webmvc-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter GraphQL

Spring Boot Starter GraphQL integrates Spring GraphQL for schema-first GraphQL controllers and query endpoints in the data module.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-graphql
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-graphql`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-graphql-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-graphql-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Actuator

Spring Boot Starter Actuator exposes production-ready health, metrics, and operational endpoints.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-actuator
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-actuator`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-actuator-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-actuator-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Micrometer Prometheus registry

Micrometer Prometheus registry exposes metrics in Prometheus scrape format for the actuator stack.

#### Scenario: backend-data declares io.micrometer:micrometer-registry-prometheus
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `io.micrometer:micrometer-registry-prometheus`

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Security

Spring Boot Starter Security enables authentication and authorization for the data module's HTTP surface.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-security
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-security`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-security-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-security-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Validation

Spring Boot Starter Validation wires Bean Validation into the web and persistence stack for request and entity constraints.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-validation
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-validation`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-validation-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-validation-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Liquibase

Spring Boot Starter Liquibase integrates Liquibase database migrations into the Spring Boot application lifecycle.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-liquibase
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-liquibase`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-liquibase-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-liquibase-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Liquibase Core

Liquibase Core executes versioned database schema and data changesets for the persistence layer.

#### Scenario: backend-data declares org.liquibase:liquibase-core
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.liquibase:liquibase-core`

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Data REST

Spring Boot Starter Data REST exports Spring Data repositories as hypermedia-driven REST resources.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-data-rest
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-data-rest`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-data-rest-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-data-rest-test` with `testImplementation` scope

### Requirement: backend-data SHALL declare a dependency to Spring Boot Starter Data JPA

Spring Boot Starter Data JPA configures Spring Data JPA repositories and the JPA persistence stack.

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-data-jpa
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-data-jpa`

#### Scenario: backend-data declares org.springframework.boot:spring-boot-starter-data-jpa-test with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.boot:spring-boot-starter-data-jpa-test` with `testImplementation` scope

#### Scenario: spring.jpa.open-in-view is false
- **GIVEN** the backend data database configuration properties are inspected
- **WHEN** the JPA open-in-view property is read
- **THEN** it is `false`

### Requirement: Spring Data REST with Spring Data JPA SHALL provide collection paging, sorting, and version ETag concurrency control

Spring Data REST exports Spring Data JPA repositories as collection and item resources.
Collection resources support paging and sorting.
Item resources provide an `ETag` response header.

#### Scenario: collection GET supports paging
- **GIVEN** a Spring Data REST collection resource backed by a Spring Data JPA repository with multiple persisted items
- **WHEN** `GET` is called with paging parameters (`page`, `size`)
- **THEN** the response is a page of that collection with page metadata reflecting the requested page and size

#### Scenario: collection GET supports sorting
- **GIVEN** a Spring Data REST collection resource backed by a Spring Data JPA repository with multiple persisted items
- **WHEN** `GET` is called with a sort parameter
- **THEN** the response orders the collection by the requested criterion

#### Scenario: item GET exposes entity version as ETag
- **GIVEN** a persisted entity with a JPA `@Version` property
- **WHEN** `GET /api/{entity}/{id}` is called
- **THEN** the response includes an `ETag` header derived from that version

#### Scenario: stale If-Match on write returns 412
- **GIVEN** a `PUT` or `PATCH` to an item resource with an `If-Match` that does not match the current entity version
- **WHEN** the request is processed by Spring Data REST
- **THEN** the response is `412 Precondition Failed`

#### Scenario: DomainObjectReader is forked for embeddable merge-patch
- **GIVEN** Spring Data REST merge-patch of nested `@Embeddable` properties
- **WHEN** the backend wires its `DomainObjectReader`
- **THEN** it uses `JsonJpaDomainObjectReader`, a copy of `DomainObjectReader` that applies private `hasIdentifierProperty` at each nested-object `if (property.isEntity())` site so embeddables without an id are not deep-merged in place

### Requirement: backend-data SHALL declare a dependency to Spring Data REST HAL Explorer

Spring Data REST HAL Explorer provides a browser UI for navigating HAL-based Spring Data REST endpoints.

#### Scenario: backend-data declares org.springframework.data:spring-data-rest-hal-explorer
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.data:spring-data-rest-hal-explorer`

### Requirement: backend-data SHALL declare a dependency to HyperSQL

HyperSQL is the in-memory relational database used by default for development and the executed test suite in the data module.

#### Scenario: backend-data declares org.hsqldb:hsqldb with runtime scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.hsqldb:hsqldb` with `runtimeOnly` scope

### Requirement: backend-data SHALL declare a dependency to Spring REST Docs MockMvc

Spring REST Docs MockMvc supports documenting REST endpoints from MockMvc tests.

#### Scenario: backend-data declares org.springframework.restdocs:spring-restdocs-mockmvc with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.springframework.restdocs:spring-restdocs-mockmvc` with `testImplementation` scope

### Requirement: Query controllers SHALL expose complex cross-table queries only

Query controllers extend the HTTP surface for plan-sensitive or multi-table SQL.
They do not replace Spring Data JPA repositories or Spring Data REST CRUD for entities.

#### Scenario: entity CRUD remains on Spring Data JPA and Spring Data REST
- **GIVEN** an entity CRUD operation under `/api/{entity}`
- **WHEN** that operation is implemented
- **THEN** it uses Spring Data JPA repositories and Spring Data REST, not a Query controller

#### Scenario: complex cross-table queries use a Query controller
- **GIVEN** a complex cross-table query that needs controlled SQL (joins, aggregation, conditional expressions)
- **WHEN** that query is exposed over HTTP
- **THEN** it is implemented by a Query controller

### Requirement: backend-data SHALL declare a dependency to JUnit

JUnit Jupiter is the JUnit 5 programming and extension model used to author and run unit tests for the data module with the JUnit Platform Launcher.

#### Scenario: backend-data declares org.junit.jupiter:junit-jupiter with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.junit.jupiter:junit-jupiter` with `testImplementation` scope

#### Scenario: backend-data declares org.junit.platform:junit-platform-launcher with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.junit.platform:junit-platform-launcher` with `testRuntimeOnly` scope

### Requirement: backend-data SHALL declare a dependency to Mockito

Mockito JUnit Jupiter integrates Mockito mocks with the JUnit Jupiter extension model for unit tests.

#### Scenario: backend-data declares org.mockito:mockito-junit-jupiter with test scope
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.mockito:mockito-junit-jupiter` with `testImplementation` scope

### Requirement: backend SHALL declare a dependency to backend-data

The `backend-data` library provides the Spring Boot persistence and web stack that the runnable backend application assembles and delivers.

#### Scenario: backend declares backend-data
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `project(':lib:backend-data')`

#### Scenario: backend receives backend-api transitively through backend-data
- **GIVEN** the `backend` module depends on `backend-data`
- **WHEN** its resolved dependency tree is inspected
- **THEN** `backend-api` is present as a transitive dependency through `backend-data`

### Requirement: backend SHALL declare runtime JDBC drivers for HyperSQL and PostgreSQL

The runnable backend application declares both supported JDBC drivers so the chosen datasource can be selected by configuration.

#### Scenario: backend declares org.hsqldb:hsqldb with runtime scope
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.hsqldb:hsqldb` with `runtimeOnly` scope

#### Scenario: backend declares org.postgresql:postgresql with runtime scope
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** its declared dependencies are listed
- **THEN** they include `org.postgresql:postgresql` with `runtimeOnly` scope
