# template

Governing rule: [rules/code/script/rule.md](../../../rules/code/script/rule.md)

## Purpose

Helper and validator scripts under `scripts\`.

## Skeleton

```powershell
#!/usr/bin/env pwsh
<#
.SYNOPSIS
<One line: what the script proves or produces>

.DESCRIPTION
<Which rule it enforces, and what a violation means>

.PARAMETER Root
<Repository root. Defaults to the parent directory of this script.>
#>
param(
  [string]$Root = (Split-Path -Parent $PSScriptRoot)
)

$ErrorActionPreference = 'Stop'

$failures = [System.Collections.Generic.List[string]]::new()

function Add-Failure([string]$message) { $script:failures.Add($message) }

# <Checks, one section per rule clause; every finding calls Add-Failure>

if ($failures.Count -gt 0) {
  Write-Host "<Name> checks failed ($($failures.Count)):"
  $failures | ForEach-Object { Write-Host "  - $_" }
  exit 1
}

Write-Host '<Name> checks passed.'
exit 0
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<Name>` | Check name used in both summary lines |
| `<rule path>` | The rule file the script enforces |
| `<Checks>` | One section per clause, keeping the order of the rule |

## Filling instructions

- Collect every finding before exiting; never stop at the first one
- Print paths relative to `$Root` so logs stay portable
- Keep the summary format byte-identical to the other checkers
- Add the script to `scripts\AGENTS.md`, to the file table, and to CI in the same change
