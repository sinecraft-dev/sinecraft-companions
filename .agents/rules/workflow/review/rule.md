# rule

Knowledge base: [reference.md](../../../references/workflow/review/reference.md)

## Scope

When a design, a change, or a document is reviewed; what the review reads; what it leaves behind; who approves it; how a failed review returns to the queue. Entry into the queue belongs to [intake](../intake/rule.md), and writing the reviewed design to [docs/design](../../docs/design/rule.md).

## Triggers

- Review a design before the work splits into units, and before an external contract changes.
- Review a design that moves a build unit boundary or changes `docs\architecture.md`.
- Review code before a commit lands on a branch that another person or agent consumes.
- Review a change to a rule, reference, template, or skill before it lands, with a person as the reviewer.
- Review a document the first time it enters `docs\`.
- Review a page specification before the first component of that page is built.

## Inputs

- A design review reads the design note, the queue row that requested it, and the artifacts the design names.
- A code review reads the diff, the queue row it closes, and the rule owning every changed path.
- A document review reads the document, its owning rule, and its template.
- A page review reads the page specification against the built page.
- A review with a missing input does not start; the missing artifact becomes a queue row.

## Evidence

- Every review writes a verdict into the queue row of the change: pass, or fail with the failing clause named.
- Every open item becomes a queue row of its own; a review leaves no TODO comment in the reviewed file.
- A pass states what was checked and which conditions would have failed it.
- A page review records each of the ten sections as present or absent, one line per section.

## Approval

- A change touching `.agents\rules`, `.agents\references`, `.agents\templates`, or `.agents\skills` needs a person to approve it.
- A code change needs the reviewer listed for every changed path in `.github\CODEOWNERS`.
- A change to an external contract needs approval from the owners of both units on each side of that contract.
- The reviewer writes the approval into the queue row; an author never approves their own change.

## Rejection

- A rejected change returns to its queue row with the failing rule named; the reviewer does not repair it inside the review.
- A change with an open blocking item does not merge, whatever its checks report.
- A second rejection of the same change reopens the requirement row instead of repeating the review.

## Documents

- A document entering `docs\` is reviewed against its owning rule and its template in the commit that adds it.
- A page specification that is missing, stale, or contradicted by the page blocks review of the page.
- A document review checks structure, single source of truth, links, and the English/Chinese pairing.

Skill entry point: [skills/workflow/SKILL.md](../../../skills/workflow/SKILL.md). Category index: [rule.md](../rule.md).
