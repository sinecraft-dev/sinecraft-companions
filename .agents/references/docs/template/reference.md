# reference

Rule: [rule.md](../../../rules/docs/template/rule.md)

## Authoritative sources

- Mustache and Handlebars: `{{name}}` placeholder semantics
- Jinja2: `{{ name }}` expressions and block-level templates
- Keep a Changelog: a template that constrains writing through fixed sections
- Docs-as-code: keeping templates and rules in the same repository

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Placeholder | A slot that must be replaced, such as `<name>` |
| Optional block | A `[optional]` section the author may delete whole |
| Annotation | A note for the author, deleted before committing |
| Skeleton | Headings and structure the author copies verbatim |
| Drift | A template and its rule disagreeing over time |

## Common pitfalls

- `todo` or an undefined placeholder survives into the committed artifact
- Template and rule are maintained apart and contradict each other a year later
- The template overfits one artifact (hard-coded project name, version, path)
- No filling instructions, so authors guess at the intended content
- A template is forced onto unstable structure, raising maintenance cost instead of lowering it

## Recommended ecosystem

- Rendering: Mustache, Handlebars, Jinja2, cookiecutter
- Checks: a small script for placeholder residue and dead links
- Generation: scaffolding tools such as Plop and Hygen
