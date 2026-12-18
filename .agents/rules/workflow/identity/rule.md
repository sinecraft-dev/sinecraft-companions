# rule

Knowledge base: [reference.md](../../../references/workflow/identity/reference.md)

## Scope

Every commit, and the hook and CI run that check it: which account a commit carries.

## Commit identity

- A commit carries a human's account: the person working on the project commits under their own name and email, configured per clone with `git config user.name` and `git config user.email`.
- An agent, bot, or automation identity never commits. The gate rejects a name or email shaped like `*-agent`, `agent@local`, `[bot]`, `copilot`, `automation`, and any `@local` / `@localhost` mailbox.
- The identity is not hardcoded to one person: any human account passes as long as it is the clone's configured identity, so a second contributor sets their own and keeps committing.
- An agent exporting `GIT_AUTHOR_NAME`, `GIT_AUTHOR_EMAIL`, `GIT_COMMITTER_NAME`, or `GIT_COMMITTER_EMAIL` is the failure this gate exists to stop: the hook compares the commit identity with the configured one and fails when they differ.
- `node scripts/check-commit-identity.mjs` enforces this on a commit, with `--audit` over `refs/heads`, and with `--range <rev-range>` over a pushed range.

## Hooks

- Each clone enables the hook once: `git config core.hooksPath .githooks`.
- A hook that cannot run exits non-zero with the reason: `node` missing or a gate script missing. Silent pass is prohibited.
- A missing `pwsh` is the one skip: the hook prints the commands that did not run and the commit continues.

## CI

- The `docs-check` workflow runs `node scripts/check-commit-identity.mjs --range <pushed range>` on every push to `main` and every pull request.

## Must not

- Commit with a bot, agent, or automation identity, or with `GIT_AUTHOR_*` / `GIT_COMMITTER_*` overrides that differ from the configured human account.
- Commit with `--no-verify` without recording the reason in the task row the commit belongs to.

## Done criteria

- `node scripts/check-commit-identity.mjs` passes for the commit being made, and `--audit` passes on `refs/heads`
- `git config --get core.hooksPath` prints `.githooks` in a clone that runs the hooks

Skill entry point: [skills/workflow/SKILL.md](../../../skills/workflow/SKILL.md). Category index: [rule.md](../rule.md).
