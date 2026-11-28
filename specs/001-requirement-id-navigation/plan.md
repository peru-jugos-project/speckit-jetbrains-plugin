# Implementation Plan: Requirement ID Navigation

**Branch**: `001-requirement-id-navigation` | **Date**: 2026-11-28 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-requirement-id-navigation/spec.md`

## Summary

Make `FR-###` mentions in any Markdown file of a Spec Kit feature navigable to the line of
the same feature's `spec.md` that defines them (spec FR-001, FR-002). The approach is a
standard IntelliJ Platform *PSI reference*: a reference contributor registered for the
Markdown language creates a soft, poly-variant reference on each `FR-###` occurrence. On
resolve, the reference locates the enclosing `specs/<feature>/` folder, reads that
feature's `spec.md` definitions from a cached per-file index and returns one target per
defining line. Undefined IDs resolve to nothing (FR-004). No third-party libraries, no
configuration, no blocking work on the UI thread. See [research.md](research.md) for the
decisions and rejected alternatives.

## Technical Context

**Language/Version**: Java 21 (required by the target platform); no Kotlin (Principle I)

**Primary Dependencies**: IntelliJ Platform (target IntelliJ IDEA 2026.1, build 261) and the
bundled Markdown plugin (`org.intellij.plugins.markdown`); no third-party libraries

**Storage**: N/A (definitions are derived from `spec.md` and held in a platform
`CachedValue`; nothing is persisted)

**Testing**: JUnit via the platform test framework, `BasePlatformTestCase` with test data
files under `src/test/testData`

**Target Platform**: Any IntelliJ-based IDE that bundles the Markdown plugin; developed and
tested against IntelliJ IDEA

**Project Type**: IDE plugin (single Gradle module, IntelliJ Platform Gradle Plugin 2.x,
Groovy build scripts)

**Performance Goals**: Navigation under 1 second in a project with 50 features of 100
requirements each (spec SC-004); resolution never blocks the UI thread

**Constraints**: Only platform and bundled plugins as dependencies; works on unmodified
Spec Kit files; no settings or configuration files

**Scale/Scope**: One `spec.md` parsed per feature on demand and cached; cost of resolving a
mention is independent of the number of features in the project

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Status |
|-----------|------|--------|
| I. Java Only | Sources, tests and build scripts contain no Kotlin; Groovy DSL for Gradle | Pass |
| II. Platform First | Uses only PSI references, `CachedValuesManager`, PSI file APIs; zero third-party dependencies | Pass |
| III. Stock Spec Kit | Reads `specs/<feature>/spec.md` as generated; no marker or config required (FR-010) | Pass |
| IV. Every IDE | Depends on `com.intellij.modules.platform` and the bundled Markdown plugin only | Pass (verified with Plugin Verifier in quickstart) |
| V. Tested | Platform tests per behavior: resolution and missing targets (see Project Structure) | Pass (planned) |
| VI. Responsive | Resolution runs in the platform's read action off the UI thread; per-feature cache; no project-wide scan | Pass |
| VII. Traceable | Every task will cite the FR/SC it implements; scaffolding tasks cite Principles I and IX | Pass (enforced in `/speckit-tasks`) |
| VIII. English Language | All artifacts and code in English | Pass |
| IX. Open Source | `LICENSE` (Apache-2.0) and `README.md` (build, run, contribute) are deliverables | Pass (planned) |

**Post-design re-check (after Phase 1)**: all gates still pass; no new dependency or
language was introduced by the design. Complexity Tracking is empty.

## Project Structure

### Documentation (this feature)

```text
specs/001-requirement-id-navigation/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/
│   └── reference-contract.md   # Phase 1 output: recognition and resolution rules
├── checklists/
│   └── requirements.md
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)

```text
build.gradle                      # IntelliJ Platform Gradle Plugin config (Groovy DSL)
settings.gradle
gradle.properties
gradlew, gradlew.bat, gradle/wrapper/
LICENSE                           # Apache-2.0
README.md                         # build, run, contribute

src/main/java/com/speckit/jetbrains/
├── FeatureLocator.java                  # mention file -> feature folder -> spec.md
├── RequirementIds.java                  # the FR-### and definition-line patterns
├── RequirementDefinitions.java          # per-spec.md cached map: ID -> definition offsets
├── RequirementReference.java            # soft poly-variant reference
└── RequirementReferenceContributor.java # creates references on Markdown elements

src/main/resources/META-INF/
└── plugin.xml                           # depends: platform + Markdown; registers contributor

src/test/java/com/speckit/jetbrains/
├── NavigationTestCase.java              # shared BasePlatformTestCase helpers
├── FeatureLocatorTest.java              # nesting, depth, no spec.md, outside specs/
├── RequirementDefinitionsTest.java      # definition parsing, duplicates, live edits
├── ResolveMentionsTest.java             # plan/tasks/checklist/spec mentions -> target line
├── NonNavigableMentionsTest.java        # undefined, SC-###, T###, lowercase, partial IDs
├── FeatureScopingTest.java              # same ID in several features/modules
├── MarkdownContextsTest.java            # lists, tables, headings, inline code, fenced code
└── PluginDescriptorTest.java            # plugin.xml declares only platform + Markdown

src/test/testData/
└── <one folder per test scenario with specs/<feature>/ trees>
```

**Structure Decision**: Single-module Gradle project with the standard IntelliJ plugin
layout. Five small classes, one responsibility each; the contributor is the only
extension-point entry. Test classes map to spec user stories and edge cases.

## Complexity Tracking

No constitution violations to justify.
