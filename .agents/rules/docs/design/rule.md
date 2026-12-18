# rule

Knowledge base: [reference.md](../../../references/docs/design/reference.md)

## Scope

Design documents under `docs\design\`, and the page specification of every page under `app\web`.

## Layers

| Layer | Artifact | Decision it records |
| ---- | ---- | ---- |
| Outline design | `docs\architecture.md` | System structure, layers, data flow, key decisions |
| Detailed design | `docs\design\<topic>.md` | One build unit or one feature: interfaces, data, flows, failure modes |
| Page specification | `docs\design\pages\<route-slug>.md` | One page, ten sections |

## When

- A page specification is written before the page's first component is built, and before a redesign starts.
- A detailed design is written before a change that crosses a build unit, and before an interface changes.
- One change does not repeat the same content in a detailed design and a page specification; the page specification is the detailed design for that page.
- A decision that outlives the change becomes a note, and the design links it.

## Page specification

A page specification has all ten sections, in this order:

1. Purpose and success criteria
2. Roles and entry points
3. Information architecture
4. Components and fields
5. Data and interfaces
6. States
7. Interaction flow
8. Copy deck
9. Responsive behaviour
10. Acceptance

- Every section states facts a reader can check against the built page; name the count, endpoint, string, or state.
- A section that does not apply says why in one line; it is not deleted.
- The specification carries no implementation history and no open TODO.
- The components, states, and copy come from the project's own rules and templates, linked, never redefined.

## Currency

- Write the specification before implementation and update it in the same commit as the implementation.
- A page whose specification is missing, stale, or contradicted by the page is not ready for review.
- Keep only the current state in the file; the version history is the audit trail.

## Ownership

- Every design document names an owner and the event that triggers its next review.
- The author of a change that invalidates a document updates it in that same change.

Skill entry point: [skills/docs/SKILL.md](../../../skills/docs/SKILL.md). Category index: [rule.md](../rule.md).
