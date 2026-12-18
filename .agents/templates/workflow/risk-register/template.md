# template

Governing rule: [rules/workflow/management/rule.md](../../../rules/workflow/management/rule.md)

## Purpose

The register that carries every batch-stopping risk from identification to closure, plus the escalation record that turns a fired trigger into a queue row and the closure record that names the outcome.

## Skeleton

```markdown
# <Batch or milestone id> risk register

## Register

| id | description | trigger signal | impact | probability | mitigation | owner | state |
| ---- | ---- | ---- | ---- | ---- | ---- | ---- | ---- |
| <R-00N> | <what can happen, one line> | <metric with threshold, or event> | <what it stops, measured> | `high` / `medium` / `low` | <preventive step and fallback> | <one role or name> | `open` / `promoted` / `closed` |

## Escalation

| risk | queue row | priority | promoted on |
| ---- | ---- | ---- | ---- |
| <R-00N> | <T-NNN> | <P0-P3> | <YYYY-MM-DD> |

## Closure

| risk | outcome | evidence |
| ---- | ---- | ---- |
| <R-00N> | <what happened, and what the mitigation bought> | <check, count, or artifact path that proves it> |
```

## Placeholder reference

| Placeholder | Description |
| ---- | ---- |
| `<Batch or milestone id>` | The batch id or milestone name the register covers |
| `<R-00N>` | Register id, unique within the register, in the order identified |
| `<what can happen, one line>` | One risk per row; two risks in one line split into two rows |
| `<metric with threshold, or event>` | The signal that fires the risk, such as "the validation pass fails" or "two units blocked on one path" |
| `<what it stops, measured>` | What the batch loses, in units the reader can compare |
| `high / medium / low` | Probability band; add the stated basis in the mitigation cell when the band is contested |
| `<preventive step and fallback>` | What lowers the probability, and what runs if the trigger fires |
| `<one role or name>` | Exactly one owner; a team name is not an owner |
| `open / promoted / closed` | Current state; `promoted` requires an escalation row |
| `<T-NNN>` | The queue row created when the trigger fired |
| `<what happened, and what the mitigation bought>` | What the trigger did, what the response changed, and whether the risk remains |
| `[bracketed name]` | Bracket notation marks an optional field; every field in this skeleton is required, so none is bracketed |

## Filling

- Add a row when the risk is identified, not when it fires; a register written after the event records history, not risk.
- Write the trigger signal first and the description second; a row whose trigger cannot be observed is not registerable.
- Keep one owner per row, and name the person or role who acts when the signal fires.
- When a trigger fires, add the escalation row and create the queue row in the same action.
- Close a row only with the closure record filled; a state change without an outcome loses the lesson.
- Re-read the open rows at each batch validation pass and update probability against the batch's actual progress.
- Delete nothing: keep `closed` rows for the next calibration.

## Verify

- Every row has all eight fields, per [the management rule](../../../rules/workflow/management/rule.md).
- Every trigger signal is an observable metric with a threshold or a named event.
- Every `promoted` row resolves to an existing queue row, and the queue row names the risk id, per [the task queue rule](../../../rules/workflow/intake/rule.md).
- Every `closed` row has an outcome and evidence, and open rows were read at the batch validation pass.
- The register id naming so the queue row and the milestone can point back to it.
