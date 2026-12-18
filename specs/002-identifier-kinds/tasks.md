---

description: "Task list for Identifier Kinds for Navigation"
---

# Tasks: Identifier Kinds for Navigation

**Input**: Design documents from `/specs/002-identifier-kinds/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/identifier-kind-contract.md

**Tests**: Included. User Story 1 is verified by the existing suite, which MUST stay unmodified except for references
to renamed classes (SC-001). User Story 2 adds platform tests with test-only kinds, covering resolution and
missing targets (constitution Principle V).

**Organization**: Tasks are grouped by user story. Each task cites the requirement (FR/SC) or
constitution principle it traces to (Principle VII).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: User story the task belongs to (US1, US2, US3)
- Java package root: `com.speckit.jetbrains`. Main sources in `src/main/java/com/speckit/jetbrains/`,
  tests in `src/test/java/com/speckit/jetbrains/`, test data in `src/test/testData/`.
- Existing test data MUST NOT be edited, and existing test classes only where they name a renamed class (SC-001).

## Phase 1: Foundational (Blocking Prerequisites)

**Purpose**: The kind and its registry, which every story builds on (FR-002, FR-009)

- [X] T001 Create `record IdentifierKind(String definingFileName, Pattern mention, Pattern definition)` in src/main/java/com/speckit/jetbrains/IdentifierKind.java, package-private, with a Javadoc stating the contract from specs/002-identifier-kinds/contracts/identifier-kind-contract.md: `definingFileName` is "Relative to the feature folder", `mention` is "Case-sensitive, word-bounded", and `definition` "Matches a single line; group 1 captures the ID" (FR-002, FR-009)
- [X] T002 Create src/main/java/com/speckit/jetbrains/IdentifierKinds.java with the constant `REQUIREMENT = new IdentifierKind("spec.md", Pattern.compile("\\bFR-\\d+\\b"), Pattern.compile("^\\s*[-*+]\\s+\\*\\*(FR-\\d+)\\*\\*"))`, keeping the Javadoc of the two patterns from RequirementIds.java, and `static List<IdentifierKind> all()` returning `List.of(REQUIREMENT)`; delete src/main/java/com/speckit/jetbrains/RequirementIds.java (FR-009, scope: issues #1 and #2; research R2, R6)

**Checkpoint**: The kind and registry compile; nothing uses them yet.

---

## Phase 2: User Story 1 - Requirement navigation keeps working exactly as before (Priority: P1) 🎯 MVP

**Goal**: Route requirement navigation through the kind abstraction with no user-visible change
(FR-001, FR-003 to FR-007).

**Independent Test**: `./gradlew test` passes, including `ScaleTest`, and existing tests changed
only in references to renamed classes (SC-001, SC-004).

- [X] T003 [P] [US1] In src/main/java/com/speckit/jetbrains/FeatureLocator.java add `static @Nullable PsiFile findDefiningFile(@NotNull PsiFile document, @NotNull String fileName)`: find the nearest folder whose parent is `specs`, return null unless it contains `spec.md`, then return that folder's `fileName` (or null); make `findSpec(document)` delegate with `"spec.md"`, and update the class Javadoc to say a feature folder is recognized only when it contains `spec.md` (FR-004, FR-005; research R3)
- [X] T004 [P] [US1] Rename src/main/java/com/speckit/jetbrains/RequirementDefinitions.java to IdentifierDefinitions.java with `git mv`, rename src/test/java/com/speckit/jetbrains/RequirementDefinitionsTest.java to IdentifierDefinitionsTest.java likewise changing only the class name and its references, and in IdentifierDefinitions.java add `static @NotNull Map<String, List<Integer>> of(@NotNull PsiFile file, @NotNull IdentifierKind kind)`: one `CachedValuesManager.getCachedValue(file, ...)` per file, depending on the file, holding a `ConcurrentHashMap<IdentifierKind, Map<String, List<Integer>>>` filled with `computeIfAbsent(kind, k -> parse(file.getText(), k.definition()))`; make `of(spec)` delegate with `IdentifierKinds.REQUIREMENT`; update the Javadoc to "cached per file and per kind" (FR-006; research R4)
- [X] T005 [US1] Rename src/main/java/com/speckit/jetbrains/RequirementGotoDeclarationHandler.java to IdentifierGotoDeclarationHandler.java with `git mv`, update its `implementation` attribute in src/main/resources/META-INF/plugin.xml, and rewrite it to hold a `List<IdentifierKind>`: the public no-argument constructor uses `IdentifierKinds.all()`, a package-private constructor takes the list; for each kind, find the mention under the caret with `kind.mention()`, take the first kind that matches, resolve its defining file with `FeatureLocator.findDefiningFile(file, kind.definingFileName())` and the offsets with `IdentifierDefinitions.of(definingFile, kind)`, keep the defining-occurrence check against the defining file; no `FR` pattern or `spec.md` literal may remain in the class, and the class Javadoc speaks of identifier kinds (FR-003, FR-004, FR-005, FR-007; research R2, R5)
- [X] T006 [US1] Run `./gradlew test` and `git diff -M -U0 --diff-filter=MDR main -- src/test | grep '^[-+][^-+]'`; all tests pass and the diff lists only lines where `RequirementDefinitions` became `IdentifierDefinitions`; run `grep -nE 'FR-|spec\.md' src/main/java/com/speckit/jetbrains/IdentifierGotoDeclarationHandler.java` and expect no output (FR-001, FR-003, SC-001, SC-004)

**Checkpoint**: Refactoring complete and behavior unchanged; mergeable on its own.

---

## Phase 3: User Story 2 - A contributor adds a new kind by registering it (Priority: P2)

**Goal**: Prove that a second kind, defined in a document other than `spec.md`, navigates by
registration alone (FR-002 to FR-006, SC-002, SC-003).

**Independent Test**: `./gradlew test --tests '*IdentifierKindsTest'` passes with the test-only
kinds registered next to the requirement kind.

- [X] T007 [P] [US2] Create scenario src/test/testData/identifierKinds/specs/: `001-a/spec.md` defining two requirements in Spec Kit format and, between them, success criteria `SC-001` and `SC-002` in the same bold list-item format, `001-a/tasks.md` with checklist tasks `T001`, `T002` (one checked `- [x]`) and `T003` defined twice, `001-a/plan.md` mentioning `FR-001`, `SC-001`, `T001`, `T002`, `T003`, the undefined `T099` and the undefined `SC-099`, with some lines mentioning `FR-001` together with `SC-001` or a task ID; `002-b/spec.md` and `002-b/tasks.md` defining `T001` on a different line than in `001-a`, `002-b/plan.md` mentioning `T001`; `003-notasks/spec.md` and `003-notasks/plan.md` mentioning `T001` and a defined `FR-001`; `004-nospec/tasks.md` defining `T001` and `004-nospec/plan.md` mentioning `T001` (research R7)
- [X] T008 [US2] Create src/test/java/com/speckit/jetbrains/IdentifierKindsTest.java extending `NavigationTestCase`, package-private, with test-only kinds `TASK = new IdentifierKind("tasks.md", Pattern.compile("\\bT\\d+\\b"), Pattern.compile("^\\s*[-*+]\\s+\\[[ xX]\\]\\s+(T\\d+)\\b"))` and `SUCCESS = new IdentifierKind("spec.md", Pattern.compile("\\bSC-\\d+\\b"), Pattern.compile("^\\s*[-*+]\\s+\\*\\*(SC-\\d+)\\*\\*"))`; in `setUp` load the `identifierKinds` scenario and install the handler with `ExtensionTestUtil.maskExtensions(GotoDeclarationHandler.EP_NAME, List.of(new IdentifierGotoDeclarationHandler(List.of(IdentifierKinds.REQUIREMENT, TASK, SUCCESS))), getTestRootDisposable())`; if `maskExtensions` is unavailable in the 2026.1 test framework, call the handler's `getGotoDeclarationTargets` directly instead and note it in specs/002-identifier-kinds/research.md R2 (SC-002; research R2)
- [X] T009 [US2] In src/test/java/com/speckit/jetbrains/IdentifierKindsTest.java test resolution: `T001` and the checked `T002` in `001-a/plan.md` land on their defining lines in `001-a/tasks.md`; `T003` offers both defining lines; `FR-001` on the same document still lands in `001-a/spec.md`; `SC-001` lands on its own line in `001-a/spec.md` and `FR-001` on its own, so each kind finds only its own definitions in the shared file; a mention of `T001` in `001-a/tasks.md` off its defining line navigates to it, while the defining occurrence does not navigate (FR-004, FR-006, SC-003)
- [X] T010 [US2] In src/test/java/com/speckit/jetbrains/IdentifierKindsTest.java test missing targets: undefined `T099` and undefined `SC-099` give no target; `T001` in `003-notasks/plan.md` gives no target while `FR-001` there still resolves; `T001` in `004-nospec/plan.md` gives no target because the folder has no `spec.md`; `T001` in `002-b/plan.md` lands only in `002-b/tasks.md` (FR-005, SC-003)
- [X] T011 [US2] In src/test/java/com/speckit/jetbrains/IdentifierKindsTest.java test that an unsaved edit of `001-a/tasks.md` moving `T001` to another line is followed by the next navigation, while `FR-001` resolution in `001-a/spec.md` is unaffected; and that an unsaved edit of `001-a/spec.md` moving `SC-001` is followed by the next `SC-001` navigation while `FR-001` lands on its correct new offset in the same edited file (FR-006)
- [X] T012 [US2] Run `./gradlew test` and confirm the whole suite, old and new, passes (SC-001, SC-002, SC-003)

**Checkpoint**: The abstraction is proven with several kinds, including two sharing `spec.md`.

---

## Phase 4: User Story 3 - A contributor learns how to add a kind (Priority: P3)

**Goal**: Document the extension point (FR-008, SC-005).

**Independent Test**: The README's contributing section names what a kind describes, where it is
registered and which tests it needs.

- [X] T013 [US3] In README.md, add an "Adding an identifier kind" subsection under "Contributing": a kind is an `IdentifierKind` with a defining file, a mention pattern and a definition pattern (group 1 is the ID); register it in `IdentifierKinds.all()`; add platform tests for resolution, undefined IDs and a missing defining file following `IdentifierKindsTest`; link specs/002-identifier-kinds/contracts/identifier-kind-contract.md; also point the "The work is organized with Spec Kit" sentence to both feature folders (FR-008, SC-005)

**Checkpoint**: A newcomer can add a kind from the README alone.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [X] T014 Run `./gradlew build verifyPlugin` and confirm `PluginDescriptorTest` and the Plugin Verifier report no new dependency or compatibility problem (Principles II, IV)
- [X] T015 Walk through specs/002-identifier-kinds/quickstart.md, including the manual `runIde` check on `specs/001-requirement-id-navigation/tasks.md` (FR-001)

---

## Dependencies & Execution Order

- Phase 1 (T001, T002) blocks everything.
- US1 (Phase 2): T003 and T004 in parallel, then T005, then T006.
- US2 (Phase 3): T007 can start any time after Phase 1; T008 to T012 need US1 done (the handler's kind-list constructor) and run in order, since they share one file.
- US3 (Phase 4): T013 needs the final names from US1; it can run in parallel with US2.
- Polish (Phase 5) after all stories.

## Parallel Example

```text
After T002:  T003 (FeatureLocator) | T004 (IdentifierDefinitions) | T007 (test data)
After T006:  T008 → T012 (IdentifierKindsTest)  |  T013 (README)
```

## Implementation Strategy

1. Phase 1 and US1: a pure refactoring, verified by the unchanged suite; it can ship alone.
2. US2: proves the abstraction with a test-only kind; nothing user-visible ships.
3. US3: documents the extension point, closing issue #7's acceptance criteria.

---

## Phase 6: Review Fixes

- [X] T016 In src/main/java/com/speckit/jetbrains/IdentifierDefinitions.java cache each kind's definitions under its own `Key`, created once per kind, with `CachedValuesManager.getManager(project).getCachedValue(file, key, provider, false)`, so a cached value never changes after it is built; update research R4 accordingly and run `./gradlew test` (FR-006; research R4)
