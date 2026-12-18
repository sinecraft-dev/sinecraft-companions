---
name: project-init
description: Initialize a new project from this template directory and file rules. Use when deriving a repository from the template.
---

# skill

## When to use

Initializing a new project from this repository as a template, or filling in missing structure against the initial directory and file lists.

## Inputs

- Root path and name of the new project
- Directories to trim (for example languages or CI configuration not yet in use)

## Steps

1. Read [path/rule.md](../../rules/project/path/rule.md) for the initial directory tree and directory table, and [file/rule.md](../../rules/project/file/rule.md) for the initial file table.
2. Create directories: work top-down through the directory table; use `.gitkeep` only for directories that are genuinely empty.
3. Create files: land each row of the file table, starting with the four `.agents` layers (rules / references / skills / templates), then `.github`, `.vscode`, `docs`, and `scripts`.
4. Write the root `AGENTS.md` and the pointer files (`.github\instructions`, `.claude\skills`, `.github\skills`) as pointers to the layer indexes rather than enumerating entries.
5. Verify counts: the actual directory count and file count equal the rows in the directory table and the file table; list differences and close each one.

## References

- Rules: [path/rule.md](../../rules/project/path/rule.md), [file/rule.md](../../rules/project/file/rule.md)
- Reference: [reference.md](../../references/docs/reference.md)
- Template: [template.md](../../templates/docs/template.md)
- Skill: [project-rule-sync](../project-rule-sync/SKILL.md)

## Done criteria

- The directory tree maps one-to-one onto the directory table with no extra levels
- Every row of the file table has a real file and no empty placeholder
- All four `.agents` layers have a root index

## Failure handling

- Counts disagree: add missing rows from the actual state, then add the missing artifacts; never only edit the table
- Platform limits block a directory (case, reserved names): rename it and update both tables together
- Trimming a directory is required: delete the artifact first, then the table row, both in the same commit
