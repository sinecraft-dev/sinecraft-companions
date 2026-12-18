---
name: code-review
description: Review code changes against the language and quality rules with evidence. Use when code enters review.
---

# skill

## When to use

A code change enters review, or a decision is needed on whether a change is mergeable.

## Inputs

- The diff (file list and patch)
- Affected languages and modules
- The related tests

## Steps

1. Determine the language: read it from the file extensions in the change and open the matching `rules\code\<language>\rule.md`, for example [go/rule.md](../../rules/code/go/rule.md).
2. Check quality: naming, error handling, boundary conditions, resource release, concurrency, and timeouts, against [quality/rule.md](../../rules/code/quality/rule.md).
3. Check comments: comments explain why and do not restate control flow; public interfaces document purpose and contract.
4. Check tests: new behavior has matching cases, failure paths are covered, and tests do not depend on execution order; see [test/rule.md](../../rules/code/test/rule.md).
5. Check duplication and dead code: whether the new implementation duplicates existing capability, and whether the change leaves code with no caller.
6. Report blocking and suggested items, listing only problems backed by evidence, each with file, line number, and how to reproduce.

## References

- Rules: [code/rule.md](../../rules/code/rule.md), [quality/rule.md](../../rules/code/quality/rule.md), [style/rule.md](../../rules/code/style/rule.md)
- Reference: [reference.md](../../references/code/reference.md)
- Skills: [code-simplify](../code-simplify/SKILL.md), [code-pre-push](../code-pre-push/SKILL.md)

## Done criteria

- Every problem is locatable, reproducible, and verifiable after a fix
- Blocking items cover only correctness, security, data, and compatibility issues
- Style preferences are filed as suggested items

## Failure handling

- The language is not covered by the rules: review against the general quality and test rules and record the gap
- The impact is unclear: ask the author for tests or the call chain instead of concluding from guesswork
- A comment cannot be backed by evidence: delete it and keep it out of the report
