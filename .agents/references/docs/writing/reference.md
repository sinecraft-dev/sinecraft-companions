# reference

Rule: [rule.md](../../../rules/docs/writing/rule.md)

## Authoritative sources

- Diátaxis: the basis for splitting tutorial, how-to, reference, and explanation
- CommonMark Spec and GitHub Flavored Markdown Spec: syntax and rendering limits
- markdownlint: writing rules that a tool can check mechanically
- Google Developer Documentation Style Guide and Microsoft Writing Style Guide: voice, terms, and formatting conventions

## Core concepts

| Concept | Meaning | Use |
| ---- | ---- | ---- |
| Single source of truth | A fact is defined once | Link to it from everywhere else |
| Document type | The one job a document does | Split the file when types mix |
| Reader prerequisites | What the reader already knows | Decides whether a concept needs introducing |
| Progressive disclosure | Conclusion first, details after | Long documents open with a table of contents |

## Common pitfalls

- A tutorial written as a reference manual, with definitions scattered through the steps
- One command copied into several documents, so a fix misses some of them
- Narrative about past behavior, leaving the reader unsure what the code does now
- Skipped heading levels that break the table of contents
- Code blocks without a language tag, which disables highlighting and linting
- Two languages mixed in one document, so neither audience reads it cleanly

## Recommended ecosystem

- Checks: markdownlint, lychee (links), Vale (prose)
- Diagrams: Mermaid (text, so it diffs)
- Sites: VitePress, MkDocs, Docusaurus
