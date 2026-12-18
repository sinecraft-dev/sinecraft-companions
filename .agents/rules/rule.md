# rule

Rule index. Rules state what must be done; knowledge, workflows, and skeletons live in the other layers.

| Category | Link | Covers |
| ---- | ---- | ---- |
| Workflow | [Workflow](workflow/rule.md) | Analysis before implementation, prioritized intake, council participation, parallel execution |
| Agent layer | [link](agent/rule.md) | How rules, references, and skills themselves are written |
| Project | [link](project/rule.md) | Initial directory structure and initial file list |
| Documentation | [link](docs/rule.md) | README, AGENTS, bilingual pairs, writing, templates |
| Open source | [link](opensource/rule.md) | Repository files, versioning and releases, licensing |
| Coding | [link](code/rule.md) | Coding fundamentals and 14 languages |

## Layers

| Layer | Location | Answers |
| ---- | ---- | ---- |
| Rules | `rules\` | Must / should / must not |
| References | `references\` | Why, and where the authority lives |
| Skills | `skills\` | In what order to work |
| Templates | `templates\` | What to copy and fill in |
| Notes | `notes\` | What was decided, and why |
| Board | `queue\` | What is being done now, in what order |

## Conventions

- Path: `rules\<category>\<topic>\rule.md`; a directory holds exactly one `rule.md`, at any depth
- A `rule.md` indexes its subdirectories when it has any, and states the requirements when it is a leaf
- A topic that outgrows one screen splits into subdirectories, each with its own `rule.md`
- Adding a rule requires regenerating `project\path\rule.md` and `project\file\rule.md`
