# template

Governing rule: [rules/agent/note/rule.md](../../../rules/agent/note/rule.md)

## Purpose

Decision records under `.agents\notes\<state>\<type>\`. It answers: what was decided, what was given up, and how the result was validated.

## Skeleton

```markdown
# <Topic>

## Context

<Two or three sentences: the situation that forced a choice>

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| <option> | <what it buys> | <what it gives up> |

## Decision

<One sentence, present tense after implementation, future tense while proposed>

## Consequences

- <What becomes easier>
- <What becomes harder, and what is now ruled out>

## Validation

<How the decision was or will be proven: test, benchmark, review, or incident>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<Topic>` | The subject in title case; the file name carries the same topic |
| `<option>` | An option that was genuinely live, including the chosen one |
| `<cost>` | The concrete loss, not "more complex" |
| `<Validation>` | An observable check, never "considered sufficient" |

## Filling instructions

- One decision per file; a second decision gets its own note
- Options table holds two to four rows; a single row means no decision was made
- Delete the options table only when the decision was forced by an external constraint, and say which
- Link the rule or code the decision produced instead of describing it
- Remove every placeholder and annotation before committing
