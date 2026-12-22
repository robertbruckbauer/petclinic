---
category: gateway
related: []
status: current
updated: 2026-12-22
---

# RestClient construction

The gateway's `spring-boot-starter-webmvc` setup does not provide a `RestClient.Builder` bean.
`GatewayRunner` supplies one explicitly so `RetailController` can inject it and tests can bind a `MockRestServiceServer` before building the client.
