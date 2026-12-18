# reference

Template: [template.md](../../../templates/code/comment/template.md)

Corresponding rule: [comment](../../../rules/code/comment/rule.md).

## Authoritative sources

- JSDoc and TSDoc: JavaScript / TypeScript documentation comments
- PEP 257 plus the Sphinx / Google docstring styles: Python
- Go Doc Comments: in Go, comments are documentation and the first word is the identifier name
- The rustdoc Book: Rust documentation comments and doctests
- The Javadoc tool specification and .NET XML documentation comments

## Division of labor between comments and documentation

| Carrier | Audience | Content |
| ---- | ---- | ---- |
| Code comments | Maintainers | Why it is written this way, constraints, pitfalls |
| Documentation comments | Callers | Contract: parameters, return value, errors, side effects, examples |
| Repository documentation | Users | Installation, configuration, tutorials, architecture |
| Commit messages | History | What changed and why |

The four do not replace each other; expand a fact in one place and link to it from the others.

## Documentation comment essentials by language

| Language | Opening marker | Key tags |
| ---- | ---- | ---- |
| TypeScript | `/** */` | `@param`, `@returns`, `@throws`, `@example` |
| Python | `""" """` | `Args`, `Returns`, `Raises` (Google style) |
| Go | `//` directly above the declaration | First word is the identifier name, `Deprecated:` paragraph |
| Rust | `///` / `//!` | `# Examples`, `# Panics`, `# Errors`, `# Safety` |
| Java | `/** */` | `@param`, `@return`, `@throws`, `{@link}` |
| C# | `///` | `<summary>`, `<param>`, `<returns>`, `<exception>` |

## Anti-pattern checklist

- Restating the code: `// return result` next to `return result`
- Stale comments: the signature changed but the comment still describes the old behavior
- Commented-out code blocks hiding real intent; change-log and attribution-date comments (`// 2024-03-02 fixed xxx`, `// @author xxx`)
- Disabling checks through comments without a reason; long comment blocks explaining logic that should be refactored; ownerless TODOs piling up

## Writing guidance

- The first sentence is complete and summarizes the purpose, since tools build summaries from it. Record the decision, not the process, and cite an RFC number, issue link, or upstream defect id.
