# Backend Database

Database and migration technology for the backend — which engine is used in which environment, and how Liquibase migrations execute.
Liquibase changesets live in `lib/backend-data/src/main/resources/liquibase`.

## Requirements

### Requirement: HyperSQL is for development and default component integration tests; PostgreSQL is the target database

HyperSQL (in-memory) and PostgreSQL are the supported database backends.
HyperSQL is used for local development and as the default database for component integration tests (`@SpringBootTest`).
The same component integration tests may optionally run against PostgreSQL with Testcontainers support.
PostgreSQL is the target database for acceptance test, system test, load test, and production stages.
Both backends run the same Liquibase changelog (`backend-data`'s `liquibase/changelog.xml` and its included `v2/*.xml` files) — there is no per-database changelog branch.

#### Scenario: The same changelog targets either database
- **GIVEN** the packaged Liquibase changelog in `backend-data`
- **WHEN** it is applied against a HyperSQL datasource or against a PostgreSQL datasource
- **THEN** the resulting schema serves the same JPA entity mappings in `backend-api` either way

#### Scenario: Component integration tests use a embedded HyperSQL as a default
- **GIVEN** a `@SpringBootTest` component integration test
- **WHEN** the test runs
- **THEN** it uses an in-memory HyperSQL instance the JVM itself owns — no separate database server needs to be started or reachable first

#### Scenario: Component integration tests may use PostgreSQL via Testcontainers
- **GIVEN** a `@SpringBootTest` component integration test
- **WHEN** the test runs
- **THEN** it uses a PostgreSQL database provided by Testcontainers as a separate database server

#### Scenario: Acceptance, system, load, and production stages use PostgreSQL
- **GIVEN** an acceptance test, system test, load test, or production stage
- **WHEN** `backend` and `migrate` connect to a database
- **THEN** that database is PostgreSQL, not in-memory HyperSQL

### Requirement: Migrations run embedded on HyperSQL, standalone on PostgreSQL

Against HyperSQL, `backend` applies the changelog itself at startup via Spring Boot's Liquibase auto-configuration — no separate step is required.
Against PostgreSQL, `backend`'s own Liquibase auto-run is disabled (`SPRING_LIQUIBASE_ENABLED=false`); a separate `migrate` process must run to completion first.

#### Scenario: Embedded HyperSQL applies the changelog in-process for development and default @SpringBootTest
- **GIVEN** `backend` or a `@SpringBootTest` configured with the embedded HyperSQL datasource and Liquibase auto-configuration enabled (the default)
- **WHEN** the application or test context starts
- **THEN** the changelog is applied in-process before the application reports itself healthy or the test proceeds, with no external migration step involved

#### Scenario: PostgreSQL stages require migrate to finish first
- **GIVEN** `backend` configured with a PostgreSQL datasource and `SPRING_LIQUIBASE_ENABLED=false`
- **WHEN** the deployment topology starts `backend` and `migrate` together
- **THEN** `backend` does not start serving requests until `migrate` has exited successfully against the same database/schema
