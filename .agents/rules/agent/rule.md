# rule

Agent layer rules cover model-readable content, capability boundaries, and persistent knowledge. Rules state requirements, references carry reasoning and external authority, skills carry action order, and notes preserve decisions.

## Index

| Name | Link | Description |
| ---- | ---- | ---- |
| Rule file | [Rule file](rule/rule.md) | One topic per file, required sections, imperative wording, no rationale, no procedure |
| Reference file | [Reference file](reference/rule.md) | Authoritative sources, concepts, pitfalls, ecosystem; never states a requirement |
| Skill file | [Skill file](skill/rule.md) | One task per skill, discovery frontmatter, flat layout, steps, done criteria, pointer files |
| Note file | [Note file](note/rule.md) | One decision per note, state and type directories, archiving without rewriting |
| Capabilities | [Capabilities](capability/rule.md) | MCP discovery and permission boundaries, canvas persistence, provider scope |
| Memory | [Memory](memory/rule.md) | Authoritative sources, notes, council records, and optional host retrieval memory |

## Scope

- Rule: what must be true, and how a violation is recognised.
- Reference: why it is true, and which external authority says so.
- Skill: in what order to work, and how to know the work is finished.
- Note: what was decided, what was given up, and how it was validated.
- Capability: which tool or surface may act, within which permission and data boundary.
- Memory: which record owns a fact, and what an optional retrieval store may copy.

Templates are out of scope: their authoring requirements live in `rules\docs\template\rule.md`.

## Routing

- Adding an acceptance criterion: `rule`.
- Adding background, a citation, or a comparison: `reference`.
- Adding or reordering steps: `skill`.
- Recording a decision: `note`.
- Unsure between rule and reference: a sentence with must or must not is a rule; everything else is a reference.

Knowledge may cite a rule or inherit ownership from an index. Many references can support one rule and one workflow skill. The skill entry point is [agent](../../skills/agent/SKILL.md).
