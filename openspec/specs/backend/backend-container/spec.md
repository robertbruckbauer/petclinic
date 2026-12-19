# backend-container

Normative container packaging and runtime requirements for the backend modules.

### Requirement: backend SHALL produce a container image via Spring Boot Cloud Native Buildpacks

`backend` is packaged as a Spring Boot executable (`bootJar`) and built into a container image via Spring Boot Cloud Native Buildpacks (`bootBuildImage`).

#### Scenario: backend enables bootJar
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** `bootJar` is listed
- **THEN** it is enabled

#### Scenario: backend enables bootBuildImage
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** the `bootBuildImage` configuration is listed
- **THEN** it is enabled and tags the image with the root `VERSION` value

#### Scenario: bootBuildImage sets BP_JVM_VERSION and disables Spring Cloud Bindings
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** the `bootBuildImage` environment is listed
- **THEN** it sets `BP_JVM_VERSION` to the project Java version and `BP_SPRING_CLOUD_BINDINGS_DISABLED` to `true`

### Requirement: backend SHALL produce a container image via Jib

`backend` is also built into a container image via Jib (`jibDockerBuild`).
The default `buildImage` task uses the Jib path.

#### Scenario: backend enables Jib image build
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** the Jib configuration is listed
- **THEN** it builds from an Eclipse Temurin JRE Alpine base image for the project Java version and tags with the root `VERSION` value

#### Scenario: backend buildImage depends on jibDockerBuild
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** the `buildImage` task is listed
- **THEN** it depends on `jibDockerBuild`

### Requirement: backend-api and backend-data SHALL NOT produce container images

`backend-api` and `backend-data` are packaged only as plain library jars (`java-library`) — neither produces a `bootJar`, a Buildpacks image, or a Jib image; neither is ever run standalone.

#### Scenario: backend-api disables boot packaging
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** `bootJar` and `bootBuildImage` are listed
- **THEN** both are disabled

#### Scenario: backend-data disables boot packaging
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** `bootJar` and `bootBuildImage` are listed
- **THEN** both are disabled
