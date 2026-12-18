# rule

Knowledge base: [reference.md](../../../references/docs/wording/reference.md)

## Scope

Every Markdown file in the repository. Files under `.agents` may quote a prohibited phrase only when they define or detect it.

## Sentence mode by file type

| File | Mode |
| ---- | ---- |
| `rules\**\rule.md` | Imperative for requirements, declarative for facts. No questions, no first person. |
| `references\**\reference.md` | Declarative present. Facts only, no requirements. |
| `skills\**\SKILL.md` | Imperative steps, one action per step. |
| `templates\**\template.md` | Imperative placeholders inside `<...>`. |
| `README.md` | Declarative present. |
| `docs\**\*.md` | Declarative present. |
| `AGENTS.md` | Imperative, one to three lines per rule. |
| `CHANGELOG.md` | Past participle under a change type. |
| `.agents\notes\**` | Past or present; chronology allowed. |

## Must

- State the current value: "The timeout is 30 seconds." Never "The timeout changed from 20 to 30 seconds."
- One fact per sentence. At most 25 words in rules and skills, at most five sentences per paragraph.
- Use one term per concept across the repository.
- Use `must`, `should`, and `may` only with their normative meaning.

## Prohibited

- Change narration: `changed from`, `changed to`, `used to`, `no longer`, `previously`, `formerly`, `anymore`, `原本`, `以前`, `改为`, `由……改为`.
- Review vantage: `in this pull request`, `as requested`, `this change`, `per the review`.
- Meta commentary: `this section describes`, `note that`, `as mentioned above`, `the following`.
- Filler: `very`, `really`, `simply`, `just`, `obviously`, `of course`, `basically`.
- Marketing: `powerful`, `seamless`, `robust`, `best-in-class`, `world-class`.
- Hedging in rules: `maybe`, `perhaps`, `try to`, `if possible`.
- Questions and exclamation marks in rules and skills.

## Conciseness

- Delete any sentence that restates the heading.
- Replace rationale with a link to the note or reference that owns it.
- Keep rules and references within 60 lines and skills within 50 lines.
- Delete examples that do not change a decision.

## Word choice

- One concept, one term; do not alternate synonyms.
- Prefer a concrete verb over a nominalisation: "decide", not "make a decision".
- Avoid `etc.` and `and so on` in rules; enumerate the items or link the list.
