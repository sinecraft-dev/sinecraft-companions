# template

Governing rule: [rules/workflow/release/rule.md](../../../rules/workflow/release/rule.md)

## Purpose

One checklist that carries a version from a green check run to a closed release. The release owner fills it; the approver reads it; the rollback sections are filled while the release is healthy, so a decision is never taken under pressure.

## Skeleton

```markdown
# Release <version>

Owner: <name>. Date: <YYYY-MM-DD>. Commit: <short hash>.

## Before going live

- [ ] Check scripts pass on the tagged commit: <command and result>
- [ ] Smoke API passes: <command and result>
- [ ] Version matches the manifests: <paths>
- [ ] `CHANGELOG.md` carries the version's changes under `[Unreleased]`
- [ ] Test report for the version: <path or note>
- [ ] Rollback drill on the same artifacts: <command and result>
- [ ] Database backup before a migration: <path, time, size>
- [ ] Notified: <queue rows and people>

## Observation

- [ ] Stage 1, internal instance or one client: <from, to>
- [ ] Check cycle per stage: <command and result>
- [ ] Stage 2, remaining clients: <from, to>
- [ ] Routes and pages covered: <list>
- [ ] Window closed at <YYYY-MM-DD HH:MM> with result: <pass or fail>

## Rollback

- [ ] Signal: <failing check, smoke result, or blocked route>, observed at <time>
- [ ] Decision by: <release owner>, at <time>
- [ ] Code: reverted commits <hashes>; previous version redeployed on <target>; smoke API result <result>
- [ ] Data: backup restored from <path and time>; row counts <expected vs observed>; golden values <command and result>
- [ ] Data loss stated: <range and why accepted, or "none">

## Release record

- [ ] `CHANGELOG.md` heading is `## [<version>] - <YYYY-MM-DD>`
- [ ] Release note from `templates\docs\release-notes\template.md`: <path or note>
- [ ] Record states version, date, checks observed, window, and rollback: <yes or no>
- [ ] Tag pushed: <tag>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<version>` | The released version, identical in the manifests, the changelog heading, and the tag |
| `<short hash>` | The tagged commit, seven characters |
| `<YYYY-MM-DD>` | The release date; the changelog heading and the tag use the same date |
| `<command and result>` | The exact command plus its exit code or output, never "checks pass" |
| `<path, time, size>` | Where the backup sits, when it was taken, how large it is |
| `<from, to>` | The stage's start and end timestamps |
| `<expected vs observed>` | Both numbers from the same query, run before and after the restore |
| `<range and why accepted>` | The rows written after the backup, and who accepted losing them |

## Filling instructions

- Fill the rollback block before the release starts; a section filled after a failure records a guess.
- Put the command and its result on the item's own line; a second line is allowed only for the output that proves it.
- Write "not triggered" into a rollback item that did not fire, together with the signal that was watched.
- Copy the changelog heading from the file rather than retyping it; the gate compares it with the tag.
- Keep the filled checklist next to the release note, and reference it from the queue row that ships the version.

## Verify

- Every section has an entry; an item that could not run says why in one line.
- Version, date, and commit match the tag and the changelog heading.
- The rollback lines name commands the next release owner can rerun without asking the author.
- No `<placeholder>` from this template survives into the filled copy.
