# Quickstart: Validate Identifier Kinds

## Prerequisites

JDK 21; run from the repository root.

## 1. No regression (spec SC-001, SC-004)

```bash
git diff -M -U0 --diff-filter=MDR main -- src/test | grep '^[-+][^-+]'
./gradlew test
```

Expected: the diff lists only lines where `RequirementDefinitions` became `IdentifierDefinitions`
(no assertion or test data changed); every test passes,
including `ScaleTest`.

## 2. Test-only kinds (spec SC-002, SC-003)

```bash
./gradlew test --tests '*IdentifierKindsTest'
```

Expected: the test-only task kind resolves to `tasks.md` of the same feature, and the test-only
success criteria kind and `FR-###` each resolve to their own lines in the shared `spec.md`;
undefined IDs, a feature without `tasks.md` and a folder without `spec.md` give no target.

## 3. Handler has no kind-specific logic (spec FR-003)

```bash
grep -nE 'FR-|spec\.md' src/main/java/com/speckit/jetbrains/IdentifierGotoDeclarationHandler.java
```

Expected: no output.

## 4. Manual check in a sandbox IDE (spec FR-001)

```bash
./gradlew runIde
```

Open this repository, then `specs/001-requirement-id-navigation/tasks.md`, and Ctrl+click an
`FR-###` ID: it opens the defining line in that feature's `spec.md`, as before.

## 5. Contributor documentation (spec FR-008, SC-005)

The README's contributing section explains how to add a kind and which tests it needs, pointing
to [contracts/identifier-kind-contract.md](contracts/identifier-kind-contract.md).
