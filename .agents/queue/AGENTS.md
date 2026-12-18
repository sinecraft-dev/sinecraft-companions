# AGENTS

## Scope

Applies to `.agents\queue\`.

## Rules

- One row per request, one request per row.
- The board holds current work; decisions live in `.agents\notes`.
- A row leaves the board only when its commit lands, and it stays as `done`.
- A blocked row names a `C-NNN` id that exists in both `CONFIRM.md` and `CONFIRM.zh.md`.
- Never create a second queue file, a dated copy, or a per-batch copy.
- Structure and conventions: [intake\rule.md](../rules/workflow/intake/rule.md).
- Enforced by `scripts/check-workflow.ps1`.
