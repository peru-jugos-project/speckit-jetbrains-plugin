# Research: Identifier Kinds for Navigation

All Technical Context items were known; the decisions below settle the design choices.

## R1. Shape of a kind

- **Decision**: a Java `record IdentifierKind(String definingFileName, Pattern mention, Pattern definition)`,
  where `definition` captures the ID in group 1. The `FR` kind is a constant instance.
- **Rationale**: the three properties of spec FR-002 and nothing else. A record is a plain class
  any code can instantiate, so tests build a second kind without touching production code and
  the set of kinds is not closed (spec FR-009).
- **Alternatives considered**:
  - `enum`: closes the set of kinds; opening it to other plugins would mean converting it and
    every reference to it (rejected by spec FR-009).
  - An interface plus an implementation: a second type for no present need. If kinds are opened
    to other plugins, the record can become the default implementation of an interface with the
    same name, without changing callers.

## R2. Registry and how tests add a kind

- **Decision**: `IdentifierKinds.all()` returns the registered kinds (only the `FR` kind ships;
  other kinds come with issues #1 and #2). The handler's public no-argument constructor reads `IdentifierKinds.all()`; a
  package-private constructor takes an explicit list. Tests that need a second kind replace the
  registered handler with `ExtensionTestUtil.maskExtensions(GotoDeclarationHandler.EP_NAME,
  List.of(new IdentifierGotoDeclarationHandler(kinds)), getTestRootDisposable())` and keep
  navigating through `GotoDeclarationAction`, as every other test does.
- **Rationale**: one source of kinds for the navigation step (spec FR-009); no mutable static
  state or test hook in production code; tests exercise the real IDE action path.
- **Alternatives considered**:
  - A static `register(kind, Disposable)` method: mutable global state that exists only for tests.
  - Calling the handler directly in tests: bypasses the platform action the user triggers.
  - A public extension point now: rejected in the clarification session; opening later means
    declaring it in `plugin.xml` and making `IdentifierKinds.all()` read it.

## R3. Feature recognition and the defining document

- **Decision**: `FeatureLocator` finds the feature folder (nearest folder whose parent is
  `specs`) and recognizes it only when it contains `spec.md`; it then returns the kind's defining
  file in that folder, or null. `findSpec(document)` stays, delegating to the general method.
- **Rationale**: keeps the clarified rule that a feature always starts with `spec.md`, for every
  kind; keeps `FeatureLocatorTest` unchanged (spec SC-001).
- **Alternatives considered**: recognizing a folder by the kind's own defining file; rejected in
  the clarification session and left to a separate issue.

## R4. Definitions cache per file and per kind

- **Decision**: one cache `Key` per kind, created on first use and kept in a static map in
  `IdentifierDefinitions`; each key holds a `CachedValue` per file, depending on the file, whose
  value is that kind's parsed definitions. `IdentifierDefinitions.of(spec)` stays, delegating with
  the `FR` kind.
- **Rationale**: any change of the file, saved or not, drops each kind's index of that file
  (spec FR-006), and each kind is parsed at most once per file version. A cached value never
  changes after it is built, as the platform requires: in tests it may rebuild a cached value and
  report an error when the result differs. `IdentifierDefinitionsTest` keeps its assertions (spec
  SC-001).
- **Alternatives considered**:
  - One `CachedValue` per file holding a map filled per kind with `computeIfAbsent`: the cached
    value changes after it is built, so a rebuilt empty map differs from the stored one.
  - Parsing every kind in one provider: the definitions cache does not know which kinds the
    handler holds.
  - Storing the key in the record: adds a field unrelated to describing a kind.

## R5. Matching a mention

- **Decision**: the handler tries each kind's mention pattern on the line under the caret and uses
  the first kind whose match covers the caret.
- **Rationale**: kinds use distinct prefixes (spec assumptions), so at most one matches; cost is
  one line scan per kind, independent of the number of features (spec FR-007, SC-004).

## R6. Names of existing classes

- **Decision**: rename `RequirementGotoDeclarationHandler` to `IdentifierGotoDeclarationHandler`
  and `RequirementDefinitions` to `IdentifierDefinitions` (its test to `IdentifierDefinitionsTest`);
  keep `FeatureLocator`; fold `RequirementIds` into `IdentifierKinds`.
- **Rationale**: both classes now serve every kind, so a requirement-specific name would mislead.
  The rename touches existing tests only in class references, never in assertions or test data,
  which still proves unchanged behavior (spec SC-001). `IdentifierDefinitions.of(spec)` stays as
  the requirement-kind shortcut, so the renamed test keeps its calls.

## R7. Test-only kinds

- **Decision**: two kinds registered only in tests, next to the requirement kind:
  - a task-like kind defined in `tasks.md`: mention `\bT\d+\b`, definition a checklist item
    `- [ ] T001 ...` (checked or not);
  - a success-criteria-like kind defined in `spec.md`: mention `\bSC-\d+\b`, definition
    `^\s*[-*+]\s+\*\*(SC-\d+)\*\*`.
- **Rationale**: the task-like kind lives in a document other than `spec.md`, which is what the
  abstraction must prove (spec SC-002), and mirrors the shape issue #2 will need. The
  success-criteria-like kind shares `spec.md` with the requirement kind, as issue #1 will, so tests
  check that each kind finds only its own definitions in a shared file and that one cached entry
  per file serves both (spec FR-006, edge cases). Neither ships; other kinds come with issues #1
  and #2.
