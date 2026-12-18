# rule

Knowledge base: [reference.md](../../../references/agent/rule/reference.md)

## Scope

Every `rule.md` under `.agents\rules`, and the decision of whether a fact belongs in a rule at all.

## One topic per file

- A directory holds exactly one `rule.md`, at any depth: `rules\<category>\<topic>\rule.md`.
- That file is the index of its directory when the directory has subdirectories, and states the requirements when it is a leaf. One name serves both roles, so splitting deeper never needs a second file name.
- A topic that outgrows one screen splits into subdirectories, each holding one `rule.md`; the parent `rule.md` becomes their index.
- A topic that would need two unrelated checklists is two topics.
- The parent `rule.md` links every child `rule.md`; `scripts/check-docs.ps1` fails on a child that no parent links.

## Structure

1. `# rule` as the only H1, so the heading equals the file name
2. `Knowledge base: [reference.md](...)` directly below the H1
3. `## Scope`: which artifacts the rule governs
4. Requirement sections, named for the object they constrain
5. A closing link to the parent `rule.md` and the skill entry point

## Wording

- Write requirements as `must`, `must not`, or a bare imperative; never write `should consider` or `it is recommended`.
- State the current value, never the change: write `500 ms`, not `reduced from 800 ms to 500 ms`.
- Keep one sentence per requirement; split clauses joined by `and` when they can fail independently.
- Name the observable signal that proves compliance; a requirement nobody can check is decoration.
- No rationale: the reason, the comparison, and the citation belong to the reference.

## Prohibited content

| Prohibited | Belongs in |
| ---- | ---- |
| Background, history, alternatives considered | Reference |
| Step order, commands to run in sequence | Skill |
| Skeleton text to copy | Template |
| A `Verification` or `Checklist` section repeated in every file | The checker script |
| English and Chinese in one file | Separate document pair |

## Registration

- List the file in `rules\<category>\rule.md` with one purpose sentence.
- Keep the category row in `rules\rule.md` current.
- Regenerate `project\path\rule.md` and `project\file\rule.md` after adding or removing a rule.

## Size

- A rule fits on one screen; beyond that, split the topic or move detail into the reference.
- Every section must be readable on its own, because readers arrive by heading.

Skill entry point: [skills\agent\SKILL.md](../../../skills/agent/SKILL.md). Category index: [rule.md](../rule.md).
