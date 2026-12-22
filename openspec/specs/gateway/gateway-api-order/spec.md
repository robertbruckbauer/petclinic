# gateway-api-order

The retail API is the OpenAPI-defined external surface exposed through the gateway as an anti-corruption layer.

### Requirement: The external retail contract SHALL be a YAML OpenAPI specification

The retail contract is maintained in `openapi/retail.yaml`. Its schema definitions are authoritative for the generated DTOs.

#### Scenario: Retail contract is YAML
- **GIVEN** the retail contract
- **WHEN** its format is inspected
- **THEN** it is a YAML OpenAPI specification

### Requirement: The sale creation operation SHALL be exposed at `POST /retail/sale`

#### Scenario: createSale is exposed as `POST /retail/sale`
- **GIVEN** an external client creates a sale through the gateway
- **WHEN** it invokes the sale creation operation
- **THEN** the contract exposes `POST /retail/sale`, mapped to the backend `createSale` mutation

### Requirement: Invoice attachment SHALL be exposed at `POST /retail/sale/{saleId}/invoice`

#### Scenario: `attachInvoice` attaches an invoice to a sale
- **GIVEN** an external client attaches an invoice to a sale
- **WHEN** it posts the invoice input to `/retail/sale/{saleId}/invoice`
- **THEN** the gateway delegates to the existing backend `attachInvoice` GraphQL mutation, using the path `saleId` as its GraphQL `orderId`
- **AND** the response identifies the sale with `saleId` and the recipient contact with `recipientId`

### Requirement: Sale cancellation SHALL be exposed at `POST /retail/sale/{saleId}/cancel`

#### Scenario: cancelSale is exposed as `POST /retail/sale/{saleId}/cancel`
- **GIVEN** an external client cancels a sale through the gateway
- **WHEN** it invokes the cancellation operation for a sale id
- **THEN** the contract exposes `POST /retail/sale/{saleId}/cancel`

#### Scenario: cancelSale forwards the `If-Match` header
- **GIVEN** an external client cancels a sale with an `If-Match` header
- **WHEN** it invokes `POST /retail/sale/{saleId}/cancel`
- **THEN** the contract declares the `If-Match` header and the gateway forwards its value unchanged to the backend `PATCH /api/sale/{id}`

### Requirement: The by-point-of-sale operation SHALL be exposed at `POST /retail/sale/by-point-of-sale`

#### Scenario: by-point-of-sale is exposed as `POST /retail/sale/by-point-of-sale`
- **GIVEN** an external client requests a sale summary by point of sale
- **WHEN** it invokes the summary operation
- **THEN** the contract exposes `POST /retail/sale/by-point-of-sale`
