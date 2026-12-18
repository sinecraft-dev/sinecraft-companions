# template

Governing rule: [rules/docs/lifecycle/rule.md](../../../rules/docs/lifecycle/rule.md)

## Purpose

The runbook for one deployed service: what runs where, how to start it and prove it healthy, how to restore data, and what to do when it fails. Written before the first deployment so the first incident is handled from a page, not from memory.

## Skeleton

```markdown
# Runbook: <service>

- Owner: <role>
- Last verified: <YYYY-MM-DD>

## Services and ports

| Service | Port | Start command |
| ---- | ---- | ---- |
| <service name> | <port> | `<command>` |

## Start, stop, health check

1. Start: `<command>`
2. Health check: `<URL>` returns `<expected body>`
3. Stop: `<command or signal>`

## Backup and restore

- Backup: `<command>`, stored at `<path>`, every `<interval>`
- Restore: `<command>`, verified by `<check>`

## Common failures

| Symptom | Check first | Action |
| ---- | ---- | ---- |
| <what the operator sees> | <log, port, or metric> | <recovery step> |

## Rollback

1. Stop the service and restore `<version>`.
2. Verify with `<health check>`.

## Escalation

- Owner: <role>
- Channel: <where to report>
- Response time: <limit>
- Send: <logs, version, and the failed check>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<service>` | The deployed unit this page covers |
| `<port>` | Real port from the project structure document |
| `<command>` | Command with its working directory |
| `<expected body>` | Exact response or status that proves health |
| `<recovery step>` | One action per row, in the order to try them |
| `[optional]` sections | A section marked optional may be deleted whole |

## Filling instructions

- Verify every command on a running instance before committing; an untested recovery step is a guess.
- One row per symptom, with the cheapest check first.
- Name the data location and the restore check, not only the command.
- Update the page when ports, commands, or versions change.
- Delete sample rows and annotations before committing.

## Verify

- Required sections present, every placeholder replaced, links resolve, and the rule and template agree.
