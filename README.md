---
cwd: .
---

# README

Self-contained pet clinic system with a Spring Boot backend, Spring Data JPA (including QueryDSL), Spring Data REST, Spring GraphQL, and Liquibase schema migration (HyperSQL or PostgreSQL).

## Versioning

Show the current application version (semantic versioning via lightweight tags).

```sh
./gradlew versionTag

```

Show changes in the current release (conventional commits; may be empty).

```sh
./gradlew versionRelease

```

Show all past release changes, grouped by version, newest first.

```sh
./gradlew versionHistory

```

Check that helm chart versions match the major/minor version in `VERSION`.
`VERSION` must not contain a line break.

```sh
./gradlew versionCheck

```

## Building

```sh
./gradlew clean build

```

Run all checks including unit tests across modules.

```sh
./gradlew check

```

Generate shared OpenAPI DTOs and gateway API interfaces from the contracts in `openapi/`.
Compilation also runs the corresponding generation task automatically.

```sh
./gradlew :lib:backend-api:generateOpenapiDto :app:gateway:generateOpenapiApi

```

```sh
./gradlew buildImage

```

```sh
./gradlew pages

```

Copy JUnit HTML test reports into `pages/html/{module}/test` (run after `test`).

```sh
./gradlew testReport

```

Copy JaCoCo HTML coverage reports into `pages/html/{module}/coverage` (run after `test`).

```sh
./gradlew coverageReport

```

## Formatting

Check formatting rules without changing source (`spotlessCheck` for Java).

```sh
./gradlew lint

```

Apply formatting rules to source (`spotlessApply` for Java).

```sh
./gradlew format

```

## Running with `java`

Start the backend as a java application on port 8080.
HAL Explorer: `localhost:8080/api/explorer`.
GraphQL Explorer: `localhost:8080/api/graphiql`.

```sh
./gradlew app:backend:bootRun

```

Activate extended Hibernate logging via environment variables:
`LOGGING_LEVEL_ORG_HIBERNATE_TYPE=TRACE` for bind parameters;
`LOGGING_LEVEL_ORG_HIBERNATE_STAT=DEBUG` for statement metrics.

Run the servers with the embedded HyperSQL database.
Backend: `localhost:8080`. Gateway: `localhost:8081`.

Start the gateway as a java application on port 8081.
Health: `localhost:8081/actuator/health`.

```sh
./gradlew app:gateway:bootRun

```

## Running with k3s

Requires `bash`, `docker`, `kubectl`, `helm`, a local container registry, and a local `k3s` single node kubernetes cluster.

```sh
bash ./k8s/local/setup.sh

```

```sh
bash ./k8s/local/deploy.sh backend
```

```sh
bash ./k8s/local/deploy.sh gateway
```

```sh
bash ./k8s/local/undeploy.sh
```

```sh
bash ./k8s/local/unsetup.sh

```
