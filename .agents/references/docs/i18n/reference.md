# reference

Rule: [rule.md](../../../rules/docs/i18n/rule.md)

## Authoritative sources

- BCP 47 and the IANA Language Subtag Registry: language tags such as `en` and `zh-Hans`
- Unicode CLDR: locale and language naming
- W3C Internationalization: practices for multilingual documents

## Project conventions

| Item | Convention |
| ---- | ---- |
| Primary language | English, repository-wide |
| Paired files | Documents under a `docs` directory: English plus Simplified Chinese. README: the same pair |
| Switcher line | Required on every `docs\` version and every README; forbidden under `.agents` |
| `.agents` files | English-only, no switcher, no link to a counterpart |
| `docs\` documents | English-only |
| Path names | ASCII English only, lowercase directories |

## Switcher format

Every version of a `docs\` document carries the full switcher. The sample below is a format reference, not a link:

```markdown
English | [中文](architecture.zh.md)
[English](architecture.md) | 中文
```

## Typography for the Chinese README

- Leave one space between CJK characters and Latin words or digits
- Chinese text uses full-width punctuation; English text uses ASCII punctuation
- Keep code, paths, and commands verbatim, untranslated
- Give the Chinese term and the original on first occurrence of a proper noun

## Common pitfalls

- Section counts differ across a pair, so readers lose their position after switching
- The Chinese file keeps English sentences and translates only the headings
- The switcher line sits at the end of the file or below the badges
- Terminology drifts between the pair (one concept, several translations)
- A switcher line is missing on a docs version, or a counterpart link leaks into `.agents`
- Directory or file names contain spaces, accents, or CJK characters
- A translation lags behind an English change because both were not edited together

## Terminology

| Term | Meaning |
| ---- | ---- |
| rule | A constraint file under `rules` |
| reference | A knowledge base file under `references` |
| skill | A procedure file under `skills` |
| template | A copyable artifact under `templates` |
| switcher | The language navigation line at the top of a README pair |
| primary language | English, the language every document is written in first |
