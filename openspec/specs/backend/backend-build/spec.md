# backend-build

Normative build system requirements for the backend modules in a multi-module setup.

### Requirement: The backend modules SHALL use Gradle as its build system

The backend modules are built with Gradle.

#### Scenario: backend is built with Gradle
- **GIVEN** the module sources and build descriptor are present
- **WHEN** the module is built
- **THEN** the build is driven by Gradle (`build.gradle`)

#### Scenario: backend-api is built with Gradle
- **GIVEN** the module sources and build descriptor are present
- **WHEN** the module is built
- **THEN** the build is driven by Gradle (`build.gradle`)

#### Scenario: backend-data is built with Gradle
- **GIVEN** the module sources and build descriptor are present
- **WHEN** the module is built
- **THEN** the build is driven by Gradle (`build.gradle`)

### Requirement: The Gradle multi-project build SHALL use the root VERSION file as the single project-version literal

The root build defines `ext.VERSION` from the repository `VERSION` file.
Module packaging (jar manifests, container image tags, embedded resources) reflects that value.
There is no per-module version declaration that diverges from the root `VERSION` file.

#### Scenario: root build defines VERSION from the VERSION file
- **GIVEN** the root build descriptor is inspected
- **WHEN** the project versioning properties are listed
- **THEN** `ext.VERSION` is read from the root `VERSION` file

#### Scenario: backend modules package with the root VERSION value
- **GIVEN** `backend`, `backend-api` or `backend-data` is built
- **WHEN** the packaged artifact metadata is inspected
- **THEN** jar manifest attributes or container image tags reflect the root `VERSION` value

#### Scenario: a version bump propagates without editing each module
- **GIVEN** the root `VERSION` file is changed
- **WHEN** any of the three Java backend modules is built
- **THEN** its packaged artifact reflects the new root `VERSION` value, not a value declared only in that module

### Requirement: Every Java backend module's build SHALL apply Spotless formatting

All Java backend modules apply `com.diffplug.spotless` for Java formatting (leading tabs to spaces, unused-import removal).

#### Scenario: backend-api applies Spotless
- **GIVEN** the `backend-api` module build descriptor is inspected
- **WHEN** its plugins and Spotless configuration are listed
- **THEN** they include `com.diffplug.spotless` with leading tabs to spaces and unused-import removal

#### Scenario: backend-data applies Spotless
- **GIVEN** the `backend-data` module build descriptor is inspected
- **WHEN** its plugins and Spotless configuration are listed
- **THEN** they include `com.diffplug.spotless` with leading tabs to spaces and unused-import removal

#### Scenario: backend applies Spotless
- **GIVEN** the `backend` module build descriptor is inspected
- **WHEN** its plugins and Spotless configuration are listed
- **THEN** they include `com.diffplug.spotless` with leading tabs to spaces and unused-import removal
