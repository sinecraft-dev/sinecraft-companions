# reference

Rule: [rule.md](../../../rules/project/ci/rule.md)

## Authoritative sources

- GitHub Actions documentation: workflow syntax, `permissions`, `concurrency`, `pull_request_target` security notes.
- OpenSSF Scorecard: the checks that score a repository's CI hygiene, including pinned actions and token permissions.
- SLSA build levels: provenance and isolation requirements for build pipelines.
- NIST SSDF (SP 800-218): the practice of gating merges on automated verification.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Least privilege token | A `GITHUB_TOKEN` scoped to what the job actually reads |
| Gate versus report | A check whose failure blocks the merge, against one that only publishes |
| Pinning | Referencing an action by version instead of a moving branch |
| Concurrency group | The queue key that cancels superseded runs |
| Fork pull request | A run whose code comes from outside the repository, with no access to secrets |
| Build provenance | Evidence of what produced an artifact, and from which commit |

## Common pitfalls

- A default write-all token, which lets a compromised dependency push to the repository
- `pull_request_target` combined with checking out the pull request head, which runs untrusted code with secrets
- Floating action tags (`@main`), where an upstream change silently alters the pipeline
- No timeout, so a hung network call consumes the runner budget for hours
- Cache keys that never change, so stale artifacts survive a dependency update
- A check that prints findings but exits zero, which trains reviewers to ignore it
- Secrets echoed through `set -x` or an interpolated `run:` line

## Recommended ecosystem

- Actions: `actions/checkout`, `actions/setup-node`, `actions/cache`, `actions/upload-artifact`
- Scanning: CodeQL, `dependency-review-action`, `gitleaks`, OpenSSF Scorecard
- Hardening: `step-security/harden-runner`, pinned commit SHAs, `zizmor` for workflow auditing
