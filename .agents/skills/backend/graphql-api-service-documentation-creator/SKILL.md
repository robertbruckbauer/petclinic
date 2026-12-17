---
name: graphql-api-service-documentation-creator
description: Create or update GraphQL service documentation in `doc/service` from implementation changes; use for prompts like "Update GraphQL service documentation" or "Create GraphQL service documentation for ...".
---

## Task preconditions

You MUST NOT generate documentation if even one of the preconditions is not met.

### Identify target entity

Extract the entity name from the request.
Check if the entity class exists.
Replace placeholder `{Entity}` with the given name.
Replace placeholder `{entity}` with kebab case of the given name.

## Task steps

Use `doc/backend/endpoint.adoc` as the implementation baseline.

### Analyse entity class

Extract properties, data types, and validation annotations.
Document relationships and constraints.
Identify required vs optional fields.

### Analyse Liquibase changeset

Extract table structure and column definitions.
Document constraints, indexes, and relationships.

### Analyse repository

Document custom query methods and their parameters.
Identify finder methods and their purposes.

### Analyse GraphQL schema

Extract type definitions and their fields.
Document custom scalar types and their Java mappings.
Identify relationships between types.
Document query and mutation operation signatures.

### Analyse GraphqlController

Extract all query and mutation operations.
Document `@QueryMapping` and `@MutationMapping` methods.
Identify `@BatchMapping` methods for relationship loading.
Document arguments and return types.
Identify optimization strategies for n+1 query problems.

### Analyse GraphqlTest

Identify test scenarios and expected behaviors.
Extract example queries and responses.
Document edge cases and error conditions.

### Analyse GraphQL service template

Use `doc/service/template/spring-graphql.adoc` as the reference template.
Apply the required sections and their structure.
Apply formatting rules and conventions.

### Create or update GraphQL API documentation

Create or update `{entity}-graphql.adoc` in `doc/service/`.
Strictly follow the template's formatting rules and conventions.
Maintain consistent style with existing documentation.
Use all instructions from the template but do not include them in the documentation.
Use the include directive to reference GraphQL schema definition files.
Do not add an `xref` to any `*-restapi.adoc`.
Document batch loading strategies where applicable.
Document custom scalar types and their Java mappings.

## Task output

Create a short summary of identified GraphQL types and query operations.
