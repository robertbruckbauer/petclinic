# Backend API: Sale

The Sale domain type and its REST and GraphQL APIs.

### Requirement: Sale types SHALL use the retail package path

#### Scenario: lib/backend-api Sale sources use package path esy.api.retail
- **GIVEN** the Sale-related Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.retail`

#### Scenario: lib/backend-data Sale sources use package path esy.app.retail
- **GIVEN** the Sale-related Java sources in `lib/backend-data` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.app.retail`

### Requirement: Sale entity

A `Sale` is one paid basket.

#### Scenario: property `id`
- **GIVEN** a `Sale` entity
- **WHEN** property `id` is defined
- **THEN**
  - its type is `UUID`
  - it is mandatory
  - it uniquely identifies that `Sale`

#### Scenario: property `version`
- **GIVEN** a `Sale` entity
- **WHEN** property `version` is defined
- **THEN**
  - its type is `Long`
  - it is mandatory
  - it is used for optimistic concurrency control via `ETag` / `If-Match`

#### Scenario: property `externalId`
- **GIVEN** a `Sale` entity
- **WHEN** property `externalId` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty
  - it MUST be unique across persisted sales

#### Scenario: property `cancelled`
- **GIVEN** a `Sale` entity
- **WHEN** property `cancelled` is defined
- **THEN**
  - its type is `boolean`
  - it is mandatory
  - it defaults to `false` for a new sale
  - `true` means the sale is cancelled: it is no longer active and its products are no longer valid
  - `false` means the sale is still active

#### Scenario: property `priceTotal`
- **GIVEN** a `Sale` entity
- **WHEN** property `priceTotal` is defined
- **THEN**
  - its type is `Price`
  - it is a mandatory embedding
  - its properties MUST satisfy the Price embedded class requirement
  - its `value` defaults to `0.00` and its `currency` defaults to EUR for a new sale
  - an empty sale (no products) has `priceTotal` of EUR `0.00`
  - its `currency` MUST be EUR
  - clients MUST NOT supply `priceTotal`; it is derived and read-only on the Sale REST and GraphQL APIs
  - Bean Validation for the use-site constraints is applied on the owning `Sale`

#### Scenario: `SaleTotalPriceEvent` recalculates `priceTotal` in the same transaction
- **GIVEN** a persisted `Sale`
- **WHEN** a `SaleTotalPriceEvent` that carries only that sale's id is published inside a repository save or delete transaction
- **THEN**
  - `SaleChangeHandler` listens to `SaleTotalPriceEvent`
  - the handler loads that sale's products via `productRepository.findAllBySaleIdInOrdered`
  - `priceTotal.value` becomes the sum over those products of (`amount` × `price.value`), then rounded to 2 decimal places with `HALF_UP`
  - `priceTotal.currency` is EUR
  - when the product list is empty, `priceTotal` is EUR `0.00`
  - the handler updates that sale's `priceTotal` in the same transaction and performs no extra product writes
  - if that sibling update fails, the triggering change is rolled back with it

#### Scenario: relation `customer`
- **GIVEN** a `Sale` entity
- **WHEN** relation `customer` is defined
- **THEN**
  - its type is `Contact`
  - its cardinality is many-to-one
  - it is mandatory

#### Scenario: relation `pointOfSale`
- **GIVEN** a `Sale` entity
- **WHEN** relation `pointOfSale` is defined
- **THEN**
  - its type is `Location`
  - its cardinality is many-to-one
  - it is mandatory

#### Scenario: property `allLabel`
- **GIVEN** a `Sale` entity
- **WHEN** property `allLabel` is defined
- **THEN**
  - its type is a sorted unique collection of `String`
  - it may be empty
  - duplicate labels are not retained

#### Scenario: property `allOption`
- **GIVEN** a `Sale` entity
- **WHEN** property `allOption` is defined
- **THEN**
  - its type is a sorted unique collection of `Option`
  - it is an embedded collection
  - it may be empty
  - duplicate options are not retained
  - each element MUST satisfy the Option embedded class requirement

#### Scenario: relation `allProduct`
- **GIVEN** a `Sale` entity
- **WHEN** relation `allProduct` is defined
- **THEN**
  - its type is an ordered list of `Product`
  - its cardinality is one-to-many
  - it may be empty

