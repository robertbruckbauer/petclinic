# gateway-build

Normative build system requirements for the gateway module.

### Requirement: The gateway module SHALL use Gradle as its build system

The gateway is built as a Gradle subproject in the repository's multi-project build.

#### Scenario: gateway is built with Gradle
- **GIVEN** the gateway sources and build descriptor are present
- **WHEN** the gateway module is built
- **THEN** the build is driven by Gradle (`app/gateway/build.gradle`)

### Requirement: The Gradle multi-project build SHALL use the root VERSION file as the single project-version literal

The root build defines `ext.VERSION` from the repository VERSION file.
Gateway packaging (jar manifest and container image tags) reflects that value.
There is no per-module version declaration that diverges from the root VERSION file.

#### Scenario: root build defines VERSION from the VERSION file
- **GIVEN** the root build descriptor is inspected
- **WHEN** the project version properties are listed
- **THEN** `ext.VERSION` is read from the root VERSION file

#### Scenario: gateway packages with the root VERSION value
- **GIVEN** the gateway is built
- **WHEN** its packaged artifact metadata is inspected
- **THEN** it reflects the root VERSION value

#### Scenario: a version bump propagates without editing the gateway module
- **GIVEN** the root VERSION file is changed
- **WHEN** the gateway module is built
- **THEN** its packaged artifact reflects the new root VERSION value, not a value declared only in the module

### Requirement: The gateway module SHALL apply Spotless formatting

The gateway applies `com.diffplug.spotless` for Java formatting (leading tabs to spaces, unused-import removal).

#### Scenario: gateway applies Spotless
- **GIVEN** the gateway build descriptor is inspected
- **WHEN** its formatting configuration is listed
- **THEN** it includes Spotless with leading tabs converted to spaces and unused imports removed
