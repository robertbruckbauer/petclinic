---
name: rest-api-service-documentation-creator
description: Create or update REST service documentation in `doc/service` from implementation changes; use for prompts like "Update REST service documentation" or "Create REST service documentation for ...".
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

### Analyse RestController

Extract all HTTP endpoints and mappings.
Document request/response models.
Identify path variables, query parameters, and request bodies.
Document HTTP status codes and error responses.

### Analyse RestApiTest

Identify test scenarios and expected behaviors.
Extract example requests and responses.
Document edge cases and error conditions.

### Analyse REST API service template

Use `doc/service/template/spring-restapi.adoc` as the reference template.
Apply the required sections and their structure.
Apply formatting rules and conventions.

### Create or update REST API documentation

Create or update `{entity}-restapi.adoc` in `doc/service/`.
Strictly follow the template's formatting rules and conventions.
Maintain consistent style with existing documentation.
Use all instructions from the template but do not include them in the documentation.
Do not add an `xref` to any `*-graphql.adoc`.

## Task output

Create a short summary of identified REST endpoints.
