# reference

Knowledge base for the management rules: milestone, risk, estimation, and retrospective; rules live in `rules\workflow\management`, templates in `templates\workflow\milestone` and `templates\workflow\risk-register`.

## Why a milestone is a verified deliverable

PMBOK treats a milestone as a zero-duration event marking a significant point, which fixes the point but not what proves the point was reached. Binding the point to an accepted deliverable makes completion observable, so a milestone cannot arrive with the calendar alone.

| Practice | What marks the point | Failure it avoids |
| ---- | ---- | ---- |
| Date milestone | The calendar date | A milestone closes with nothing proven |
| Deliverable plus acceptance, used here | The acceptance is executed and its evidence stored | Completion is a fact, not an announcement |
| Definition of done (Scrum) | A shared checklist applied to every increment | "Done" means one thing across batches |

One milestone open at a time follows from attention being the scarce resource: parallel milestones split every acceptance into partial evidence, and each partial claim looks complete while none is.

## Why a risk needs an observable trigger

A register built from ISO 31000 practice records id, description, trigger, impact, likelihood, mitigation, owner, and state; the trigger is the part that turns a list into a monitoring device. PRINCE2 defines a risk trigger as the defined event that indicates the risk has occurred, and escalation as management by exception: the owner acts when the trigger fires, not when someone remembers the risk.

| Field | Purpose | Weak-entry signal |
| ---- | ---- | ---- |
| Trigger signal | Decides when the risk becomes a task | "might be a problem" |
| Impact | Sizes what the batch loses | "bad" |
| Probability | Orders the register | a number with no stated basis |
| Mitigation | Names the preventive step and the fallback | one step for both cases |
| Owner | One name to act or report | a team name |
| State | Open, promoted, or closed | left stale after closure |

Escalation through intake keeps the promoted work inside the queue discipline it would otherwise bypass: the row inherits a priority and a path list, and the gate can trace its commit.

## Why estimation needs calibration and a range

The cone of uncertainty (Boehm) shows that an early estimate is a range whose width shrinks with evidence; a point value fabricates precision the evidence does not support. Reference class forecasting (Flyvbjerg) replaces an inside view of the current batch with the actual duration of comparable past ones, which is also what the XP practice "yesterday's weather" does for capacity: the recent actual throughput, not the hoped-for one.

| Estimation failure | Mechanism | Correction |
| ---- | ---- | ---- |
| Point value treated as a promise | Precision borrowed from nothing | A range with named bounds |
| Estimate from the plan, not the record | Planning fallacy | Calibrate against closed batches |
| Capacity overrun answered with hours | The capacity is the constraint | Cut scope instead |
| No actual duration recorded | The next estimate has no data | Write the actual at closure |

Little's law supplies the capacity reading: work in progress divided by throughput gives the expected cycle time, so a full batch queue predicts delay before any estimate is made.

## Why a retrospective must produce actions

The retrospective is the act step of the Deming cycle: a review that changes nothing leaves the next batch in the same state as the last. Kerth's prime directive keeps the review blameless, which is what lets an action name a mechanism rather than a person. An action routed into the queue or into a rule, template, or script is a change that survives the session; an insight without a destination is gone at the next context switch, and a sibling reference already lists "a retrospective lists feelings and no owner" as a failure in [the lifecycle knowledge base](../../docs/lifecycle/reference.md).

| Output | State after the session | Why |
| ---- | ---- | ---- |
| Insight, no action | Forgotten | Nothing was changed |
| Action with owner and due date | Recorded in a note | Someone answers for it |
| Action routed to the queue or a rule, template, or script | Enforced | The mechanism carries it |

## Sources

- PMBOK Guide (PMI): milestone as a zero-duration significant point, risk register fields
- ISO 31000: risk principles, likelihood and consequence, monitoring and review
- PRINCE2: risk trigger, tolerance, and management by exception
- Scrum, definition of done: shared, verifiable completion criteria
- Barry Boehm, Software Engineering Economics: the cone of uncertainty
- Bent Flyvbjerg, reference class forecasting: calibrating against comparable past cases
- Kent Beck, Extreme Programming Explained: yesterday's weather and capacity from actual throughput
- W. Edwards Deming, PDCA: retrospective as the act step
- Norm Kerth, Project Retrospectives: the prime directive and blameless review
