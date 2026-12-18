# template

Template entry point for documentation. The governing rule is [rules/docs/template/rule.md](../../rules/docs/template/rule.md).

| Template | Purpose | Link |
| ---- | ---- | ---- |
| Architecture document | `docs\architecture.md` and module-level architecture notes | [link](architecture/template.md) |
| Design document | Overview or detailed design for one feature or subsystem | [link](design/template.md) |
| Test plan | Scope, environment, cases, and exit criteria before a change is verified | [link](test-plan/template.md) |
| Test report | What ran, what passed or failed, and what was waived after verification | [link](test-report/template.md) |
| Runbook | How to observe, deploy, roll back, and recover an operation | [link](runbook/template.md) |
| Release notes | What changed, what to upgrade, and what breaks in one release | [link](release-notes/template.md) |

## How to use

1. Confirm the artifact already appears three or more times with a stable structure.
2. Copy the skeleton and keep its heading order.
3. Replace every placeholder and delete every annotation.
4. Verify the result against the rule before committing.

README and `AGENTS.md` have no template: a fixed section order without fixed fields is constrained well enough by `rules\docs\readme\rule.md` and `rules\docs\agents\rule.md`.
