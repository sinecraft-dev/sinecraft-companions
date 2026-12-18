# Scripts

English | [中文](README.zh.md)

Helper scripts for repository maintenance. A script earns its place only when a manual step repeats often enough to be error-prone.

## Contents

| Script | Purpose |
| ---- | ---- |
| `check-commit-identity.mjs` | Commit author and committer are a human account, never an agent, bot, or automation identity |
| `check-comments.ps1` | Validate comment markers, forbidden markers, and comment line length |
| check-workflow.ps1 | Validate the task board and the confirmation queue |
| check-council.mjs | Validate council decision records and their vote arithmetic |
| mcp-symbols.mjs | Index project symbols and serve them as MCP tools |
| link-skills.ps1 | Replace the skill pointer files with real junctions or symbolic links, and restore them |
| template-sync.ps1 | Report and apply template updates from Project_Temple in this project |

## Conventions

- One script, one job; accept paths as arguments and default to the repository root.
- Print what changed and exit non-zero on failure.
- Keep scripts deterministic and free of network access unless the job requires it.
