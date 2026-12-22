---
category: gateway
related: []
status: current
updated: 2026-12-21
---

# RestClient construction

The gateway's `spring-boot-starter-webmvc` setup does not provide a `RestClient.Builder` bean. Construct the client with `RestClient.create(backendBaseUrl)` instead of injecting a builder; the gateway application-context test exposed the missing bean.
