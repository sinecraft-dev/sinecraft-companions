# template

Governing rule: [rules/agent/skill/rule.md](../../../rules/agent/skill/rule.md)

## Purpose

`SKILL.md` files under `.agents\skills`. It answers: what the skill does, when an agent should open it, and how completion is proven.

## Skeleton

```markdown
---
name: <task-name>
description: <What the skill does in one clause>. Use when <observable trigger>.
---

# skill

## When to use

<One or two sentences: the artifact being changed, or the action being taken>

## Inputs

- <What the reader must have in hand before starting>

## Steps

1. <One action, naming the file it reads or writes>
2. <Next action>

## References

- Rules: [<topic>/rule.md](<relative path>)
- Reference: [reference.md](<relative path>)
- Skills: [<name>](<relative path>)

## Done criteria

- <Observable state that proves completion>
- `<command that must pass>`

## Failure handling

- <Realistic dead end>: <what to do instead>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<task-name>` | Lowercase ASCII with hyphens; equals the directory name |
| `<observable trigger>` | A changed file, a state, or an action; never "understand" or "consider" |
| `<relative path>` | Relative to the skill file, resolving to the canonical `.agents` file |
| `<command that must pass>` | A check script or test command, with its arguments |

## Filling instructions

- Keep `description` on one line, under two hundred characters, and make the trigger decidable
- Number the steps and keep one action per step, in execution order
- Cite rules by link; never copy requirement text into the skill
- List the checks the skill actually runs; omit a section that has no content
- Delete every placeholder and annotation before committing, then run `pwsh scripts/check-docs.ps1`
