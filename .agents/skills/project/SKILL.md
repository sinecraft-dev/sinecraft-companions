---
name: project
description: Initialise a project from this template and keep its structure tables true. Use when deriving a repository from the template or after paths change.
---

# skill

## When to use

Starting a repository from this template, or adding, deleting, or renaming directories and files.

## Inputs

- Whether the task is initialisation or maintenance
- The changed path list, or the target project name and technology stack

## Steps

1. Initialisation: copy the repository, then create directories from [path/rule.md](../../rules/project/path/rule.md) and files from [file/rule.md](../../rules/project/file/rule.md).
2. Delete what the new project does not need, in one pass, and keep the `.agents` layers intact.
3. Maintenance: enumerate the actual structure, compare it with both tables, and regenerate the rows that changed.
4. Replace template placeholders that do not belong to the new project: repository URL, owner, version, and licence holder.
5. Update `README.md`, `README.zh.md`, `AGENTS.md`, and `AGENTS.zh.md` before the first commit so the entry points match the new project.

## References

- Rules: [path/rule.md](../../rules/project/path/rule.md), [file/rule.md](../../rules/project/file/rule.md)
- Reference: [reference.md](../../references/reference.md)
- Skills: [project-init](../project-init/SKILL.md), [project-rule-sync](../project-rule-sync/SKILL.md)

## Done criteria

- Directory and file counts equal the tables, row for row
- No path still carries a template placeholder
- The four entry documents describe the project that now exists

## Failure handling

- A directory is needed but missing from the table: add the row and the directory in the same change
- A template file is copied and never edited: delete it instead of keeping a stub
- The new project's language stack differs from the template: update `rules\code` and the templates before writing code
