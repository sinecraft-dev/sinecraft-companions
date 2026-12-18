# template

Governing rule: [rules/workflow/requirement/rule.md](../../../rules/workflow/requirement/rule.md)

## Purpose

The one-page requirement record that travels from a first statement to a task queue row. It carries the necessity answers, the in/out scope, the acceptance line, the priority, the risks, and the change history, so the queue row can link to it instead of repeating it.

## Skeleton

```markdown
# <Requirement title>

<One sentence: the outcome this requirement buys>

## Source and stakeholder

- Source: <who or which channel raised it>
- Stakeholder: <who decides, who uses the result>
- Date: <YYYY-MM-DD>

## Problem

<What is wrong or missing today, naming the file, screen, count, or error that shows it>

## Necessity

| Question | Answer |
| ---- | ---- |
| What breaks or is lost if the work is not done | <the loss, with its size> |
| Who needs it, and how often | <a role and a frequency> |
| Cheaper alternative, and why it loses | <the alternative and the cost that rejects it> |
| Why now | <what makes this batch the right one> |

## Scope

- In: <capability or behaviour, one item per acceptance line>
- Out: <what stays untouched, and why it can wait>

## Acceptance

1. <Observable result, command, or screen state that proves the first in item>
2. <Second check>

## Priority

`P<0-3>`. Interruption cost: <which row a P0 displaces, or "none">

## Risks

- <risk>: <trigger>, <mitigation>

## Change log

| Date | Change | Supersedes |
| ---- | ---- | ---- |
| <YYYY-MM-DD> | <what changed in this record> | <T-NNN, or "none"> |
```

## Placeholder reference

| Placeholder | Description |
| ---- | ---- |
| `<Requirement title>` | The outcome in a few words, not the technique used |
| `<One sentence: ...>` | Thirty words or fewer, naming what the user gains |
| `<who or which channel ...>` | A person, a chat thread, an issue; "the user" alone is a defect |
| `<a role and a frequency>` | Who meets the problem and how often, such as "every batch" or "twice a month" |
| `<the loss, with its size>` | A count, a time, a broken flow; not "it feels wrong" |
| `<the alternative and the cost that rejects it>` | The cheaper path and the concrete cost that loses |
| `<capability or behaviour>` | What becomes true, not which file changes |
| `<Observable result ...>` | A count, a state, a command exit code, a visible screen state |
| `<risk>` | One row per real risk; delete the section when there is none |
| `[bracketed name]` | Bracket notation marks an optional field; this skeleton requires every field, so none is bracketed |

## Filling

- Fill the necessity table before the scope; a scope without necessity answers has no reason to exist.
- Write in and out as two separate lists; never merge them into one path list.
- Keep one acceptance line per in item, and make each line passable or failable by a check.
- Rewrite the change log instead of deleting a superseded answer; the superseded line is the audit trail.
- Delete the skeleton's explanation rows and this section's examples once the record is real; never leave `todo`.

## Verify

- Necessity: all four questions answered, the alternative recorded, the priority set, per [the requirement rule](../../../rules/workflow/requirement/rule.md).
- Scope: in and out lists both present, every in item paired with acceptance.
- Acceptance: an observable result, command, or screen state; no adjective stands alone.
- Record: source and stakeholder named, title and one sentence present, change log current.
- Queue: the row links to this record and carries the priority and affected paths, per [the intake rule](../../../rules/workflow/intake/rule.md).
