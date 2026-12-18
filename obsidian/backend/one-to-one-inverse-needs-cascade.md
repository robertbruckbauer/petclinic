---
category: backend
related:
  - querydsl-exclude-inverse-one-to-one.md
  - moc.md
status: current
updated: 2026-12-18
---

# Inverse OneToOne of an exclusive child needs cascade

`Invoice` is an exclusive child of `Sale`: `Invoice.sale` owns the foreign key, `Sale.invoice` is the `mappedBy` inverse side.
The inverse carries `cascade = CascadeType.ALL` and `orphanRemoval = true`, like `Sale.allProduct`.

Without the cascade, deleting a `Sale` that has an `Invoice` fails on flush with `TransientPropertyValueException` (the persistent `Invoice` references the removed `Sale`).
Creating, updating, or attaching an `Invoice` works either way, so only a delete test (`SaleRestApiTest.deleteApiSaleWithInvoiceRemovesInvoice`) pins the cascade.

REST PUT and PATCH on a `Sale` leave its `Invoice` untouched; `SaleRestApiTest.putApiSaleKeepsInvoice` and `patchApiSaleKeepsInvoice` guard against orphan removal on those paths.
