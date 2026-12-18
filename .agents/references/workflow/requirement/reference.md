# reference

Knowledge base for requirement analysis; rules live in `rules\workflow\requirement`, skills in `skills\workflow-requirement`.

## Why necessity comes first

A queue that admits every request without a necessity test turns attention into backlog, and every later row inherits the delay. Three standard lenses make the test cheap before any scheduling happens:

| Lens | Reading | Role at this layer |
| ---- | ---- | ---- |
| Cost of delay, as used by WSJF (SAFe) | The value and urgency lost per unit of time the work waits | Ranks a row after its necessity is established |
| MoSCoW (DSDM) | Must, Should, Could, Won't, with Won't written down | Produces the out-of-scope list that a path list cannot express |
| Kano | Basic, performance, delighter | Explains why a polite request loses to a repair |

The interruption cost of a running row is already priced in [the authorization knowledge base](../authorization/reference.md); the requirement layer prices non-delivery before a row competes for a slot.

## The four questions

The four questions are the "definition of ready" gate of Scrum practice narrowed to four decisions, plus the feasibility test from Wiegers' requirement attributes.

| Question | Failure it prevents |
| ---- | ---- |
| What breaks or is lost if the work is not done | Requests that only restate a preference or a mood |
| Who needs it, and how often | A single observation generalised into a feature |
| Which cheaper alternative exists | Building when a setting, a document, or a deletion would do |
| Why now | A backlog that grows without ever being ordered against current work |

An answer that cannot name a person, a frequency, or a loss is a wish; recording it as `P3` preserves it without letting it compete.

## Scope and acceptance failure modes

| Failure | Signal | Consequence |
| ---- | ---- | ---- |
| Scope written as a path list | No in/out lists, only files | The promisor and the reviewer read different promises |
| Scope without an out list | Everything adjacent gets pulled in | The batch has no closure, and review finds "while we were there" edits |
| Acceptance written as an adjective | "cleaner", "faster", "more usable" | The row closes on opinion, and the gate cannot audit it |
| Acceptance written after implementation | Criteria first appear in the completed row's evidence cell | The criterion is reverse-engineered from what happened to be built |
| Acceptance that names a path instead of a result | "change X.vue" | A file edit is not a behaviour; a regression passes the check |

INVEST (Bill Wake) supplies the companion test for the record itself: independent, negotiable, valuable, estimable, small, testable.

## Change and re-evaluation

A changed requirement invalidates three surfaces, and each is re-read rather than assumed:

| Surface | What to re-read |
| ---- | ---- |
| The record | Necessity, scope, and acceptance carry the new outcome |
| Dependent rows | Rows naming the superseded id, or waiting on its output, are re-prioritised |
| Stored artifacts | Documents, generated files, and rows whose evidence cites the old outcome |

A supersession line in the new record is the audit trail; a silent edit of the old row loses the reason the change happened, which is the only part a later reader cannot reconstruct.

## Sources

- SAFe, WSJF and cost of delay: ordering work by value and urgency per unit of time
- DSDM, MoSCoW prioritisation: the four coarse levels and the written Won't list
- Kano model: basic, performance, and delighter expectations
- IIBA BABOK v3: requirement classification and elicitation techniques
- Karl Wiegers, Software Requirements: requirement attributes, feasibility, and necessity
- Scrum, definition of ready: what a work item needs before it can be scheduled
- Bill Wake, INVEST: the quality test for a single requirement
