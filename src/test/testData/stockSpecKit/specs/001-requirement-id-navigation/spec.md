# Feature Specification: Requirement ID Navigation

**Feature Branch**: `001-requirement-id-navigation`

**Created**: 2026-11-28

**Status**: Draft

**Input**: User description: "A plugin for JetBrains IDEs that makes requirement IDs navigable in Spec Kit artifacts. Spec Kit features live in specs/<feature>/ and their documents (plan.md, tasks.md, research.md, checklists) mention functional requirements by ID, for example FR-001, which are defined in the feature's spec.md. When a developer Ctrl+clicks (or uses Go to Declaration) on an FR-### ID in any Markdown file of a feature, the IDE jumps to the line of that feature's spec.md where the requirement is defined. IDs not defined in spec.md are not navigable. Out of scope for this first version: success criteria (SC-###), task IDs, research references, and navigation across different features."

## Clarifications

### Session 2026-11-28

- Q: In which project folders is a Spec Kit feature recognized so its `FR-###` IDs are navigable? → A: Any `specs/<feature>/` folder at any depth in the project, as long as the feature contains a `spec.md`.
- Q: Should `FR-###` IDs inside fenced code blocks be navigable like those in normal text? → A: Yes, anywhere in the Markdown, fenced code blocks included.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Jump from a requirement mention to its definition (Priority: P1)

A developer is reading a feature document such as `plan.md`, `tasks.md`, `research.md` or a
checklist and sees a mention of a functional requirement, for example `FR-003`. They
Ctrl+click on the ID (or invoke Go to Declaration) and the IDE opens the feature's `spec.md`
with the caret on the line that defines that requirement.

**Why this priority**: This is the whole purpose of the feature. Without it there is no
value; with only this, the plugin is already a viable MVP.

**Independent Test**: Create a feature folder with a `spec.md` defining `FR-001` and a
`plan.md` mentioning `FR-001`. Ctrl+click the mention in `plan.md` and verify the IDE lands
on the defining line in `spec.md`.

**Acceptance Scenarios**:

1. **Given** `specs/001-demo/spec.md` defines `FR-001` on a specific line and
   `specs/001-demo/plan.md` mentions `FR-001`, **When** the developer Ctrl+clicks the
   mention in `plan.md`, **Then** `spec.md` opens with the caret on the line defining
   `FR-001`.
2. **Given** a mention of `FR-002` in `specs/001-demo/tasks.md`, **When** the developer
   uses Go to Declaration on it, **Then** the IDE navigates to the definition of `FR-002` in
   `specs/001-demo/spec.md`.
3. **Given** a mention of `FR-004` in `specs/001-demo/checklists/requirements.md`,
   **When** the developer Ctrl+clicks it, **Then** the IDE navigates to the definition of
   `FR-004` in `specs/001-demo/spec.md`.
4. **Given** a mention of `FR-001` inside `specs/001-demo/spec.md` itself outside the
   defining line, **When** the developer Ctrl+clicks it, **Then** the IDE navigates to the
   line that defines `FR-001`.

---

### User Story 2 - Undefined requirement IDs are not navigable (Priority: P2)

A developer sees a mention of a requirement ID that is not defined in the feature's
`spec.md` (a typo, a removed requirement, or a requirement not yet written). The ID is not
presented as navigable, so the developer is not sent to a wrong place and can tell that the
reference is dangling.

**Why this priority**: It prevents misleading navigation and makes broken references
visible, but only matters once navigation itself works.

**Independent Test**: Mention `FR-099` in `plan.md` when `spec.md` does not define it.
Ctrl+click on it and verify that no navigation happens and no link styling is shown.

**Acceptance Scenarios**:

1. **Given** `FR-099` is mentioned in `plan.md` and not defined in `spec.md`, **When** the
   developer Ctrl+clicks it, **Then** no navigation occurs.
2. **Given** a feature folder with no `spec.md`, **When** the developer Ctrl+clicks any
   `FR-###` mention in its documents, **Then** no navigation occurs and no error is shown.

---

### User Story 3 - Navigation stays within the feature (Priority: P3)

A project contains several features, each with its own `FR-001`. A mention of `FR-001` in
one feature's documents always leads to that same feature's `spec.md`, never to another
feature's.

**Why this priority**: It guarantees correctness in multi-feature projects, which are the
normal case for Spec Kit, but a single-feature project already benefits from stories 1 and 2.

**Independent Test**: Create two features that both define `FR-001` on different lines.
Ctrl+click `FR-001` in each feature's `plan.md` and verify each lands in its own `spec.md`.

**Acceptance Scenarios**:

1. **Given** `specs/001-a/spec.md` and `specs/002-b/spec.md` both define `FR-001`, **When**
   the developer Ctrl+clicks `FR-001` in `specs/002-b/plan.md`, **Then** the IDE navigates
   to `specs/002-b/spec.md`.
