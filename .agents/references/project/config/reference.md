# reference

Rule: [rule.md](../../../rules/project/config/rule.md)

## Authoritative sources

- EditorConfig specification: the property set and the "closest file wins" resolution.
- Git documentation, `gitattributes` and `gitignore`: pattern precedence and the `text=auto` algorithm.
- markdownlint and markdownlint-cli2 rule reference: the rule identifiers and their configuration keys.
- GitHub documentation on line endings and `.gitattributes` templates.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Editor hint | A setting the editor applies while writing; it never rewrites history |
| Stored normalisation | The line ending and encoding Git actually records |
| Pattern precedence | Later `.gitignore` lines and nested files override earlier ones |
| Negation | A `!` pattern that re-includes a path excluded by a broader pattern |
| Binary detection | The `binary` attribute that disables text conversion and diffing |
| Single enforcement point | One mechanism owns a constraint, so two cannot disagree |

## Common pitfalls

- Line endings normalised only in the editor, so a Linux clone receives CRLF
- A `.gitignore` entry that hides a committed file, which then silently stops being updated
- Byte order marks introduced by an editor configured with UTF-8 "with signature"
- Duplicating a script-enforced rule in an editor setting, then changing only one of them
- Ignoring a lock file, which removes the reproducibility the lock file exists for
- Ignoring an entire directory to hide one unwanted file, taking needed files with it

## Recommended ecosystem

- EditorConfig core plugins shipped with most editors
- `git check-ignore -v` for tracing why a path is ignored
- markdownlint-cli2 in CI, with the same config file the editor uses
- Language formatters (Prettier, dprint, rustfmt) configured to read `.editorconfig`
