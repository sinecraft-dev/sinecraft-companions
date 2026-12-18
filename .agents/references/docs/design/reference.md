# reference

Rule: [rule.md](../../../rules/docs/design/rule.md)

## Why three layers

Design documents differ by decision granularity and by the reader who acts on them. One document cannot serve all three readers, and three documents that repeat each other become three sources of truth.

| Layer | Decision it records | Reader who acts on it | Cost of being stale |
| ---- | ---- | ---- | ---- |
| Outline design | Structure, layers, data flow, key decisions | Someone changing behaviour across modules | A refactor lands in the wrong layer |
| Detailed design | Interfaces, storage, flows, failure modes of one unit | The implementer of that unit | Calls and migrations disagree |
| Page specification | What one page shows, from which data, with which words | The implementer and reviewer of that page | The page is rebuilt from guesses |

The rule against duplication follows from the [writing rule](../../../rules/docs/writing/rule.md): one fact is defined once and linked everywhere else.

## Where the ten sections come from

Each section answers one question that an implementer otherwise answers by choosing.

| Section | Question it answers | Origin |
| ---- | ---- | ---- |
| Purpose and success criteria | Why the page exists, and how we know it worked | Goal-directed design (Cooper, About Face); outcome statements in requirement practice |
| Roles and entry points | Who reaches it, with which permission, from where | Use-case actors (Cockburn, Writing Effective Use Cases) |
| Information architecture | What sits where, in which order | Information architecture (Rosenfeld, Morville, Arango) |
| Components and fields | What each region is made of, holding which values | Component inventory and page contract |
| Data and interfaces | Where every value comes from, and where writes go | API-first design; `docs\design\api.md` |
| States | What the page shows with no data, an error, or no permission | State-matrix practice |
| Interaction flow | What follows each action, within which feedback tier | Interaction design (Tidwell, Designing Interfaces) |
| Copy deck | The exact strings, written before the code | Content-first design |
| Responsive behaviour | What changes at each breakpoint | Responsive design practice |
| Acceptance | What a reviewer checks to call the page done | Specification by example (Adzic); the gate rule |

Sections that no repository rule owns are the ones most often skipped; purpose, data and interfaces, and copy are the usual gaps.

## A page specification is not a page skeleton

The specification is prose and tables about a page: its purpose, decisions, data, strings, and checks. The page template is markup for building the page: a skeleton with regions and classes. They link to each other and never copy each other. A skeleton in the specification is a wireframe of regions and order, not component code; a purpose paragraph in the component file duplicates the specification and drifts from it.

## Why design documents rot

- The document is written after the code, so it records a decision already displaced.
- The same content lives in two layers, and one update misses the other.
- History stays in the body, so a reader cannot tell which statement is current.
- No owner and no review trigger, so nobody notices the drift.
- The document answers intentions instead of facts, so no reader can check it.

The countermeasures are the rule's clauses: write before implementation, update in the same commit, one source per fact, current state only, an owner with a review event, and observable statements. A decision that outlives the change goes to a note under `.agents\notes\`, and the design links it.

## Sources

- Rosenfeld, Morville, Arango, Information Architecture: section order, navigation, and findability.
- Cooper et al., About Face: goal-directed design and the purpose of a screen.
- Cockburn, Writing Effective Use Cases: actors, entry points, and main-versus-exception flows.
- Tidwell, Designing Interfaces: interaction patterns and feedback timing.
- Adzic, Specification by Example: acceptance written before the build, in observable terms.
- W3C, WCAG 2.2: keyboard, zoom, contrast, and reduced-motion acceptance checks.
- Diataxis: splitting document types instead of mixing them.
