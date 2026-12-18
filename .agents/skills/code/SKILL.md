---
name: code
description: Apply coding rules for a language, pick the matching template, and self-check quality, comments, and tests. Use when adding or changing code.
---

# skill

## When to use

- A new source file, or a new function, type, or component
- A change to the behavior, signature, or error handling of existing code
- A defect fix (a failing case must come first)
- A review finding a gap in style, quality, comments, or tests

## Inputs

- Language and purpose (required): target language, module responsibility, owning directory
- Existing conventions (optional): neighboring files, formatter and lint configuration
- Change scope (required): add / modify / refactor / fix

## Steps

1. Pick the language rule: open [rules](../../rules/code/rule.md) and follow the language matrix into `<language>/rule.md`; for languages absent from the matrix, apply the four foundational topics only.
2. Check the knowledge base: read the matching topic and language documents in [references](../../references/code/reference.md) to confirm naming, error, testing, and toolchain conventions.
3. Take the template skeleton: copy the module, component or class, and test skeletons from [templates](../../templates/code/template.md) and replace every placeholder.
4. Self-check the four topics: verify naming and size, errors and boundaries, comments and documentation, and tests and isolation in the order style then quality then comment then test.
5. Run the tests: run formatting, static checks, and the targeted tests in order; fix the cause first and never loosen the rules.

## References

- Rules: [rules](../../rules/code/rule.md)
- Knowledge base: [references](../../references/code/reference.md)
- Templates: [templates](../../templates/code/template.md)

## Done criteria

- Code passes formatting and static checks with no new warnings
- Size thresholds are respected, or each exception is explained
- Function and API shape matches the design tables in [quality reference](../../references/code/quality/reference.md): one job, at most four positional parameters, explicit failure, one error body
- Failure branches are handled explicitly and external input is validated at the boundary
- Public APIs have documentation comments that match the language specification
- New behavior has tests, and defects have a case that fails then passes
- Targeted and related tests all pass

## Failure handling

- No rule for the language: apply the four foundational topics only and register the language in the pending expansion list of `rules\code\rule.md`.
- Existing code conflicts with the rules: align code inside the change scope, file an issue for what lies outside, and do not expand the scope now.
- Test environment missing: describe the missing dependency and a minimal reproduction instead of finishing with skipped tests.
- Uncertain about a threshold trade-off: implement per current convention and state the rationale in the review description.
