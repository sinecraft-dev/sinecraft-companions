# AGENTS

## Scope

Applies to `scripts\`.

## Rules

- One script, one job. Refuse to grow a script that already does two unrelated things.
- Accept the target path as an argument; default to the repository root.
- Exit non-zero on failure and print an actionable message.
- Update the table in `README.md` in the same change.

## Documentation

- [scripts README](README.md)
- [Rule sync skill](../.agents/skills/project-rule-sync/SKILL.md)