#### Scenario: changing `allProduct` membership recalculates `priceTotal` in the same transaction
- **GIVEN** a persisted `Sale`
- **WHEN** `Sale.allProduct` membership is replaced or cleared via REST PUT or PATCH (or via `setAllProduct` then repository save) in a way that alters the total
- **THEN**
  - a `SaleTotalPriceEvent` with that sale's id is published inside the repository save transaction
  - that sale's `priceTotal` is recalculated for that event in the same transaction
  - if that sibling update fails, the sale change is rolled back with it

#### Scenario: relation `invoice`
- **GIVEN** a `Sale` entity
- **WHEN** relation `invoice` is defined
- **THEN**
  - its type is `Invoice`
  - its cardinality is one-to-one
  - it is optional
  - each `Sale` has at most one `Invoice`

### Requirement: Sale REST API

Sales are exposed under `/api/sale`.

#### Scenario: `POST /api/sale` creates a sale
- **GIVEN** a JSON body with the mandatory `Sale` attributes
- **WHEN** `POST /api/sale` is called
- **THEN**
  - `201 Created` on success
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `externalId` is already taken

#### Scenario: `GET /api/sale` lists sales
- **GIVEN** zero or more persisted sales
- **WHEN** `GET /api/sale` is called with optional pagination, sort, and filter parameters
- **THEN**
  - `200 OK` with a paginated, sortable, filterable collection of `Sale`

#### Scenario: `GET /api/sale/{id}` gets one sale
- **GIVEN** a sale id
- **WHEN** `GET /api/sale/{id}` is called
- **THEN**
  - `200 OK` with that `Sale` if it exists
  - `404 Not Found` otherwise

#### Scenario: `PUT /api/sale/{id}` replaces a sale
- **GIVEN** a JSON body and a sale id
- **WHEN** `PUT /api/sale/{id}` is called
- **THEN**
  - an existing `Sale` is replaced wholesale, or a new one is created at that id if none exists yet
  - `200 OK` if updated
  - `201 Created` if created
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `externalId` is already taken by another sale
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `PATCH /api/sale/{id}` partially updates a sale
- **GIVEN** a partial JSON body and an existing sale id
- **WHEN** `PATCH /api/sale/{id}` is called
- **THEN**
  - only the given fields of that `Sale` are updated
  - `200 OK` if updated
  - `404 Not Found` if the sale does not exist
  - `400 Bad Request` if validation fails
  - `409 Conflict` if `externalId` is already taken by another sale
  - `412 Precondition Failed` on a stale `If-Match`

#### Scenario: `DELETE /api/sale/{id}` deletes a sale
- **GIVEN** a sale id
- **WHEN** `DELETE /api/sale/{id}` is called
- **THEN**
  - `200 OK` with the deleted entity if it existed
  - `404 Not Found` otherwise

### Requirement: Sale REST API authentication

Endpoints under `/api/sale` SHALL NOT require authentication.

### Requirement: Sale GraphQL API

Sales are exposed through GraphQL queries and mutations under `/api/graphql`.

#### Scenario: `countSale` counts sales
- **GIVEN** zero or more persisted sales
- **WHEN** the GraphQL query `countSale` is executed
- **THEN** the response data contains the number of `Sale` records

#### Scenario: `saleById` gets one sale
- **GIVEN** a sale id
- **WHEN** the GraphQL query `saleById(id: …)` is executed
- **THEN**
  - the response data contains that `Sale` if it exists
  - the response data is `null` for that field otherwise

#### Scenario: `Sale.priceTotal` is selectable
- **GIVEN** a `Sale` selected in a GraphQL operation
- **WHEN** the selection set includes `priceTotal`
- **THEN** the response contains that sale's derived `priceTotal` (`Price` with EUR currency)

#### Scenario: `Sale.allProduct` is selectable
- **GIVEN** a `Sale` selected in a GraphQL operation
- **WHEN** the selection set includes `allProduct`
- **THEN** the response contains the ordered list of `Product` elements for that sale

#### Scenario: `Sale.invoice` is selectable
- **GIVEN** a `Sale` selected in a GraphQL operation
- **WHEN** the selection set includes `invoice`
- **THEN** the response contains that sale's `Invoice` if one exists, otherwise `null`

