# reference

Rule: [rule.md](../../../rules/docs/readme/rule.md)

## Authoritative sources

- GitHub Docs, "About READMEs": purpose and rendering rules of a README
- makeareadme.com: structure advice for a minimal viable README
- shields.io: badge generation

## Structural elements

| Element | Required | Description |
| ---- | ---- | ---- |
| Project name plus one-sentence positioning | Required | Say what it is in thirty words or fewer |
| Badges | Optional | Build, version, license; six at most |
| Quick start | Required | Commands that run after copying |
| Directory / module table | Recommended | Helps readers locate code |
| Documentation links | Required | Point into `docs\` |
| Contributing and license | Required | Point to `CONTRIBUTING.md` and `LICENSE` |

## Common pitfalls

- Quick start omits prerequisites such as runtime version and package manager
- Badges link to dead targets or to a former repository
- The README grows into full documentation and drifts away from `docs\`
- The English README exists without its Chinese counterpart, so the pair is incomplete
- The switcher line is missing or placed away from the H1
- Screenshots use absolute paths or external temporary links

## Ecosystem

- Badges: shields.io, badgen.net
- Directory trees: the `tree` command, `tree-cli`
- Checks: markdownlint, link checkers such as lychee
