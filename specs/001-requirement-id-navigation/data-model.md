# Data Model: Requirement ID Navigation

Nothing is persisted. These are the in-memory concepts the implementation works with,
derived from the spec's Key Entities.

## Feature (scope)

A folder `specs/<feature>/` (the folder directly under a directory named `specs`, at any
depth in the project) that contains a `spec.md`.

| Field | Meaning |
|-------|---------|
| directory | The `<feature>` folder |
| specFile | Its `spec.md` child; absent means the feature has no navigable targets |

Rules: determined from a mentioning file by walking up its parent folders (spec FR-001,
FR-005); a file outside any `specs/<feature>/` folder has no feature.

## RequirementDefinitions (per spec.md)

Cached map built from one `spec.md`.

| Field | Meaning |
|-------|---------|
| entries | `ID -> ordered list of offsets` of the ID on each defining line |

Rules:
- A defining line is a list item whose first token is the bold ID, for example
  `- **FR-001**: ...` (spec FR-003).
- An ID with several entries is a duplicate definition; all entries become targets (FR-006).
- The cache is invalidated by any modification of the `spec.md` file, including unsaved
  edits (FR-008).

## Requirement mention

An occurrence of `FR-` followed by digits inside Markdown text of a feature document.

| Field | Meaning |
|-------|---------|
| id | The matched text, case-sensitive, for example `FR-001` |
| range | Text range of the ID inside its PSI element |
| feature | The Feature found for the containing file |

Rules: word-bounded match, so `FR-1` inside `AFR-12` or `FR-0012x` is not a mention of a
different ID; `SC-###`, `T###` and lowercase forms never match (FR-009). A mention that is
a defining occurrence in `spec.md` produces no reference (FR-007).

## Resolution result

For a mention: the list of targets (one per defining line of the same feature's
`spec.md`), or empty when the ID is undefined or the feature has no `spec.md` (FR-004).
Each target is the PSI position of the ID on its defining line, so navigation places the
caret on that line (FR-002).
