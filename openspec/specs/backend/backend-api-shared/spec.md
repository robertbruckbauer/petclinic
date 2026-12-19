# Backend API: Shared

Reusable domain value types shared across entity packages.

### Requirement: Shared types SHALL use the shared package path

#### Scenario: lib/backend-api shared sources use package path esy.api.shared
- **GIVEN** the shared reusable Java sources in `lib/backend-api` are inspected
- **WHEN** their package declarations are examined
- **THEN** they use the package path `esy.api.shared`

### Requirement: Address embedded class

#### Scenario: property `street`
- **GIVEN** an `Address` embedded class
- **WHEN** property `street` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: property `zip`
- **GIVEN** an `Address` embedded class
- **WHEN** property `zip` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: property `city`
- **GIVEN** an `Address` embedded class
- **WHEN** property `city` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: property `country`
- **GIVEN** an `Address` embedded class
- **WHEN** property `country` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

### Requirement: Option embedded class

#### Scenario: property `key`
- **GIVEN** an `Option` embedded class
- **WHEN** property `key` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

#### Scenario: property `value`
- **GIVEN** an `Option` embedded class
- **WHEN** property `value` is defined
- **THEN**
  - its type is `String`
  - it is mandatory
  - it MUST NOT be blank or empty

### Requirement: Price embedded class

A `Price` is a reusable monetary amount with a currency.
Sign and currency-code constraints that differ by owning role are applied at use sites, not on `Price` itself.
Invalid currency codes fail when a `Currency` is constructed or deserialized; there is no separate string pattern constraint on a currency code field.

#### Scenario: property `value`
- **GIVEN** a `Price` embedded class
- **WHEN** property `value` is defined
- **THEN**
  - its type is `BigDecimal`
  - it is mandatory
  - defaults to zero
  - is rounded half-up to at most 2 fractional digits

#### Scenario: property `currency`
- **GIVEN** a `Price` embedded class
- **WHEN** property `currency` is defined
- **THEN**
  - its type is `Currency`
  - it is mandatory

### Requirement: Sex enumeration

#### Scenario: enumeration values
- **GIVEN** the `Sex` enumeration
- **WHEN** its constants are defined
- **THEN**
  - it defines `M` with fluent text `male`
  - it defines `F` with fluent text `female`
