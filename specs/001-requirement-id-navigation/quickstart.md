# Quickstart: Validate Requirement ID Navigation

Prerequisites: JDK 21, internet or a populated Gradle cache, the repository checked out.

## 1. Run the automated tests

```bash
./gradlew test
```

Expected: all platform tests pass. They cover the scenarios in [spec.md](spec.md): jump to
definition from plan, tasks, research and checklist files (User Story 1), undefined IDs
(User Story 2), feature scoping and nested modules (User Story 3), and the edge cases.

## 2. Try it in a sandbox IDE

```bash
./gradlew runIde
```

In the sandbox IDE open a folder containing a Spec Kit feature (for example this
repository's own `specs/001-requirement-id-navigation/`):

1. Open `plan.md`, Ctrl+click an `FR-00X` mention: `spec.md` opens on the line defining it.
2. Type a mention of an undefined ID such as `FR-099`: Ctrl+hover shows no link, Ctrl+click
   does nothing.
3. Edit `spec.md` without saving, moving a requirement: navigation follows the new line.

## 3. Check compatibility with other IDEs

```bash
./gradlew verifyPlugin
```

Expected: no compatibility problems reported for the IDEs configured for verification,
confirming the plugin depends only on the platform and the bundled Markdown plugin
(Principle IV).

See [contracts/reference-contract.md](contracts/reference-contract.md) for the expected
behavior in detail and [data-model.md](data-model.md) for the concepts involved.
