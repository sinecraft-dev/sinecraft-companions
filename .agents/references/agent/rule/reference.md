# reference

Rule: [rule.md](../../../rules/agent/rule/rule.md)

## Authoritative sources

- RFC 2119 and RFC 8174: the keywords `MUST`, `SHOULD`, `MAY`, and their precise readings; this repository keeps `must` in lower case for readability but keeps the strict reading.
- ISO/IEC Directives, Part 2: rules for normative language in standards, including one requirement per clause.
- ASD-STE100 Simplified Technical English: sentence length, one instruction per sentence, active voice.
- Diátaxis: separating tutorial, how-to, reference, and explanation, which is the split this repository reproduces as skill, rule, and reference.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Normative statement | A sentence that changes what an implementation is allowed to do |
| Requirement | A normative statement with an observable check |
| Rationale | The reasoning behind a requirement; descriptive, never binding |
| Scope clause | The declaration of which artifacts a rule governs |
| Single source of truth | One file owns a fact; every other mention links to it |
| Normative drift | A rule and its rationale disagreeing after edits |

## Common pitfalls

- Requirements written as preferences, so nobody can say whether they were met
- One requirement joining two independent clauses, which makes partial compliance invisible
- Rules that restate background, so the binding sentence is buried under explanation
- The same requirement copied into a rule, a reference, and a skill, which then diverges
- Checkers that encode a rule the rule file no longer states
- Rules written for one project, then reused elsewhere with the project name still inside

## Recommended ecosystem

- Linting: Vale, markdownlint, textlint for prose rules that can be automated
- Style guides: Microsoft Writing Style Guide, Google Developer Documentation Style Guide
- Normative language: RFC 2119 keyword checkers used by specification repositories
- Structure: Diátaxis, Docs-as-code
