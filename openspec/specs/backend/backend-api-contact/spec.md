# Backend API: Contact

The Contact domain type and its REST and GraphQL APIs.

### Requirement: Contact types SHALL use the contact package path

#### Scenario: lib/backend-api Contact sources use package path esy.api.contact
- **GIVEN** the Contact-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.contact`

#### Scenario: lib/backend-data Contact sources use package path esy.backend.contact
- **GIVEN** the Contact-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.backend.contact`

### Requirement: Contact entity

A `Contact` is a person or organization that can be reached.

#### Scenario: property `id`
- **GIVEN** a `Contact` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Contact`

#### Scenario: property `version`
- **GIVEN** a `Contact` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `name`
- **GIVEN** a `Contact` entity
- **WHEN** property `name` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique across persisted contacts

#### Scenario: property `title`
- **GIVEN** a `Contact` entity
- **WHEN** property `title` is defined
- **THEN**
  - its type is `String`
  - it is optional
  - when set, it MUST NOT be blank or empty

#### Scenario: property `address`
- **GIVEN** a `Contact` entity
- **WHEN** property `address` is defined
- **THEN**
  - its type is `Address`
  - it is an embedded class
  - it is optional
  - when set, its properties MUST satisfy the Address embedded class requirement

### Requirement: Contact REST API

Contacts are exposed under `/api/contact`.

#### Scenario: `POST /api/contact` creates a contact
- **GIVEN** a JSON body with the mandatory `Contact` attributes
- **WHEN** `POST /api/contact` is called
- **THEN**
  - `201 Created` on success
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `name` is already taken

#### Scenario: `GET /api/contact` lists contacts
- **GIVEN** zero or more persisted contacts
- **WHEN** `GET /api/contact` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a paginated, sortable, filterable collection of `Contact`

#### Scenario: `GET /api/contact/{id}` gets one contact
- **GIVEN** a contact id
- **WHEN** `GET /api/contact/{id}` is called
- **THEN**
  - `200 OK` with that `Contact` if it exists
  - `404 Not Found` otherwise

#### Scenario: `PUT /api/contact/{id}` replaces a contact
- **GIVEN** a JSON body and a contact id
- **WHEN** `PUT /api/contact/{id}` is called
- **THEN**
  - an existing `Contact` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `name` is already taken by another contact
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/contact/{id}` partially updates a contact
- **GIVEN** a partial JSON body and an existing contact id
- **WHEN** `PATCH /api/contact/{id}` is called
- **THEN**
  - only the given fields of that `Contact` are updated
  - `200 OK` if updated
  - `404 Not Found` if the contact does not exist
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `name` is already taken by another contact
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `DELETE /api/contact/{id}` deletes a contact
- **GIVEN** a contact id
- **WHEN** `DELETE /api/contact/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise

### Requirement: Contact REST API authentication

Endpoints under `/api/contact` SHALL NOT require authentication.

### Requirement: Contact GraphQL API

Contacts are exposed through GraphQL queries under `/api/graphql`.

#### Scenario: `countContact` counts contacts
- **GIVEN** zero or more persisted contacts
- **WHEN** the GraphQL query `countContact` is executed
- **THEN** the response data contains the number of `Contact` records

#### Scenario: `allContactByTitle` lists contacts by title
- **GIVEN** a title and zero or more persisted contacts with that title
- **WHEN** the GraphQL query `allContactByTitle(title: …)` is executed
- **THEN** the response data contains the matching `Contact` records sorted by `name` ascending

#### Scenario: `contactById` gets one contact
- **GIVEN** a contact id
- **WHEN** the GraphQL query `contactById(id: …)` is executed
- **THEN**
  - the response data contains that `Contact` if it exists
  - the response data is `null` for that field otherwise

#### Scenario: `contactByName` gets one contact by name
- **GIVEN** a contact name
- **WHEN** the GraphQL query `contactByName(name: …)` is executed
- **THEN**
  - the response data contains that `Contact` if it exists
  - the response data is `null` for that field otherwise

### Requirement: Contact GraphQL API authentication

GraphQL operations for Contact SHALL NOT require authentication.
