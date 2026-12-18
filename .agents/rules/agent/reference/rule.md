# rule

Knowledge base: [reference.md](../../../references/agent/reference/reference.md)

## Scope

Every `reference.md` under `.agents\references`, and the decision of whether a fact is knowledge or a requirement.

## One topic per file

- A directory holds exactly one `reference.md`, at any depth: `references\<category>\<topic>\reference.md`.
- That file is the index of its directory when the directory has subdirectories, and carries the knowledge when it is a leaf.
- The path mirrors the rule path one for one, so a rule and its knowledge base cannot drift apart silently.
- A reference without a rule is a topic that has no requirement yet; it must be folded into an existing reference.
- The parent `reference.md` links every child `reference.md`; `scripts/check-docs.ps1` fails on a child that no parent links.

## Split by instance

A topic whose knowledge is a set of comparable instances splits one directory per instance, and the parent `reference.md` becomes their index:

```
references\ui\component\reference.md            the model: props, state, composition
references\ui\component\button\reference.md     one instance
references\ui\component\table\reference.md      one instance
```

- Use an instance directory when the entries share a shape but differ in content, so a reader opens only the one they need.
- Keep one file when the entries are rows of a single comparison; splitting one table across directories costs a lookup and buys nothing.

## Structure

1. `# reference` as the only H1, so the heading equals the file name
2. `Rule: [rule.md](...)` directly below the H1
3. `## Authoritative sources`
4. `## Core concepts`
5. `## Common pitfalls`
6. `## Recommended ecosystem`

Sections without content are deleted rather than left empty, and the order of the remaining sections stays fixed.

## Prohibited content

- Requirement verbs that address the reader: knowledge is descriptive, so `must` and `must not` appear only inside a quoted standard, with its source named.
- A copy of the rule text: summarize, then link; a second copy of a requirement is a second source of truth.
- Bare URLs as the whole content of a line: cite the name, the version, and what it settles.
- Steps: how to work belongs to a skill.
- Change narration, such as `this was previously handled by ...`.

## Wording

- Write in the present tense and the third person; the subject is the standard, the library, or the practice.
- Every claim names where it comes from; a claim without an origin is an opinion and does not belong here.
- Prefer tables: one row per concept or per pitfall, one clause per cell.
- Keep each section to the size of a screen; a longer section is a topic that needs splitting.

## Registration

- Link the reference from the owning rule's first line, and from `references\<category>\reference.md`.
- Keep the category row in `references\reference.md` current.
- Regenerate the project tables after adding or removing a reference.

Skill entry point: [skills\agent\SKILL.md](../../../skills/agent/SKILL.md). Category index: [rule.md](../rule.md).
