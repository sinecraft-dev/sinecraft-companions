# rule

Knowledge base: [reference.md](../../../references/project/ci/reference.md)

## Scope

Every workflow under `.github\workflows`.

## Triggers

- A push to the default branch and a pull request targeting it are the minimum triggers.
- A scheduled run is added only when a check can drift without a commit, for example a link check.
- A manual trigger is added when a maintainer needs to re-run a pipeline for a reason the other triggers cannot express.

## Permissions

- The workflow declares `permissions` explicitly and starts from `contents: read`.
- A write permission is granted per job, with the narrowest scope that job needs.
- `pull_request_target` is prohibited unless the job runs no code from the pull request.

## Checks

- Every workflow runs the repository checkers, and a non-zero exit fails the job.
- A workflow invokes a script through `pwsh -NoProfile -File <path>`, so the run does not depend on the execute bit of the file.
- The workflow installs nothing that the repository does not declare.
- A check that does not fail the job is a report, not a gate, and is named as such.

## Runtime

- Every job sets `timeout-minutes`; the default of six hours hides a hung step.
- Actions are pinned to a major version tag, for example `actions/checkout@v4`.
- Concurrency cancels superseded runs on the same branch, so pull requests do not queue behind stale pushes.

## Secrets and logs

- A workflow outside the release path runs with no secrets at all.
- A secret is referenced through the secrets context only, never echoed and never interpolated into a command line that reaches the log.
- Artifacts are uploaded only when they help diagnose a failure, and they carry no user path or token.

## Registration

- Adding or removing a workflow updates this rule and the directory table in the same change.
- The workflow file name states its purpose, in lowercase ASCII with hyphens.

Skill entry point: [skills\project\SKILL.md](../../../skills/project/SKILL.md). Category index: [rule.md](../rule.md).
