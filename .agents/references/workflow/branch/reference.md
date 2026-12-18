# reference

Rule: [rule.md](../../../rules/workflow/branch/rule.md)

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Default branch | `main`; the trunk every other branch is measured against and the only branch that is always releasable |
| Task branch | A branch that carries one queue row and merges through a pull request |
| Base | The commit a branch starts from; a stale base multiplies conflicts |
| Head | The current tip of a branch; the pull request compares it with its base |
| Worktree | A second checkout of the same repository, so a branch can run beside `main` without switching files |
| Squash merge | One commit per pull request on the trunk, which keeps the queue row and the commit in one-to-one correspondence |
| Linear history | A trunk with no merge commits, so `git log` reads as a sequence of reviewed changes |
| Protected branch | A branch whose rules block direct pushes, deletion, and force pushes, and require checks and review |
| Ruleset | GitHub's newer protection container; a branch may be governed by a ruleset, legacy protection, or both |
| Merge queue | A service that rebases and tests candidate pull requests one at a time before merging |

## Branch types

| Type | Use when |
| ---- | ---- |
| `feature` | A new capability or a behaviour change from a queue row |
| `fix` | A defect repair |
| `docs` | Documentation or knowledge-base work with no behaviour change |
| `refactor` | Behaviour-preserving restructuring |
| `test` | Test coverage or tooling only |
| `chore` | Build, dependency, or configuration maintenance |
| `hotfix` | An urgent repair cut from a release tag and merged back to `main` |
| `release` | A stabilization branch for a version that is being published |

## Command recipes

Create a branch from the current trunk:

```sh
git switch main
git pull --ff-only
git switch -c feature/T-101-council-records
```

Run a unit in an isolated worktree:

```sh
git worktree add .agents/worktrees/T-101 -b feature/T-101-council-records main
```

Stay current before review (rebase keeps the history linear):

```sh
git fetch origin
git rebase origin/main
git push --force-with-lease
```

Delete the branch after the pull request merges:

```sh
git switch main
git pull --ff-only
git branch -d feature/T-101-council-records
git push origin --delete feature/T-101-council-records
git worktree remove .agents/worktrees/T-101
git fetch --prune
```

Audit merged branches and stale worktrees:

```sh
git branch --merged main
git worktree list
git remote prune origin
```

Read and, where authorized, change protection with the GitHub CLI:

```sh
gh api repos/{owner}/{repo}/branches/main/protection
gh api repos/{owner}/{repo} --jq '.delete_branch_on_merge'
gh api -X PATCH repos/{owner}/{repo} -f delete_branch_on_merge=true
```

## Common pitfalls

- A long-lived feature branch accumulates conflicts, hides drift, and delays feedback; the trunk moves while the branch is inactive.
- `git push --force` on a shared branch rewrites commits a reviewer may already have read; `--force-with-lease` is the safe form after a rebase.
- Deleting a branch before its pull request merges loses the only reference to the work, unless the commits are reachable from another ref.
- A protection rule that excludes administrators protects nobody who can push anyway; enforce the rules for admins too.
- A required check that always passes, or that runs only on `push`, is absent on the pull request and does not block the merge.
- A private repository on a plan without protection has no server-side enforcement; local hooks and review only work while every clone enables them.
- Reusing a merged branch name makes `git log --grep` and the pull request trail ambiguous, because the name now points at different work.
- Squash merging a batch discards the unit commits a reviewer approved; use a merge commit when those unit boundaries matter.

## Recommended ecosystem

- Git documentation on `git switch`, `git rebase`, `git worktree`, and `--force-with-lease`.
- GitHub documentation on protected branches, rulesets, required status checks, CODEOWNERS, and the merge queue.
- The `docs-check` workflow in `.github/workflows/` is the required check for this repository.
- Repository setting `delete_branch_on_merge` keeps remote branches clean without a manual step.
