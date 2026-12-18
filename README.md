# Spec Kit Navigation for JetBrains IDEs

A JetBrains IDE plugin that makes the requirement IDs in [Spec Kit](https://github.com/github/spec-kit)
artifacts navigable. Ctrl+click (or Go to Declaration) on a functional requirement ID such as
`FR-001` in any Markdown file of a feature jumps to the line of that feature's `spec.md` that
defines it.

## What it does

Spec Kit keeps each feature in `specs/<feature>/`. Its documents (`plan.md`, `tasks.md`,
`research.md`, `checklists/*.md`, ...) mention requirements by ID, and `spec.md` defines them:

```markdown
- **FR-001**: System MUST ...
```

With the plugin installed:

- Ctrl+click or Go to Declaration on `FR-001` in any Markdown file of the feature opens that
  feature's `spec.md` on the line defining `FR-001`.
- The ID is recognized in paragraphs, lists, tables, headings, inline code and code blocks.
- An ID defined more than once offers every defining line.
- An ID that `spec.md` does not define is not navigable, and nothing breaks.
- Each feature is resolved on its own: the same ID in another feature or module never matters.
- Edits to `spec.md` are picked up immediately, saved or not.

No configuration and no change to your Spec Kit files is needed. The exact rules are in
[`specs/001-requirement-id-navigation/contracts/reference-contract.md`](specs/001-requirement-id-navigation/contracts/reference-contract.md).

Out of scope for now: success criteria (`SC-###`), task IDs, research references and navigation
between different features.

## Requirements

- JDK 21
- An IntelliJ-based IDE that bundles the Markdown plugin (the plugin depends only on the
  IntelliJ Platform and the bundled Markdown plugin)

## Build, run and test

The project uses Gradle with the IntelliJ Platform Gradle Plugin. Sources and tests are Java.

```bash
./gradlew build         # compile, test and package the plugin
./gradlew test          # run the platform tests only
./gradlew runIde        # start a sandbox IDE with the plugin installed
./gradlew verifyPlugin  # check compatibility with the configured IDEs
```

In the sandbox IDE, open this repository (it has its own Spec Kit feature under `specs/`), open
`specs/001-requirement-id-navigation/tasks.md` and Ctrl+click an `FR-###` ID.

## Contributing

Contributions are welcome. The project follows its
[constitution](.specify/memory/constitution.md); the points that matter most when contributing:

- Plugin sources and tests are written in Java; prefer IntelliJ Platform APIs over new
  dependencies.
- Every behavior has platform tests (`BasePlatformTestCase` with files under
  `src/test/testData`) covering resolution and missing targets.
- Resolution must never block the UI thread.
- Code, comments, commits and specification artifacts are written in English.
- Each change traces to a requirement or task in `specs/<feature>/`; cite it in the commit.

The work is organized with Spec Kit: each folder under `specs/` (for example
`specs/001-requirement-id-navigation/` and `specs/002-identifier-kinds/`) holds a feature's
specification, plan and task list.

### Adding an identifier kind

Navigation is driven by identifier kinds. A kind is an `IdentifierKind` with:

- the name of the feature file that holds its definitions, such as `spec.md` or `tasks.md`;
- a mention pattern, case-sensitive and word-bounded, with a prefix no other kind uses;
- a definition pattern that matches one defining line, with the ID in group 1.

To support a new kind, add it to `IdentifierKinds.all()`. The Go to Declaration handler, the
feature lookup and the definitions cache work the same for every kind, so nothing else changes.
Cover it with platform tests for resolution, undefined IDs and a feature without its defining
file; `IdentifierKindsTest` shows how. The full rules are in
[`specs/002-identifier-kinds/contracts/identifier-kind-contract.md`](specs/002-identifier-kinds/contracts/identifier-kind-contract.md).

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).
