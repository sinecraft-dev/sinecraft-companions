# template

Rule: [repo/rule.md](../../../rules/opensource/repo/rule.md)

## Purpose

Generate `SECURITY.md`. Move vulnerability reports from public issues into a private channel and state a predictable response time.

## Skeleton

```markdown
# Security Policy

## Supported versions

| Version | Receives security fixes |
| ---- | ---- |
| <latest major> | Yes |
| <previous major> | <Yes / No> |

## Reporting a vulnerability

Do not report through a public issue or discussion. Submit through <GitHub Security Advisory / private email> including:

- Affected versions and runtime environment
- Steps to reproduce or a minimal reproduction
- Impact assessment (confidentiality / integrity / availability) and any known mitigation

## Response targets

| Stage | Target |
| ---- | ---- |
| Acknowledged | <2 business days> |
| Initial assessment and severity | <7 business days> |
| Fix and release | <Agreed by severity, for example 7 days for critical> |

## Disclosure policy

- Publish details <30 days> after the fixed release; earlier disclosure requires agreement from both maintainers and the reporter.
- Reporters may be credited in the release notes, and stay anonymous on request; technical details are not discussed publicly before a fix ships.
```

## Placeholders

`<latest major>`, `<previous major>`, `<GitHub Security Advisory / private email>`, `<2 business days>`, `<7 business days>`, `<Agreed by severity, for example 7 days for critical>`, `<30 days>`.

## Filling guide

- List only major versions that are genuinely maintained; mark retired versions "No" rather than promising fixes that cannot be delivered.
- The channel must be a private entry point (security advisory, dedicated mailbox); never a personal social account.
- State targets in business days and give an escalation path when they are missed; match the disclosure window to the release cadence and use a range when unsure instead of a single-point promise.
- Write the file in English only: no language switcher and no parallel translation.
