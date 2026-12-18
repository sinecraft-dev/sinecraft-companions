---
name: code-simplify
description: Find and remove dead code, duplication, and speculative abstractions with evidence. Use when code grows or a change wraps up.
---

# skill

## When to use

Cleanup removes dead code, duplicated implementations, and speculative abstractions; or a review finds the structure bloated.

## Inputs

- Modules and symbols slated for cleanup
- Existing tests and coverage information

## Steps

1. Gather evidence: use reference counts and the call chain to confirm whether a symbol is reachable; a symbol has no references only when `git grep -n <symbol>` returns nothing.
2. Decide deletion: confirm the symbol is not a reflection target, configuration entry, template hook, or external entry point; for duplicate implementations pick the side to keep and state the reason.
3. Change in small steps: handle one symbol or one duplication per step so each can be rolled back on its own.
4. Run tests: run the affected tests for each step and a full run at the end; revert that step immediately if anything turns red.
5. Record the payoff: deleted lines, merged sites, and removed abstraction layers, written into the matching note under [agent-notes](../agent-notes/SKILL.md).

## References

- Rules: [quality/rule.md](../../rules/code/quality/rule.md), [style/rule.md](../../rules/code/style/rule.md)
- Reference: [reference.md](../../references/code/reference.md)
- Skills: [code-review](../code-review/SKILL.md), [agent-notes](../agent-notes/SKILL.md)

## Done criteria

- Every deletion is backed by evidence of no references
- The full test run passes and behavior is unchanged
- The payoff is quantified and recorded

## Failure handling

- References are zero but the symbol may be an external entry point: keep it and mark it as public interface
- An abstraction is used in several places: inline one site first to validate, then decide whether to roll it out
- Tests turn red: revert that step, narrow the scope, and retry
