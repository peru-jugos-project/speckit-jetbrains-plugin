---

description: "Task list for Requirement ID Navigation"
---

# Tasks: Requirement ID Navigation

**Input**: Design documents from `/specs/001-requirement-id-navigation/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/reference-contract.md

**Tests**: Included. Constitution Principle V (NON-NEGOTIABLE) requires platform tests
(`BasePlatformTestCase` with test data files) covering resolution and missing targets, and
tests are written before the code they cover.

**Organization**: Tasks are grouped by user story so each story can be implemented and
tested independently. Each task cites the spec requirement (FR/SC) or constitution
principle it traces to (Principle VII).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: User story the task belongs to (US1, US2, US3)
- Java package root: `com.speckit.jetbrains`. Main sources in `src/main/java/com/speckit/jetbrains/`,
  tests in `src/test/java/com/speckit/jetbrains/`, test data in `src/test/testData/`.
- All code, comments and test data are written in English (Principle VIII).

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Gradle project, plugin descriptor and open source files (Principles I, IX)

- [X] T001 Create `settings.gradle` (root project `speckit-jetbrains-plugin`), `gradle.properties` and the Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) at the repository root; Groovy DSL only, no Kotlin (Principle I)
- [X] T002 Create `build.gradle` using the IntelliJ Platform Gradle Plugin 2.x: Java 21 toolchain, `intellijIdea('2026.1')`, `bundledPlugin('org.intellij.plugins.markdown')`, platform test framework plus JUnit 4, `sinceBuild` 261, no third-party dependencies (Principles I, II, IV; research R8)
- [X] T003 [P] Create `src/main/resources/META-INF/plugin.xml` with id `com.speckit.jetbrains`, name, description, `<depends>com.intellij.modules.platform</depends>` and `<depends>org.intellij.plugins.markdown</depends>`, and a vendor element marked `TODO: owner to set vendor name and URL` (Principle IV; research R2, R9)
- [X] T004 [P] Add `LICENSE` with the full Apache-2.0 text at the repository root (Principle IX)
- [X] T005 [P] Create `README.md` with what the plugin does, how to build (`./gradlew build`), run (`./gradlew runIde`), test (`./gradlew test`) and contribute (Principle IX)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Shared building blocks every user story relies on

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T006 [P] Create `src/test/java/com/speckit/jetbrains/NavigationTestCase.java`: a `BasePlatformTestCase` subclass with `getTestDataPath()` pointing to `src/test/testData`, helpers to copy a scenario tree into the project and to find the reference at a `<caret>` marker (Principle V)
- [X] T007 [P] Create `src/main/java/com/speckit/jetbrains/RequirementIds.java` holding two compiled patterns: the mention pattern `\bFR-\d+\b` (case-sensitive) and the definition-line pattern `^\s*[-*+]\s+\*\*(FR-\d+)\*\*` (FR-001, FR-003, FR-009; data-model "Requirement mention")
- [X] T008 [P] Write `src/test/java/com/speckit/jetbrains/FeatureLocatorTest.java` with data under `src/test/testData/featureLocator/`: feature found from `plan.md` and from `checklists/requirements.md`, found at any depth (`module-a/specs/001-demo/`), none for a file outside `specs/<feature>/`, none when the feature has no `spec.md` (FR-001, FR-005; depends on T006). Tests MUST fail before T009
- [X] T009 Implement `src/main/java/com/speckit/jetbrains/FeatureLocator.java`: from a mentioning `PsiFile`, walk up parent directories to the first directory whose parent is named `specs` and return that feature's `spec.md` PSI file, or empty (FR-001, FR-005; research R5)
- [X] T010 [P] Write `src/test/java/com/speckit/jetbrains/RequirementDefinitionsTest.java` with data under `src/test/testData/requirementDefinitions/`: one definition per ID, a duplicate ID yields two offsets in order, non-definition lines (plain text, non-bold, non-list) are ignored, and editing the `spec.md` document without saving changes the result (FR-003, FR-006, FR-008; depends on T006). Tests MUST fail before T011
- [X] T011 Implement `src/main/java/com/speckit/jetbrains/RequirementDefinitions.java`: scan the `spec.md` text line by line with the definition pattern from T007, store `ID -> ordered list of offsets` in a `CachedValue` on the `spec.md` PSI file so any modification invalidates it (FR-003, FR-006, FR-008; research R4)
- [X] T012 [P] Write `src/test/java/com/speckit/jetbrains/MarkdownPsiGranularityTest.java` with data under `src/test/testData/granularity/`: for an ID in a paragraph, list item, table cell, heading, inline code and fenced code block, assert which PSI element contains the full ID text; the outcome decides whether R3's fallback is needed and is recorded in a comment at the top of the test (research R3; depends on T006)
- [X] T013 [P] Write `src/test/java/com/speckit/jetbrains/PluginDescriptorTest.java` asserting that `plugin.xml` declares only `com.intellij.modules.platform` and `org.intellij.plugins.markdown` as dependencies (Principle IV; depends on T003)

**Checkpoint**: Feature location, definition index and Markdown PSI facts are in place; user stories can begin

---

## Phase 3: User Story 1 - Jump from a requirement mention to its definition (Priority: P1) 🎯 MVP

**Goal**: Ctrl+click or Go to Declaration on an `FR-###` mention in any Markdown file of a
feature opens that feature's `spec.md` on the defining line.

