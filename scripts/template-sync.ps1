#!/usr/bin/env pwsh
<#
.SYNOPSIS
Reports and applies template updates in a project derived from this repository.

.DESCRIPTION
A derived project edits the files it inherits, so copying the template over it
destroys that work. This script keeps a per-file baseline under
.agents/template-baseline.json: the template hash and the local hash at the last
sync. A later run compares three versions per file and classifies every path:

  clean              neither side changed
  upstream-only      the template changed, the local copy did not; safe to apply
  local-only         the local copy changed, the template did not; never touched
  converged          both changed to the same content
  conflict           both changed differently; a person merges it
  new-in-template    the template added a path the project does not have
  local-first        the project already had that path before the template
  deleted-locally    the project removed a file the template still has
  gone-from-template the template removed a file the project may still need
  local-extra        the project added a file the template never had

Without -Apply the script only reports. With -Apply it copies the paths classified
upstream-only and new-in-template, then rewrites the baseline.

.PARAMETER Template
Path to this repository, or any checkout of it at the version to adopt.

.PARAMETER Target
Path to the derived project. Defaults to the current directory.

.PARAMETER Apply
Copies the safe files. Conflicts are never overwritten.

.PARAMETER Init
Writes the baseline from the current template without copying anything, and lists
every inherited file whose content already differs. Use it once, on first adoption.

.PARAMETER Report
Writes the full classification to a Markdown file.

.PARAMETER Exclude
Relative paths this project deliberately keeps on its own, for example
`CONFIRM.md` when the confirmation queue lives elsewhere. The pattern accepts
wildcards. An excluded path is never copied, and stays out of the baseline.
#>
param(
  [Parameter(Mandatory)][string]$Template,
  [string]$Target = (Get-Location).Path,
  [switch]$Apply,
  [switch]$Init,
  [string]$Report = '',
  [string[]]$Exclude = @()
)

$ErrorActionPreference = 'Stop'
$Exclude = @($Exclude | ForEach-Object { $_ -split ',' } | Where-Object { $_ })

