# Implementation Plan: Identifier Kinds for Navigation

**Branch**: `002-identifier-kinds` | **Date**: 2026-12-08 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/002-identifier-kinds/spec.md`

## Summary

Replace the hard-wired requirement ID with an identifier kind: a record holding the defining file
name, the mention pattern and the definition pattern (spec FR-002). An internal registry,
`IdentifierKinds.all()`, ships only the requirement kind (spec FR-009; other kinds come with issues #1 and #2). The Go to
Declaration handler loops over the registered kinds with no kind-specific logic (spec FR-003);
`FeatureLocator` returns a kind's defining file within the feature, still recognized by its
`spec.md`; the definitions cache is kept per file and per kind, under one cache key per kind (spec FR-006; research R4).
Existing entry points used by tests stay as thin delegates, so the current suite runs unchanged
(spec FR-001, SC-001). Test-only kinds, one in `tasks.md` and one sharing `spec.md`, prove the abstraction (spec
SC-002, SC-003), and the README documents how to add a kind (spec FR-008). Decisions are in
[research.md](research.md).

## Technical Context

**Language/Version**: Java 21; no Kotlin (Principle I)

**Primary Dependencies**: IntelliJ Platform 2026.1 (build 261) and the bundled Markdown plugin;
no third-party libraries

**Storage**: N/A (definitions held in a platform `CachedValue` per file and kind)

**Testing**: JUnit platform tests extending `BasePlatformTestCase`, data under
`src/test/testData`; `ExtensionTestUtil.maskExtensions` to install a handler with a test-only kind

**Target Platform**: Any IntelliJ-based IDE that bundles the Markdown plugin

**Project Type**: IDE plugin (single Gradle module, Groovy build script)

**Performance Goals**: Navigation under 1 second with 50 features of 100 requirements each
(spec SC-004); one line scan per registered kind per navigation

**Constraints**: No user-visible change; existing tests change only in renamed class references; no configuration; no public
extension point

**Scale/Scope**: The navigation classes of feature 001, a new test class with its test data, and
a README section

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Status |
|-----------|------|--------|
| I. Java Only | Record, registry and tests in Java | Pass |
| II. Platform First | Only `CachedValuesManager`, PSI and test framework APIs; no dependency added | Pass |
| III. Stock Spec Kit | Same files and formats as today; no marker or config, as feature 001 requires | Pass |
| IV. Every IDE | `plugin.xml` dependencies unchanged; `PluginDescriptorTest` stays green | Pass |
| V. Tested | Test-only kinds cover resolution, undefined IDs and missing defining file | Pass (planned) |
| VI. Responsive | Same read-action path; per-file cache; cost independent of feature count | Pass |
| VII. Traceable | Refactoring traces to the preserved requirements of feature 001 and to this spec's FR/SC | Pass (enforced in `/speckit-tasks`) |
| VIII. English Language | All artifacts in English | Pass |
| IX. Open Source | README gains the contributor note; license unchanged | Pass |

**Post-design re-check (after Phase 1)**: all gates still pass; the design adds no dependency, no
language and no public API. Complexity Tracking is empty.

## Project Structure

### Documentation (this feature)

```text
specs/002-identifier-kinds/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── identifier-kind-contract.md
├── checklists/
│   └── requirements.md
└── tasks.md             # /speckit-tasks output
```

### Source Code (repository root)

```text
src/main/java/com/speckit/jetbrains/
├── IdentifierKind.java                      # new: record (definingFileName, mention, definition)
├── IdentifierKinds.java                     # new: registry; requirement kind (replaces RequirementIds)
├── RequirementIds.java                      # removed
├── FeatureLocator.java                      # findDefiningFile(document, fileName); findSpec delegates
├── IdentifierDefinitions.java               # renamed from RequirementDefinitions; of(file, kind), cached per file and kind
└── IdentifierGotoDeclarationHandler.java    # renamed from RequirementGotoDeclarationHandler; loops over kinds

src/main/resources/META-INF/plugin.xml       # handler implementation class renamed

src/test/java/com/speckit/jetbrains/
├── IdentifierDefinitionsTest.java           # renamed from RequirementDefinitionsTest; class references only
└── IdentifierKindsTest.java                 # new: test-only kinds alongside the requirement kind

src/test/testData/identifierKinds/          # new scenario
└── specs/
    ├── 001-a/      spec.md, tasks.md, plan.md
    ├── 002-b/      spec.md, tasks.md, plan.md     # same task IDs as 001-a, other lines
    ├── 003-notasks/ spec.md, plan.md
    └── 004-nospec/  tasks.md, plan.md

README.md                                    # contributing: how to add an identifier kind
```

**Structure Decision**: single plugin module as in feature 001; existing test data is not modified, and existing test classes change only where they name a
renamed class.

## Complexity Tracking

No constitution violations.
