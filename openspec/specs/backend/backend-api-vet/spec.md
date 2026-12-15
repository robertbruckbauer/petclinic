# Backend API: Vet

The Vet domain type and its REST and GraphQL APIs.

### Requirement: Vet types SHALL use the clinic package path

#### Scenario: lib/backend-api Vet sources use package path esy.api.clinic
- **GIVEN** the Vet-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.clinic`

#### Scenario: lib/backend-data Vet sources use package path esy.app.clinic
- **GIVEN** the Vet-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.app.clinic`

### Requirement: Vet entity

A `Vet` is a veterinarian with skills and species they handle.

#### Scenario: property `id`
- **GIVEN** a `Vet` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Vet`

#### Scenario: property `version`
- **GIVEN** a `Vet` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `name`
- **GIVEN** a `Vet` entity
- **WHEN** property `name` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique across persisted vets

#### Scenario: property `allSkill`
- **GIVEN** a `Vet` entity
- **WHEN** property `allSkill` is defined
- **THEN**
  - its type is a sorted unique collection of `String`
  - it may be empty
  - each element MUST NOT be blank or empty
  - duplicate skills are not retained
  - uniqueness within the set is enforced at the application layer

#### Scenario: property `allSpecies`
- **GIVEN** a `Vet` entity
- **WHEN** property `allSpecies` is defined
- **THEN**
  - its type is a sorted unique collection of `String`
  - it may be empty
  - each element MUST NOT be blank or empty
  - duplicate species are not retained
  - uniqueness within the set is enforced at the application layer

### Requirement: VetItem projection

#### Scenario: property `value`
- **GIVEN** a `VetItem`
- **WHEN** property `value` is defined
- **THEN**
  - its type is `UUID`
  - it is the vet's id when present, otherwise `null`

#### Scenario: property `text`
- **GIVEN** a `VetItem`
- **WHEN** property `text` is defined
- **THEN**
  - its type is `String`
  - it is the vet's `name` when present, otherwise empty

### Requirement: Vet REST API

Vets are exposed under `/api/vet`.
Request and response bodies are `application/json` (or `application/hal+json` for collections).

#### Scenario: `GET /api/vet` has no side effects
- **GIVEN** any `GET /api/vet` or `GET /api/vet/{id}` request
- **WHEN** the request is processed
- **THEN** no persisted state changes as a result

#### Scenario: `POST /api/vet` creates a vet
- **GIVEN** a JSON body with the mandatory `Vet` attributes
- **WHEN** `POST /api/vet` is called
- **THEN**
  - `201 Created` on success (`Location` header set)
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken

#### Scenario: `GET /api/vet` lists vets
- **GIVEN** zero or more persisted vets
- **WHEN** `GET /api/vet` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a HAL-style paginated collection
  - `name` is filterable as a case-insensitive substring or `LIKE` pattern
  - `allSkill` and `allSpecies` match a vet that has at least one matching entry
  - without `page`/`size`, the endpoint's default page size and page 0 are used

#### Scenario: `GET /api/vet/{id}` gets one vet
- **GIVEN** a vet id
- **WHEN** `GET /api/vet/{id}` is called
- **THEN**
  - `200 OK` with that `Vet` if it exists, including an `ETag` derived from `version`
  - `404 Not Found` otherwise

#### Scenario: conditional `GET /api/vet/{id}` returns 304
- **GIVEN** a client holds a vet's current `ETag`
- **WHEN** it sends `GET /api/vet/{id}` with matching `If-None-Match`
- **THEN** the server responds `304 Not Modified`

#### Scenario: `GET /api/vet/search/findAllItem` lists vets as items
- **GIVEN** zero or more persisted vets
- **WHEN** `GET /api/vet/search/findAllItem` is called with the same filters as `GET /api/vet`
- **THEN**
  - `200 OK` with `VetItem` elements (`value` = id, `text` = `name`)
  - results are sorted by name and unpaginated

#### Scenario: `PUT /api/vet/{id}` replaces a vet
- **GIVEN** a JSON body and a vet id
- **WHEN** `PUT /api/vet/{id}` is called
- **THEN**
  - an existing `Vet` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another vet
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/vet/{id}` partially updates a vet
- **GIVEN** a partial JSON body and an existing vet id
- **WHEN** `PATCH /api/vet/{id}` is called
- **THEN**
  - only the given fields of that `Vet` are updated (JSON Merge Patch)
  - when `allSkill` or `allSpecies` is included, that collection is replaced wholesale, not merged element-wise
  - an omitted property or collection is unchanged
  - `200 OK` if updated
  - `404 Not Found` if the vet does not exist
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another vet
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: stale `If-Match` is rejected on Vet writes
- **GIVEN** a client holds a vet's `ETag` from an earlier `GET`
- **AND** that vet has since been modified
- **WHEN** the client sends `PUT`/`PATCH`/`DELETE` with the stale `If-Match`
- **THEN** the server responds `412 Precondition Failed` and does not apply the change

#### Scenario: `DELETE /api/vet/{id}` deletes a vet
- **GIVEN** a vet id
- **WHEN** `DELETE /api/vet/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise
  - `412 Precondition Failed` on a stale `If-Match`

### Requirement: Vet REST API authentication

Endpoints under `/api/vet` SHALL NOT require authentication.

### Requirement: Vet GraphQL API

Vet reads are GraphQL queries only; writes happen through REST.
There is no Vet mutation type.

#### Scenario: `allVet` lists vets
- **GIVEN** zero or more persisted vets
- **WHEN** the GraphQL query `allVet` is executed
- **THEN** the response data is a list of `Vet`, or `[]` if none exist (not `null`, not an error)

#### Scenario: `vetById` gets one vet
- **GIVEN** a vet id
- **WHEN** the GraphQL query `vetById(id: …)` is executed
- **THEN**
  - the response data contains that `Vet` if it exists
  - the response data is `null` for that field if the id is unknown (not an error)

#### Scenario: `vetByName` gets one vet by name
- **GIVEN** a vet name
- **WHEN** the GraphQL query `vetByName(name: …)` is executed
- **THEN**
  - the response data contains that `Vet` on exact, case-sensitive name match
  - the response data is `null` for that field otherwise

### Requirement: Vet GraphQL operations SHALL NOT require authentication
