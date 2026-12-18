# template

Governing rule: [rules/workflow/management/rule.md](../../../rules/workflow/management/rule.md)

## Purpose

The one-page milestone record: the deliverable, the acceptance that proves it, the evidence of its execution, and the risk carried while it is open. A date appears only as the day the acceptance ran, never as the milestone's definition.

## Skeleton

```markdown
# <Milestone name>

<One sentence: the deliverable that exists when this milestone closes>

## Deliverable

- Artifact: <path, capability, or result that exists at closure>
- Out of scope: <what stays outside this milestone>

## Acceptance

1. <Command, check, or observation that proves the deliverable>
2. <Second condition>

## Evidence

- Executed: <the command run, or the observation made>
- Result: <exit code, count, or stored artifact path>
- Day run: <YYYY-MM-DD>

## Risks

- <R-00N>: <risk carried from the register, or "none">

## Status

`open` / `closed`. Owner: <one role or name>
```

## Placeholder reference

| Placeholder | Description |
| ---- | ---- |
| `<Milestone name>` | The deliverable in a few words, such as "workflow rules registered" |
| `<One sentence: ...>` | Thirty words or fewer, naming what exists at closure |
| `<path, capability, or result>` | What can be inspected afterwards; a plan or a percentage does not qualify |
| `<what stays outside>` | The adjacent work deferred to a later milestone |
| `<Command, check, or observation ...>` | A reproducible check; "reviewed" alone is not acceptance |
| `<the command run, or the observation made>` | The literal command or the specific observation |
| `<exit code, count, or stored artifact path>` | Evidence another person can re-run |
| `<YYYY-MM-DD>` | The day the acceptance executed, not the planned date |
| `<risk carried from the register, or "none">` | An id from the risk register, with its state |
| `[bracketed name]` | Bracket notation marks an optional field; every field in this skeleton is required, so none is bracketed |

## Filling

- Write the deliverable first, then the acceptance that proves it; a milestone whose acceptance cannot be written has not been defined.
- Keep acceptance to observable conditions: a command, a count, a stored artifact, or a screen state.
- Write the evidence line only after the acceptance ran; the record is closed by execution, not by filling.
- Leave the day-run field empty while the milestone is open; fill it with the execution day at closure.
- Reference the risk row by id instead of restating the risk.
- Keep the file open at one cell per field, and give it a name that matches the milestone.

## Verify

- Milestone defined by deliverable plus acceptance, no date used as the definition, per [the management rule](../../../rules/workflow/management/rule.md).
- Acceptance observable and executed, evidence with a day, and the status `closed` only after that.
- At most one milestone is `open` at a time, and the queue row that closes it names the id, per [the task queue rule](../../../rules/workflow/intake/rule.md).
- Risk ids resolve in [the risk register](../risk-register/template.md).
