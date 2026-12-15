# Backend API: Visit

The Visit domain type and its REST and GraphQL APIs.

### Requirement: Visit types SHALL use the clinic package path

#### Scenario: lib/backend-api Visit sources use package path esy.api.clinic
- **GIVEN** the Visit-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.clinic`

#### Scenario: lib/backend-data Visit sources use package path esy.app.clinic
- **GIVEN** the Visit-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.app.clinic`

### Requirement: Visit entity

A `Visit` is an examination of a pet by a vet.
A visit may be created as a placeholder before `pet` or `vet` is known.

#### Scenario: property `id`
- **GIVEN** a `Visit` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Visit`

#### Scenario: property `version`
- **GIVEN** a `Visit` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `date`
- **GIVEN** a `Visit` entity
- **WHEN** property `date` is defined
- **THEN**
  - its type is `LocalDate`
  - it is mandatory
  - REST/JSON uses pattern `yyyy-MM-dd`
  - it MUST be unique together with `pet`

#### Scenario: property `time`
- **GIVEN** a `Visit` entity
- **WHEN** property `time` is defined
- **THEN**
  - its type is `LocalTime`
  - it is optional
  - REST/JSON uses pattern `HH:mm`

#### Scenario: property `text`
- **GIVEN** a `Visit` entity
- **WHEN** property `text` is defined
- **THEN**
  - its type is `String`
  - it is optional
  - it defaults to an empty string for a new visit

#### Scenario: property `billable`
- **GIVEN** a `Visit` entity
- **WHEN** property `billable` is defined
- **THEN**
  - its type is `boolean`
  - it is mandatory
  - it defaults to `false` for a new visit

#### Scenario: property `duration`
- **GIVEN** a `Visit` entity
- **WHEN** property `duration` is defined
- **THEN**
  - its type is `Duration`
  - it is mandatory
  - it defaults to `Duration.ZERO` for a new visit
  - REST/JSON and GraphQL expose it as an ISO-8601 duration string (e.g. `PT30S`, `PT45M`)

#### Scenario: relation `pet`
- **GIVEN** a `Visit` entity
- **WHEN** relation `pet` is defined
- **THEN**
  - its type is `Pet`
  - its cardinality is many-to-one
  - it is optional
  - it is write-only on the Visit REST JSON (set by pet URI)
  - a subsequent `GET` never returns `pet` itself
  - responses expose derived `petItem` and `ownerItem` with related ids and display text

#### Scenario: relation `vet`
- **GIVEN** a `Visit` entity
- **WHEN** relation `vet` is defined
- **THEN**
  - its type is `Vet`
  - its cardinality is many-to-one
  - it is optional
  - it is write-only on the Visit REST JSON (set by vet URI)
  - a subsequent `GET` never returns `vet` itself
  - responses expose derived `vetItem` with that vet's id and display text

### Requirement: Visit REST API

Visits are exposed under `/api/visit`.
Request and response bodies are `application/json` (or `application/hal+json` for collections).

#### Scenario: `GET /api/visit` has no side effects
- **GIVEN** any `GET /api/visit` or `GET /api/visit/{id}` request
- **WHEN** the request is processed
- **THEN** no persisted state changes as a result

#### Scenario: `POST /api/visit` creates a visit
- **GIVEN** a JSON body with at least `date` and optional `time`, `text`, `billable`, `duration`, `pet`, and `vet` URI references
- **WHEN** `POST /api/visit` is called
- **THEN**
  - `201 Created` on success (`Location` header set)
  - `400 Bad Request` if validation fails or a given `pet`/`vet` does not exist, naming the failing field(s) and why
  - `409 Conflict` if the given `pet` already has a visit on that `date`

#### Scenario: `GET /api/visit` lists visits
- **GIVEN** zero or more persisted visits
- **WHEN** `GET /api/visit` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a HAL-style paginated collection
  - `date` matches exactly for one value, as an inclusive range for two values, or as a set for three or more
  - `pet.id`, `pet.owner.id`, and `vet.id` each match by referenced entity id
  - `text` is filterable as a case-insensitive substring or `LIKE` pattern
  - `duration` matches an exact ISO-8601 value
  - without `page`/`size`, the endpoint's default page size and page 0 are used

#### Scenario: `GET /api/visit/{id}` gets one visit
- **GIVEN** a visit id
- **WHEN** `GET /api/visit/{id}` is called
- **THEN**
  - `200 OK` with that `Visit` if it exists, including an `ETag` derived from `version` and `petItem`/`ownerItem`/`vetItem` (not raw relations)
  - `404 Not Found` otherwise

#### Scenario: conditional `GET /api/visit/{id}` returns 304
- **GIVEN** a client holds a visit's current `ETag`
- **WHEN** it sends `GET /api/visit/{id}` with matching `If-None-Match`
- **THEN** the server responds `304 Not Modified`

#### Scenario: `GET /api/visit/{id}/pet` gets a visit's pet
- **GIVEN** a visit id
- **WHEN** `GET /api/visit/{id}/pet` is called
- **THEN**
  - `200 OK` with the full `Pet` if the visit exists and has a pet
  - `404 Not Found` if the visit does not exist or has no pet

#### Scenario: `GET /api/visit/{id}/vet` gets a visit's vet
- **GIVEN** a visit id
- **WHEN** `GET /api/visit/{id}/vet` is called
- **THEN**
  - `200 OK` with the full `Vet` if the visit exists and has a vet
  - `404 Not Found` if the visit does not exist or has no vet

#### Scenario: `PUT /api/visit/{id}` replaces a visit
- **GIVEN** a JSON body and a visit id
- **WHEN** `PUT /api/visit/{id}` is called
- **THEN**
  - an existing `Visit` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if the given `pet` already has a visit on that `date`
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/visit/{id}` partially updates a visit
- **GIVEN** a partial JSON body and an existing visit id
- **WHEN** `PATCH /api/visit/{id}` is called
- **THEN**
  - only the given fields of that `Visit` are updated (JSON Merge Patch), including reassigning `pet` or `vet` alone by URI
  - an omitted property or relation is unchanged
  - `200 OK` if updated
  - `404 Not Found` if the visit does not exist
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if the given `pet` already has a visit on that `date`
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: stale `If-Match` is rejected on Visit writes
- **GIVEN** a client holds a visit's `ETag` from an earlier `GET`
- **AND** that visit has since been modified
- **WHEN** the client sends `PUT`/`PATCH`/`DELETE` with the stale `If-Match`
- **THEN** the server responds `412 Precondition Failed` and does not apply the change

