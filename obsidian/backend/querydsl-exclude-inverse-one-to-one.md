---
category: backend
related:
  - one-to-one-inverse-needs-cascade.md
  - MOC.md
status: current
updated: 2026-12-18
---

# Exclude the inverse OneToOne from the QueryDSL Q-class

`Invoice.sale` and `Sale.invoice` form a bi-directional association, so QueryDSL generates mutually nested paths in `QSale` and `QInvoice`.
The annotation processor then warns `[QueryDSL] Circular Q-class references detected`.

`Sale.invoice` is annotated `@QueryType(PropertyType.NONE)`: JPA, REST, and GraphQL keep the association, but `QSale` has no `invoice` path and the warning is gone.
Query from the owning side instead, for example `QInvoice.invoice.sale`; `QuerySaleByPointOfSaleBuilder` left-joins `QInvoice.invoice` with `on(invoice.sale.eq(sale))`.
