# Contract: Identifier Kinds

What a contributor relies on when adding a kind, and what users keep seeing. The user-facing
rules for requirement IDs are unchanged and stay in
[`001-requirement-id-navigation/contracts/reference-contract.md`](../../001-requirement-id-navigation/contracts/reference-contract.md).

## Describing a kind

| Property | Requirement |
|----------|-------------|
| Defining file | One file name relative to the feature folder |
| Mention pattern | Case-sensitive and word-bounded (`\b...\b`); its prefix differs from every other registered kind's |
| Definition pattern | Matches a single line; group 1 captures the ID exactly as mentions write it |

## Registering a kind

Add the instance to `IdentifierKinds.all()`. Nothing else changes: the navigation handler,
feature lookup and cache treat every kind alike.

## Guarantees for every kind

| Case | Result |
|------|--------|
| ID defined once in the kind's defining file of the same feature | One target: the defining line |
| ID defined on several lines | All defining lines offered |
| ID not defined, or the feature lacks the defining file | No target, no error; other kinds unaffected |
| Folder without `spec.md` | Not a feature: no kind navigates |
| Same ID in another feature | Ignored |
| Mention on its own defining line | Not navigable |
| Defining file edited, saved or not | Next navigation uses the edited content |

## Tests a new kind needs

Platform tests (`BasePlatformTestCase`, data under `src/test/testData`) for resolution,
undefined IDs and a missing defining file (constitution Principle V).
