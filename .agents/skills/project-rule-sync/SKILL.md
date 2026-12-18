---
name: project-rule-sync
description: Regenerate the directory and file tables after structural changes. Use when directories or files are added, deleted, or renamed.
---

# skill

## When to use

After any directory or file is added, deleted, or renamed; or when a review finds a table that disagrees with the actual structure.

## Inputs

- The list of changed paths (added / deleted / renamed)
- The directory table and file table from the previous commit

## Steps

1. Enumerate the actual structure: run `Get-ChildItem -Recurse` to produce a directory list and a file list, each sorted by full path.
2. Compare line by line against the directory table in [path/rule.md](../../rules/project/path/rule.md) and the file table in [file/rule.md](../../rules/project/file/rule.md) to obtain three difference sets: extra, missing, and renamed.
3. Regenerate the tables: directory table in tree order, file table in path order; one row holds the path and a one-sentence purpose, with no implementation detail.
4. Verify links: every relative link in the tables and every reference in the body resolves, and anchors match the target section.
5. Confirm no `todo` placeholders remain and state the row-count change of both tables in the commit message.

## References

- Rules: [path/rule.md](../../rules/project/path/rule.md), [file/rule.md](../../rules/project/file/rule.md)
- Reference: [reference.md](../../references/docs/reference.md)
- Skills: [project-init](../project-init/SKILL.md), [code-pre-push](../code-pre-push/SKILL.md)

## Done criteria

- Directory table rows equal the actual directory count; file table rows equal the actual file count
- Renames keep only the new path and leave no stale row
- Each purpose description matches what the artifact actually does

## Failure handling

- Differences have an unclear origin: run `git status` first to separate local uncommitted work, then decide whether to update the table or revert
- Row counts do not match: change the table to match reality, never change reality to fit the table
- One file is registered twice: merge into a single row and delete the duplicate
