# gateway-container

Normative container packaging and runtime requirements for the gateway module.

### Requirement: gateway SHALL produce a container image via Spring Boot Cloud Native Buildpacks

`gateway` is packaged as a Spring Boot executable (`bootJar`) and built into a container image via Spring Boot Cloud Native Buildpacks (`bootBuildImage`).

#### Scenario: gateway enables `bootJar`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** `bootJar` is listed
- **THEN** it is enabled

#### Scenario: gateway enables `bootBuildImage`
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** the `bootBuildImage` configuration is listed
- **THEN** it is enabled and tags an image with the root `VERSION` value

#### Scenario: bootBuildImage sets BP_JVM_VERSION and disables Spring Cloud Bindings
- **GIVEN** the `gateway` module build descriptor is inspected
- **WHEN** its environment variables are listed
- **THEN** it sets `BP_JVM_VERSION` to the project Java version and `BP_SPRING_CLOUD_BINDINGS_DISABLED` to `true`

### Requirement: gateway SHALL produce a container image via Jib

`gateway` is also built into a container image via Jib (`jibDockerBuild`).
The default `buildImage` task uses the Jib path.

#### Scenario: gateway enables Jib image build
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** the Jib configuration is listed
- **THEN** it builds from an Eclipse Temurin JRE Alpine base image for the project Java version and tags with the root VERSION value

#### Scenario: gateway buildImage depends on jibDockerBuild
- **GIVEN** the gateway `buildImage` task is inspected
- **WHEN** its dependencies are listed
- **THEN** it depends on `jibDockerBuild`
