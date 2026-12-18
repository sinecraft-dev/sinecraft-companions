# reference

Rule: [rule.md](../../../rules/workflow/release/rule.md)

## Authoritative sources

- Jez Humble and David Farley, "Continuous Delivery": the deployment pipeline, small batches, rollback as a designed capability
- Google SRE Workbook, "Canarying Releases": staged exposure, observation, and the decision to roll back
- Martin Fowler, "BlueGreenDeployment" and "CanaryRelease": two ways to keep the previous version live
- Michael Nygard, "Release It!": stability patterns and designing a system that can be rolled back
- Keep a Changelog and Semantic Versioning: cited through `rules\opensource\release`, not restated here

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Release candidate | The exact commit whose checks passed and which may be exposed |
| Staged exposure | Showing a version to one instance or one client before the rest |
| Observation window | The fixed period of normal use during which a version may still be rolled back |
| Rollback signal | A failing check, a failed smoke run, or a reported blocked route |
| Code rollback | Reverting commits and redeploying, with the published tag left in place |
| Data rollback | Restoring the pre-migration backup and stating what that loses |
| Release record | The changelog section, the release note, and the observed results for one version |

## Why small batches and a fixed window

- A defect found in the first hour of exposure reaches few users and costs one revert
- A window turns "seems fine" into a claim with a start and an end that a later reader can check
- A second version in flight during an open window makes the rollback decision ambiguous, so exposure stays serial

## Why code and data rollback are separate

- Code rollback is repeatable and cheap: revert, redeploy, smoke
- Data rollback destroys every row written after the backup, so it needs a stated loss and an explicit decision
- Combining the two hides which path restored service, and the next incident repeats the mistake

## Common pitfalls

- Tagging before the changelog entry exists, so the release record is written from memory
- Calling a version stable while its observation window is still open
- Planning a rollback without a drill, then finding the backup unreadable
- Patching forward during a failed window, which moves the failure to more clients
- No named decision owner, so a clear signal waits for a meeting
- Moving or deleting a published tag to undo a release
- Deleting the release note after a rollback instead of recording it

## Recommended ecosystem

- Pipeline: `.github\workflows\ci.yml`, `.github\workflows\docs-check.yml`
- Checks: `pwsh scripts/check-docs.ps1`, `pwsh scripts/check-workflow.ps1`, `pwsh scripts/check-comments.ps1`
- Records: `CHANGELOG.md`, `templates\docs\release-notes\template.md`, a runbook from `templates\docs\runbook\template.md`
- Versioning and changelog wording: `rules\opensource\release`

## Sources

- Humble, Farley, "Continuous Delivery", deployment pipeline and rollback design
- Google SRE Workbook, "Canarying Releases", staged exposure and observation
- Fowler, "BlueGreenDeployment" and "CanaryRelease", keeping the previous version live
- Nygard, "Release It!", stability patterns and rollback-friendly design
- Keep a Changelog and Semantic Versioning, as referenced by `rules\opensource\release`
