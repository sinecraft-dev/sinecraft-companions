# AGENTS

## Scope

Applies to the whole repository.

## Standing rules

- Read `.agents/rules/rule.md` before changing rules, references, skills, or templates; each rule owns one topic.
- Project-owned requirements live in `.agents/rules/project/sinecraft-companions/rule.md`.
- Write English first. Only README pairs carry a language switcher; files under `.agents` never link a counterpart.
- Use ASCII English for every directory and file name; no spaces, accents, or CJK characters.
- Keep one `rule.md`, one `reference.md`, one `template.md` per topic, and one `SKILL.md` per task.
- Before any code change, a request enters the task board at `.agents/queue/task.md` and open questions go to `CONFIRM.md`.
- Regenerate `.agents/rules/project/path/rule.md` and `file/rule.md` after any structural change.

## Layout

```
.agents/    rules, references, skills, templates, notes, queue, council
docs/       project documentation and diagrams
gradle/     shared per-loader Gradle scripts
libs/       legacy companion-core module, pending migration
mods/       mod projects: entity-ai and golems, plus the autoi18n, autoupgrade, and conflict-resolution submodules
scripts/    helper scripts
.github/    skill and instruction pointer files
```

## Commands

```powershell
pwsh scripts/check-comments.ps1
pwsh scripts/check-workflow.ps1
node scripts/check-council.mjs
pwsh scripts/link-skills.ps1   # only when a tool needs a real directory
pwsh scripts/template-sync.ps1 -Template <path to Project_Temple> -Target .
.\gradlew.bat :mods:golems:fabric-26.4:build
```

## Documentation

- [README](README.md)
- [Task board](.agents/queue/task.md)
- [Confirmation queue](CONFIRM.md)
- [Rule index](.agents/rules/rule.md)
- [Skill index](.agents/skills/skill.md)