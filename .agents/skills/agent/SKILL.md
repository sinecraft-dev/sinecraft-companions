---
name: agent
description: Write or revise rules, references, skills, and templates under .agents. Use when adding model-readable content or fixing one that agents ignore.
---

# skill

## When to use

Writing or changing anything under `.agents\`: `rule.md`, `reference.md`, `SKILL.md`, `template.md`, a note, or an index.
Human-facing READMEs and project documents are out of scope.

## Inputs

- Target path and its layer: rule, reference, skill, template, or note
- The behavior the file constrains, and the observable signal that makes a reader open it

## Steps

1. Place by layer: requirement goes to a rule, reasoning and external authority to a reference, action order to a skill, fixed structure to a template.
2. Write the trigger first, naming an observable signal such as a changed file or an action being taken; never write unfalsifiable phrasing such as "understand X".
3. Cite instead of copy: keep one source per fact and link it from everywhere else, so the two cannot drift.
4. Register the file in its category index and in the layer index; a file missing from both is invisible.
5. Check discovery: ASCII path, `name` equals the skill directory, one level of topic per file, heading equal to the search keyword a reader would use.
6. Run `pwsh scripts/check-docs.ps1` before committing; it validates the skill indexes and the pointer files. After any structural change follow [project-rule-sync](../project-rule-sync/SKILL.md).

## References

- Rules: [rule.md](../../rules/agent/rule.md)
- References: [reference.md](../../references/agent/reference.md)
- Templates: [template.md](../../templates/agent/template.md)
- Index: [skill.md](../skill.md)

## Done criteria

- The file sits in the layer that matches its content, and no content duplicates another file
- The trigger is decidable: a reader can answer "should I open this now"
- Both indexes list the file, and the directory and file tables are regenerated
- `check-docs.ps1` passes

## Failure handling

- Content straddles two layers: split it, one responsibility per file
- Rule or reference is unclear: anything expressible as "must / must not" is a rule, anything explaining "why" is a reference
- A skill duplicates an existing one: merge into the existing skill and keep one entry point