**Independent Test**: With a feature whose `spec.md` defines `FR-001` and a `plan.md`
mentioning it, resolving the reference on the mention yields the defining line in `spec.md`.

### Tests for User Story 1 ⚠️ (write first, MUST fail before implementation)

- [X] T014 [P] [US1] Write `src/test/java/com/speckit/jetbrains/ResolveMentionsTest.java` with data under `src/test/testData/resolveMentions/`: a mention in `plan.md`, `tasks.md`, `research.md` and `checklists/requirements.md` resolves to the line defining it in `spec.md`; a non-defining mention inside `spec.md` resolves to the defining line; the defining occurrence itself has no reference (FR-001, FR-002, FR-007)
- [X] T015 [P] [US1] Write `src/test/java/com/speckit/jetbrains/MarkdownContextsTest.java` with data under `src/test/testData/markdownContexts/`: mentions in a list item, table cell, heading, inline code and fenced code block all resolve to the defining line (FR-001 incl. clarification of 2026-11-28; research R3)
- [X] T016 [P] [US1] Write `src/test/java/com/speckit/jetbrains/DuplicateAndLiveEditTest.java` with data under `src/test/testData/duplicateAndLiveEdit/`: an ID defined twice resolves to both lines; after inserting text above a definition in the open `spec.md` document without saving, the same mention resolves to the new line (FR-006, FR-008)

### Implementation for User Story 1

- [X] T017 [US1] Create `src/main/java/com/speckit/jetbrains/RequirementGotoDeclarationHandler.java`: a `GotoDeclarationHandler` that, for a Markdown file inside a feature folder, reads the `FR-###` ID under the caret from the file text, uses `FeatureLocator` and `RequirementDefinitions`, and returns one target per defining offset of the ID in the feature's `spec.md` so the caret lands on the defining line (FR-001, FR-002, FR-004, FR-006; research R1, R3)
- [X] T018 [US1] In `RequirementGotoDeclarationHandler.java`, return no targets when the caret is on the defining occurrence itself in `spec.md` (FR-007; research R6)
- [X] T019 [US1] Register the handler in `src/main/resources/META-INF/plugin.xml` with `<gotoDeclarationHandler implementation="com.speckit.jetbrains.RequirementGotoDeclarationHandler"/>` (FR-001; depends on T017)
- [X] T020 [US1] Run T014, T015, T016 and make them pass (all three pass). The research R3 fallback was applied from the start because Markdown PSI elements other than paragraphs do not host references (see `MarkdownPsiGranularityTest`) (FR-001, FR-002)

**Checkpoint**: User Story 1 works and is testable on its own; this is the MVP

---

## Phase 4: User Story 2 - Undefined requirement IDs are not navigable (Priority: P2)

**Goal**: IDs that `spec.md` does not define, and non-`FR` identifiers, are not navigable
and never produce an error.

**Independent Test**: A mention of `FR-099` not defined in `spec.md` has no resolve result,
and no exception is raised, including when the feature has no `spec.md`.

### Tests for User Story 2 ⚠️

- [X] T021 [P] [US2] Write `src/test/java/com/speckit/jetbrains/NonNavigableMentionsTest.java` with data under `src/test/testData/nonNavigable/`: undefined `FR-099` resolves to nothing; a feature with no `spec.md` resolves to nothing without error; `SC-001`, `T001`, lowercase `fr-001`, `AFR-001` and `FR-0012x` are not mentions; a Markdown file outside any `specs/<feature>/` folder has no references (FR-004, FR-009; data-model "Requirement mention")

### Implementation for User Story 2

- [X] T022 [US2] Run T021; adjust `src/main/java/com/speckit/jetbrains/RequirementGotoDeclarationHandler.java` (no targets for undefined IDs) and `src/main/java/com/speckit/jetbrains/RequirementIds.java` (word boundaries) only where a test fails (FR-004, FR-009)

**Checkpoint**: User Stories 1 and 2 both work independently

---

## Phase 5: User Story 3 - Navigation stays within the feature (Priority: P3)

**Goal**: With several features or modules, a mention always resolves inside its own
feature, never to another feature's `spec.md`.

**Independent Test**: Two features both defining `FR-001` each resolve to their own
`spec.md`; an ID defined only in another feature resolves to nothing.

### Tests for User Story 3 ⚠️