$skip = @('\.git\', '\node_modules\', '\.agents\worktrees\', '\dist\', '\build\', '\out\', '\docs\temp\', '\scaffold\')

function Test-Skipped([string]$path) {
  if ($path -like '*template-baseline.json') { return $true }
  foreach ($pattern in $skip) { if ($path -like "*$pattern*") { return $true } }
  return $false
}

function Get-Files([string]$root) {
  Get-ChildItem -LiteralPath $root -Recurse -File -Force |
    Where-Object { -not (Test-Skipped $_.FullName) } |
    ForEach-Object { [System.IO.Path]::GetRelativePath($root, $_.FullName).Replace('\', '/') }
}

function Test-Excluded([string]$relative) {
  foreach ($pattern in $Exclude) { if ($relative -like $pattern) { return $true } }
  return $false
}

function Get-Hash([string]$path) {
  if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { return $null }
  return (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
}

$Template = (Resolve-Path -LiteralPath $Template).Path
$Target = (Resolve-Path -LiteralPath $Target).Path
if ($Template -eq $Target) { throw 'Template and Target are the same directory' }

$baselinePath = Join-Path $Target '.agents/template-baseline.json'
$baseline = @{ templateVersion = ''; syncedAt = ''; files = @{} }
if (Test-Path -LiteralPath $baselinePath) {
  $loaded = Get-Content -LiteralPath $baselinePath -Raw | ConvertFrom-Json
  $baseline.templateVersion = $loaded.templateVersion
  $baseline.syncedAt = $loaded.syncedAt
  foreach ($property in $loaded.files.PSObject.Properties) {
    $baseline.files[$property.Name] = @{ t = $property.Value.t; l = $property.Value.l }
  }
}

$version = git -C $Template rev-parse --short HEAD 2>$null
if (-not $version) { $version = 'unversioned' }

$templateFiles = Get-Files $Template
$localFiles = Get-Files $Target

$results = New-Object System.Collections.Generic.List[object]
foreach ($relative in ($templateFiles | Sort-Object)) {
  if (Test-Excluded $relative) { continue }
  $templateHash = Get-Hash (Join-Path $Template $relative)
  $localHash = Get-Hash (Join-Path $Target $relative)
  $entry = $baseline.files[$relative]

  if (-not $entry) {
    $state = if ($localHash) { 'local-first' } else { 'new-in-template' }
  } elseif (-not $localHash) {
    $state = if ($entry.l) { 'deleted-locally' } else { 'new-in-template' }
  } else {
    $templateChanged = $entry.t -ne $templateHash
    $localChanged = $entry.l -ne $localHash
    if (-not $templateChanged -and -not $localChanged) { $state = 'clean' }
    elseif ($templateChanged -and -not $localChanged) { $state = 'upstream-only' }
    elseif (-not $templateChanged -and $localChanged) { $state = 'local-only' }
    elseif ($templateHash -eq $localHash) { $state = 'converged' }
    else { $state = 'conflict' }
  }
  $results.Add([pscustomobject]@{ Path = $relative; State = $state })
}

foreach ($relative in $localFiles) {
  if ($templateFiles -contains $relative) { continue }
  if (Test-Excluded $relative) { continue }
  $state = if ($baseline.files.ContainsKey($relative)) { 'gone-from-template' } else { 'local-extra' }
  $results.Add([pscustomobject]@{ Path = $relative; State = $state })
}

$order = @('conflict', 'new-in-template', 'upstream-only', 'deleted-locally', 'gone-from-template', 'local-only', 'converged', 'local-first', 'local-extra', 'clean')
$groups = $results | Group-Object State | Sort-Object { $order.IndexOf($_.Name) }

Write-Host "template: $Template ($version)"
Write-Host "target:   $Target"
Write-Host ''
foreach ($group in $groups) { Write-Host ("{0,-20} {1}" -f $group.Name, $group.Count) }

$show = @('conflict', 'new-in-template', 'upstream-only', 'deleted-locally', 'gone-from-template')
foreach ($group in $groups | Where-Object { $show -contains $_.Name }) {
  Write-Host ''
  Write-Host "[$($group.Name)]"
  foreach ($item in $group.Group) { Write-Host "  $($item.Path)" }
}

if ($Report) {
  $lines = @('# Template sync report', '', "Template version: $version", '', '| State | Count |', '| ---- | ---- |')
  foreach ($group in $groups) { $lines += "| $($group.Name) | $($group.Count) |" }
  foreach ($group in $groups | Where-Object { $_.Name -ne 'clean' }) {
    $lines += ''
    $lines += "## $($group.Name)"
    $lines += ''
    foreach ($item in $group.Group) { $lines += "- $($item.Path)" }
  }
  Set-Content -LiteralPath $Report -Value $lines -Encoding utf8NoBOM
  Write-Host ''
  Write-Host "report written: $Report"
}

function Write-Baseline([System.Collections.Generic.List[string]]$Differing) {
  $files = @{}
  foreach ($relative in $templateFiles) {
    if (Test-Excluded $relative) { continue }
    $templateHash = Get-Hash (Join-Path $Template $relative)
    $localHash = Get-Hash (Join-Path $Target $relative)
    $files[$relative] = @{ t = $templateHash; l = $localHash }
    if ($null -ne $Differing -and $localHash -and $templateHash -ne $localHash) { $Differing.Add($relative) }
  }
  $snapshot = [ordered]@{ templateVersion = $version; syncedAt = (Get-Date -Format 'yyyy-MM-dd'); files = $files }
  $baselineDirectory = Split-Path -Parent $baselinePath
  if (-not (Test-Path -LiteralPath $baselineDirectory)) { New-Item -ItemType Directory -Path $baselineDirectory -Force | Out-Null }
  $snapshot | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath $baselinePath -Encoding utf8NoBOM
  return $files.Count
}

if ($Init) {
  $differing = New-Object System.Collections.Generic.List[string]
  $count = Write-Baseline $differing
  Write-Host ''
  Write-Host "baseline written: $count files at template $version"
  Write-Host "inherited files that already differ from the template: $($differing.Count)"
  foreach ($relative in $differing) { Write-Host "  $relative" }
  Write-Host 'Review that list by hand: the baseline cannot tell an unfilled template from a deliberate local change.'
  exit 0
}

if (-not $Apply) {
  Write-Host ''
  Write-Host 'report only: pass -Apply to copy upstream-only and new-in-template paths'
  exit 0
}

$applied = 0
foreach ($item in $results | Where-Object { $_.State -in @('upstream-only', 'new-in-template') }) {
  $from = Join-Path $Template $item.Path
  $to = Join-Path $Target $item.Path
  $directory = Split-Path -Parent $to
  if (-not (Test-Path -LiteralPath $directory)) { New-Item -ItemType Directory -Path $directory -Force | Out-Null }
  Copy-Item -LiteralPath $from -Destination $to -Force
  $applied++
}

$null = Write-Baseline $null
Write-Host ''
Write-Host "applied $applied files; baseline updated to template $version"
