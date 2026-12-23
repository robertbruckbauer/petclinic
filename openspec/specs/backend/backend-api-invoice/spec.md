# Backend API: Invoice

The Invoice domain type and its REST and GraphQL APIs.

### Requirement: Invoice types SHALL use the invoice package path

#### Scenario: lib/backend-api Invoice sources use package path esy.api.invoice
- **GIVEN** the Invoice-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.invoice`

#### Scenario: lib/backend-data Invoice sources use package path esy.backend.invoice
- **GIVEN** the Invoice-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.backend.invoice`

### Requirement: Invoice entity

An `Invoice` is an exclusive child of a `Sale`.

#### Scenario: property `id`
- **GIVEN** an `Invoice` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Invoice`

#### Scenario: property `version`
- **GIVEN** an `Invoice` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `title`
- **GIVEN** an `Invoice` entity
- **WHEN** property `title` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: relation `sale`
- **GIVEN** an `Invoice` entity
- **WHEN** relation `sale` is defined
- **THEN**
  - its type is `Sale`
  - its cardinality is one-to-one
  - it is mandatory
  - it is the owning side of a bi-directional association with `Sale.invoice`
  - each `Sale` has at most one `Invoice`

#### Scenario: removing an invoice on a sale fails
- **GIVEN** a `Sale` that has an `Invoice`
- **WHEN** `Invoice.removeSale` is called
- **THEN**
  - an `UnsupportedOperationException` is thrown

#### Scenario: relation `recipient`
- **GIVEN** an `Invoice` entity
- **WHEN** relation `recipient` is defined
- **THEN**
  - its type is `Contact`
  - its cardinality is many-to-one
  - it is mandatory
  - the same `Contact` MAY be referenced by more than one `Invoice`

### Requirement: Invoice REST API

Invoices are exposed under `/api/invoice`.

#### Scenario: `POST /api/invoice` creates an invoice
- **GIVEN** a JSON body with the mandatory `Invoice` attributes
- **WHEN** `POST /api/invoice` is called
- **THEN**
  - `201 Created` on success
  - `400 Bad Request` if validation fails
  - `409 Conflict` if the given `Sale` already has an `Invoice`

#### Scenario: `GET /api/invoice` lists invoices
- **GIVEN** zero or more persisted invoices
- **WHEN** `GET /api/invoice` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a paginated, sortable, filterable collection of `Invoice`

#### Scenario: `GET /api/invoice/{id}` gets one invoice
- **GIVEN** an invoice id
- **WHEN** `GET /api/invoice/{id}` is called
- **THEN**
  - `200 OK` with that `Invoice` if it exists
  - `404 Not Found` otherwise

#### Scenario: `PUT /api/invoice/{id}` replaces an invoice
- **GIVEN** a JSON body and an invoice id
- **WHEN** `PUT /api/invoice/{id}` is called
- **THEN**
  - an existing `Invoice` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails
  - `409 Conflict` if the given `Sale` already has another `Invoice`
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/invoice/{id}` partially updates an invoice
- **GIVEN** a partial JSON body and an existing invoice id
- **WHEN** `PATCH /api/invoice/{id}` is called
- **THEN**
  - only the given fields of that `Invoice` are updated
  - `200 OK` if updated
  - `404 Not Found` if the invoice does not exist
  - `400 Bad Request` if validation fails
  - `409 Conflict` if the given `Sale` already has another `Invoice`
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `DELETE /api/invoice/{id}` deletes an invoice
- **GIVEN** an invoice id
- **WHEN** `DELETE /api/invoice/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise

### Requirement: Invoice REST API authentication

Endpoints under `/api/invoice` SHALL NOT require authentication.

### Requirement: Invoice GraphQL type

The `Invoice` GraphQL type exposes `id`, `title`, `sale`, and `recipient`.
There are no root GraphQL Query operations for Invoice (`allInvoice` list query, `countInvoice`, and `invoiceById` MUST NOT exist).

#### Scenario: no root Query for Invoice
- **GIVEN** the GraphQL schema
- **WHEN** root Query fields are inspected
- **THEN**
  - there is no root field that lists all invoices by themselves
  - there is no root field `countInvoice`
  - there is no root field `invoiceById`

### Requirement: Invoice GraphQL mutation attachInvoice

Invoices are attached to an existing `Sale` through the GraphQL mutation `attachInvoice` under `/api/graphql`.

#### Scenario: `attachInvoice` creates an invoice for a sale with a recipient in one transaction
- **GIVEN** a `saleId` and an `AttachInvoiceInput` with mandatory non-blank `title` and a `recipient` input
- **WHEN** the GraphQL mutation `attachInvoice(saleId: …, input: …)` is executed
- **THEN**
  - a new `Invoice` is created and attached to that `Sale`
  - the mutation fails if no `Sale` exists for `saleId`
  - the mutation fails if that `Sale` already has an `Invoice`
  - the mutation fails if `title` is blank or empty
  - if `recipient.id` is absent, a new `Contact` is created from the input properties
  - if `recipient.id` is absent and `recipient.address` is set, that value is a pipe-delimited string parsed into the new `Contact` address
  - if `recipient.id` is present, that existing `Contact` is loaded and not updated
  - if `recipient.id` is present, `recipient.address` is ignored
  - if `recipient.id` is present but no such `Contact` exists, the mutation fails
  - the mutation fails if the contact cannot be created due to constraints
  - when `recipient.id` is absent, `recipient.name` is required and MUST NOT be blank or empty
  - the sale load, the recipient resolve-or-create, and the invoice create run in one database transaction
  - the created `Invoice` references that `Sale` as its `sale`
  - the created `Invoice` references that resolved or created `Contact` as its `recipient`
  - the response payload contains the sale identifier as `saleId` and the resolved or created contact identifier as `recipientId`

### Requirement: Invoice GraphQL API authentication

GraphQL operations for Invoice SHALL NOT require authentication.
