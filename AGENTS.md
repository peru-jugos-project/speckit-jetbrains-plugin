# Agent instructions

## Commands

```bash
./gradlew build                 # compile, test and package
./gradlew test                  # platform tests only
./gradlew test --tests 'com.speckit.jetbrains.IdentifierKindsTest'                              # one class
./gradlew test --tests 'com.speckit.jetbrains.IdentifierKindsTest.testUndefinedIdsHaveNoTarget' # one method
./gradlew runIde                # sandbox IDE with the plugin; open this repo and Ctrl+click an FR-### ID
./gradlew verifyPlugin          # Plugin Verifier against IntelliJ IDEA 2026.1
```

JDK 21, Groovy Gradle build (no Kotlin anywhere, build script included), IntelliJ Platform
Gradle Plugin targeting 2026.1 (since build 261), bundled Markdown plugin as the only plugin
dependency.

## Architecture

The plugin is a single `gotoDeclarationHandler` registered in `src/main/resources/META-INF/plugin.xml`.
A navigation request flows through:

1. `IdentifierGotoDeclarationHandler`: for a Markdown file, looks at the line under the caret and
   tries each registered `IdentifierKind`'s mention pattern; the first kind whose match covers
   the caret wins. It works on raw text, not Markdown PSI, so IDs resolve the same in paragraphs,
   tables, headings, inline code and code blocks.
2. `FeatureLocator.findDefiningFile`: walks up to the nearest folder whose parent is `specs`
   (at any depth, so modules work). That folder is a feature only if it contains `spec.md`;
   then it returns the kind's defining file in it, or null.
3. `IdentifierDefinitions.of(file, kind)`: line-by-line parse of the defining file with the kind's
   definition pattern (group 1 is the ID), giving ID → offsets. Cached through
   `CachedValuesManager` with one `Key` per kind, invalidated by any edit to the file, saved or
   not. A cached value must never be mutated after it is built: in tests the platform randomly
   recomputes cached values and fails when the result differs.
4. Back in the handler: a click on the ID's own defining line returns no target; otherwise every
   defining line is offered.

Kinds are described by the `IdentifierKind` record and registered only in `IdentifierKinds.all()`
(only `REQUIREMENT`, `FR-###` in `spec.md`, ships). The handler must stay free of kind-specific
logic. How to add a kind is in the README and in
`specs/002-identifier-kinds/contracts/identifier-kind-contract.md`.

## Tests

- Platform tests extend `NavigationTestCase` (a `BasePlatformTestCase`). Each test class loads a
  scenario: a directory under `src/test/testData/` copied into the test project, laid out as real
  Spec Kit files (`specs/<feature>/spec.md`, `plan.md`, ...). Tests navigate through the real
  `GotoDeclarationAction` with helpers like `targetsOn(path, mention)` and `lineOf(element)`.
- The test framework is JUnit 3 style: test classes and `test*` methods must be `public`, or they
  don't run.
- To test kinds that don't ship, replace the registered handler with
  `ExtensionTestUtil.maskExtensions(GotoDeclarationHandler.EP_NAME, ...)`, as `IdentifierKindsTest` does.
- Every behavior needs tests for both successful resolution and missing targets (constitution,
  non-negotiable). `ScaleTest` guards the performance requirement.

## Spec Kit workflow

Work is organized with Spec Kit: each `specs/<feature>/` holds spec, plan, research, contracts and
`tasks.md`, and `.specify/memory/constitution.md` governs. Rules from it that affect everyday work:

- Java only; IntelliJ Platform APIs before any third-party dependency.
- The plugin must work on files exactly as Spec Kit generates them: no markers, no configuration.
- Depend only on the platform and bundled plugins, so it runs in every IntelliJ-based IDE.
- Resolution must never block the UI thread and must not scale with the number of features.
- Every change traces to a requirement or task; commits cite the ID, for example
  `fix: ... (T016, #7)`. Conventional Commits, in English.

## Code review findings

Fix findings from a code review through Spec Kit when the code belongs to a feature under
`specs/`. Suggest these steps instead of only patching the code:

1. Update the design artifact that the fix changes, such as a decision in `research.md` or the
   plan, so it describes the code as it will be.
2. Append a task for the fix to the feature's `tasks.md`, under a "Review Fixes" phase at the end
   of the file, citing the requirement it keeps. Never rewrite or renumber existing tasks, even
   when the fix replaces what one of them prescribed.
3. Implement the fix, run the test suite, and mark the task done.
4. Run `/speckit-analyze` to check that the artifacts still agree, then `/speckit-converge` to
   check the code against them.
5. Commit the fix referencing the new task ID.
