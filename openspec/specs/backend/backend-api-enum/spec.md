# Backend API: Enum

The Enum domain type and its REST and GraphQL APIs for shared picklists.
Enum endpoints do not use `ETag` / `If-Match` concurrency control.

### Requirement: Enum types SHALL use the basis package path

#### Scenario: lib/backend-api Enum sources use package path esy.api.basis
- **GIVEN** the Enum-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.basis`

#### Scenario: lib/backend-data Enum sources use package path esy.app.basis
- **GIVEN** the Enum-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.app.basis`

### Requirement: Enum entity

An `Enum` item is one entry in a picklist category (`art`).

#### Scenario: property `id`
- **GIVEN** an `Enum` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Enum`

#### Scenario: property `version`
- **GIVEN** an `Enum` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is NOT used for REST `If-Match`/`ETag` concurrency control on Enum endpoints

#### Scenario: property `art`
- **GIVEN** an `Enum` entity
- **WHEN** property `art` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it is set once at creation and never changed via REST update

#### Scenario: property `code`
- **GIVEN** an `Enum` entity
- **WHEN** property `code` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it MUST be zero or positive
  - it MUST be unique together with `art`
  - it is set once at creation and never changed via REST update

#### Scenario: property `name`
- **GIVEN** an `Enum` entity
- **WHEN** property `name` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique together with `art`

#### Scenario: property `text`
- **GIVEN** an `Enum` entity
- **WHEN** property `text` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

### Requirement: Enum REST API

Enum picklist items are exposed under `/api/enum/{art}`.
Collection listing does not accept filter, sort, or pagination parameters.
Request and response bodies are `application/json`.

#### Scenario: `GET /api/enum/{art}` has no side effects
- **GIVEN** any `GET /api/enum/{art}` request
- **WHEN** the request is processed
- **THEN** no persisted state changes as a result

#### Scenario: `POST /api/enum/{art}` creates a picklist item
- **GIVEN** a JSON body with `code`, `name`, and `text` for the given `art`
- **WHEN** `POST /api/enum/{art}` is called
- **THEN**
  - `201 Created` on success
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `code` or `name` is already taken within that `art`

#### Scenario: `GET /api/enum/{art}` lists a picklist category
- **GIVEN** zero or more persisted items for the given `art`
- **WHEN** `GET /api/enum/{art}` is called
- **THEN**
  - `200 OK` with every item for that `art`, ordered by `code`
  - the result set is unfiltered, unsorted by query parameters, and unpaginated
  - the list may be empty

#### Scenario: `PUT /api/enum/{art}/{code}` updates a picklist item
- **GIVEN** a JSON body with `name` and `text` for an existing `art`/`code`
- **WHEN** `PUT /api/enum/{art}/{code}` is called
- **THEN**
  - only an existing item is updated (`art`/`code` cannot be changed; no create-on-missing)
  - `200 OK` if updated
  - `404 Not Found` if no item exists at that `art`/`code`
  - `400 Bad Request` if validation fails, naming the failing field(s) and why
  - `409 Conflict` if `name` is already taken by another item in the same `art`

#### Scenario: `DELETE /api/enum/{art}/{code}` deletes a picklist item
- **GIVEN** an `art` and `code`
- **WHEN** `DELETE /api/enum/{art}/{code}` is called
- **THEN**
  - `200 OK` with the deleted item if it existed
  - `404 Not Found` otherwise

### Requirement: Enum REST API authentication

Endpoints under `/api/enum` SHALL NOT require authentication.

### Requirement: Enum GraphQL API

Enum reads are GraphQL queries only; create/update/delete remain REST-only.
There is no Enum mutation type.

#### Scenario: `allEnum` lists a picklist category
- **GIVEN** an `art` argument
- **WHEN** the GraphQL query `allEnum(art: …)` is executed
- **THEN** the response data is every matching item ordered by `code`, or `[]` if none exist (not `null`, not an error)

#### Scenario: GraphQL `code` is typed as Int
- **GIVEN** the GraphQL schema for `Enum`
- **WHEN** field `code` is inspected
- **THEN**
  - it is typed `Int!` (signed 32-bit)
  - the underlying value is a 64-bit `Long`
  - a `code` beyond 2,147,483,647 would fail to serialize

### Requirement: Enum GraphQL operations SHALL NOT require authentication
