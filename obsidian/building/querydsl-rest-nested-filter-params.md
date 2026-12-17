---
category: building
related:
  - querydsl-rest-empty-filter-params.md
  - moc.md
status: current
updated: 2026-12-17
---

# Nested QueryDSL REST filter params work for Contact address

Earlier Spring Data REST builds dropped dotted QueryDSL filter keys (e.g. `address.street`) in `QuerydslAwareRootResourceInformationHandlerMethodArgumentResolver.filterByJacksonVisibility` ([spring-data-rest#2579](https://github.com/spring-projects/spring-data-rest/issues/2579)), so the collection returned every row.

In this codebase, nested `address.*` filters on `GET /api/contact` do apply.
`FilteringRestApiTest.getApiContactFilterByNestedProperty` pins the happy path (street, zip, city, country).

Empty top-level values remain a separate pitfall — see [querydsl-rest-empty-filter-params.md](querydsl-rest-empty-filter-params.md).
