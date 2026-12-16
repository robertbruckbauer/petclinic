# migrate-build

Normative build system requirements for the migrate module in a multi-module setup.

### Requirement: The migrate module SHALL use Gradle as its build system

The migrate module is built with Gradle.

#### Scenario: migrate is built with Gradle
- **GIVEN** the module sources and build descriptor are present
- **WHEN** the module is built
- **THEN** the build is driven by Gradle (`build.gradle`)

### Requirement: The migrate module SHALL package with the root VERSION file

The migrate module embeds the repository `VERSION` file into its resources and tags container images with that value.

#### Scenario: processResources includes the root VERSION file
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** the `processResources` configuration is listed
- **THEN** it copies the root `VERSION` file into the module resources

#### Scenario: container image tags use the root VERSION value
- **GIVEN** the `migrate` module is built into a container image
- **WHEN** the image tags are listed
- **THEN** they include the root `VERSION` value

### Requirement: The migrate module's build SHALL apply Spotless formatting

The migrate module applies `com.diffplug.spotless` for Java formatting (leading tabs to spaces, unused-import removal).

#### Scenario: migrate applies Spotless
- **GIVEN** the `migrate` module build descriptor is inspected
- **WHEN** its plugins and Spotless configuration are listed
- **THEN** they include `com.diffplug.spotless` with leading tabs to spaces and unused-import removal