- [X] T023 [P] [US3] Write `src/test/java/com/speckit/jetbrains/FeatureScopingTest.java` with data under `src/test/testData/featureScoping/`: `FR-001` in `002-b/plan.md` resolves to `002-b/spec.md` even when `001-a/spec.md` also defines it; `FR-005` defined only in `001-a` resolves to nothing from `002-b`; features in two modules (`module-a/specs/…`, `module-b/specs/…`) resolve independently (FR-001, FR-005; spec clarification of 2026-11-28)

### Implementation for User Story 3

- [X] T024 [US3] Run T023; fix `src/main/java/com/speckit/jetbrains/FeatureLocator.java` only where a test fails (FR-005)

**Checkpoint**: All user stories are independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Non-functional goals, compatibility and documentation

- [X] T025 [P] Write `src/test/java/com/speckit/jetbrains/ScaleTest.java`: generate a project with 50 features of 100 requirements each, resolve mentions in several features, assert each resolve completes in under 1 second and that the time does not grow with the number of features (SC-004; Principle VI)
- [X] T026 [P] Write `src/test/java/com/speckit/jetbrains/StockSpecKitArtifactsTest.java` using unmodified copies of Spec Kit generated files (this repository's `specs/001-requirement-id-navigation/` documents) as test data and assert navigation works with no changes to them (FR-010, SC-005; Principle III)
- [X] T027 Configure `pluginVerification` in `build.gradle` (recommended IDEs) and run `./gradlew verifyPlugin`, fixing any compatibility problem reported (Principle IV; quickstart step 3)
- [X] T028 [P] Update `README.md` with the recognized mention and definition formats, the supported behavior from `contracts/reference-contract.md`, and the out-of-scope list (SC-###, task IDs, research references, cross-feature navigation) (Principle IX, FR-009)
- [X] T029 Run the full quickstart validation: `./gradlew test`, `./gradlew runIde` manual checks, `./gradlew verifyPlugin` (quickstart.md; SC-001 to SC-005)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; T003, T004, T005 run in parallel with T002 once T001 exists
- **Foundational (Phase 2)**: Depends on T001 and T002 (build must compile); BLOCKS all user stories
- **User Stories (Phase 3+)**: All depend on Foundational completion
  - US2 and US3 only add tests and small fixes over the code US1 creates, so run them after US1 in priority order
- **Polish (Phase 6)**: Depends on US1 to US3

### Task Dependencies

- T008, T010, T012 depend on T006; T009 depends on T007, T008; T011 depends on T007, T009, T010
- T017 depends on T009, T011; T018 depends on T017; T019 depends on T017; T020 depends on T014–T019
- T022 depends on T021 and T020; T024 depends on T023 and T020
- T027 depends on T002; T029 depends on everything else

### Parallel Opportunities

- Setup: T003, T004, T005 together
- Foundational: T006 with T007; then T008, T010, T012, T013 together
- US1 tests T014, T015, T016 together; US2 and US3 tests can be written in parallel with US1 implementation
- Polish: T025, T026, T028 together

---

## Parallel Example: User Story 1

```text
# Launch all US1 tests together:
Task: "ResolveMentionsTest in src/test/java/com/speckit/jetbrains/ResolveMentionsTest.java"
Task: "MarkdownContextsTest in src/test/java/com/speckit/jetbrains/MarkdownContextsTest.java"
Task: "DuplicateAndLiveEditTest in src/test/java/com/speckit/jetbrains/DuplicateAndLiveEditTest.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (blocks all stories)
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: `./gradlew test` and a manual `./gradlew runIde` check
5. The MVP already delivers the whole headline value of the plugin

### Incremental Delivery

1. Setup + Foundational, then User Story 1 (MVP)
2. Add User Story 2 (undefined IDs), then User Story 3 (feature scoping)
3. Polish: scale, stock artifacts, verifier, README

## Notes

- [P] tasks = different files, no dependencies on incomplete tasks
- Verify tests fail before implementing (Principle V)
- Commit after each task or logical group, citing the task or requirement (Principle VII)
- The `plugin.xml` vendor name and URL are intentionally left for the project owner
- Scope exclusions (SC-###, task IDs, research references, cross-feature navigation) have no tasks by design

---

## Phase 7: Convergence

- [X] T030 Make `src/main/java/com/speckit/jetbrains/RequirementGotoDeclarationHandler.java` navigate from fenced code blocks that inject another language (for example `java`): when the source file is an injected fragment, resolve the top-level Markdown file with `InjectedLanguageManager` and map the offset to the host file before locating the ID, and add `src/test/java/com/speckit/jetbrains/InjectedCodeFenceTest.java` with data under `src/test/testData/injectedCodeFence/` per FR-001 (partial). Outcome: both new tests (host editor and injected editor) pass without a handler change, because the platform maps the injected editor to the host file; the gap found by inspection did not exist
- [X] T031 Remove the whole-file `substring` copy in `idLength` of `src/main/java/com/speckit/jetbrains/RequirementGotoDeclarationHandler.java` by using the length of the matched ID, keeping `ResolveMentionsTest` green, per Constitution VI (partial)
