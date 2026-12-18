#!/usr/bin/env pwsh
<#
.SYNOPSIS
Validates source comments against the comment rules.

.DESCRIPTION
Checks that TODO and FIXME markers name an owner and a removal condition,
rejects XXX and HACK markers, and enforces the maximum comment line length.
Reads C-style, hash-style, and markup comments.

.PARAMETER Root
Repository root. Defaults to the parent directory of this script.
#>
param(
  [string]$Root = (Split-Path -Parent $PSScriptRoot)
)

$ErrorActionPreference = 'Stop'
$failures = New-Object System.Collections.Generic.List[string]
$maxLine = 120

$cStyle = @('.ts', '.tsx', '.js', '.jsx', '.mjs', '.cjs', '.go', '.rs', '.cs', '.java', '.kt', '.kts', '.swift', '.cpp', '.cc', '.hpp', '.h', '.css')
$hashStyle = @('.py', '.ps1', '.psm1', '.sh', '.yml', '.yaml')
$markup = @('.html', '.vue')
$skipDirs = @('.git', '.gradle', 'node_modules', 'dist', 'build', 'out', 'vendor')

function Test-Skipped([string]$FullName) {
  $relative = [System.IO.Path]::GetRelativePath($Root, $FullName).Replace('\', '/')
  foreach ($skip in $skipDirs) { if ($relative -eq $skip -or $relative.StartsWith("$skip/") -or $relative.Contains("/$skip/")) { return $true } }
  return $false
}

function Get-CommentBodies([string]$path) {
  $ext = [System.IO.Path]::GetExtension($path).ToLower()
  $lines = @(Get-Content -LiteralPath $path)
  $comment = New-Object System.Collections.Generic.List[object]
  $inBlock = $false
  $blockEnd = '*/'
  for ($i = 0; $i -lt $lines.Count; $i++) {
    $line = $lines[$i]
    $number = $i + 1

    if ($cStyle -contains $ext) {
      if ($inBlock) {
        $body = $line -replace '^\s*\*\s?', ''
        if ($line -match '\*/') { $inBlock = $false }
        if ($body.Trim()) { $comment.Add([pscustomobject]@{ Line = $number; Body = $body.Trim() }) }
        continue
      }
      if ($line -match '/\*') {
        $inBlock = $true
        $rest = $line -replace '^.*?/\*+!?', ''
        if ($line -match '\*/') { $inBlock = $false }
        if ($rest -notmatch '^\s*$' -and $rest -notmatch '^\s') { }
        if ($rest.Trim() -and $rest -notmatch '^\s*$') { $comment.Add([pscustomobject]@{ Line = $number; Body = $rest.Trim() }) }
        continue
      }
      if ($line -match '^\s*//[^/]?(.*)$') {
        $comment.Add([pscustomobject]@{ Line = $number; Body = $Matches[1].Trim() })
        continue
      }
    }
    elseif ($hashStyle -contains $ext) {
      if ($line -match '^\s*#(?![!-])(.*)$') {
        $comment.Add([pscustomobject]@{ Line = $number; Body = $Matches[1].Trim() })
      }
      continue
    }
    elseif ($markup -contains $ext) {
      if ($inBlock) {
        if ($line -match '-->') { $inBlock = $false }
        continue
      }
      if ($line -match '<!--(.*?)-->') {
        if ($Matches[1].Trim()) { $comment.Add([pscustomobject]@{ Line = $number; Body = $Matches[1].Trim() }) }
        continue
      }
      if ($line -match '<!--') { $inBlock = $true; continue }
      if ($line -match '^\s*//\s?(.*)$') { $comment.Add([pscustomobject]@{ Line = $number; Body = $Matches[1].Trim() }) }
      continue
    }
  }
  return $comment
}

$files = Get-ChildItem -LiteralPath $Root -Recurse -File -Force |
  Where-Object {
    $p = $_.FullName
    ($cStyle -contains $_.Extension.ToLower()) -or
    ($hashStyle -contains $_.Extension.ToLower()) -or
    ($markup -contains $_.Extension.ToLower())
  } |
  Where-Object { -not (Test-Skipped $_.FullName) }

foreach ($file in $files) {
  $relative = [System.IO.Path]::GetRelativePath($Root, $file.FullName).Replace('\', '/')
  foreach ($item in (Get-CommentBodies $file.FullName)) {
    $body = $item.Body
    if (-not $body) { continue }

    if ($body -match '^\s*(TODO|FIXME)\b') {
      if ($body -notmatch '^(TODO|FIXME)\([^)]+\):\s*\S.*\s-\s\S') {
        $failures.Add("${relative}:$($item.Line) marker needs owner and condition: $body")
      }
    }
    if ($body -match '\b(XXX|HACK)\b') {
      $failures.Add("${relative}:$($item.Line) replace XXX/HACK with TODO(owner): action - condition")
    }
    if ($body.Length -gt $maxLine) {
      $failures.Add("${relative}:$($item.Line) comment exceeds $maxLine characters")
    }
  }
}

if ($failures.Count -gt 0) {
  Write-Host "Comment checks failed ($($failures.Count)):"
  $failures | ForEach-Object { Write-Host "  - $_" }
  exit 1
}

Write-Host "Comment checks passed ($($files.Count) files)."
exit 0
