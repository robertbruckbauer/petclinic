# gateway-api-order

The Order API is the OpenAPI-defined external surface exposed through the gateway as an anti-corruption layer.

### Requirement: The external Order contract SHALL be a YAML OpenAPI specification

The Order contract is maintained in the top-level `openapi/` directory. Its schema definitions are authoritative for the generated DTOs.

#### Scenario: Order contract is YAML
- **GIVEN** the Order contract
- **WHEN** its format is inspected
- **THEN** it is a YAML OpenAPI specification

### Requirement: The Order creation operation SHALL be exposed at `POST /order`

#### Scenario: createSale is exposed as `POST /order`
- **GIVEN** an external client creates an order through the gateway
- **WHEN** it invokes the order creation operation
- **THEN** the contract exposes `POST /order`, mapped to the backend `createSale` mutation

### Requirement: Order cancellation SHALL be exposed at `POST /order/{id}/cancel`

#### Scenario: cancelSale is exposed as `POST /order/{id}/cancel`
- **GIVEN** an external client cancels an order through the gateway
- **WHEN** it invokes the cancellation operation for an order id
- **THEN** the contract exposes `POST /order/{id}/cancel`

#### Scenario: cancelSale forwards the `If-Match` header
- **GIVEN** an external client cancels an order with an `If-Match` header
- **WHEN** it invokes `POST /order/{id}/cancel`
- **THEN** the contract declares the `If-Match` header and the gateway forwards its value unchanged to the backend `PATCH /api/sale/{id}`

### Requirement: The by-point-of-sale operation SHALL be exposed at `POST /order/by-point-of-sale`

#### Scenario: by-point-of-sale is exposed as `POST /order/by-point-of-sale`
- **GIVEN** an external client requests an order summary by point of sale
- **WHEN** it invokes the summary operation
- **THEN** the contract exposes `POST /order/by-point-of-sale`
