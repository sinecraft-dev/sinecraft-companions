# AGENTS

All skill content lives under `.agents\skills\`.

The five layers sit side by side:

- `notes` ==> `.agents\notes`
- `references` ==> `.agents\references`
- `rules` ==> `.agents\rules`
- `skills` ==> `.agents\skills` (this directory)
- `templates` ==> `.agents\templates`

## Layout

```
skills\
  <name>\
    SKILL.md
```

- Flat by design: every tool discovers `<name>\SKILL.md` one level deep.
- The category lives in the name prefix, not in a directory: `agent-`, `project-`, `docs-`, `opensource-`, `code-`, `workflow-`.
- Category entry skills use the bare category name, for example `docs\SKILL.md`.

## Rules

- One task per skill; split when the action differs, not when only the subject differs.
- Frontmatter carries `name` equal to the directory and a `description` that states the trigger.
- `.github\skills` and `.claude\skills` are pointer files (`../.agents/skills`); never create copies there.
- Authoring requirements: [rules\agent\skill\rule.md](../rules/agent/skill/rule.md).
- Index: [skill.md](skill.md).
