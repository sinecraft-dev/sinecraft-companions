# rule

Knowledge base: [reference.md](../../../references/docs/readme/reference.md)

## Scope

README files in the repository root and in every module top-level directory.

## Placement

`README.md` and `README.zh.md` must both exist in:

- the repository root
- every module top-level directory (for example `app\<module>`, `packages\<package>`, `clients\<language>`, `services\<service>`)
- `docs\` itself; its subdirectories carry no README

Exempt directories:

- configuration and tooling only: `.agents`, `.claude`, `.vscode`, and the configuration subtrees of `.github`
- assets only: `assets`, `data`, generated output directories
- empty directories with no readable content

Criterion: a directory needs a README as soon as another document refers to it as a module or a subproject.

## Naming

| File | Language | Description |
| ---- | ---- | ---- |
| `README.md` | English | Default entry point, no suffix |
| `README.zh.md` | Simplified Chinese | One-to-one counterpart of the English file |

## Structure

Fixed order:

1. `H1` title (exactly one)
2. Language switcher line (directly after the H1)
3. One-sentence positioning: what this module is and which problem it solves
4. Badges (optional, six at most)
5. Module / directory table (submodules, key files)
6. Quick start (copy-and-run commands)
7. Documentation links (to `docs\` or module-level documents)
8. Contributing and license (links to `CONTRIBUTING.md`, `LICENSE`)

## Content

- Answer four questions: what it is, what it does, how to start, where to read more
- Commands must run as written, including required prerequisites
- Link details to `docs\`; do not repeat them in the README
- Keep tables at six columns and twenty rows or fewer; split overflow into a separate document
- Describe the current state, not the version history

## Prohibited

- Restating rules that belong in `AGENTS.md`
- Marketing language, slogans, and adjectives that carry no information
- Images referenced through absolute paths or external temporary links
- An English README without its Chinese counterpart, or the reverse
- A switcher line outside the README pair
