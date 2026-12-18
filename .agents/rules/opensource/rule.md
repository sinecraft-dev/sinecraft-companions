# rule

Open-source rules covering three concerns: repository files, version releases, and license statements.

## Index

| Name | Link | Description |
| ---- | ---- | ---- |
| Repository files | [link](repo/rule.md) | Root-level required files, issue / PR templates, CODEOWNERS |
| Release | [link](release/rule.md) | SemVer, Keep a Changelog, Conventional Commits |
| License | [link](license/rule.md) | LICENSE consistency, dependency license audit, DCO / CLA |

## Structure

- Rules live in this directory: only "must / should / prohibited" and pass criteria, with no background or sources.
- Knowledge base lives in `references\opensource\<topic>\reference.md`: authoritative sources, concepts, common pitfalls, ecosystem tooling.
- Templates live in `templates\opensource\<artifact>\template.md`: skeletons that can be copied directly.
- The skill entry point lives in `skills\opensource\SKILL.md`: it strings the three layers into one executable path.

## Topic boundaries

| Topic | Covers | Does not cover |
| ---- | ---- | ---- |
| repo | Whether files exist, where they sit, whether the structure is compliant | Writing quality inside the files (owned by the `docs` area) |
| release | How versions increment, how changes are recorded | How artifacts are uploaded and distributed |
| license | License statements and dependency compliance | Commercial licensing negotiation |

## Cross-topic conventions

- Every reader-facing file exists exactly once, written in English; there are no parallel language variants and no in-document language switcher.
- Version numbers, dates, and license names appearing in a file must match the actual repository state; expected values are not allowed.
- A single release action touches three places at once: `CHANGELOG.md`, the Git tag, and the package metadata version. A missing one means the release is incomplete.

## Prohibited

- Inlining full template text in this index or in a topic rule; templates exist only under `templates\`.
- Defining the same constraint in more than one topic; link to it instead.
- Using "to be added later" or "TBD" placeholders in place of unfinished content.
