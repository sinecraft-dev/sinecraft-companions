---
name: workflow-council
description: Convene evidence-based route decisions with represented interests and recorded ballots. Use when consequential alternatives compete and an explicit technical or workflow route must be selected.
---

# skill

## When to use

Several feasible implementation routes have substantial architectural, data, legal, cost, security, or delivery consequences. Existing facts and routine reversible details do not need a council.

## Inputs

- Authorized task, objective, acceptance constraints, budget, and affected interests
- Candidate routes, current evidence, uncertainties, and any prior decision round
- Available actual participants and their evaluation capability; no invented reviewers

## Steps

1. Read the [council rule](../../rules/workflow/council/rule.md), the [council entry](../../council/council.md), and the [participation page](../../council/participation.md). Distinguish suggestions, ballots, and required input.
2. Create a proposed round from the [decision template](../../templates/workflow/council/template.md), link its task as `pending-confirmation` with the decision ID, and compare feasible routes, costs, constraints, reversibility, and verification.
3. Link suggestions from users or other contributors to the task or draft; record their evidence and disposition without counting them as votes. Select relevant interests from [members](../../council/members.md); appoint actual participants, record excluded interests and conflicts, and freeze the electorate and option revision before requesting votes.
4. Request independent initial evaluations with the common evidence pack, represented interests, bounded question, and a stop condition; use sub-agents only when authorized and useful, never multiple imaginary votes from one agent.
5. Record returned evidence, expose substantive objections, and request final ballots on the unchanged revision. Capture source handles, confidence, risks, and abstentions; leave unavailable responses pending.
6. Apply quorum and majority from the rule, checking constraint eligibility separately. Select one route only, or record a blocked outcome; give every alternative a rejected or deferred disposition.
7. Run `node scripts/check-council.mjs`, review evidence authenticity, and index the round in [records](../../council/records/records.md). Preserve earlier rounds through supersession links.
8. Link the result from the task and any [decision note](../../notes/note.md). Return the task to `todo` only when both the route and execution authorization are ready; otherwise retain its blocker.

## References

- Rationale: [council knowledge](../../references/workflow/council/reference.md)
- Sources and persistence: [memory governance](../../rules/agent/memory/rule.md)
- Tool and data boundaries: [capability governance](../../rules/agent/capability/rule.md)
- Implementation handoff: [workflow](../workflow/SKILL.md)

## Done criteria

- A record identifies actual participants and evidence; one participant has only one vote even when representing several interests.
- The route satisfies constraints, quorum, and majority, or the record explicitly states why it is blocked.
- One selected route, alternative dispositions, dissent, revisit triggers, and execution permissions are preserved.
- Structural validation passes; it is not presented as proof of expertise, evidence authenticity, or permission.

## Failure handling

- Too few independent participants or unavailable tooling: retain a proposed or blocked record; report the missing capability without inventing votes.
- No majority or unresolved constraint: obtain evidence or revise the proposal in a new round; the chair has no deciding vote.
- Unknown legal or financial premise: seek authoritative evidence or qualified advice, not confident role-play.
- Missing permission: record it as required input in the confirmation queue, not as a ballot.
