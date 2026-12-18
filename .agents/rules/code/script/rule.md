# rule

Knowledge base: [reference.md](../../../references/code/script/reference.md)

## Scope

Every script under `scripts\`, and any helper script added to a project derived from this template.

## Shape

- The file starts with `#!/usr/bin/env pwsh` and a comment-based help block carrying `.SYNOPSIS`, `.DESCRIPTION`, and one `.PARAMETER` per parameter.
- A `param()` block declares every input with a type; the default of a path parameter derives from `$PSScriptRoot`, never from the current directory.
- `$ErrorActionPreference = 'Stop'` is set before any work, so a failed cmdlet stops the script.
- The script body ends with an explicit `exit 0` on success and `exit 1` on a violation; no `exit` inside a function.

## Node ESM variant

The Node checkers in `scripts\` use the same contract with a JavaScript shape:

- The file is `.mjs`, imports only `node:` builtins plus local modules, and declares no dependencies; a clone runs it with `node scripts/<name>.mjs` and no install step.
- The help block sits in a leading `/** */` comment stating what is checked, the rule it enforces, and the usage lines.
- Every finding prints one line prefixed `[<script-name>]`, to `stderr`; success prints one `[<script-name>] ...` line to `stdout`.
- Exit `0` when everything checked passed, `1` on any violation or when the check could not complete; every violation is printed before exiting.
- Paths are joined with `node:path`, never with a literal separator; input from the queue or git is normalised so `\` and `/` both match.
- A flag carries its own value (`--queue <path>`) so fixtures can point the check at another file.

## Exit codes

| Code | Meaning |
| ---- | ---- |
| 0 | Everything checked passed |
| 1 | Violations found, or the script could not complete its check |

- A validator reports every violation it can find in one run; stopping at the first one hides the rest.
- A violation prints one line per finding, in the form `path: line: message` or `path -> message`.

## Output

- Output uses ASCII only, one line per finding, no colour, no progress bar, no interactive prompt.
- Success prints a single summary line, for example `Documentation checks passed.`
- Failure prints the count on the first line, then the findings, so CI logs stay readable.
- Secrets, tokens, and full home paths never reach the output.

## Safety

- A script modifies only paths inside the repository, resolved through an explicit parameter or `$PSScriptRoot`.
- Wildcard deletion at the repository root is prohibited; a temporary directory is created and removed by name.
- Running a script twice leaves the same state as running it once.
- A script that rewrites files writes `UTF-8` without a byte order mark, keeps a trailing newline, and uses `\n` line endings.

## Registration

- Every script is listed in `scripts\AGENTS.md` and in `project\file\rule.md`.
- A script that enforces a rule states that rule in its help block, so the checker and the requirement stay traceable.
- A script is added to CI in the same change; a checker nobody runs is not a check.

Template: [script/template.md](../../../templates/code/script/template.md). Category index: [rule.md](../rule.md).
