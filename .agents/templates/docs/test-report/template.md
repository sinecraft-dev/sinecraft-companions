# template

Governing rule: [rules/docs/lifecycle/rule.md](../../../rules/docs/lifecycle/rule.md)

## Purpose

The report of one test run, written before release: what ran, what failed, what the run did not cover, and the release decision. A plan lists intent; a report lists evidence.

## Skeleton

```markdown
# Test report: <version>

- Owner: <role>
- Commit: <hash>
- Date: <YYYY-MM-DD>

## Environment

| Item | Value |
| ---- | ---- |
| Runtime | <OS and runtime version> |
| Services | <service, port, and start command> |
| Data | <database snapshot, fixture, or seed> |

## Results

| Suite | Command | Passed | Failed | Skipped |
| ---- | ---- | ---- | ---- | ---- |
| <suite> | `<command>` | <count> | <count> | <count> |

## Failures

| ID | Reproduce | Actual | Expected | Status |
| ---- | ---- | ---- | ---- | ---- |
| TC-01 | <numbered steps> | <observed result> | <specified result> | open |

## Not covered

- <behavior, platform, or path the run did not exercise>

## Conclusion

- <pass, pass with known failures, or fail, plus the release decision>

## Follow-up rows

- T-NNN: <defect or gap this run opened>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<version>` | Version being released, matching the release note |
| `<hash>` | Full commit hash that was tested |
| `<command>` | Command with its working directory |
| `<count>` | Number taken from the run output, never an estimate |
| `[optional]` sections | A section marked optional may be deleted whole |

## Filling instructions

- Report only what the run observed; a rerun gets its own dated report or a new section with its own date.
- Cite case IDs from the plan, and add IDs for cases discovered during the run.
- List every failed case with reproduction steps; a failure without steps is not a failure.
- State the release decision in the conclusion, not only in chat.
- Open a queue row for every defect that outlives the release.

## Verify

- Required sections present, every placeholder replaced, links resolve, and the rule and template agree.
