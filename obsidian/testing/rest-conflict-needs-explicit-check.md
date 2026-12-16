---
category: testing
related:
  - unique-constraint-save-and-flush.md
  - moc.md
status: current
updated: 2026-12-16
---

# A REST 409 from a unique constraint is not reproducible in `@RestApiTest`

`@RestApiTest` is class-level `@Transactional` with rollback, so the repository save of a POST, PUT, or PATCH joins the test transaction and the unique constraint is never checked.
A duplicate `Invoice.sale` returned `201` or `200` instead of `409` in `InvoiceRestApiTest`, although the database constraint exists.

`InvoiceRestController` therefore rejects a second invoice for a sale before saving: `InvoiceService.verifySaleHasNoOtherInvoice` throws `DataIntegrityViolationException`, which `EndpointExceptionResolver` maps to `409`.
The database unique constraint `uk_invoice` stays as the last line of defence.