---
category: building
related:
  - json-patch-element-collections-need-list.md
  - moc.md
status: current
updated: 2026-12-17
---

# REST merge-patch skips embeddable setters

Stock Spring Data REST `DomainObjectReader` treats `@Embeddable` types as `property.isEntity()` and deep-merges nested JSON into the existing instance, then strips that field from the root `ObjectNode` before `readerForUpdating`.
Owner setters such as `Product.setPrice` never run, so domain events registered only in those setters miss merge-patch updates.

This project replaces that reader with `org.springframework.data.rest.webmvc.json.JsonJpaDomainObjectReader` (fork of SDR `DomainObjectReader`).
The fork lives in the SDR package so it can call package-private `MappedJacksonProperties`.
Nested deep-merge runs only when `property.isEntity() && hasIdentifierProperty(type)`.
Embeddables without an id keep their JSON node so the owner setter is invoked.

Wiring: `EndpointConfiguration` exposes a `domainObjectReader` bean (`JsonJpaDomainObjectReader`), injects it into `jsonJpaPersistentEntityArgumentResolver`, and uses a `BeanDefinitionRegistryPostProcessor` that removes the stock `persistentEntityArgumentResolver` bean definition.
A same-named `@Primary` override fails under Boot’s default `allow-bean-definition-overriding=false`, and enabling overriding would let SDR’s later definition win.

`MergePatchTest` exercises the reader without `@RepositoryTest`: Hibernate metadata builds `PersistentEntities` (no live database) and `ResourceMappings` is mocked when constructing `Associations`.

When upgrading `spring-data-rest`, re-copy upstream `DomainObjectReader` into `JsonJpaDomainObjectReader` and re-apply the `hasIdentifierProperty` condition at each nested `property.isEntity()` site.

Normative pin: `openspec/specs/backend/backend-platform/spec.md`.