#### Scenario: `createSale` creates a sale with a customer contact, point of sale, and products in one transaction
- **GIVEN** a `CreateSaleInput` with `externalId`, a `customer` input, a `pointOfSale` input, and an `allProduct` list (may be empty) where each element has an `externalId`, an `amount`, and a `price` (in EUR only)
- **WHEN** the GraphQL mutation `createSale(input: …)` is executed
- **THEN**
  - a new `Sale` is created
  - the mutation operation fails if a sale with the given `externalId` already exists
  - if `customer.id` is absent, a new `Contact` is created from the input properties
  - if `customer.id` is absent and `customer.address` is set, that value is a pipe-delimited string parsed into the new `Contact` address
  - if `customer.id` is present, that existing `Contact` is loaded and not updated
  - if `customer.id` is present, `customer.address` is ignored
  - if `customer.id` is present but no such `Contact` exists, the mutation fails
  - the mutation fails if the contact cannot be created due to constraints
  - if `pointOfSale.id` is absent, a new `Location` is created from the input `externalId`
  - if `pointOfSale.id` is present, that existing `Location` is loaded and not updated
  - if `pointOfSale.id` is present but no such `Location` exists, the mutation fails
  - the mutation fails if the location cannot be created due to constraints
  - for each element of `allProduct`, a new `Product` is created with that `externalId`, that `amount` (default `1` when omitted), `price` and `priceLocal` both set from that EUR `price` value, a `rank` matching its zero-based position in `allProduct`, and attached to the created `Sale`
  - products are always created (never resolved by id)
  - the mutation fails if a product `externalId` is blank or empty
  - the mutation fails if a product `amount` is zero or negative
  - the mutation fails if the product `price` is not set
  - the created products preserve the order of `allProduct` in the input
  - the customer resolve-or-create, the point-of-sale resolve-or-create, the sale create, and the product creates run in one database transaction
  - `createSale` does not set `priceTotal` manually; product saves register `SaleTotalPriceEvent` and `SaleChangeHandler` updates the sale's `priceTotal`
  - when `allProduct` is empty, the created sale's `priceTotal` remains EUR `0.00`
  - the created `Sale` references that resolved or created `Contact` as its `customer`
  - the created `Sale` references that resolved or created `Location` as its `pointOfSale`
  - the response payload contains the created `sale`, the resolved or created `customer`, and the resolved or created `pointOfSale`

### Requirement: Sale GraphQL API authentication

GraphQL operations for Sale SHALL NOT require authentication.

### Requirement: Sale Query API

A sale summary by point of sale and invoice presence supports operational overview of baskets.

#### Scenario: `by-point-of-sale` summarizes sales by point of sale
- **GIVEN** persisted sales with customers, points of sale, and products
- **WHEN** a summary by point of sale is requested without filters
- **THEN**
  - the request is handled by `POST /api/sale/by-point-of-sale`
  - the response is `200 OK` with a JSON body that contains a `allRow` collection
  - each element of `allRow` has `pointOfSale`, `invoiceStatus`, `saleCount`, and `totalAmount`
  - rows are grouped by point of sale and invoice status
  - `saleCount` is computed with `COUNT(DISTINCT sale.id)` so product lines do not inflate the count
  - `totalAmount` is the coalesced `SUM(product.amount)` for that group

#### Scenario: `by-point-of-sale` classifies each group by invoice presence
- **GIVEN** some sales have an invoice and others do not
- **WHEN** a summary by point of sale is requested
- **THEN**
  - each group carries an `invoiceStatus`
  - `invoiceStatus` is `1` when the sale has no invoice
  - `invoiceStatus` is `0` when the sale has an invoice
  - sales with and without an invoice for the same point of sale appear as separate groups

#### Scenario: `by-point-of-sale` narrows the summary by point of sale or invoice presence
- **GIVEN** a request that optionally names a point of sale and/or an invoice presence
- **WHEN** the summary by point of sale is requested
- **THEN**
  - optional filters are `pointOfSaleExternalId` and `invoiceStatus` (`0` or `1`) on `POST /api/sale/by-point-of-sale`
  - only matching groups are returned
  - omitting both filters returns all groups

### Requirement: Sale Query API authentication

The sales-by-point-of-sale summary SHALL NOT require authentication.
