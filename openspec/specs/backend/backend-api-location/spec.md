# Backend API: Location

The Location domain type and its REST and GraphQL APIs.

### Requirement: Location types SHALL use the location package path

#### Scenario: lib/backend-api Location sources use package path esy.api.location
- **GIVEN** the Location-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.location`

#### Scenario: lib/backend-data Location sources use package path esy.backend.location
- **GIVEN** the Location-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.backend.location`

### Requirement: Location entity

A `Location` is a place where a sale took place.

#### Scenario: property `id`
- **GIVEN** a `Location` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Location`

#### Scenario: property `version`
- **GIVEN** a `Location` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `externalId`
- **GIVEN** a `Location` entity
- **WHEN** property `externalId` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique across persisted locations

### Requirement: Location REST API

Locations are exposed under `/api/location`.

#### Scenario: `POST /api/location` creates a location
- **GIVEN** a JSON body with the mandatory `Location` attributes
- **WHEN** `POST /api/location` is called
- **THEN**
  - `201 Created` on success
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `externalId` is already taken

#### Scenario: `GET /api/location` lists locations
- **GIVEN** zero or more persisted locations
- **WHEN** `GET /api/location` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a paginated, sortable, filterable collection of `Location`

#### Scenario: `GET /api/location/{id}` gets one location
- **GIVEN** a location id
- **WHEN** `GET /api/location/{id}` is called
- **THEN**
  - `200 OK` with that `Location` if it exists
  - `404 Not Found` otherwise

#### Scenario: `PUT /api/location/{id}` replaces a location
- **GIVEN** a JSON body and a location id
- **WHEN** `PUT /api/location/{id}` is called
- **THEN**
  - an existing `Location` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `externalId` is already taken by another location
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/location/{id}` partially updates a location
- **GIVEN** a partial JSON body and an existing location id
- **WHEN** `PATCH /api/location/{id}` is called
- **THEN**
  - only the given fields of that `Location` are updated
  - `200 OK` if updated
  - `404 Not Found` if the location does not exist
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `externalId` is already taken by another location
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `DELETE /api/location/{id}` deletes a location
- **GIVEN** a location id
- **WHEN** `DELETE /api/location/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise

### Requirement: Location REST API authentication

Endpoints under `/api/location` SHALL NOT require authentication.

### Requirement: Location GraphQL API

Locations are exposed through GraphQL queries under `/api/graphql`.

#### Scenario: `countLocation` counts locations
- **GIVEN** zero or more persisted locations
- **WHEN** the GraphQL query `countLocation` is executed
- **THEN** the response data contains the number of `Location` records

#### Scenario: `locationById` gets one location
- **GIVEN** a location id
- **WHEN** the GraphQL query `locationById(id: …)` is executed
- **THEN**
  - the response data contains that `Location` if it exists
  - the response data is `null` for that field otherwise

### Requirement: Location GraphQL API authentication

GraphQL operations for Location SHALL NOT require authentication.
