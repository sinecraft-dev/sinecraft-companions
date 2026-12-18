# rule

Knowledge base: [reference.md](../../../references/workflow/management/reference.md)

## Scope

Milestone, risk register, estimation, and retrospective for a batch that already has a queue row. Intake, authorization, confirmation, and concurrency decide everything else.

## Milestone

- Define a milestone as one verifiable deliverable plus the acceptance condition that proves it; a date is a forecast, never a milestone.
- Open one milestone at a time; open the next only after the current one closes.
- Close a milestone only after its acceptance has been executed and the evidence is written into its record.
- Reference the milestone id from the queue row that closes it, using [the milestone template](../../../templates/workflow/milestone/template.md).

## Risk register

- Register every risk that can stop the batch, one row per risk, in [the risk register template](../../../templates/workflow/risk-register/template.md).
- Fill all eight fields: id, description, trigger signal, impact, probability, mitigation, owner, and state.
- Write the trigger signal as an observable metric with a threshold or a named event; a judgement about likelihood is not a signal.
- Name one owner per risk; a risk without an owner is not registered.
- Promote a risk whose signal fires into a queue row under [the intake rule](../intake/rule.md), carrying the risk id and its priority.
- Review every open risk at the batch validation pass.
- Close a risk with its outcome and the evidence that closed it.

## Estimation

- Calibrate an estimate against the actual duration of comparable past batches and the capacity left in the current one; an estimate without a comparison is a guess.
- Give a range and name the basis of its lower and upper bounds.
- Cut the scope when the range exceeds remaining capacity; never answer an overrun with extra hours.
- Write the actual duration into the closing note so the next calibration uses real numbers.

## Retrospective

- Hold the retrospective after a batch or a production event closes, before the next batch starts.
- Produce one to three actions, each with an owner and a due date.
- Route every action into a queue row or into a rule, template, or script change; an action with no destination did not happen.
- Record the retrospective and its actions as a note under [the notes directory](../../../notes/), following [the notes rule](../../../notes/note.md).

## Must not

- Treat a date as a milestone, or close a milestone because its date arrived.
- Write a trigger signal as a feeling, or a probability without a stated basis.
- Commit to a point estimate, or fit an estimate to a deadline by lowering it.
- Write advice in place of an action, or an action with no owner or due date.

## Done criteria

- At most one milestone is open, and it carries a deliverable and an executed acceptance.
- Every open risk has all eight fields, and every fired trigger has a queue row.
- Every estimate names its comparable batch and its range, and the frozen scope fits the remaining capacity.
- Every closed batch has a retrospective note with one to three owned, dated actions, each routed to a destination.

Skill entry point: [skills/workflow/SKILL.md](../../../skills/workflow/SKILL.md). Category index: [rule.md](../rule.md).
