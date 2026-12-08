# Research: Requirement ID Navigation

All Technical Context unknowns are resolved below. Items marked **Verify early** are
design decisions with a documented fallback, confirmed by the first test written
(`MarkdownContextsTest`), so a wrong assumption costs one class, not a redesign.

## R1. Navigation mechanism

- **Decision**: A `GotoDeclarationHandler` that reads the `FR-###` ID under the caret from the
  Markdown file text and returns the defining positions in the feature's `spec.md`.
- **Rationale**: Ctrl+click and Go to Declaration both run the registered handlers. It does not
  depend on how the Markdown plugin splits its PSI (see R3), so it behaves identically in
  paragraphs, lists, tables, headings and code. It is testable with `BasePlatformTestCase`
  through `GotoDeclarationAction.findAllTargetElements`.
- **Alternatives considered**: A `PsiReferenceContributor` was the first choice and was
  implemented and rejected (see R3): the platform only asks elements that host references, and
  in the Markdown plugin that is `MarkdownParagraph` alone. Symbol references share that host
  limit. A reference would have given Find Usages and Ctrl+hover underlining; those are not
  requirements of this feature.

## R2. Dependency on the Markdown plugin

- **Decision**: Declare `<depends>org.intellij.plugins.markdown</depends>` plus
  `com.intellij.modules.platform`.
- **Rationale**: Without the Markdown plugin, `.md` files are plain text and have no
  Markdown PSI to hang references on. The plugin is bundled with IntelliJ-based IDEs, so
  Principle IV (platform and bundled plugins only) holds. Compatibility with other IDEs is
  checked with the Plugin Verifier (quickstart).
- **Alternatives considered**: Registering for all languages / plain text (would also fire
  in non-Markdown files and miss Markdown-specific PSI); rejected.

## R3. Granularity of Markdown PSI (verified)

- **Finding**: `MarkdownPsiGranularityTest` shows the full ID always lies inside one PSI leaf, in
  paragraphs, list items, table cells, headings, inline code and fenced code. However, calling
  `getReferences()` on those elements returned nothing with a registered contributor, and
  `javap` shows only `MarkdownParagraph` implements `PsiExternalReferenceHost`; table cells,
  header content and code fence content do not.
- **Decision**: Use the handler of R1 as the single mechanism instead of references. The handler
  reuses `FeatureLocator` and `RequirementDefinitions` (R4, R5).
- **Note**: Compiled leftovers under the ignored `build/` directory from an earlier attempt also
  contained a table-cell goto handler; they are not tracked and were not used as a source.
- **Injected code blocks**: A fenced block whose info string injects another language (for
  example `xml`) is also navigable: `InjectedCodeFenceTest` passes through both the host editor
  and the injected editor with no extra handling.

## R4. Reading definitions from spec.md

- **Decision**: Scan the `spec.md` file text line by line with the pattern
  `^\s*[-*+]\s+\*\*(FR-\d+)\*\*` (list item whose first token is the bold ID, spec FR-003);
  record the offset of the ID on each matching line; store `ID -> list of offsets` in a
  `CachedValue` attached to the `spec.md` PSI file.
- **Rationale**: One cheap pass over a small file. The `CachedValue` depends on the PSI
  file, so unsaved edits and moved requirements are picked up without a refresh (spec
  FR-008) and the map is rebuilt lazily, only for features actually navigated.
- **Alternatives considered**: A `FileBasedIndex` (powerful but heavyweight; the lookup is
  already scoped to a single known file, so an index buys nothing); walking the Markdown
  PSI tree (slower and more fragile than a line pattern, and depends on R3 details).

## R5. Locating the feature

- **Decision**: From the mentioning file, walk up the parent directories; the feature folder
  is the first directory whose parent is named `specs`; the target file is its `spec.md`
  child. No `spec.md` means no navigation.
- **Rationale**: Implements spec FR-001/FR-005 and the clarification (any depth, so
  monorepo modules work) with no configuration, using PSI directory APIs that also work in
  the in-memory file system of platform tests.
- **Alternatives considered**: Only `specs/` at the content root (rejected by the
  clarification); a settings page for custom paths (rejected: violates the
  zero-configuration goal and Principle III).

## R6. Missing targets and the defining occurrence

- **Decision**: The handler returns no targets, and raises no error, when the ID is undefined or
  the feature has no `spec.md` (spec FR-004). A caret on the defining occurrence of an ID in
  `spec.md` has no target (spec FR-007).
- **Rationale**: With no target the IDE simply does not navigate. The `spec.md` is only read when
  the user navigates, so nothing is paid while browsing.

## R7. Threading and scalability

- **Decision**: No custom threads. The handler runs inside the platform's read action during
  navigation; the parse is bounded by one file and cached.
- **Rationale**: Satisfies Principle VI and spec SC-004. Cost per mention does not depend
  on the number of features, because only the enclosing feature's `spec.md` is read.

## R8. Build, platform version and tests

- **Decision**: Gradle with IntelliJ Platform Gradle Plugin 2.x, Groovy DSL (keeps the
  repository free of Kotlin, Principle I), JDK 21, development target IntelliJ IDEA 2026.1
  (build 261) with the Markdown plugin as a bundled-plugin dependency, platform test
  framework for tests. The minimum supported build starts at 261 and is widened later only
  if the Plugin Verifier confirms compatibility.
- **Rationale**: A 2026.1 IDEA distribution is already available in the local Gradle cache,
  so builds work offline. Tests extend `BasePlatformTestCase` with files under
  `src/test/testData` (Principle V).

## R9. Identity and licensing metadata

- **Decision**: Plugin id `com.speckit.jetbrains`, Java package `com.speckit.jetbrains`,
  Apache-2.0 `LICENSE`. The vendor name and URL in `plugin.xml` are left for the owner to
  fill in before any marketplace publication.
- **Rationale**: Avoids inventing an organization or domain the project does not control.
