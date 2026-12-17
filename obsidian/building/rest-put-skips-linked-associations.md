---
category: building
related:
  - rest-merge-patch-skips-embeddable-setters.md
status: current
updated: 2026-12-17
---

# REST PUT does not replace linked associations

`PUT /api/{entity}/{id}` on an existing entity goes through `JsonJpaDomainObjectReader.mergeForPut`.
That merge copies mapped properties by field access and skips linkable associations, such as `Sale.allProduct`.
It never calls the `@JsonSetter` methods on the persisted entity.

Consequences:

- A PUT does not change the `allProduct` membership of an existing `Sale`; only PATCH (merge-patch, which uses the setters) or the association link endpoints do.
- A domain event registered in a setter, such as `SaleTotalPriceEvent` in `Sale.setAllProduct`, fires on the throw-away deserialized instance and is lost on PUT.
- `SaleRestApiTest.putApiSaleKeepsAllProduct` pins this behavior.

Decision: not worked around, because registering the event on PUT would recalculate a total that PUT cannot change anyway.