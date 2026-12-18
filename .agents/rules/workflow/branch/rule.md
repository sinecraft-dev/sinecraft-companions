# rule

Knowledge base: [reference.md](../../../references/workflow/branch/reference.md)

## Scope

Every branch in the repository: when one is created, how it is named, how it integrates, when it is deleted, and how the default branch is protected.

## Default branch

- `main` is the only default branch, and the only branch that must stay releasable and green at every commit.
- A change that alters behaviour, spans more than one commit, needs review, or must run CI in isolation lands on a task branch and merges through a pull request.
- A single-commit change limited to documentation, `.agents/`, or formatting may land on `main` directly when every pre-commit gate passes.
- Branch from an up-to-date `main`. Never branch from another unmerged branch unless the task row declares the stack and its parent branch.

## Naming

- Format: `<type>/<task>-<slug>`, for example `feature/T-101-council-records`.
- `type` is one of `feature`, `fix`, `docs`, `refactor`, `test`, `chore`, `hotfix`, `release`.
- `<task>` is the queue id `T-NNN` when a row exists; omit it only when no row exists and the change is trivial.
- `<slug>` is lowercase ASCII words joined by hyphens, at most five words, naming the subject rather than the author.
- A release branch is `release/<version>`; a hotfix off a release is `hotfix/<version>-<slug>`.
- No personal prefixes, spaces, uppercase, accents, or CJK characters. A merged branch name is never reused.

## Lifetime

- Keep a task branch short-lived: open the pull request as a draft once the first commit is useful, and integrate within one batch wave or two working days, whichever is shorter.
- Rebase onto `main`, or merge `main` in, before requesting review. Resolve conflicts on the branch, never by pushing a conflict resolution into `main`.
- Integrate by squash merge by default so `main` keeps one commit per queue row; use a merge commit only for a batch that must keep its unit commits visible.
- Close the pull request and delete the branch when work is abandoned; keep a rejected decision as a note, not as a live branch.

## Cleanup

- The author deletes the merged branch, local and remote, in the session that merges it, then runs `git fetch --prune`.
- Each parallel unit runs in its own worktree under `.agents/worktrees/`; remove the worktree when its branch merges.
- Auto-delete head branches is enabled in repository settings, so a missed manual delete still leaves no remote branch.
- Never delete `main`, a `release/*` branch that still backs a published version, or another person's open branch.

## Protection

- `main` is protected: a pull request is required, with at least one approval, the required status checks from the `docs-check` workflow, conversation resolution, linear history, blocked force pushes, blocked deletion, and the rules enforced for administrators.
- A required status check names a job that can fail; a check that always passes is reported, never required.
- `.github/CODEOWNERS` requires review for the paths it owns.
- Enable a merge queue when concurrent pull requests to `main` would otherwise race the required checks.
- A private repository on a plan without server-side protection records that gap, and enforces the same rules through local hooks and review until the plan or the visibility changes.
- Changing protection settings is itself a reviewed change.

## Must not

- Commit a behaviour change directly to `main`.
- Force-push `main` or any shared branch.
- Reuse a merged branch name, or keep a long-lived `develop` branch beside `main`.
- Merge with a red or missing required check, or dismiss a review to land a change.
- Delete a branch that is not yours and not merged.

## Done criteria

- `git branch --merged main` lists no task branch past the day it merged
- The pull request shows every required check green, and its head branch deleted
- `gh api repos/{owner}/{repo}/branches/main/protection` reports the settings above for a hosted repository
- No local worktree outlives the branch it served

Category index: [rule.md](../rule.md).
