<!--
Sync Impact Report
- Version change: (unfilled template) → 1.0.0
- Modified principles: none renamed (initial ratification; all principles newly defined)
- Added sections: Core Principles I–IX, Technology & Platform Constraints,
  Development Workflow & Quality Gates, Governance
- Removed sections: none
- Follow-up TODOs: none
-->

# Spec Kit JetBrains Plugin Constitution

## Core Principles

### I. Java Only
Plugin sources and tests MUST be written in Java. The project MUST be built with the
IntelliJ Platform Gradle Plugin. Kotlin and other JVM languages MUST NOT be used for
plugin code or tests.
Rationale: any Java developer can contribute without learning another language.

### II. Platform First
Features MUST be implemented with IntelliJ Platform APIs before any third-party
dependency is considered. A third-party dependency MAY be added only when the platform
offers no adequate alternative, and the justification MUST be recorded in the feature's
plan.

### III. Stock Spec Kit
The plugin MUST work with the files Spec Kit generates exactly as they are. It MUST NOT
require users to alter the format, naming or structure of their Spec Kit artifacts.
Rationale: adoption must cost nothing for existing Spec Kit projects.

### IV. Every IDE
The plugin MUST depend only on the IntelliJ Platform and bundled plugins, so that it runs
on any IntelliJ-based IDE and not only on IntelliJ IDEA. Dependencies on plugins or
modules specific to a single IDE MUST NOT be declared as required.

### V. Tested (NON-NEGOTIABLE)
Every reference type MUST have platform tests that extend `BasePlatformTestCase` and use
test data files. Tests MUST cover both successful resolution and missing targets. A
change that adds or alters a reference type MUST NOT be merged without these tests.

### VI. Responsive
Reference resolution MUST NOT block the UI thread. It MUST scale to projects containing
many features, which means avoiding full-project scans on each resolution and using
platform indexes or caches where lookups would otherwise grow with project size.

### VII. Traceable
Each change MUST trace to a requirement or task in the feature's specification. Commits
and pull requests MUST reference the requirement or task identifier they implement.

### VIII. English Language
Code, comments, commit messages and specification artifacts MUST be written in English,
regardless of the language used in conversation.

### IX. Open Source
The project MUST be licensed under Apache-2.0 and MUST include a `LICENSE` file. The
repository MUST include a README that explains how to build, run and contribute.

## Technology & Platform Constraints

- Language: Java; build tool: Gradle with the IntelliJ Platform Gradle Plugin.
- Allowed dependencies: IntelliJ Platform and bundled plugins only, unless a documented
  exception is approved under Principle II.
- Tests: JUnit-based platform tests using `BasePlatformTestCase` and test data files.
- Threading: resolution and indexing work MUST follow IntelliJ Platform threading rules
  (read actions, no blocking on the EDT).

## Development Workflow & Quality Gates

- Work follows the Spec Kit flow: specify, plan, tasks, implement.
- Every pull request MUST pass the build and the full test suite before merge.
- Reviewers MUST verify compliance with this constitution; any deviation MUST be
  justified in the plan's complexity or constitution check section.
- Commit messages MUST be in English and reference the related requirement or task.

## Governance

This constitution supersedes other project practices. Amendments MUST be proposed through
a pull request that updates this file, states the rationale, and describes any migration
needed for existing specs, plans or code. Versioning follows semantic versioning: MAJOR
for backward-incompatible removals or redefinitions of principles, MINOR for new
principles or materially expanded guidance, PATCH for clarifications and wording fixes.
Compliance MUST be reviewed in every plan (constitution check) and every pull request
review.

**Version**: 1.0.0 | **Ratified**: 2026-11-28 | **Last Amended**: 2026-11-28
