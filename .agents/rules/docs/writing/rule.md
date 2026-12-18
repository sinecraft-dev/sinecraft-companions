# rule

Knowledge base: [reference.md](../../../references/docs/writing/reference.md)

## Scope

Every document under `docs\`, plus the body of README and `AGENTS.md` files.

## Document types

One document serves one type:

| Type | Purpose | Shape |
| ---- | ---- | ---- |
| tutorial | Walk the reader through one task | Ordered steps that introduce concepts only when needed |
| how-to | Solve one concrete problem | Goal, steps, verification |
| reference | Facts the reader looks up | Structured tables or lists, not narrative |
| explanation | Explain why | Background, trade-offs, conclusion |

When types mix, split the file or label each section with its type.

## Single source of truth

- Define a fact once and link to it from everywhere else.
- Do not repeat the same command, version number, or path in several places.
- Copying loses synchronization; ask whether a link will do before copying.

## Structure

- One `H1` per file
- No skipped heading levels (`H1`, `H2`, `H3` in order)
- One topic per section
- Long documents open with a table of contents
- Tables are for comparison only and never nest

## Voice

- Present tense, active voice
- Rules use imperatives: must, must not, do not
- Describe the current state; never write about what used to be or what this change altered
- Avoid marketing words, inflated adjectives, and filler transitions
- Use ASCII punctuation, one space after a period, and no double spaces

## Links and code

- Repository links are always relative
- External links carry a name, never a bare URL
- Every code block declares a language
- Examples run as written; truncate long output with an explicit omission note

## Assets

- Put images in `docs\assets\` under a subdirectory named after the document
- Reference images with relative paths
- Prefer text or Mermaid diagrams to binary assets
