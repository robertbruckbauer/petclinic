# Backend API: Pet

The Pet domain type and its REST and GraphQL APIs.

### Requirement: Pet types SHALL use the client package path

#### Scenario: lib/backend-api Pet sources use package path esy.api.client
- **GIVEN** the Pet-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.client`

#### Scenario: lib/backend-data Pet sources use package path esy.app.client
- **GIVEN** the Pet-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.app.client`

### Requirement: Pet entity

A `Pet` belongs to exactly one `Owner`.

#### Scenario: property `id`
- **GIVEN** a `Pet` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Pet`

#### Scenario: property `version`
- **GIVEN** a `Pet` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `name`
- **GIVEN** a `Pet` entity
- **WHEN** property `name` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique together with `owner` (not globally)

#### Scenario: property `born`
- **GIVEN** a `Pet` entity
- **WHEN** property `born` is defined
- **THEN**
  - its type is `LocalDate`
  - it is mandatory
  - REST/JSON uses pattern `yyyy-MM-dd`

#### Scenario: property `species`
- **GIVEN** a `Pet` entity
- **WHEN** property `species` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: property `sex`
- **GIVEN** a `Pet` entity
- **WHEN** property `sex` is defined
- **THEN**
  - its type is `Sex`
  - it is mandatory
  - its values MUST satisfy the Sex enumeration requirement in `backend-api-shared`

#### Scenario: relation `owner`
- **GIVEN** a `Pet` entity
- **WHEN** relation `owner` is defined
- **THEN**
  - its type is `Owner`
  - its cardinality is many-to-one
  - it is mandatory
  - it is write-only on the Pet REST JSON (set by owner URI)
  - a subsequent `GET` never returns `owner` itself
  - responses expose derived `ownerItem` with that owner's id and display text

### Requirement: PetItem projection

#### Scenario: property `value`
- **GIVEN** a `PetItem`
- **WHEN** property `value` is defined
- **THEN**
  - its type is `UUID`
  - it is the pet's id when present, otherwise `null`

#### Scenario: property `text`
- **GIVEN** a `PetItem`
- **WHEN** property `text` is defined
- **THEN**
  - its type is `String`
  - it is `"<species> '<name>'"` when present, otherwise empty

### Requirement: Pet REST API

Pets are exposed under `/api/pet`.
Request and response bodies are `application/json` (or `application/hal+json` for collections).

#### Scenario: `GET /api/pet` has no side effects
- **GIVEN** any `GET /api/pet` or `GET /api/pet/{id}` request
- **WHEN** the request is processed
- **THEN** no persisted state changes as a result

#### Scenario: `POST /api/pet` creates a pet
- **GIVEN** a JSON body with the mandatory `Pet` attributes including an `owner` URI reference
- **WHEN** `POST /api/pet` is called
- **THEN**
  - `201 Created` on success (`Location` header set)
  - `400 Bad Request` if validation fails or `owner` references an entity that does not exist, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another pet of the same owner

#### Scenario: `GET /api/pet` lists pets
- **GIVEN** zero or more persisted pets
- **WHEN** `GET /api/pet` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a HAL-style paginated collection
  - `name`, `species`, and `owner.name` are each filterable as a case-insensitive substring or `LIKE` pattern
  - `sex` matches its exact code (`M` or `F`)
  - without `page`/`size`, the endpoint's default page size and page 0 are used

#### Scenario: `GET /api/pet/{id}` gets one pet
- **GIVEN** a pet id
- **WHEN** `GET /api/pet/{id}` is called
- **THEN**
  - `200 OK` with that `Pet` if it exists, including an `ETag` derived from `version` and `ownerItem` (not `owner`)
  - `404 Not Found` otherwise

#### Scenario: conditional `GET /api/pet/{id}` returns 304
- **GIVEN** a client holds a pet's current `ETag`
- **WHEN** it sends `GET /api/pet/{id}` with matching `If-None-Match`
- **THEN** the server responds `304 Not Modified`

#### Scenario: `GET /api/pet/search/findAllItem` lists pets as items
- **GIVEN** zero or more persisted pets
- **WHEN** `GET /api/pet/search/findAllItem` is called with the same filters as `GET /api/pet`
- **THEN**
  - `200 OK` with `PetItem` elements
  - results are sorted by name and unpaginated

#### Scenario: `GET /api/pet/{id}/owner` gets a pet's owner
- **GIVEN** a pet id
- **WHEN** `GET /api/pet/{id}/owner` is called
- **THEN**
  - `200 OK` with the full `Owner` if the pet exists
  - `404 Not Found` otherwise

#### Scenario: `PUT /api/pet/{id}` replaces a pet
- **GIVEN** a JSON body and a pet id
- **WHEN** `PUT /api/pet/{id}` is called
- **THEN**
  - an existing `Pet` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another pet of the same owner
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/pet/{id}` partially updates a pet
- **GIVEN** a partial JSON body and an existing pet id
- **WHEN** `PATCH /api/pet/{id}` is called
- **THEN**
  - only the given fields of that `Pet` are updated (JSON Merge Patch), including reassigning `owner` alone by URI
  - an omitted property or relation is unchanged
  - `200 OK` if updated
  - `404 Not Found` if the pet does not exist
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another pet of the same owner
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: stale `If-Match` is rejected on Pet writes
- **GIVEN** a client holds a pet's `ETag` from an earlier `GET`
- **AND** that pet has since been modified
- **WHEN** the client sends `PUT`/`PATCH`/`DELETE` with the stale `If-Match`
- **THEN** the server responds `412 Precondition Failed` and does not apply the change

#### Scenario: `DELETE /api/pet/{id}` deletes a pet
- **GIVEN** a pet id
- **WHEN** `DELETE /api/pet/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise
  - `412 Precondition Failed` on a stale `If-Match`

### Requirement: Pet REST API authentication

Endpoints under `/api/pet` SHALL NOT require authentication.

### Requirement: Pet GraphQL API

Pet reads are GraphQL queries only; writes happen through REST.
There is no Pet mutation type.

#### Scenario: `allPet` lists pets
- **GIVEN** zero or more persisted pets
- **WHEN** the GraphQL query `allPet` is executed
- **THEN** the response data is a list of `Pet`, or `[]` if none exist (not `null`, not an error)

#### Scenario: `petById` gets one pet
- **GIVEN** a pet id
- **WHEN** the GraphQL query `petById(id: …)` is executed
- **THEN**
  - the response data contains that `Pet` if it exists
  - the response data is `null` for that field if the id is unknown (not an error)

#### Scenario: `Pet.owner` is batch-loaded
- **GIVEN** a `Pet` selected in a GraphQL operation
- **WHEN** the selection set includes `owner`
- **THEN** the relation is resolved via `@BatchMapping`, not one query per pet

### Requirement: Pet GraphQL operations SHALL NOT require authentication
