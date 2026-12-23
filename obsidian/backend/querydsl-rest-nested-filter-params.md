---
category: backend
related:
  - querydsl-rest-empty-filter-params.md
  - MOC.md
status: current
updated: 2026-12-23
---

# Nested QueryDSL REST filter params are ignored

The current Spring Data REST version drops dotted QueryDSL filter keys (e.g. `address.street`) in `QuerydslAwareRootResourceInformationHandlerMethodArgumentResolver.filterByJacksonVisibility` ([spring-data-rest#2579](https://github.com/spring-projects/spring-data-rest/issues/2579)), so the collection returns every row instead of filtering.

`ContactRestApiFilteringTest.getApiContactFilterByNestedPropertyUnsupported` checks this behavior for Contact address fields.

Empty top-level values remain a separate pitfall — see [querydsl-rest-empty-filter-params.md](querydsl-rest-empty-filter-params.md).
