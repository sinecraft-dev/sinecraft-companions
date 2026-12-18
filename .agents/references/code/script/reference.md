# reference

Rule: [rule.md](../../../rules/code/script/rule.md)

## Authoritative sources

- Microsoft PowerShell documentation: `about_Scripts`, `about_Functions_Advanced`, `about_Comment_Based_Help`, `about_Try_Catch_Finally`.
- PowerShell Practice and Style (PoshCode): approved verbs, parameter naming, output discipline.
- POSIX exit status convention: `0` for success, non-zero for failure, and the CI runner's reliance on it.
- Twelve-Factor App, "Logs": treating output as an event stream read by machines.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Validator script | A script whose success means "no violation found", consumed by CI |
| Exit code | The only signal CI reads; text output is for humans |
| Idempotence | A second run produces the same state as the first |
| Non-interactive | The script never waits for input, so it can run unattended |
| Comment-based help | The `.SYNOPSIS` block that `Get-Help` reads |
| Blast radius | The set of paths a script may modify |

## Common pitfalls

- A validator that throws on the first problem, hiding the rest of the report
- Writing files without specifying encoding, which produces a BOM on Windows PowerShell 5.1
- Depending on the current directory, so the script works only when launched from the repository root
- Wildcard deletion (`Remove-Item *`) with a mistyped path, destroying unrelated files
- Progress bars and colour sequences polluting CI logs
- Printing a token or a full user path into a log that is uploaded as an artifact
- A script called by CI but absent from the documentation, so nobody updates it when the rule changes

## Recommended ecosystem

- Tooling: PSScriptAnalyzer with the `PSGallery` ruleset, Pester for script tests
- Harness: `Invoke-ScriptAnalyzer`, `Invoke-Pester` in CI
- Cross-platform shell: `pwsh` 7 and above, `shellcheck` for POSIX sh equivalents
