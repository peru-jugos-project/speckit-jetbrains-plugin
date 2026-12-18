# Feature Specification: Identifier Kinds for Navigation

**Feature Branch**: `002-identifier-kinds`

**Created**: 2026-12-08

**Status**: Draft

**Input**: User description: "implement issue 7: Generalize navigation to support several kinds of identifiers. Introduce a small abstraction for an identifier kind (mention pattern, defining file of the feature, defining-line pattern), so that supporting a new kind means registering one entry, with no change to the navigation handler. No user-visible change for functional requirement IDs; prepares success criteria IDs (issue 1) and task IDs (issue 2)."

## Clarifications

### Session 2026-12-08

- Q: Should new identifier kinds be registered only inside this plugin's own code, or through a public extension point that other plugins can also contribute to? → A: Internal only for now, built so it can be opened later: the navigation step obtains all kinds from a single registry, and a kind is an open, implementable description rather than a closed set of values.
- Q: Is a folder a feature when it lacks `spec.md` but has another kind's defining document (for example `tasks.md`)? → A: No. A feature always starts with `spec.md`; without it the folder is not a feature for any kind. Making this configurable is left to a separate issue.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Requirement navigation keeps working exactly as before (Priority: P1)

A developer using the plugin keeps Ctrl+clicking functional requirement IDs (`FR-` followed by
digits) in the documents of a Spec Kit feature. After this change, every behavior specified by
feature `001-requirement-id-navigation` still holds: the same mentions are navigable, they land
on the same defining lines, undefined IDs stay non-navigable, and resolution stays within the
feature.

**Why this priority**: This change is a preparation step. If it alters what developers see
today, it is a regression and has no value on its own.

**Independent Test**: Run the existing navigation test suite of feature
`001-requirement-id-navigation` without modifying it, and verify that every test passes.

**Acceptance Scenarios**:

1. **Given** a feature whose `spec.md` defines a requirement and whose `plan.md` mentions it,
   **When** the developer Ctrl+clicks the mention, **Then** `spec.md` opens on the defining
   line, as before this change.
2. **Given** a mention of a requirement ID that the feature's `spec.md` does not define,
   **When** the developer Ctrl+clicks it, **Then** no navigation occurs and no error is shown,
   as before this change.
3. **Given** a project with many features, **When** the developer navigates from a requirement
   mention, **Then** navigation is as fast as before this change.

---

### User Story 2 - A contributor adds a new kind of identifier by registering it (Priority: P2)

A contributor wants the plugin to recognize another family of Spec Kit identifiers, for example
success criteria IDs defined in `spec.md` or task IDs defined in `tasks.md`. They describe the
new kind once: what a mention looks like, which document of the feature defines it, and what a
defining line looks like. Registering that description is enough: mentions of the new kind
become navigable to their definitions, without changing the shared navigation step and without
affecting existing kinds.

**Why this priority**: This is the purpose of the change: it unblocks the success criteria and
task ID features, so each of them only adds its own kind.

**Independent Test**: In tests only, register a second kind whose definitions live in a
different document of the feature than `spec.md`. Verify that its mentions navigate to their
definitions in that document, that its undefined mentions are not navigable, and that
requirement IDs keep navigating to `spec.md`.

**Acceptance Scenarios**:

1. **Given** a second registered kind defined in a document other than `spec.md`, and a feature
   where that document defines one of its IDs, **When** the developer Ctrl+clicks a mention of
   that ID in another document of the feature, **Then** the IDE opens the defining document on
   the defining line.
2. **Given** the same second kind and a mention of one of its IDs that the defining document
   does not define, **When** the developer Ctrl+clicks it, **Then** no navigation occurs and no
   error is shown.
3. **Given** a feature that has no defining document for the second kind, **When** the
   developer Ctrl+clicks a mention of that kind, **Then** no navigation occurs and no error is
   shown, while requirement IDs in the same feature stay navigable.
4. **Given** two features that both define the same ID of the second kind, **When** the
   developer Ctrl+clicks it in one feature, **Then** the IDE navigates only within that feature.
5. **Given** a document that mentions IDs of both kinds, **When** the developer Ctrl+clicks
   each mention, **Then** each one lands in the defining document of its own kind.

---

### User Story 3 - A contributor learns how to add a kind (Priority: P3)

A newcomer to the project wants to add support for a new kind of identifier. The project
documentation tells them, briefly, what describing a kind involves and where to register it,
and what tests a new kind needs.

**Why this priority**: The extension point only pays off if contributors find it without
reading the whole codebase, but it is useful only once the extension point exists.

**Independent Test**: Read the contributor documentation and verify that it names what a kind
describes, where kinds are registered, and which tests a new kind is expected to have.

