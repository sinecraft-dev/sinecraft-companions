# reference

Rule: [rule.md](../../../rules/workflow/authorization/rule.md)

## Authoritative sources

- Kanban: pull-based work, one item in progress, the queue as the only intake
- MoSCoW prioritisation: must, should, could, will not, as a coarse ordering that needs no estimates
- WSJF (SAFe): cost of delay divided by job size, for ordering without arguing about effort
- Weinberg, "Quality Software Management": context switching cost, the case for batching interruptions

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Analysis request | A report of a problem or a question; produces a finding, not a change |
| Implementation request | An explicit instruction to change code |
| Priority band | The coarse ordering that decides what runs next |
| Preemption | Interrupting a running row for a higher priority one |
| Cost of delay | What waiting costs, the only number worth comparing across rows |

## Reading a request

| Utterance | Reading | Effect |
| ---- | ---- | ---- |
| "This looks wrong" | Analysis | Queue an observation with a suspected cause |
| "Why is it like this" | Analysis | Answer, and record a row only if a change is implied |
| "Fix it" | Implementation | The row may start |
| "Also fix X" while Y runs | New row | X joins the queue, Y keeps its state |
| "This page is ugly" | Analysis | Never permission to restyle |

## Why analysis-first pays

- A change made before the cause is known has to be reverted, and the revert costs more than the read
- A finding written into the queue survives the session; a finding told in chat does not
- The person keeps control of scope, which is the only thing they can decide without reading the code

## Common pitfalls

- Treating a bug report as an instruction, then shipping a fix the person wanted to discuss
- Bundling an adjacent fix into a requested change, which makes both unreviewable
- Priority inflation, where everything becomes `P1` and the order stops meaning anything
- Silent reordering, so the person loses the ability to predict what comes next
- Queue rows without an outcome, so "done" is a matter of opinion

## Recommended ecosystem

- Boards: GitHub Projects, Linear, Jira; a single Markdown table is enough for one repository
- Priority frameworks: MoSCoW, WSJF, RICE
- Traceability: commit trailers naming the row id
