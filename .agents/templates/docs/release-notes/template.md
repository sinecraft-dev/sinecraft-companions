# template

Governing rule: [rules/docs/lifecycle/rule.md](../../../rules/docs/lifecycle/rule.md)

## Purpose

The release note for one published version: what a user gains, what breaks, and how to move across the break. The changelog lists every version in one file; a release note explains one version to the person upgrading.

## Skeleton

```markdown
# Release <version>

- Date: <YYYY-MM-DD>
- Tag: `v<version>`
- Owner: <role>

## Added

- <user-visible capability> (<issue or task id>)

## Changed

- <behavior a user notices> (<issue or task id>)

## Fixed

- <defect and its visible effect> (<issue or task id>)

## Removed

- <capability removed> (<issue or task id>)

## Breaking changes and migration

- <what breaks>: `<old usage>` becomes `<new usage>`. Steps: <migration steps>

## Known issues

- <symptom, workaround, and the row that tracks it>

## Verification

- <link to the test report or acceptance record>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<version>` | SemVer version that the tag and package metadata carry |
| `<issue or task id>` | Issue number or `T-NNN` that the entry closes |
| `<old usage>` / `<new usage>` | Runnable snippets, side by side |
| `<migration steps>` | Ordered actions, including how to verify the result |
| `[optional]` sections | A section marked optional may be deleted whole |

## Filling instructions

- Write for the user upgrading, not for the team that shipped; keep internal refactors out unless they change behavior.
- Use one line per entry, starting with a verb.
- Put every breaking change in its own section with migration steps; a breaking change without steps is incomplete.
- Keep the version, tag, and changelog heading identical.
- Delete empty sections, sample rows, and annotations before committing.

## Verify

- Required sections present, every placeholder replaced, links resolve, and the rule and template agree.
