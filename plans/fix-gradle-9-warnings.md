# Fix Gradle 9 warnings

**Issued:** 2026-12-18

## Goal

Identify and remove warnings emitted by a complete Gradle build, fixing their root causes rather than suppressing them.

## Identified warnings

The complete `clean build` and image-task runs were executed with Gradle 9.4.1 and `--warning-mode=all`. They produced two distinct deprecation warnings. The first is emitted during project configuration; the second is emitted by the backend Jib Docker task.

### GRADLE-1: Deprecated `StartParameter.isConfigurationCacheRequested`

Gradle 9.4.1 reported this during `clean build`, `format`, `check`, and image-task configuration:

> The `StartParameter.isConfigurationCacheRequested` property has been deprecated and is scheduled for removal in Gradle 10. Gradle recommends `configurationCache.requested` on the `BuildFeatures` service instead.

**Cause:** The stack trace leads from `org.asciidoctor.gradle.base.AsciidoctorBasePlugin` through Grolifant 8 to `DefaultProjectTools.defaultVersionProvider`, which calls `StartParameter.isConfigurationCacheRequested` at `DefaultProjectTools.groovy:53`. This repository pins `org.asciidoctor.jvm.convert` to 4.0.5 in `settings.gradle`.

**Root cause analysis:** This is a transitive third-party plugin deprecation, not a direct use in repository Java, Groovy, or Gradle scripts. The Asciidoctor plugin applies Grolifant 8 during project configuration, so the warning appears even when the requested task does not build documentation.

**Resolution plan:**

1. Check for an Asciidoctor Gradle plugin release whose Grolifant dependency no longer calls the deprecated property and that remains compatible with Gradle 9.4.1.
2. Upgrade the pinned plugin in `settings.gradle` to that compatible release. If no fixed release exists, track/report the upstream issue and evaluate replacing the plugin; do not suppress the warning or override its transitive dependency without compatibility evidence.
3. Verify with `.\gradlew.bat pages` and the complete build; confirm the warning is absent.

### GRADLE-2: `Task.project` accessed during `:app:backend:jibDockerBuild`

Gradle 9.4.1 reported this while running `:app:backend:jibDockerBuild`:

> Invocation of Task.project at execution time has been deprecated. This will fail with an error in Gradle 10. This API is incompatible with the configuration cache, which will become the only mode supported in a future release.

**Cause:** The stack trace points to `com.google.cloud.tools.jib.gradle.BuildDockerTask.buildDocker` at `BuildDockerTask.java:111`, where the task action calls `Task.getProject()`. The repository pins Jib Gradle plugin 3.5.6 in `settings.gradle`.

**Root cause analysis:** The warning originates in Jib's task implementation during task execution, not in this repository's Jib DSL configuration. It is incompatible with configuration-cache requirements and becomes an error in Gradle 10. The `clean build` does not execute this task; the separate `buildImage` workflow does.

**Resolution plan:**

1. Upgrade the pinned Jib plugin to a release whose `BuildDockerTask` does not access `Task.project` during execution. If no fixed compatible release exists, track/report the upstream issue and evaluate an alternative image-building plugin rather than suppressing the warning.
2. Run `.\gradlew.bat buildImage --warning-mode=all` and confirm both backend and migrate images still build with their existing names, tags, and labels and without the warning.

## Verification

Run the complete build and image tasks with all warnings enabled:

```powershell
.\gradlew.bat clean build buildImage --warning-mode=all
```

Close out the plan when the command succeeds and its output contains no Gradle warnings.
