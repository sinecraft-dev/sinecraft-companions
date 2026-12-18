# rule

Knowledge base: [reference.md](../../../references/workflow/council/reference.md)

## Scope

Consequential choices with multiple viable routes: architecture, data models, external services, cost, legality, security, schedule, and competing stakeholder interests. Routine reversible implementation details stay with the implementer.

## Boundary

- An explicit user request defines the objective, scope, and execution mandate; a council chooses a route within that mandate.
- Record missing objectives, access consent, spending authorization, destructive operations, and other permissions the council cannot grant under [required input](../confirmation/rule.md) and the [participation page](../../../council/participation.md).
- Do not ask the user to choose a technical route merely because several options exist.
- Council votes cannot override host permissions, law, safety, confidentiality, resource ownership, or required code-owner approval.
- A role is an interest represented by a participant, not proof of professional qualification. Legal uncertainty needs verified sources or qualified advice, not a role-playing assertion.

## Membership

- Select relevant seats from [the member registry](../../../council/members.md) and justify omitted affected interests before soliciting ballots.
- Freeze the electorate, roles, acceptance constraints, budget, and option definitions in the record before voting. A material change starts a new round.
- A consequential vote has at least three distinct participants. Each participant has one equal vote regardless of the number of roles represented.
- Record the participant's actual human or agent execution handle and evidence reference. Several perspectives written by one agent are one participant, not independent votes.
- The user may hold a seat or chair the session, with one ordinary vote and no casting vote. An unavailable user is not a presumed vote.
- The chair coordinates scope, evidence, and record keeping; it does not choose the winner. The chair only votes if included in the frozen electorate.
- Add relevant interests, not duplicate voters to manufacture a majority. Record conflicts of interest and recusals; a membership change resets the round.

## Evidence and ballot

- A user may submit a suggestion with or without a seat. Link it to the relevant task or proposal; record its source and disposition. It is not a ballot and cannot authorize execution.
- Compare two or more feasible options, including deferral or no change when viable; name scope, benefits, costs, uncertainties, reversibility, and validation for each.
- Identify mandatory constraints separately from preferences. An infeasible option is ineligible regardless of popularity.
- Solicit initial evaluations independently, then expose objections and request final ballots against the same option revision.
- A ballot names one option or abstention, its evidence, confidence, risks, and response to material objections.
- An evaluation identifies the represented interests and distinguishes measured facts, sourced estimates, and assumptions. A numerical score without those inputs is not evidence.
- Count only actually returned ballots. Unavailable reviewers and unexecuted evaluations remain pending; never invent consensus.
- A supported unresolved legal, security, or data-loss constraint blocks the affected option until resolved. A preference objection is recorded dissent, not a unilateral veto.

## Decision

- Quorum is at least two thirds of the frozen electorate, rounded up; an explicit abstention counts toward quorum but not support.
- A winner requires more than half of the entire electorate, not merely the votes returned, and must satisfy every mandatory constraint.
- Select exactly one implementation route. Mark other routes deferred with a revisit trigger, or rejected with a reason; do not implement alternatives in parallel as insurance.
- With no quorum, no strict majority, a tie, or unresolved mandatory constraints, record `blocked`; gather missing evidence or revise the proposal and start a new round. The chair does not break ties.
- A decision records dissent, uncertainty, verification, review triggers, execution authorization, and the tasks that will implement it.
- Its blocked task uses `pending-confirmation` with the `D-NNN` id in the note; after a valid decision and required execution consent it returns to `todo`. The task queue does not need a duplicate user-choice item for technical deliberation.
- Choosing a route does not authorize its consequential side effects. A `decided` record with missing execution consent remains unimplemented.

## Records

- [council.md](../../../council/council.md) indexes durable records under `.agents/council/records/`; one JSON record per round uses [the decision template](../../../templates/workflow/council/template.md).
- A new round links `supersedes` to the earlier record; keep the earlier ballots intact. Never retroactively change the electorate or options of a closed round.
- Validate record shape and majority arithmetic with `node scripts/check-council.mjs`; separately review the authenticity of participants and evidence, which the checker cannot establish.
- Notes link a record for rationale and implementation validation. Host memory links the authoritative source; neither duplicates the ballot store.
- A `C-NNN` item already open in the confirmation queue keeps its id and pending state until it is resolved individually; routing it to a council round is not an answer.

Skill: [workflow-council](../../../skills/workflow-council/SKILL.md). Category: [rule.md](../rule.md).