#### Scenario: `DELETE /api/visit/{id}` deletes a visit
- **GIVEN** a visit id
- **WHEN** `DELETE /api/visit/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise
  - `412 Precondition Failed` on a stale `If-Match`

### Requirement: Visit REST API authentication

Endpoints under `/api/visit` SHALL NOT require authentication.

### Requirement: Visit GraphQL API

Visit reads are GraphQL queries only; writes happen through REST.
There is no Visit mutation type and no `visitById` root query.

#### Scenario: `allVisit` lists visits
- **GIVEN** zero or more persisted visits
- **WHEN** the GraphQL query `allVisit` is executed
- **THEN** the response data is a list of `Visit`, or `[]` if none exist (not `null`, not an error)

#### Scenario: `allVisitAt` lists visits on a date
- **GIVEN** a date
- **WHEN** the GraphQL query `allVisitAt(date: …)` is executed
- **THEN** the response data is every matching `Visit` ordered by date ascending, or `[]` if none match

#### Scenario: `allVisitByPetId` lists visits for a pet
- **GIVEN** a pet id
- **WHEN** the GraphQL query `allVisitByPetId(id: …)` is executed
- **THEN** the response data is every matching `Visit` ordered by date ascending, or `[]` if none match

#### Scenario: `allVisitByVetId` lists visits for a vet
- **GIVEN** a vet id
- **WHEN** the GraphQL query `allVisitByVetId(id: …)` is executed
- **THEN** the response data is every matching `Visit` ordered by date ascending, or `[]` if none match

#### Scenario: `Visit.pet` and `Visit.vet` are batch-loaded and nullable
- **GIVEN** a `Visit` selected in a GraphQL operation
- **WHEN** the selection set includes `pet` or `vet`
- **THEN**
  - each relation is resolved via `@BatchMapping`, not one query per visit
  - a visit with no pet or no vet assigned resolves that field as `null`

#### Scenario: GraphQL `duration` is a non-null string
- **GIVEN** the GraphQL schema for `Visit`
- **WHEN** field `duration` is inspected
- **THEN** it is typed `String!` using ISO-8601 duration notation

### Requirement: Visit GraphQL operations SHALL NOT require authentication
