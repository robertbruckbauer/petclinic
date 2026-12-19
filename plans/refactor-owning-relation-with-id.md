# Refactor owning relations with id

**Issued:** 2026-12-17

## Problem

Expose writable UUID foreign-key properties named `{relation}Id` for owning `@ManyToOne` and `@OneToOne` relations. Keep each entity reference as a read-only JPA convenience for backend logic.

## Approach

- Map the entity reference with `insertable = false, updatable = false` and exclude it from JSON.
- Map the `{relation}Id` property to the existing foreign-key column and expose it in JSON.
- Preserve nullable and mandatory relation semantics.
- Add the ID/reference pair only on the owning side: the side that declares the foreign-key `@JoinColumn`. If a relation uses `mappedBy`, its inverse side does not own the foreign key and does not receive a duplicate ID property.
- Remove entity-valued relation fields from GraphQL entity types and expose scalar relation IDs instead.
- Preserve existing custom GraphQL mutation input shapes and behavior.

## Affected owning relations

The current owning relations in scope are:

| Owning entity | Relation | Relation ID property | Mapping |
|---|---|---|---|
| `Invoice` | `sale` | `saleId` | `@OneToOne`, mandatory |
| `Invoice` | `recipient` | `recipientId` | `@ManyToOne`, mandatory |
| `Pet` | `owner` | `ownerId` | `@ManyToOne`, mandatory |
| `Product` | `sale` | `saleId` | `@ManyToOne`, mandatory |
| `Sale` | `customer` | `customerId` | `@ManyToOne`, mandatory |
| `Sale` | `pointOfSale` | `pointOfSaleId` | `@ManyToOne`, mandatory |
| `Visit` | `pet` | `petId` | `@ManyToOne`, optional |
| `Visit` | `vet` | `vetId` | `@ManyToOne`, optional |

`Sale.invoice` is an inverse `@OneToOne(mappedBy = "sale")`; retain the backend reference, but do not add `invoiceId` or treat it as an owning relation.

## Tasks

1. Update owning relation mappings and entity lifecycle/update logic in `Invoice`, `Visit`, `Pet`, `Product`, and `Sale`; add or update entity, repository, and REST tests for relation ID reads and writes.
   Replace relation `.setPath(...)` calls in `InvoiceRestApiTest`, `PetRestApiTest`, `ProductRestApiTest`, `SaleRestApiTest`, and `VisitRestApiTest` with `.setValue(...)` calls on the corresponding `{relation}Id` Querydsl properties and UUID values. Do not send API URI paths for these relations.
2. Update GraphQL entity schemas and tests to replace entity-valued relation fields with relation ID fields; preserve current custom mutation inputs.
3. Update REST/GraphQL service documentation and OpenSpec requirements. Update these implementation guides:
   - `doc/backend/json-jpa-entity/relation-many-to-one-list.adoc`
   - `doc/backend/json-jpa-entity/relation-one-to-one.adoc`
   - `doc/backend/json-jpa-entity/relation-one-to-many.adoc`
4. Update these relation-adder skills:
   - `.agents/skills/backend/json-jpa-entity-relation-many-to-one-adder/SKILL.md`
   - `.agents/skills/backend/json-jpa-entity-relation-one-to-one-adder/SKILL.md`
   - `.agents/skills/backend/json-jpa-entity-relation-one-to-many-adder/SKILL.md`
5. Run formatting, full Gradle checks, diff validation, Obsidian maintenance, and the documentation consistency check.

## Considerations

- Relation ID fields reuse the existing foreign-key columns; no database migration is expected.
- Use UUID to match entity primary keys in this repository.
- Preserve optional `Visit.pet` and `Visit.vet`; retain existing mandatory semantics for other owning relations, including temporary null initialization where constructors require it.
- Keep backend entity references available to business logic, but do not expose entity-valued relations in REST JSON or GraphQL entity types.
