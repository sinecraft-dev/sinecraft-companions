# template

Rule: [repo/rule.md](../../../rules/opensource/repo/rule.md)

## Purpose

Generate `.github\pull_request_template.md`. Let a reviewer judge "what changed, why, and how it was verified" within two minutes.

## Skeleton

```markdown
# <change title>

## Summary
<One to three sentences: what changed, why, and which users are affected>

## Change type
Tick what applies: `fix` / `feat` / `refactor` / `docs` / `build` / `ci` / `BREAKING`.

## Related issue
Closes #<number>

## How it was tested
- Steps: <command or path to operate>
- Result: <expected result and actual result>
- Not covered: <what was not tested and why>

## Breaking changes
<None; or impact surface / migration steps / old usage -> new usage>

## Checklist
- [ ] <test command> passes locally
- [ ] New or changed behavior has matching tests
- [ ] Documentation and CHANGELOG are updated
- [ ] No debug leftovers, no secrets, no unrelated changes
- [ ] Issue is linked, and breaking changes are flagged
```

## Placeholders

`<change title>`, `<One to three sentences: what changed, why, and which users are affected>`, `<number>`, `<command or path to operate>`, `<expected result and actual result>`, `<what was not tested and why>`, `<None; or impact surface / migration steps / old usage -> new usage>`, `<test command>`.

## Filling guide

- Lead the summary with the conclusion so a reviewer grasps the intent without reading the diff.
- "How it was tested" holds reproducible steps and real output; conclusion-style wording such as "tested" is prohibited.
- A breaking change must appear in both this template and `CHANGELOG.md` with identical wording.
- Explain why a checklist item is unchecked instead of deleting the item to pass the check.
- Write the template in English only: no language switcher and no parallel translation.
