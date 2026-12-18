# template

Governing rule: [rules/docs/lifecycle/rule.md](../../../rules/docs/lifecycle/rule.md)

## Purpose

The test plan for one version or one batch: what is tested, where, with which data, and what result closes the run. The rule sets when the plan exists; this template sets its fields.

## Skeleton

```markdown
# Test plan: <version or batch>

- Owner: <role>
- Date: <YYYY-MM-DD>

## Scope and non-goals

- In scope: <components, routes, or behaviors covered>
- Not in scope: <what this plan deliberately skips>

## Environment and data

| Item | Value |
| ---- | ---- |
| Runtime | <OS and runtime version> |
| Services | <service, port, and start command> |
| Data | <database snapshot, fixture, or seed> |

## Cases

| ID | Precondition | Steps | Expected |
| ---- | ---- | ---- | ---- |
| TC-01 | <state before the case> | <numbered actions> | <observable result> |

## Regression set

- <existing check that must stay green>

## Exit criteria

- <count, command, or percentage that closes the run>

## Risks

- <risk, its detection signal, and the case that covers it>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<version or batch>` | Version from the release rule or the batch file name |
| `<role>` | Owner from the lifecycle table |
| `<numbered actions>` | Ordered steps a second person can replay |
| `<observable result>` | Screen, status code, body, or count, never "works" |
| `[optional]` sections | A section marked optional may be deleted whole |

## Filling instructions

- Write the plan before implementation starts; a case added during the run belongs in the report as an uncovered area.
- Give every case an ID the report can cite.
- Name the data source, not just "a database".
- Keep one expected result per case; split a case that has two.
- Delete sample rows and annotations before committing.

## Verify

- Required sections present, every placeholder replaced, links resolve, and the rule and template agree.