2. **Given** `FR-005` is defined only in `specs/001-a/spec.md` and mentioned in
   `specs/002-b/plan.md`, **When** the developer Ctrl+clicks it, **Then** no navigation
   occurs.

---

### Edge Cases

- A mention of `FR-1` or `FR-12` (fewer than three digits) or of a longer ID such as
  `FR-0001`: only IDs of the form `FR-` followed by digits that exactly match a defined ID
  are navigable; partial matches inside longer words or numbers are not.
- The same ID is defined more than once in one `spec.md`: the developer is offered every
  defining line to choose from.
- A Markdown file outside any `specs/<feature>/` folder mentions `FR-001`: it is not
  navigable, because there is no feature to resolve against.
- Several modules of one project each have their own `specs/` folder: each feature is
  resolved only against its own `spec.md`, whichever module it lives in.
- A document in a nested folder of a feature (for example `specs/001-demo/checklists/`)
  is resolved against the feature folder that contains it.
- The `spec.md` is edited so a requirement moves to another line: navigation follows the
  new position without any manual refresh.
- The ID appears in lowercase (`fr-001`) or in a different series (`SC-001`, `T001`):
  not navigable in this version.
- A feature with a very large `spec.md` or a project with many features: navigation stays
  as fast as in a small project.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Mentions of functional requirement IDs (`FR-` followed by digits), anywhere
  in the text including fenced code blocks, in any Markdown file located inside a
  `specs/<feature>/` folder, including nested folders, MUST be navigable using Ctrl+click
  and Go to Declaration. A `specs/<feature>/` folder is
  recognized at any depth in the project (for example `module-a/specs/001-demo/`), provided
  the feature contains a `spec.md`.
- **FR-002**: Navigation MUST open the `spec.md` of the same feature as the mentioning
  document and place the caret on the line that defines the requirement.
- **FR-003**: A requirement is defined in `spec.md` by a line that declares its ID in bold
  as a list item, in the form Spec Kit generates it (for example `- **FR-001**: ...`).
- **FR-004**: Mentions of IDs that are not defined in the feature's `spec.md` MUST NOT be
  navigable, MUST NOT trigger navigation, and MUST NOT produce an error.
- **FR-005**: Resolution MUST be scoped to the feature that contains the mentioning
  document; the same ID defined in other features MUST NOT influence the result.
- **FR-006**: When an ID is defined on more than one line of the same `spec.md`, all
  defining lines MUST be offered as navigation targets.
- **FR-007**: Mentions inside `spec.md` itself MUST be navigable to the defining line,
  except that the defining occurrence itself is the target and needs no navigation.
- **FR-008**: Navigation MUST reflect the current content of `spec.md`, including unsaved
  edits and moved requirements, without a manual refresh.
- **FR-009**: Success criteria IDs (`SC-###`), task IDs, research references and
  references across different features MUST NOT be made navigable in this version.
- **FR-010**: The feature MUST work with Spec Kit artifacts exactly as Spec Kit generates
  them, without requiring any change to their format or any extra configuration file.

### Key Entities

- **Feature**: A folder `specs/<feature>/` holding the Spec Kit documents of one feature.
  It is the scope within which requirement IDs are resolved.
- **Requirement definition**: A line in the feature's `spec.md` that declares a functional
  requirement ID. It is the navigation target.
- **Requirement mention**: An occurrence of a functional requirement ID in any Markdown
  document of the feature. It is the navigation source.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A developer can go from a requirement mention to its definition with a single
  action (one Ctrl+click or one Go to Declaration invocation).
- **SC-002**: In 100% of the test scenarios with a defined ID, navigation lands on the
  defining line of the correct feature's `spec.md`.
- **SC-003**: In 100% of the test scenarios with an undefined ID, no navigation occurs and
  no error is shown.
- **SC-004**: In a project with 50 features of 100 requirements each, navigation completes
  in under 1 second and the editor never freezes while it is being resolved.
- **SC-005**: Existing Spec Kit projects benefit from the feature with zero changes to
  their files.

## Assumptions

- Target users are developers using Spec Kit inside a JetBrains IDE.
- Spec Kit features live in `specs/<feature>/` folders, as generated by Spec Kit's default
  layout; the `specs/` folder may sit at the project root or inside any sub-folder (for
  example a module).
- Requirement IDs follow Spec Kit's `FR-###` convention (`FR-` followed by digits) and are
  case-sensitive.
- Requirement definitions follow the Spec Kit template format: a bold ID at the start of a
  list item in `spec.md`.
- Mentions are recognized anywhere in the Markdown text of documents, including inside
  lists, tables, inline code and fenced code blocks.
- Showing no link and no error for undefined IDs is the intended behavior; warnings or
  quick fixes for dangling references are out of scope for this version.
- Out of scope: success criteria (`SC-###`), task IDs, research references, and navigation
  between different features.
