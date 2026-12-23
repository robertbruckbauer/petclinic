# Backend API: Ping

The Ping domain type and its REST API for lightweight reachability/heartbeat records.
No GraphQL API exists for this capability.
Ping endpoints do not use `ETag` / `If-Match` concurrency control and disable several standard collection/item verbs.

### Requirement: Ping types SHALL use the ping package path

#### Scenario: lib/backend-api Ping sources use package path esy.api.ping
- **GIVEN** the Ping-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.ping`

#### Scenario: lib/backend-data Ping sources use package path esy.backend.ping
- **GIVEN** the Ping-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.backend.ping`

### Requirement: Ping entity

A `Ping` is a heartbeat record identified by id and stamped with the current time on every update.

#### Scenario: property `id`
- **GIVEN** a `Ping` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Ping`

#### Scenario: property `version`
- **GIVEN** a `Ping` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is NOT used for REST `If-Match`/`ETag` concurrency control on Ping endpoints

#### Scenario: property `at`
- **GIVEN** a `Ping` entity
- **WHEN** property `at` is defined
- **THEN**
  - its type is `LocalDateTime`
  - it is mandatory
  - every create/refresh sets it to the current time
  - REST/JSON uses pattern `yyyy-MM-dd'T'HH:mm:ss[.SSSSSSSSS]`

### Requirement: Ping REST API

Pings are exposed under `/api/ping`.
Only create-or-refresh by id and get-by-id are supported.
Request and response bodies are `application/json` where a body is returned.

#### Scenario: `GET /api/ping/{id}` has no side effects
- **GIVEN** any `GET /api/ping/{id}` request
- **WHEN** the request is processed
- **THEN** no persisted state changes as a result

#### Scenario: `PUT /api/ping/{id}` creates or refreshes a ping
- **GIVEN** a ping id and no request body
- **WHEN** `PUT /api/ping/{id}` is called
- **THEN**
  - the `Ping` at that id is set to the current time, creating it if it does not exist
  - `200 OK` if it already existed and was refreshed
  - `201 Created` if it was created
  - `400 Bad Request` if the data was not processed

#### Scenario: `GET /api/ping/{id}` gets one ping
- **GIVEN** a ping id
- **WHEN** `GET /api/ping/{id}` is called
- **THEN**
  - `200 OK` with that `Ping` if it exists
  - `404 Not Found` otherwise

#### Scenario: `POST /api/ping` is disabled
- **GIVEN** any request body
- **WHEN** `POST /api/ping` is called
- **THEN** `405 Method Not Allowed`

#### Scenario: `GET /api/ping` is disabled
- **GIVEN** any query parameters
- **WHEN** `GET /api/ping` is called
- **THEN** `405 Method Not Allowed`

#### Scenario: `DELETE /api/ping/{id}` is disabled
- **GIVEN** a ping id
- **WHEN** `DELETE /api/ping/{id}` is called
- **THEN**
  - `405 Method Not Allowed`
  - old pings are removed by a scheduled job depending on age, not by an explicit delete

### Requirement: Ping REST API authentication

Endpoints under `/api/ping` SHALL NOT require authentication.
