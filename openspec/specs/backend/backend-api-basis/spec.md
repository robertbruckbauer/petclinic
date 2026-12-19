# Backend API: Basis

Report the running application's identity and health over plain HTTP.
Unlike every other capability, none of these paths are under `/api`.
No GraphQL API exists for this capability.

### Requirement: Version types SHALL use the version package path

#### Scenario: lib/backend-api Version sources use package path esy.api.version
- **GIVEN** the Version-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.version`

### Requirement: Version embeddable

A `Version` is a SemVer major/minor pair loaded from the application's packaged version file.

#### Scenario: property `major`
- **GIVEN** a `Version` embeddable
- **WHEN** property `major` is defined
- **THEN**
  - its type is `int`
  - it is mandatory
  - it MUST NOT be negative

#### Scenario: property `minor`
- **GIVEN** a `Version` embeddable
- **WHEN** property `minor` is defined
- **THEN**
  - its type is `int`
  - it is mandatory
  - it MUST NOT be negative

### Requirement: Basis REST API

Identity and health probes are exposed outside `/api`.

#### Scenario: `GET /version` reports the running application's version
- **GIVEN** the application's packaged version file
- **WHEN** `GET /version` is called (optionally with `.adoc` or `.html` suffix)
- **THEN**
  - `200 OK` if the version file is present and readable
  - `404 Not Found` if it is missing or unreadable
  - `400 Bad Request` if its content is syntactically invalid
  - `406 Not Acceptable` if the requested format cannot be produced
  - JSON is the default; AsciiDoc/HTML are available via the path suffix

#### Scenario: `GET /home` is a trivial liveness probe
- **GIVEN** the process is accepting HTTP requests
- **WHEN** `GET /home` is called
- **THEN** `200 OK` with no body

#### Scenario: `GET /healthz` is a trivial liveness probe
- **GIVEN** the process is accepting HTTP requests
- **WHEN** `GET /healthz` is called
- **THEN** `200 OK` with no body

#### Scenario: `GET /` always reports not found
- **GIVEN** any request to the root path
- **WHEN** `GET /` is called
- **THEN** `404 Not Found`

#### Scenario: `GET /actuator/health` reports overall health
- **GIVEN** the actuator health endpoint is explicitly enabled in configuration
- **WHEN** `GET /actuator/health` is called
- **THEN** the response reports the application's overall health status

#### Scenario: `GET /actuator/health/liveness` reports process liveness
- **GIVEN** the actuator liveness probe is explicitly enabled in configuration
- **WHEN** `GET /actuator/health/liveness` is called
- **THEN** the response reports whether the process itself is running

#### Scenario: `GET /actuator/health/readiness` reports readiness to serve requests
- **GIVEN** the actuator readiness probe is explicitly enabled in configuration
- **WHEN** `GET /actuator/health/readiness` is called
- **THEN** the response reports whether the process is ready to serve requests

### Requirement: Basis REST API authentication

Endpoints under this capability SHALL NOT require authentication.
