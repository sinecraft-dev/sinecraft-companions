# template

Template index. Templates exist only for artifacts with a fixed structure; README and AGENTS files have none.

| Category | Link | Covers |
| ---- | ---- | ---- |
| Workflow | [link](workflow/template.md) | Task board, confirmation queue, requirement, milestone, risk register, release checklist |
| Agent layer | [link](agent/template.md) | `SKILL.md` skeleton |
| Documentation | [link](docs/template.md) | Architecture document |
| Open source | [link](opensource/template.md) | CHANGELOG, CONTRIBUTING, SECURITY, pull request |
| Coding | [link](code/template.md) | Module, component, and test skeletons for 14 languages |
| Project | [link](project/template.md) | Skeleton for a project-owned domain rule page |

## Conventions

- Path: `templates\<category>\<artifact>\template.md`; a directory holds exactly one `template.md`, at any depth
- A `template.md` indexes its subdirectories when it has any, and holds the skeleton when it is a leaf
- Each template links its rule on the first content line
- Placeholders use `<name>`; never leave `todo` behind
