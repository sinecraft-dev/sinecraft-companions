#!/usr/bin/env pwsh
<#
.SYNOPSIS
Validates the task board and the confirmation queue.

.DESCRIPTION
Enforces rules/workflow/intake, rules/workflow/confirmation,
rules/workflow/authorization, and rules/workflow/council: every board row
carries a known priority and state, a blocked row names a confirmation or
decision id that exists, both confirmation files carry the same id set, and
every question states concrete options and a cost of waiting.

.PARAMETER Root
Repository root. Defaults to the parent directory of this script.
#>
param(
  [string]$Root = (Split-Path -Parent $PSScriptRoot)
)

$ErrorActionPreference = 'Stop'
$failures = New-Object System.Collections.Generic.List[string]

function Add-Failure([string]$message) { $script:failures.Add($message) }

$priorities = @('P0', 'P1', 'P2', 'P3')
$states = @('todo', 'in-progress', 'pending-confirmation', 'done')
$board = Join-Path $Root (Join-Path '.agents' (Join-Path 'queue' 'task.md'))

function Get-TableRows([string]$Path, [string]$Prefix) {
  if (-not (Test-Path -LiteralPath $Path)) { return @() }
  return @(Get-Content -LiteralPath $Path |
      Where-Object { $_ -match "^\|\s*$Prefix" } |
      ForEach-Object { ($_ -split '\|')[1..(($_ -split '\|').Count - 2)] | ForEach-Object { $_.Trim() } })
}

function Split-Row([string]$Line) {
  $cells = $Line -split '\|'
  return @($cells[1..($cells.Count - 2)] | ForEach-Object { $_.Trim() })
}

if (-not (Test-Path -LiteralPath $board)) {
  Add-Failure "missing task board: .agents/queue/task.md"
} else {
  $rows = @(Get-Content -LiteralPath $board | Where-Object { $_ -match '^\|\s*T-\d+' })
  $ids = New-Object System.Collections.Generic.List[string]
  foreach ($line in $rows) {
    $cells = Split-Row $line
    if ($cells.Count -lt 8) {
      Add-Failure "board row has fewer than eight columns: $($cells[0])"
      continue
    }
    $id = $cells[0]
    $priority = $cells[1]
    $state = $cells[6]
    $note = $cells[7]
    $ids.Add($id)
    if ($id -notmatch '^T-\d{3,}$') { Add-Failure "board id must be T-NNN: $id" }
    if ($priorities -notcontains $priority) { Add-Failure "unknown priority '$priority' on $id" }
    if ($states -notcontains $state) { Add-Failure "unknown state '$state' on $id" }
    if (-not $cells[2]) { Add-Failure "board row has no subject: $id" }
    if (-not $cells[3]) { Add-Failure "board row has no outcome: $id" }
    if ($state -eq 'pending-confirmation' -and $note -notmatch '(C|D)-\d{3,}') {
      Add-Failure "blocked row must name a confirmation or decision id: $id"
    }
    if ($state -eq 'done' -and $note -notmatch '^[0-9a-f]{7,}$') {
      Add-Failure "done row must carry a commit hash: $id"
    }
  }
  $duplicates = $ids | Group-Object | Where-Object { $_.Count -gt 1 }
  foreach ($duplicate in $duplicates) { Add-Failure "duplicate board id: $($duplicate.Name)" }
}

$confirmationFiles = @('CONFIRM.md', 'CONFIRM.zh.md')
$idSets = @{}
foreach ($name in $confirmationFiles) {
  $path = Join-Path $Root $name
  if (-not (Test-Path -LiteralPath $path)) {
    Add-Failure "missing confirmation file: $name"
    continue
  }
  $set = New-Object System.Collections.Generic.List[string]
  foreach ($line in (Get-Content -LiteralPath $path | Where-Object { $_ -match '^\|\s*C-\d+' })) {
    $cells = Split-Row $line
    if ($cells.Count -lt 7) {
      Add-Failure "confirmation row has fewer than seven columns in ${name}: $($cells[0])"
      continue
    }
    $set.Add($cells[0])
    if ($cells[3] -notmatch 'A') { Add-Failure "confirmation row states no option A in ${name}: $($cells[0])" }
    if ($cells[3].Length -lt 40) { Add-Failure "confirmation options are too thin in ${name}: $($cells[0])" }
    if (-not $cells[4]) { Add-Failure "confirmation row states no cost of waiting in ${name}: $($cells[0])" }
  }
  $idSets[$name] = $set
}

if ($idSets.Count -eq 2) {
  $diff = Compare-Object $idSets['CONFIRM.md'] $idSets['CONFIRM.zh.md']
  foreach ($entry in $diff) { Add-Failure "confirmation id sets diverge: $($entry.InputObject) ($($entry.SideIndicator))" }
}

if (Test-Path -LiteralPath $board) {
  $openIds = @()
  if ($idSets.ContainsKey('CONFIRM.md')) { $openIds = $idSets['CONFIRM.md'] }
  foreach ($line in (Get-Content -LiteralPath $board | Where-Object { $_ -match '^\|\s*T-\d+' })) {
    $cells = Split-Row $line
    if ($cells.Count -lt 8) { continue }
    if ($cells[6] -ne 'pending-confirmation') { continue }
    $match = [regex]::Match($cells[7], 'C-\d{3,}')
    if ($match.Success -and $openIds -notcontains $match.Value) {
      Add-Failure "board row $($cells[0]) names a confirmation id that does not exist: $($match.Value)"
    }
    $decision = [regex]::Match($cells[7], 'D-\d{3,}')
    if ($decision.Success -and -not (Test-Path -LiteralPath (Join-Path $Root (Join-Path '.agents' (Join-Path 'council' (Join-Path 'records' "$($decision.Value).json")))))) {
      Add-Failure "board row $($cells[0]) names a decision id with no record: $($decision.Value)"
    }
  }
}

if ($failures.Count -gt 0) {
  Write-Host "Workflow checks failed ($($failures.Count)):"
  $failures | ForEach-Object { Write-Host "  - $_" }
  exit 1
}

Write-Host 'Workflow checks passed.'
exit 0
