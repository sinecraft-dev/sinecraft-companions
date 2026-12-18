#!/usr/bin/env pwsh
<#
.SYNOPSIS
Replaces the skill pointer files with real junctions or symbolic links.

.DESCRIPTION
.github/skills and .claude/skills are committed as pointer files carrying
`../.agents/skills`. A tool that does not follow a pointer needs a real
directory at that path. This script creates the link without admin rights on
Windows (a junction), and removes it again with -Restore so the pointer files
can be committed.

.PARAMETER Root
Repository root. Defaults to the parent directory of this script.

.PARAMETER Restore
Removes the created links and writes the pointer files back.
#>
param(
  [string]$Root = (Split-Path -Parent $PSScriptRoot),
  [switch]$Restore
)

$ErrorActionPreference = 'Stop'
$target = Join-Path $Root (Join-Path '.agents' 'skills')
$pointers = @('.github/skills', '.claude/skills')

if (-not (Test-Path -LiteralPath $target -PathType Container)) { throw "Missing skill directory: $target" }

foreach ($relative in $pointers) {
  $path = Join-Path $Root $relative
  $item = Get-Item -LiteralPath $path -Force -ErrorAction SilentlyContinue
  if ($item -and ($item.LinkType -or $item.Attributes -band [System.IO.FileAttributes]::ReparsePoint)) {
    [System.IO.Directory]::Delete($path, $false)
    Write-Host "removed link: $relative"
  } elseif ($item) {
    Remove-Item -LiteralPath $path -Recurse -Force
  }

  if ($Restore) {
    Set-Content -LiteralPath $path -Value '../.agents/skills' -Encoding utf8NoBOM -NoNewline
    Write-Host "restored pointer: $relative"
    continue
  }

  if ($IsWindows) {
    New-Item -ItemType Junction -Path $path -Target $target | Out-Null
  } else {
    New-Item -ItemType SymbolicLink -Path $path -Target $target | Out-Null
  }
  Write-Host "linked: $relative -> ../.agents/skills"
}
