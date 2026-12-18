# reference

Rule: [rule.md](../../../rules/docs/maintenance/rule.md)

Why documents drift away from the system they describe, and what ownership adds to a single source of truth.

## Why documents decay

- The code changes in one commit and the document describing it changes in none.
- A path moves and the documents citing it keep the old spelling.
- A document written for one release is read as current three releases later.
- Nobody owns the document, so every reader assumes someone else maintains it.
- The document is accurate when written, and accuracy reads as permanence.

Decay is not a quality failure of the author; it is the default state of a text that no process visits.

## One source, one owner

A single source of truth fixes where a fact lives; it does not fix who keeps it true. The two mechanisms cover different failures:

| Mechanism | Failure it prevents |
| ---- | ---- |
| Single source of truth | The same fact copied in several places, drifting apart |
| One owner per area | A correct but abandoned document, with no one to notice |
| Review cadence | A document that was true and quietly stopped being true |
| Archive gate | A dead file that readers still find and trust |

Ownership is assigned to an area rather than a sentence, so one person covers a coherent set and sees related changes together. A role name such as `maintainers` keeps the table usable before people are named, and replacing it with a person is a one-cell edit.

## Review cost and benefit

One review of one area costs a reading pass and the edits it finds. The same drift found by a reader costs a wrong decision and a debugging session. Cadence follows change rate, not document importance:

- Architecture and decisions change rarely, so a semiannual pass is enough.
- Usage and guides change with each release, so quarterly.
- Design and page specifications change with the page itself, so review them in the same change.
- Setting follows its data source, which is the only authority for its values.
- Verification is per release by definition.
- Structure documents follow directory and file changes.

A review that finds nothing still updates the date, because the date is the evidence that the review happened.

## Common failure modes

| Failure | Symptom | Countermeasure |
| ---- | ---- | ---- |
| Ownership in a rule | Two lists disagree about who owns an area | Keep the table in one document |
| Cadence without a date | Nobody can tell whether a review is due | Store `Last reviewed` per area |
| Staleness by feeling | Review triggered only after a wrong decision | Name the three observable stale signals |
| Silent deletion | A reader lands on a 404 and loses the reasoning | Leave the replacement link, archive the reasoning |
| Review as a rewrite | Every review turns into a documentation project | Review against the area's current code and links, not the prose |

## Sources

| Source | Use |
| ---- | ---- |
| ISO 15489-1 | Retention, review, and disposal of records |
| ISO/IEC/IEEE 12207 | Lifecycle artifacts that need an owner |
| docs-as-code | Documents reviewed with the change that touches them |
| Write the Docs documentation guide | Review and deprecation practice |
