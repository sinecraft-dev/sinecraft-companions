# reference

Rule: [rule.md](../../../rules/agent/reference/rule.md)

## Authoritative sources

- W3C Style Manual and the Chicago Manual of Style: citation form, attribution, and the difference between quoting and paraphrasing.
- ISO 690: reference structure, including responsible party, title, medium, and date.
- Keep a Changelog and Semantic Versioning: examples of a specification whose authority is the published document, not a local copy.
- Docs-as-code: treating knowledge bases and code as one versioned artifact.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Authority | The document that settles a question, such as a standard, a specification, or an upstream manual |
| Provenance | Where a claim comes from, and whether it is quoted or paraphrased |
| Secondary source | An article that summarizes an authority; useful for orientation, never for the final answer |
| Knowledge base | The file holding reasoning, comparisons, and citations for one rule |
| Volatility | How fast a source changes; version pins belong in the citation |

## Common pitfalls

- Requirements copied into a reference, which turns the knowledge base into a second rule file
- Citations given as a bare URL, which rots and hides the source name
- Mixing sources of different authority without saying which one wins
- Summaries that drop the version, so a future reader cannot tell which behaviour was described
- Knowledge bases left behind when the rule changes, so the reasoning describes an earlier design
- Encyclopedia-style filler that repeats the rule in longer words

## Recommended ecosystem

- Style: Chicago Manual of Style, Microsoft Writing Style Guide
- Citations: ISO 690, BibTeX and CSL for generated bibliographies
- Versioned specifications: Semantic Versioning on the cited document
- Link health: `markdown-link-check`, `lychee`
