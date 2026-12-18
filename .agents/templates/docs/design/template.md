# template

Governing rule: [rules/docs/design/rule.md](../../../rules/docs/design/rule.md)

## Purpose

`docs\design\<topic>.md` when one build unit or one feature needs a detailed design before implementation. The document answers: what this unit is for, which interfaces it exposes and consumes, where its data lives, how its flows run and fail, how it is tested, and which queue rows deliver it.

## Skeleton

```markdown
# <Feature> detailed design

Status: <draft | current> | Owner: <person or role> | Last reviewed: <YYYY-MM-DD>

## Context and links

- Context: <the change or problem this design serves, one sentence>
- Requirement: <link to the requirement record or queue row T-NNN>
- Outline design: <link to the architecture section this unit belongs to>
- Page specification: <link to docs/design/pages/<slug>.md, or "none: no page changes">

## Goals and non-goals

- Goals: <capability this unit delivers, one item per acceptance line>
- Non-goals: <work left to another unit, and which unit>

## Interfaces

| Caller | Direction | Contract |
| ---- | ---- | ---- |
| <module, page, or client> | <outbound call / inbound call / event> | <signature, HTTP method and path, payload shape, error codes> |

## Data

| Data | Stored in | Owner | Migration |
| ---- | ---- | ---- | ---- |
| <record or field> | <SQLite table, JSON document row, in-memory state> | <module> | <none, additive, or rewrite step> |

## Flows

1. <Entry point and trigger>
2. <Step and the module that performs it>
3. <Commit or output, and the observable result>

- Exception: <condition, and where the flow returns>

## Failure modes

| Condition | Signal | Response | Recovery |
| ---- | ---- | ---- | ---- |
| <timeout, invalid input, missing row> | <log line, status code, screen state> | <retry, fallback, rejection> | <what the user or operator does> |

## Test plan

| Level | What it proves | Where |
| ---- | ---- | ---- |
| unit | <function or branch> | `<path>` |
| integration | <route or module boundary> | `<path>` |
| manual | <screen state or command> | <steps> |

## Open questions

| Question | Needs answer from | Blocks |
| ---- | ---- | ---- |
| <question> | <person or team> | <section or task row> |

Delete this table when it has no rows.

## Delivery

| Unit | Queue row | Paths |
| ---- | ---- | ---- |
| <unit name> | <T-NNN> | `<path>` |

## Decisions

- <link to a note under .agents/notes/ when a decision outlives this change>
```

## Placeholder reference

| Placeholder | Description |
| ---- | ---- |
| `<Feature>` | The build unit or feature in a few words, not the technique |
| `<draft \| current>` | `draft` while open questions remain; `current` once implemented |
| `<person or role>` | One named owner, not a team |
| `<T-NNN>` | The queue row that delivers the unit, per the workflow rules |
| `<outbound call / inbound call / event>` | Which side starts the interaction |
| `<signature, HTTP method and path, payload shape, error codes>` | Enough for the caller to code without reading this unit |
| `<none, additive, or rewrite step>` | `none` is a value; write it instead of leaving the cell blank |
| `<path>` | A real file, in backticks |

## Filling

- Fill context before anything else; a design without a requirement link has no owner to accept it.
- Write interfaces before data; the payload shape decides the storage, not the reverse.
- Write flows as numbered sentences, the main path first, then each exception with the step it returns to.
- Keep failure modes to conditions that can actually happen; drop the row when the condition cannot.
- Name a path or command in every test plan row, so the plan is runnable.
- Park unanswered questions in the confirmation queue, per the workflow rules; never leave a question without an owner.
- Describe only the current design; delete history and alternatives, and link a decision note instead.

## Verify

- Sections: all skeleton sections present, in order; open questions table deleted or owned.
- Links: requirement, outline design, and page specification resolve, per [the writing rule](../../../rules/docs/writing/rule.md).
- Interfaces: every cross-unit boundary has a caller, a direction, and a contract.
- Data: every record names its store and its migration, with `none` written out.
- Failure modes: each row names a signal and a recovery, not only a response.
- Test plan: each level names a path or a command.
- Delivery: every row names a real queue ID and the paths it touches.
