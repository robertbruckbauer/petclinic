# Backend API: Product

The Product domain type and its REST and GraphQL APIs.

### Requirement: Product types SHALL use the product package path

#### Scenario: lib/backend-api Product sources use package path esy.api.product
- **GIVEN** the Product-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.product`

#### Scenario: lib/backend-data Product sources use package path esy.backend.product
- **GIVEN** the Product-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.backend.product`

### Requirement: Product entity

A `Product` is an element of a `Sale`.

#### Scenario: property `id`
- **GIVEN** a `Product` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Product`

#### Scenario: property `version`
- **GIVEN** a `Product` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `rank`
- **GIVEN** a `Product` entity
- **WHEN** property `rank` is defined
- **THEN**
  - its type is `int`
  - it is mandatory
  - it is the zero-based position of that `Product` within its `Sale`

#### Scenario: property `amount`
- **GIVEN** a `Product` entity
- **WHEN** property `amount` is defined
- **THEN**
  - its type is `int`
  - it is mandatory
  - it MUST NOT be zero or negative

#### Scenario: changing `amount` recalculates `Sale.priceTotal` in the same transaction
- **GIVEN** a persisted `Product` linked to a `Sale`
- **WHEN** `Product.amount` is changed via REST PUT or PATCH (or via `setAmount` then repository save)
- **THEN**
  - a `SaleTotalPriceEvent` with that sale's id is published inside the repository save transaction
  - that sale's `priceTotal` is recalculated for that event in the same transaction
  - if that sibling update fails, the product change is rolled back with it

#### Scenario: property `price`
- **GIVEN** a `Product` entity
- **WHEN** property `price` is defined
- **THEN**
  - its type is `Price`
  - it is a mandatory embedding
  - its properties MUST satisfy the Price embedded class requirement
  - its `value` MUST NOT be negative
  - its `currency` MUST be EUR (`Currency.getInstance("EUR")`)
  - Bean Validation for those use-site constraints is applied on the owning `Product`
  - it is readable and writable on the Product REST and GraphQL APIs
  - it is independent of `priceLocal` (no foreign-exchange conversion between them)

#### Scenario: changing `price` recalculates `Sale.priceTotal` in the same transaction
- **GIVEN** a persisted `Product` linked to a `Sale`
- **WHEN** `Product.price` is changed via REST PUT or PATCH (or via `setPrice` then repository save)
- **THEN**
  - a `SaleTotalPriceEvent` with that sale's id is published inside the repository save transaction
  - that sale's `priceTotal` is recalculated for that event in the same transaction
  - if that sibling update fails, the product change is rolled back with it

#### Scenario: property `priceLocal`
- **GIVEN** a `Product` entity
- **WHEN** property `priceLocal` is defined
- **THEN**
  - its type is `Price`
  - it is a mandatory embedding
  - its properties MUST satisfy the Price embedded class requirement
  - its `value` MUST be strictly positive
  - its `currency` MUST be a non-null valid `Currency` (any ISO 4217 currency)
  - Bean Validation for those use-site constraints is applied on the owning `Product`
  - it is readable and writable on the Product REST and GraphQL APIs
  - it is independent of `price` (no foreign-exchange conversion between them)

#### Scenario: property `externalId`
- **GIVEN** a `Product` entity
- **WHEN** property `externalId` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: relation `sale`
- **GIVEN** a `Product` entity
- **WHEN** relation `sale` is defined
- **THEN**
  - its type is `Sale`
  - its cardinality is many-to-one
  - it is mandatory

#### Scenario: creating a product recalculates `Sale.priceTotal` in the same transaction
- **GIVEN** a new `Product` attached to a persisted `Sale`
- **WHEN** that product is created via REST POST or GraphQL `createSale` (or via `setSale` on a not-yet-persisted product then repository save)
- **THEN**
  - a `SaleTotalPriceEvent` with that sale's id is published inside the repository save transaction
  - that sale's `priceTotal` is recalculated for that event in the same transaction
  - if that sibling update fails, the product create is rolled back with it

#### Scenario: deleting a product recalculates `Sale.priceTotal` in the same transaction
- **GIVEN** a persisted `Product` linked to a `Sale`
- **WHEN** that product is deleted via REST DELETE (or repository delete), including orphan-removal from the sale
- **THEN**
  - a `SaleTotalPriceEvent` with that sale's id is published inside the repository delete or parent save transaction
  - that sale's `priceTotal` is recalculated for that event in the same transaction
  - if that sibling update fails, the product delete is rolled back with it

### Requirement: Product REST API

Products are exposed under `/api/product`.

#### Scenario: `POST /api/product` creates a product
- **GIVEN** a JSON body with the mandatory `Product` attributes
- **WHEN** `POST /api/product` is called
- **THEN**
  - `201 Created` on success
  - `400 Bad Request` if validation fails

#### Scenario: `GET /api/product` lists products
- **GIVEN** zero or more persisted products
- **WHEN** `GET /api/product` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a paginated, sortable, filterable collection of `Product`

#### Scenario: `GET /api/product/{id}` gets one product
- **GIVEN** a product id
- **WHEN** `GET /api/product/{id}` is called
- **THEN**
  - `200 OK` with that `Product` if it exists
  - `404 Not Found` otherwise

#### Scenario: `PUT /api/product/{id}` replaces a product
- **GIVEN** a JSON body and a product id
- **WHEN** `PUT /api/product/{id}` is called
- **THEN**
  - an existing `Product` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/product/{id}` partially updates a product
- **GIVEN** a partial JSON body and an existing product id
- **WHEN** `PATCH /api/product/{id}` is called
- **THEN**
  - only the given fields of that `Product` are updated
  - `200 OK` if updated
  - `404 Not Found` if the product does not exist
  - `400 Bad Request` if validation fails
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `DELETE /api/product/{id}` deletes a product
- **GIVEN** a product id
- **WHEN** `DELETE /api/product/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise

### Requirement: Product REST API authentication

Endpoints under `/api/product` SHALL NOT require authentication.

### Requirement: Product GraphQL type

The `Product` GraphQL type exposes `id`, `rank`, `amount`, `price`, `priceLocal`, `externalId`, and `sale`.
There are no root GraphQL Query operations for Product (`allProduct` list query, `countProduct`, and `productById` MUST NOT exist).

#### Scenario: no root Query for Product
- **GIVEN** the GraphQL schema
- **WHEN** root Query fields are inspected
- **THEN**
  - there is no root field that lists all products by themselves
  - there is no root field `countProduct`
  - there is no root field `productById`
