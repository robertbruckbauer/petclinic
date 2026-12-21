module.exports = {
  // https://docs.renovatebot.com/self-hosted-configuration/#globalextends
  globalExtends: [
    "mergeConfidence:all-badges",
    "config:best-practices",
    "group:allNonMajor",
    "group:monorepos",
    "group:springBoot",
    ":preserveSemverRanges",
    ":disableDependencyDashboard",
    ":disableVulnerabilityAlerts",
  ],
  labels: ["renovate"],
  // https://docs.renovatebot.com/self-hosted-configuration/#onboarding
  onboarding: true,
  // https://docs.renovatebot.com/self-hosted-configuration/#onboardingbranch
  onboardingBranch: "renovate-onboarding",
  // https://docs.renovatebot.com/self-hosted-configuration/#onboardingprtitle
  onboardingPrTitle: "Renovate onboarding",
  // https://docs.renovatebot.com/configuration-options/#branchprefix
  branchPrefix: "renovate-",
  // https://docs.renovatebot.com/configuration-options/#commitmessageprefix
  commitMessagePrefix: "renovate:",
  // https://docs.renovatebot.com/configuration-options/#semanticcommits
  semanticCommits: "disabled",
  // https://docs.renovatebot.com/configuration-options/#prConcurrentLimit
  prConcurrentLimit: 0,
  // https://docs.renovatebot.com/configuration-options/#prhourlylimit
  prHourlyLimit: 0,
  // https://docs.renovatebot.com/configuration-options/#rebasewhen
  rebaseWhen: "behind-base-branch",
  // https://docs.renovatebot.com/configuration-options/#ignoredeps
  ignoreDeps: [],
  // https://docs.renovatebot.com/modules/manager/
  enabledManagers: ["gradle", "custom.regex"],
  customManagers: [
    {
      customType: "regex",
      managerFilePatterns: ["/^k8s\\/local\\/env\\.sh$/"],
      matchStrings: [
        "POSTGRES_IMAGE=\"postgres:(?<currentValue>[^@\"]+)@(?<currentDigest>sha256:[a-f0-9]{64})\"",
      ],
      depNameTemplate: "postgres",
      datasourceTemplate: "docker",
    },
  ],
  packageRules: [
    {
      groupName: "playwright group",
      groupSlug: "playwright-group",
      matchPackageNames: ["com.microsoft.playwright:playwright"],
      matchUpdateTypes: ["patch", "minor", "major"],
    },
    // https://docs.renovatebot.com/modules/manager/gradle/
    {
      matchManagers: ["gradle"],
      matchFileNames: ["settings.gradle", "buildSrc/build.gradle"],
    },
    // https://docs.renovatebot.com/modules/datasource/docker/
    {
      matchDatasources: ["docker"],
      matchUpdateTypes: ["minor", "patch"],
      enabled: false,
    },
  ],
};
