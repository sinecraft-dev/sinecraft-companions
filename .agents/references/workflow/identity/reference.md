# reference

Rule: [rule.md](../../../rules/workflow/identity/rule.md)

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Author identity | The name and email recorded in a commit's author field; what hosting shows as the contributor |
| Committer identity | The name and email recorded in a commit's committer field; who applied the commit |
| Configured identity | `git config user.name` and `git config user.email` for the clone, the account a human sets once |
| Agent identity | A name or email shaped like a bot or assistant, for example `copilot`, `*-agent`, `agent@local`, `[bot]` |
| Identity override | `GIT_AUTHOR_*` / `GIT_COMMITTER_*` environment variables or `--author` / `--committer` flags |
| Attribution trailer | A commit message line such as `Co-authored-by:` or `Signed-off-by:` that names a person or tool |

## Where a foreign identity enters

| Entry point | How it happens | What catches it |
| ---- | ---- | ---- |
| Tool default identity | An assistant or automation commits under `Copilot`, `*-agent`, `agent@local`, or a `[bot]` account | Name and email shape check |
| Environment variables | `GIT_AUTHOR_NAME`, `GIT_AUTHOR_EMAIL`, `GIT_COMMITTER_NAME`, `GIT_COMMITTER_EMAIL` override configuration for one commit | Commit identity compared with the configured account |
| Command flags | `git commit --author` or `--committer` sets another name or email for one commit | Commit identity compared with the configured account |
| Shared or borrowed config | A copied config or credential store leaves another person's account in the clone | Commit identity compared with the configured account |
| Attribution trailers | `Co-authored-by: Copilot ...` or `Signed-off-by` lines name an assistant or bot | Review of the commit message; an existing trailer needs a history edit or a revert |
| History rewriting | A batch rebase or filter re-stamps old commits with the current tool identity | `--audit` over `refs/heads` |
| Lookalike addresses | A near-identical email domain or display name passes a visual check | Exact comparison with the configured account |

## Why the gate does not hardcode a person

The check hardcodes no name or email. The human account is whatever the clone configures, so a second contributor sets their own and keeps committing, a rename does not break the gate, and the same script works in every derived project. The shape check catches an agent identity whatever it is called, and the comparison with the configured account catches an override that uses a human-looking name.

## Why commit identity matters

- Hosting ties reviews, signatures, and contribution history to the email and account on the commit; a borrowed identity credits or blames the wrong person.
- An assistant that adds `Co-authored-by: Copilot ...` or commits under its own name puts a non-human author on the record, and maintainers reject pull requests that carry it.
- Tools that reuse the current environment inherit whatever identity is configured there or exported in it; without a gate an agent commits under whoever is configured.

## Common pitfalls

- Checking only the author field while the committer field names a tool or another person.
- Checking only the newest commit, so history rewritten or pushed in a batch escapes.
- Trusting a bot exemption broad enough to cover a human account.
- Editing the configured account to match a misconfigured environment instead of fixing the environment.
- A hook that passes silently when `node` or a gate script is missing, which is the same as no gate.

## Sources

- Git documentation on `user.name`, `user.email`, `git var GIT_AUTHOR_IDENT`, `GIT_AUTHOR_*` and `GIT_COMMITTER_*`, and `--author` / `--committer`.
- GitHub documentation on commit attribution, co-authors, and verified signatures.
- Supply-chain provenance guidance such as SLSA, which treats the source identity of a change as part of its integrity.
