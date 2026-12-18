# rule

Knowledge base: [reference.md](../../../references/docs/i18n/reference.md)

## Scope

Every human-facing document in the repository: README files, `AGENTS.md`, documents under `docs\`, and contributing, security, and license notes.

## Language policy

- English is the primary language of the repository. Write every document in English first.
- Every documentation file placed under any directory named `docs` ships two versions: English and Simplified Chinese. `AGENTS.md` files are rule files, not documentation: they also stay English plus Simplified Chinese and never carry a switcher.
- Every README ships English and Simplified Chinese; other languages are optional.
- Files under `.agents` are English-only: no switcher line, no link to a translated counterpart.
- Do not use language subdirectories (`en\`, `zh\`); keep every version beside the English file.

## Paired naming

| Language | Suffix | Example |
| ---- | ---- | ---- |
| English | none | `architecture.md` |
| Simplified Chinese | `.zh.md` | `architecture.zh.md` |

The suffix follows the base name; `README.md` follows the same rule.

## Switcher line

- Every version carries a switcher on the first non-empty line after the `H1`.
- The current language is plain text; every other version is a link, separated by ` | `.
- Documents under a `docs` directory list both versions; a README lists the versions that exist.
- The switcher never moves below the H1 and is excluded from body word counts.
- Files under `.agents` never carry a switcher.

Switcher format for a document pair:

```markdown
English | [中文](architecture.zh.md)
[English](architecture.md) | 中文
```
## Structural alignment

A document pair must match on:

- heading levels and order
- list type (ordered or unordered) and item count
- table row and column counts
- code block count, language tags, and content
- link targets, except the switcher line

## Synchronized updates

- Change one side of a pair only together with the other side in the same commit.
- Do not land English first and backfill Chinese later.
- Keep terminology consistent with the terminology table in `references\docs\i18n\reference.md`.

## Naming

- Use ASCII English only: letters, digits, `-`, `_`, and `.`.
- No spaces, no accented characters, and no CJK characters in any path segment.
- Directory names are lowercase; file names follow the convention of their directory.

## Prohibited

- An English README without a Chinese counterpart, or the reverse
- A switcher line that is missing, misplaced, or points at a nonexistent file
- Structural drift inside a pair (a missing section, an extra table)
- Untranslated English sentences left in the Chinese file (proper nouns excepted)
- Switcher lines or counterpart links anywhere under `.agents`
- A switcher line in a document without a counterpart, or anywhere under `.agents`
- Non-ASCII directory or file names
