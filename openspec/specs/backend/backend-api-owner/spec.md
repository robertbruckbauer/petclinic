# Backend API: Owner

The Owner domain type and its REST and GraphQL APIs.

### Requirement: Owner types SHALL use the client package path

#### Scenario: lib/backend-api Owner sources use package path esy.api.client
- **GIVEN** the Owner-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.client`

#### Scenario: lib/backend-data Owner sources use package path esy.app.client
- **GIVEN** the Owner-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.app.client`

### Requirement: Owner entity

An `Owner` is a pet owner acting as a client of the clinic.

#### Scenario: property `id`
- **GIVEN** an `Owner` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Owner`

#### Scenario: property `version`
- **GIVEN** an `Owner` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `name`
- **GIVEN** an `Owner` entity
- **WHEN** property `name` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique across persisted owners

#### Scenario: property `title`
- **GIVEN** an `Owner` entity
- **WHEN** property `title` is defined
- **THEN**
  - its type is `String`
  - it is optional (`null` means no title)
  - when set, it MUST NOT be blank or empty

#### Scenario: property `address`
- **GIVEN** an `Owner` entity
- **WHEN** property `address` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: property `contact`
- **GIVEN** an `Owner` entity
- **WHEN** property `contact` is defined
- **THEN**
  - its type is `String`
  - it is mandatory (never `null`)
  - it MAY be blank or empty
  - an empty string means no contact given

#### Scenario: relation `allPet`
- **GIVEN** an `Owner` entity
- **WHEN** relation `allPet` is defined
- **THEN**
  - its type is a set of `Pet`
  - its cardinality is one-to-many
  - it may be empty
  - it is write-only on the Owner REST JSON (set by pet URI references)
  - a subsequent `GET` never returns `allPet` itself
  - responses expose derived `allPetItem` with each related pet's id and display text

### Requirement: OwnerItem projection

#### Scenario: property `value`
- **GIVEN** an `OwnerItem`
- **WHEN** property `value` is defined
- **THEN**
  - its type is `UUID`
  - it is the owner's id when present, otherwise `null`

#### Scenario: property `text`
- **GIVEN** an `OwnerItem`
- **WHEN** property `text` is defined
- **THEN**
  - its type is `String`
  - it is the owner's `name` when present, otherwise empty

### Requirement: Owner REST API

Owners are exposed under `/api/owner`.
Request and response bodies are `application/json` (or `application/hal+json` for collections).

#### Scenario: `GET /api/owner` has no side effects
- **GIVEN** any `GET /api/owner` or `GET /api/owner/{id}` request
- **WHEN** the request is processed
- **THEN** no persisted state changes as a result

#### Scenario: `POST /api/owner` creates an owner
- **GIVEN** a JSON body with the mandatory `Owner` attributes
- **WHEN** `POST /api/owner` is called
- **THEN**
  - `201 Created` on success (`Location` header set)
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken

#### Scenario: `GET /api/owner` lists owners
- **GIVEN** zero or more persisted owners
- **WHEN** `GET /api/owner` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a HAL-style paginated collection (`_embedded`, `page: {size, totalElements, totalPages, number}`)
  - `name`, `address`, and `contact` are each filterable as a case-insensitive substring or `LIKE` pattern
  - without `page`/`size`, the endpoint's default page size and page 0 are used

#### Scenario: filtering owners by name is case-insensitive
- **GIVEN** owners named "Max Mustermann" and "Erika Musterfrau"
- **WHEN** `GET /api/owner?name=Max` is requested
- **THEN** only "Max Mustermann" is returned, regardless of case

#### Scenario: `GET /api/owner/{id}` gets one owner
- **GIVEN** an owner id
- **WHEN** `GET /api/owner/{id}` is called
- **THEN**
  - `200 OK` with that `Owner` if it exists, including an `ETag` derived from `version`
  - `404 Not Found` otherwise

#### Scenario: conditional `GET /api/owner/{id}` returns 304
- **GIVEN** a client holds an owner's current `ETag`
- **WHEN** it sends `GET /api/owner/{id}` with matching `If-None-Match`
- **THEN** the server responds `304 Not Modified`

#### Scenario: `GET /api/owner/search/findAllItem` lists owners as items
- **GIVEN** zero or more persisted owners
- **WHEN** `GET /api/owner/search/findAllItem` is called with the same filters as `GET /api/owner`
- **THEN**
  - `200 OK` with `OwnerItem` elements (`value` = id, `text` = `name`)
  - results are sorted by name and unpaginated

#### Scenario: `PUT /api/owner/{id}` replaces an owner
- **GIVEN** a JSON body and an owner id
- **WHEN** `PUT /api/owner/{id}` is called
- **THEN**
  - an existing `Owner` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another owner
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/owner/{id}` partially updates an owner
- **GIVEN** a partial JSON body and an existing owner id
- **WHEN** `PATCH /api/owner/{id}` is called
- **THEN**
  - only the given fields of that `Owner` are updated (JSON Merge Patch)
  - an omitted property, collection, or relation is unchanged
  - when `allPet` is included, it is replaced wholesale, not merged element-wise
  - `200 OK` if updated
  - `404 Not Found` if the owner does not exist
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another owner
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: stale `If-Match` is rejected on Owner writes
- **GIVEN** a client holds an owner's `ETag` from an earlier `GET`
- **AND** that owner has since been modified
- **WHEN** the client sends `PUT`/`PATCH`/`DELETE` with the stale `If-Match`
- **THEN** the server responds `412 Precondition Failed` and does not apply the change

#### Scenario: `DELETE /api/owner/{id}` deletes an owner
- **GIVEN** an owner id
- **WHEN** `DELETE /api/owner/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise
  - `412 Precondition Failed` on a stale `If-Match`

### Requirement: Owner REST API authentication

Endpoints under `/api/owner` SHALL NOT require authentication.

### Requirement: Owner GraphQL API

Owner reads are GraphQL queries only; writes happen through REST.
There is no Owner mutation type.

#### Scenario: `allOwner` lists owners
- **GIVEN** zero or more persisted owners
- **WHEN** the GraphQL query `allOwner` is executed
- **THEN** the response data is a list of `Owner`, or `[]` if none exist (not `null`, not an error)

#### Scenario: `ownerById` gets one owner
- **GIVEN** an owner id
- **WHEN** the GraphQL query `ownerById(id: …)` is executed
- **THEN**
  - the response data contains that `Owner` if it exists
  - the response data is `null` for that field if the id is unknown (not an error)

#### Scenario: `ownerByName` gets one owner by name
- **GIVEN** an owner name
- **WHEN** the GraphQL query `ownerByName(name: …)` is executed
- **THEN**
  - the response data contains that `Owner` on exact, case-sensitive name match
  - the response data is `null` for that field otherwise

#### Scenario: `Owner.allPet` is batch-loaded
- **GIVEN** an `Owner` selected in a GraphQL operation
- **WHEN** the selection set includes `allPet`
- **THEN** the relation is resolved via `@BatchMapping`, not one query per owner

#### Scenario: GraphQL `title` is optional
- **GIVEN** the GraphQL schema for `Owner`
- **WHEN** field `title` is inspected
- **THEN** it is typed `String` (nullable); absence/`null` means no title

#### Scenario: GraphQL `contact` is nullable but never absent in data
- **GIVEN** the GraphQL schema for `Owner`
- **WHEN** field `contact` is inspected
- **THEN**
  - it is typed `String` (nullable)
  - the underlying value defaults to an empty string and is never `null`
  - treat an empty string, not `null`, as "no contact given"

### Requirement: Owner GraphQL operations SHALL NOT require authentication
