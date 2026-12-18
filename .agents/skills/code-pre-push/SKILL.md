---
name: code-pre-push
description: Choose the smallest test and check set for the outgoing diff. Use when the diff is ready to push or a pull request is about to be marked ready.
---

# skill

## When to use

Before pushing to a remote, or when a pre-commit check is requested.

## Inputs

- The change set (commit range or working tree changes)
- Affected languages, modules, and documents

## Steps

1. Collect the change set: run `git --no-pager diff --stat origin/main...HEAD` to get the file list and change size.
2. Derive the minimal check set from the change set: code changes follow [test/rule.md](../../rules/code/test/rule.md) and [style/rule.md](../../rules/code/style/rule.md); documentation changes check bilingual pairing and links; directory or file changes go through [project-rule-sync](../project-rule-sync/SKILL.md).
3. Run only the affected tests and static checks, escalating from single file to module to full run; escalate only when the lower level fails or the impact is uncertain.
4. Record results: command, duration, failing items, and cause; fix failures before pushing, never skip them.
5. Do not run the full suite blindly: leave it to CI or the release gate and favor fast local feedback.

## References

- Rules: [test/rule.md](../../rules/code/test/rule.md), [style/rule.md](../../rules/code/style/rule.md)
- Reference: [reference.md](../../references/code/reference.md)
- Skills: [opensource-pr](../opensource-pr/SKILL.md), [code-review](../code-review/SKILL.md)

## Done criteria

- Every affected surface in the change set has a corresponding check record
- Blocking failures are zero; non-blocking items state their cause
- Any check not run locally notes that CI covers it

## Failure handling

- Impact cannot be judged: escalate to module-level tests, and if still uncertain run the full suite and say so in the pull request
- Local dependencies are missing: record the gap and let CI decide, never skip silently
- The check command itself errors: fix the command first and never treat a command failure as a pass