**Acceptance Scenarios**:

1. **Given** the repository documentation, **When** a contributor looks for how to support a
   new identifier kind, **Then** they find a short description of the extension point and the
   tests it requires.

---

### Edge Cases

- A mention could match the pattern of more than one registered kind: kinds have distinct
  prefixes, so each mention belongs to at most one kind.
- Two kinds are defined in the same document (for example requirement and success criteria IDs
  in `spec.md`): each kind finds only its own definitions in that document.
- A document defines IDs of one kind and is edited, saved or not: navigation for that kind
  reflects the edit without a manual refresh, and other kinds and other documents are not
  affected.
- A feature has a `spec.md` but no defining document for another kind: only that kind's
  mentions are non-navigable.
- A folder has another kind's defining document (for example `tasks.md`) but no `spec.md`: it
  is not a feature, so no mention of any kind in it is navigable.
- A kind's defining document is opened in a feature where the kind's own mentions appear inside
  that same document: mentions resolve to the defining line within it, as requirement mentions
  inside `spec.md` do today.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Navigation of functional requirement IDs MUST keep every behavior specified by
  feature `001-requirement-id-navigation` (all of its functional requirements), with no
  user-visible change.
- **FR-002**: The plugin MUST support several identifier kinds. Each kind MUST describe: the
  form of a mention (case-sensitive, matched as a whole word), the document of the feature that
  holds its definitions, and the form of a defining line in that document.
- **FR-003**: Supporting a new kind MUST require only registering its description; the shared
  navigation step MUST NOT need to change and MUST NOT contain logic specific to any kind.
- **FR-004**: A mention MUST resolve, within the feature that contains the mentioning document,
  against the defining document of the kind it belongs to.
- **FR-005**: Mentions of a kind whose defining document is missing, or that the defining
  document does not define, MUST NOT be navigable and MUST NOT produce an error; other kinds
  MUST be unaffected.
- **FR-006**: The definitions found in a document MUST be kept per document and per kind and
  reused until that document changes; any change, saved or not, MUST be reflected on the next
  navigation.
- **FR-007**: Navigation cost MUST NOT grow with the number of features in the project, as
  required by feature `001-requirement-id-navigation`.
- **FR-008**: The shipped plugin MUST register only the functional requirement kind; success
  criteria IDs and task IDs remain out of scope and are added by their own features.
- **FR-009**: The repository documentation MUST briefly describe how to add a kind and which
  tests a new kind requires.
- **FR-010**: Kinds MUST be registered inside the plugin only; other plugins cannot contribute
  kinds in this version. To keep opening registration to other plugins a small change, the
  navigation step MUST obtain all kinds from a single registry, and a kind MUST be an open
  description that new code can provide, not a member of a closed, fixed set of values.

### Key Entities

- **Identifier kind**: A family of Spec Kit identifiers (for example functional requirements).
  Described by its mention form, its defining document within a feature, and its defining-line
  form.
- **Kind registry**: The single source of the kinds the plugin recognizes, internal to the
  plugin. The shipped plugin holds one kind; tests may register more.
- **Definitions index**: The defining lines of one kind found in one document, kept until that
  document changes.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of the existing navigation tests pass without modification.
- **SC-002**: A second kind, defined in a document other than `spec.md`, becomes navigable by
  registering its description, with zero changes to the shared navigation step.
- **SC-003**: In 100% of the test scenarios for the second kind, defined IDs land on the
  correct defining line of the same feature, and undefined or orphaned IDs produce no
  navigation and no error.
- **SC-004**: In a project with 50 features of 100 requirements each, navigation still
  completes in under 1 second and the editor never freezes.
- **SC-005**: A contributor can identify, from the documentation alone, what to describe and
  where to register it to add a kind.

## Assumptions

- This is a refactoring of the existing navigation; no new user-facing capability ships with
  it, and it traces to the requirements of feature `001-requirement-id-navigation` it
  preserves.
- The second kind used to validate the abstraction exists only in tests; the real success
  criteria and task kinds are delivered by issues 1 and 2.
- Kinds are registered in the plugin's code by contributors; end users cannot configure kinds,
  no configuration file is introduced, and no public extension point for other plugins is
  offered yet.
- Each kind is defined in exactly one document of the feature, located at a fixed name relative
  to the feature folder (for example `spec.md` or `tasks.md`).
- Registered kinds use distinct ID prefixes, so their mention forms do not overlap.
- A feature is recognized by the presence of its `spec.md` for every kind, as in feature
  `001-requirement-id-navigation`, since every Spec Kit feature starts with it. Making the
  recognition rule configurable is out of scope.
