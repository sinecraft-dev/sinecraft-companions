# reference

## Purpose

Explain how license families differ in practice and what evidence a compliance review needs, so a maintainer can pick an identifier and defend it without giving legal advice.

## Authoritative sources

- choosealicense.com: side-by-side guidance for choosing a license by intent (permissive / conditional / prohibitive).
- SPDX License List: canonical identifiers and official texts, and the source of the `GPL-3.0-only` / `GPL-3.0-or-later` distinction.
- REUSE (reuse.software): practice for making every file traceable to its license and copyright information.
- License texts (apache.org, gnu.org) and the OSI open source definition: criteria for judging whether terms constitute an open source grant.

## Common license comparison

| Dimension | MIT | Apache-2.0 | GPL-3.0 |
| ---- | ---- | ---- | ---- |
| Type | Permissive | Permissive plus patent terms | Strong copyleft |
| Must publish modifications | No | No | Yes, when distributed |
| Patent grant | Not explicit | Explicit grant | Explicit grant |
| Trademark grant | None | Explicitly excluded | None |
| Integration with closed-source products | Allowed | Allowed (keep NOTICE) | Distribution requires releasing the whole under the same terms |
| Typical fit | Libraries, examples, the simplest compliance path | Infrastructure needing patent protection and explicit contribution terms | Projects that require downstream to give back |

Selection guide: widest adoption -> MIT; patent and contributor terms -> Apache-2.0; derivatives must stay open -> GPL-3.0. When unsure, prefer the license that matches the dependency ecosystem and whose compliance cost the project can carry.

## Third-party notice essentials

- The smallest unit is the "direct dependency"; transitive dependencies must trace back to the same list. Each record holds package name, version, SPDX identifier, purpose, and source link; when a NOTICE exists, attach its key points.
- Static linking, inlined code, and bundling into an artifact all count as distribution and must be declared; development-only tooling usually does not; an undeterminable license (no declaration, custom terms) is treated as a blocker.

## DCO versus CLA

| Dimension | DCO | CLA |
| ---- | ---- | ---- |
| Form | `Signed-off-by` in the commit message | A separately signed agreement |
| Effect | Declares the right to submit under the project license | Grants additional copyright or patent license |
| Barrier | Low, completed with the commit | High, needs a signing flow and records |
| Fit | Most open source projects | Projects needing dual licensing or patent grants |

## Common pitfalls

- The repository carries MIT while the README says Apache-2.0, leaving users unable to tell which applies.
- Using only an SPDX identifier without the full license text, which is not a complete legal grant.
- `GPL-3.0` without the `-only` / `-or-later` distinction, leaving downstream unable to determine the selectable versions.
- THIRD_PARTY_NOTICES written only for the first release, with new dependencies never appended; and assuming a public repository is open source (no license means all rights reserved).
