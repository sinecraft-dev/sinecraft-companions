# reference

Rule: [rule.md](../../../rules/workflow/confirmation/rule.md)

## Authoritative sources

- Amazon "one-way door / two-way door" decisions: reversible choices are made by the team, irreversible ones escalate
- RFC culture (IETF, Rust, Python PEPs): a proposal, a comment period, an accepted or rejected end state
- Architecture Advice Process (Zalando): anyone may decide, after consulting those affected
- Nielsen on question framing: an option set changes the answer more than the question does

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Reversibility | Whether a wrong pick can be undone cheaply; the threshold for asking |
| Option content | The concrete values behind a choice, not its label |
| Cost of waiting | What the blocked row loses while the question stays open |
| Parking | Moving a blocked row out of the critical path instead of stalling the batch |
| Answer artifact | The note that replaces the question and keeps the rejected option |

## Why a written option set

- A question without options invites a vague answer, and a vague answer becomes rework
- Writing the cost of each option forces the asker to check whether the question is worth asking at all
- Recording the rejected option prevents the same discussion two months later

## Common pitfalls

- Asking about reversible choices, which turns the person into a bottleneck
- Options written as labels (`A` / `B`) with the content left implicit
- A second confirmation file per batch, so open questions live in several places
- Answering a question by implementing the assumed default, which hides the decision
- Keeping answered rows as history, so the queue grows and the open items disappear in the noise
- A question asked in chat only, which the next session never sees

## Recommended ecosystem

- Formats: RFC, ADR, a Markdown table with one row per question
- Tooling: a checker that compares id sets across language pairs, and that links each blocked row to its question
- Process: a weekly sweep that closes or merges stale questions
