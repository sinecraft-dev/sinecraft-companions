# reference

Knowledge index. References provide authoritative sources, core concepts, common pitfalls, and ecosystem notes. They never state requirements.

| Category | Link | Covers |
| ---- | ---- | ---- |
| Workflow | [link](workflow/reference.md) | Analysis versus implementation, queue discipline, priority levels |
| Agent layer | [Agent layer](agent/reference.md) | Requirement writing, citation practice, skill discovery, decision records, capability and memory governance |
| Project | [link](project/reference.md) | Repository configuration, continuous integration |
| Documentation | [link](docs/reference.md) | README, AGENTS, bilingual pairs, writing, templates |
| Open source | [link](opensource/reference.md) | Repository files, versioning, licensing |
| Coding | [link](code/reference.md) | Coding fundamentals and 14 languages |

## Conventions

- Path: `references\<category>\<topic>\reference.md`; a directory holds exactly one `reference.md`, at any depth
- A `reference.md` indexes its subdirectories when it has any, and carries the knowledge when it is a leaf
- A topic made of comparable instances splits one directory per instance, for example `references\agent\note\reference.md`
- Cite sources by name and purpose, never as a bare URL
- When a reference conflicts with a rule, the rule wins and the reference gets fixed
