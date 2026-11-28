# Research: Requirement ID Navigation

All Technical Context unknowns are resolved below. Items marked **Verify early** are
design decisions with a documented fallback, confirmed by the first test written
(`MarkdownContextsTest`), so a wrong assumption costs one class, not a redesign.

## R1. Navigation mechanism

- **Decision**: A PSI reference (`PsiPolyVariantReference`) created by a
  `PsiReferenceContributor` registered for the Markdown language.
- **Rationale**: This is the platform's native mechanism: Ctrl+click, Go to Declaration,
  Ctrl+hover highlighting and Find Usages all work from one object, and it is directly
  testable with `BasePlatformTestCase` (`getReferenceAtCaretPosition`, `resolve`).
  Poly-variant resolution gives the multiple-definition behavior of spec FR-006 for free.
- **Alternatives considered**: `GotoDeclarationHandler` only (works from text at the caret
  and ignores PSI granularity, but gives no hover underline, no Find Usages and weaker
  testing); kept as the fallback in R3.

## R2. Dependency on the Markdown plugin

- **Decision**: Declare `<depends>org.intellij.plugins.markdown</depends>` plus
  `com.intellij.modules.platform`.
- **Rationale**: Without the Markdown plugin, `.md` files are plain text and have no
  Markdown PSI to hang references on. The plugin is bundled with IntelliJ-based IDEs, so
  Principle IV (platform and bundled plugins only) holds. Compatibility with other IDEs is
  checked with the Plugin Verifier (quickstart).
- **Alternatives considered**: Registering for all languages / plain text (would also fire
  in non-Markdown files and miss Markdown-specific PSI); rejected.

## R3. Granularity of Markdown PSI (Verify early)

- **Decision**: Contribute references on Markdown leaf text elements and match the pattern
  `FR-\d+` (word-bounded) inside each element's text; fenced code content and inline code
  are covered too (spec clarification: IDs are navigable anywhere).
- **Rationale**: Reference lookup walks from the leaf at the caret up through its parents,
  so any element whose text contains the full ID can host the reference.
- **Risk / fallback**: The Markdown lexer may split an ID across tokens, and some
  constructs (table cells, headings) may not request references from the registry. If
  `MarkdownContextsTest` shows a context that fails, host the reference one level up (the
  smallest composite element containing the full ID), and for any context still failing add
  a `GotoDeclarationHandler` that reads the ID around the caret offset and reuses the same
  resolution code (R4, R5). Both fallbacks reuse `RequirementDefinitions` unchanged.
- **Note**: Compiled leftovers under the ignored `build/` directory hint that an earlier
  attempt needed table-cell special handling. They are not tracked and are not used as a
  source; they only raise the priority of testing tables and headings first.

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

- **Decision**: The reference is *soft* (never reported as an error) and resolves to an
  empty result when the ID is undefined or the feature has no `spec.md` (spec FR-004). A
  mention that is itself a defining occurrence in `spec.md` creates no reference (spec
  FR-007).
- **Rationale**: The platform does not underline unresolved references on Ctrl+hover, so the
  ID simply is not navigable. Creating the reference lazily keeps it cheap: the spec file
  is only read on resolve.

## R7. Threading and scalability

- **Decision**: No custom threads. Reference resolution runs inside the platform's read
  action (background highlighting and navigation); the parse is bounded by one file and
  cached.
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
