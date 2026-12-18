# template

Governing rule: [rule](../../../rules/project/sinecraft-companions/rule.md)

## Purpose

One domain rule page for this project: a short, testable statement of a product requirement an agent must obey.

## Skeleton

```markdown
# rule

Knowledge base: [reference.md](../../../references/project/<slug>/<topic>/reference.md)

## Scope

<the domain area this rule governs>

## Requirements

- <one imperative requirement per bullet, stating the condition and the observable result>
- <name the data, the operation, and the boundary when they matter>

## Done criteria

- <the observable state or command that proves the rule holds>

Category index: [rule.md](../rule.md).
```

## Filling instructions

- Put one topic in one file; split into a subdirectory when the page passes one screen.
- State what must be true, not the history of the decision; put the reasoning in the linked reference.
- Replace every `<placeholder>` and delete the ones that do not apply.
- Link the design document under `docs/` only when a reader needs the narrative, not as the requirement itself.
