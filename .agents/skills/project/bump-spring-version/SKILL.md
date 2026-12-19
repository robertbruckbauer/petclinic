---
name: bump-spring-version
description: Bump the Spring Boot version and verify the Spring Data REST reader fork; use for prompts like "Bump Spring Boot to 4.2.1" or "Update the Spring version".
---

## Task preconditions

You MUST NOT change files if even one of the preconditions is not met.

### Identify target version

Extract the target Spring Boot version from the request.
Validate that it identifies an available release and is compatible with the project's Java and Gradle versions.
Replace `{version}` with the target Spring Boot version.
If the version is missing or incompatible, ask for a valid version and stop.

## Task steps

### Update `settings.gradle`

Set the `org.springframework.boot` plugin version to `{version}`.
Update other dependencies or configuration only when required for compatibility with the requested release.

### Check `JsonJpaDomainObjectReader.java`

Resolve the effective `spring-data-rest-webmvc` version for the backend-data runtime classpath after the bump:

```sh
./gradlew :lib:backend-data:dependencyInsight --dependency spring-data-rest-webmvc --configuration runtimeClasspath
```

Identify the BOM-managed version and report any override.
Obtain the matching release's upstream `DomainObjectReader.java` source and compare it with `JsonJpaDomainObjectReader.java` under `lib/backend-data/src/main/java/`.
Follow the [DomainObjectReader fork scenario](../../../../openspec/specs/backend/backend-platform/spec.md#scenario-domainobjectreader-is-forked-for-embeddable-merge-patch) to align the fork with upstream changes.

After the comparison and reconciliation succeed, update the Javadoc version in `JsonJpaDomainObjectReader.java`.

## Validation checklist

- [ ] Run `gradle build --parallel` and report any failures.

## Task output

Report the new Spring version and which files were updated.