# Council

Entry for consequential route decisions. Use [participation](participation.md) to submit suggestions, see how to vote, or find where required intent or consent is recorded. [Members](members.md) define interests; [records](records/records.md) preserve the actual electorate, evidence, votes, dissent, and chosen route.

## Routing

| Situation | Route |
| ---- | ---- |
| Existing rule or verified fact already answers | Follow it; no vote |
| Small reversible implementation detail | Implementer decides within task scope |
| Multiple viable routes with substantial impact | [Council workflow](../skills/workflow-council/SKILL.md) |
| User suggestion or ballot | [Participation](participation.md) |
| Permission, spending, deletion, missing user objective | [Required input](../rules/workflow/confirmation/rule.md), separate from suggestions and ballots |
| Implementation and acceptance | [Task queue](../queue/task.md) |
| Rationale and outcome after the decision | [Notes](../notes/note.md), linking the decision |

## Current state

Round [D-001](records/D-001.json) on Minecraft multi-version support is open as proposed; no ballot has been returned yet. The member registry is a pool of interests, not a set of running agents.

## Source of truth

The [council rule](../rules/workflow/council/rule.md) owns membership, quorum, majority, and blocked outcomes. [Memory governance](../rules/agent/memory/rule.md) distinguishes these records from notes and optional host memory.
