---
name: agent-notes
description: Record decisions and proposals in .agents/notes with the right state and type. Use when a decision must persist.
---

# skill

## When to use

A decision, proposal, trade-off, or defect fix plan must be recorded; or stale notes are being cleaned up.

## Inputs

- Topic, conclusion, and the state the decision has reached
- Options that were live, what each one cost, and how the result was validated

## Steps

1. Choose the state and the type, then place the file at `.agents\notes\<state>\<type>\<topic>.md`; the permitted values are listed in [note/rule.md](../../rules/agent/note/rule.md).
2. Fill the structure from [note/template.md](../../templates/agent/note/template.md): context, options, decision, consequences, validation.
3. Answer the three questions the record exists for: why this option, what was given up, how it was validated; link code instead of quoting it.
4. Move the note to `implemented` only after the change lands, and write it in the present tense at that point.
5. Archive by moving the file and adding one line at the top with the reason; never rewrite the original body.

## References

- Rule: [note/rule.md](../../rules/agent/note/rule.md)
- Reference: [note/reference.md](../../references/agent/note/reference.md)
- Template: [note/template.md](../../templates/agent/note/template.md)
- Skills: [code-simplify](../code-simplify/SKILL.md), [project-rule-sync](../project-rule-sync/SKILL.md)

## Done criteria

- State and type match the content and the directory
- The three questions are answered, and the note holds exactly one decision
- The note links the rule or code it produced instead of quoting it

## Failure handling

- The state is uncertain: start in `proposed` and move it after landing; never pre-create an `implemented` note
- The note reads like a tutorial: keep the conclusion, move the process into documentation or delete it
- Several notes cover one decision: keep the earliest and merge later additions into it
