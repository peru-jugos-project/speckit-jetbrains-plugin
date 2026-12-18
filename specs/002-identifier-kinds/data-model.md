# Data Model: Identifier Kinds for Navigation

Nothing is persisted. These are the in-memory shapes behind navigation.

## IdentifierKind

| Field | Meaning | Rule |
|-------|---------|------|
| `definingFileName` | File of the feature folder that holds the definitions (`spec.md`, `tasks.md`) | Relative to the feature folder |
| `mention` | Pattern of a mention | Case-sensitive, word-bounded; no overlap with other kinds' prefixes |
| `definition` | Pattern of a defining line | Group 1 is the ID; applied to one line at a time |

Shipped instance: the requirement kind (`spec.md`, `\bFR-\d+\b`,
`^\s*[-*+]\s+\*\*(FR-\d+)\*\*`). Tests add a task-like kind (`tasks.md`, `\bT\d+\b`,
checklist item) and a success-criteria-like kind sharing `spec.md` (`\bSC-\d+\b`, bold list item).

## IdentifierKinds (registry)

The single source of kinds for the navigation step: `all()` returns the shipped kinds. Internal
to the plugin (spec FR-009).

## Feature

A folder `specs/<feature>/` at any depth that contains `spec.md`. A document belongs to the
nearest such folder above it. Without `spec.md` the folder is not a feature for any kind.

## Definitions index

Per file and per kind: ID → offsets of the ID on its defining lines, in file order (several
offsets when an ID is defined more than once). Held in a cached value tied to the file; any
modification, saved or not, invalidates every kind's index of that file.

## Resolution flow

1. Markdown file, caret offset → the first kind whose `mention` match covers the caret, and the ID.
2. Document → feature folder (requires `spec.md`) → the kind's defining file, or none.
3. Defining file + kind → definitions index → offsets for the ID, or none.
4. Mention on a defining occurrence → no target; otherwise one target per offset.
