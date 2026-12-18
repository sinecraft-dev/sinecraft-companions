# rule

Knowledge base: [reference.md](../../../references/docs/template/reference.md)

## Scope

Every template under `.agents\templates`, plus the decision of whether an artifact needs a template at all.

## When to create a template

Create one only when all three hold:

1. The same artifact appears **three or more times** (several README files, several module architecture documents, several language skeletons)
2. The structure is stable and the fields are essentially fixed
3. The filling requirements are explicit and the placeholders can be enumerated

Do not create templates for README or `AGENTS.md`: they have a fixed section order but no fixed fields, so rules plus a knowledge base constrain them well enough.

## Structure

1. Purpose (which artifacts the template covers)
2. Skeleton (headings and paragraphs the author can copy verbatim)
3. Placeholder reference (meaning and example for each `<placeholder>`)
4. Filling instructions and prohibitions

## Placeholders

| Form | Meaning |
| ---- | ---- |
| `<name>` | Required; delete the angle brackets after filling |
| `[optional]` | The whole block may be deleted |
| `<!-- -->` | Author-facing note; delete before committing |

Never leave undefined placeholders such as `todo`, `TODO`, or `<fill me in>` in a template.

## Templates and rules

- A rule states what must be satisfied; a template shows what to write
- Every template links its rule from the top; every rule links its template from the end
- When a rule changes, re-check the template, and the other way round

## Authoring, refactoring, verification

| Action | Requirement |
| ---- | ---- |
| Author | Pick the template, copy the skeleton, fill placeholders, delete notes, self-check |
| Refactor | Diff against the template first, replace step by step, keep semantics, review the diff |
| Verify | Required sections present, no placeholder residue, links resolve, no conflict with the rule |

Step-by-step procedures live in [skills\docs\SKILL.md](../../../skills/docs/SKILL.md) for documentation artifacts and in [skills\agent\SKILL.md](../../../skills/agent/SKILL.md) for rules, references, and templates themselves.
