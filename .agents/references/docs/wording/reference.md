# reference

Rule: [rule.md](../../../rules/docs/wording/rule.md)

## Authoritative sources

- Microsoft Writing Style Guide: plain language, sentence structure, terminology
- Google developer documentation style guide: voice, tense, and word choice
- Federal Plain Language Guidelines (plainlanguage.gov): short sentences, active voice
- RFC 2119 and RFC 8174: the meaning of MUST, SHOULD, and MAY

## Key concepts

| Concept | Meaning |
| ---- | ---- |
| Declarative present | States what is true now; the default for documents |
| Imperative | States an action to take; the default for rules and steps |
| Diff in prose | Narrating a change instead of stating the result |
| Review vantage | Writing for the reviewer instead of the reader |
| Meta commentary | Text about the text rather than about the subject |
| Normative keyword | A word with a defined obligation level |

## Sentence patterns

| Instead of | Write |
| ---- | ---- |
| The timeout changed from 20 to 30 seconds. | The timeout is 30 seconds. |
| This option no longer applies. | Remove the option, or state the condition under which it applies. |
| We previously used YAML. | Configuration is JSON. |
| As requested in review, the field is optional. | The field is optional. |
| Note that the table lists every file. | The table lists every file. |
| This section describes the layout. | Delete the sentence; the heading already says it. |

## Common pitfalls

- Narrating a change: "changed from X to Y", "used to", "no longer", "now returns Z"
- Writing for the reviewer: "as discussed", "in this change", "per the review"
- Telling the reader what the document does: "this document explains"
- Hedging a rule: "try to", "if possible", "should probably"
- Alternating synonyms for one concept across sections
- Padding with adjectives that carry no decision
- Sentences that repeat the heading immediately below it

## Ecosystem

- Vale: style rules for prose, with a custom vocabulary
- textlint: rule-based Markdown and prose linting
- write-good: passive voice and filler detection
- markdownlint: structure only; it does not judge wording
