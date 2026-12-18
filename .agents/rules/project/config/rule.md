# rule

Knowledge base: [reference.md](../../../references/project/config/reference.md)

## Scope

`.editorconfig`, `.gitattributes`, `.gitignore`, `.markdownlint.json`, and `.markdownlint-cli2.jsonc`.

## Division of labour

- `.editorconfig` fixes what an editor does while typing: indent, final newline, trailing whitespace.
- `.gitattributes` fixes what Git stores: line endings, binary detection, diff drivers.
- `.gitignore` decides what never enters the repository.
- The markdownlint files fix the rules documentation must satisfy; the checker runs them.
- A constraint enforced by `scripts\` is not repeated in an editor setting that only one editor honours.

## Encoding and line endings

- Every text file is UTF-8 without a byte order mark and uses `\n`.
- `.gitattributes` sets `* text=auto eol=lf` and marks binary types `binary`.
- A Windows-only file, if one ever exists, is declared explicitly rather than relying on the platform default.

## Indent

- Indent width is two spaces for Markdown, JSON, YAML, HTML, CSS, and JavaScript; four spaces for PowerShell and Python; tabs only for Go.
- `end_of_line`, `insert_final_newline = true`, and `trim_trailing_whitespace = true` apply to every text file.
- A language rule that needs a different width is declared in both files, and the rule wins.

## Ignore rules

- `.gitignore` groups entries by purpose with a comment above each group, for example `# Dependencies`, `# Build output`, `# Editor state`.
- Build output, dependency directories, virtual environments, and editor state are ignored; configuration, lock files, and documentation are always tracked.
- Ignoring a path is never used to hide a secret: a secret is removed from the repository and rotated.
- A new tool's cache directory is added to the matching group rather than appended at the end.

## Registration

- A configuration file that constrains authors is described in this rule and in `README`; a file that only serves tooling is registered in the directory table alone.
- Changing a setting requires re-running `pwsh scripts/check-docs.ps1` and confirming the existing tree still passes.

Skill entry point: [skills\project\SKILL.md](../../../skills/project/SKILL.md). Category index: [rule.md](../rule.md).
