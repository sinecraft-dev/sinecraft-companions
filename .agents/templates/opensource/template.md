# template

Template index for the open-source area. Templates provide only skeletons and filling instructions; constraints and pass criteria live in the rules layer.

## Index

| Template | Artifact | Description |
| ---- | ---- | ---- |
| [changelog](changelog/template.md) | `CHANGELOG.md` | Keep a Changelog structure with `Unreleased` and the six sections |
| [contributing](contributing/template.md) | `CONTRIBUTING.md` | Contribution flow, development environment, commit conventions, PR flow |
| [security](security/template.md) | `SECURITY.md` | Supported versions, reporting channel, response targets, disclosure policy |
| [pull-request](pull-request/template.md) | `.github\pull_request_template.md` | Summary, change type, related issue, how it was tested, checklist |

## Usage order

1. Read `../../rules/opensource/rule.md` to find the rule for the topic and confirm the required items.
2. Copy the skeleton, replace every `<placeholder>`, and delete sections that do not apply instead of leaving them empty.
3. Self-check item by item against the "Filling guide" at the end of the template, then against the rule that governs the artifact.

## Template rules

- Placeholders in a skeleton are written as `<name>`, and one placeholder has a single meaning throughout the file.
- A template carries no project-specific information: no concrete version numbers, people, or internal links.
- Each artifact has exactly one template and one output file; there are no parallel language variants and no language switcher.
- Example text inside a template is marked as an example and removed before delivery.

## Relationship to the other layers

| Layer | Location | Responsibility |
| ---- | ---- | ---- |
| Rules | `../../rules/opensource/rule.md` | Constraints, pass criteria, prohibited items |
| Knowledge base | `../../references/opensource/reference.md` | Authoritative sources, background, pitfalls |
| Templates | This directory | Copy-ready skeletons |
