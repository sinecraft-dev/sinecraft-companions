# reference

Rule: [rule.md](../../../rules/code/html/rule.md)

## Authoritative sources

- MDN HTML (developer.mozilla.org/docs/Web/HTML): element and attribute reference
- The WHATWG HTML specification (html.spec.whatwg.org): the final authority on semantics and parsing
- W3C WAI (w3.org/WAI): ARIA Authoring Practices and accessibility guidance
- W3C Nu HTML Checker (validator.w3.org/nu), HTMLHint (htmlhint.com)

## Key concepts

| Concept | Key points |
| ---- | ---- |
| Semantic elements | An element's meaning follows its content model; `section` needs a heading and `article` can be distributed independently |
| Accessible name | `<label>` before `aria-labelledby`, then `aria-label`, then text content |
| Document outline | Use `<h1>` to `<h6>` in order; landmarks help screen reader navigation |
| Form association | `for` / `id` come in pairs; group with `fieldset` plus `legend` |
| Resource loading | `defer` does not block parsing, `async` order is unspecified, and `preload` needs `as` |
| Progressive enhancement | Ship base semantics and forms first, then let scripts add a layer of capability |

## Common pitfalls

- Heading levels chosen for styling rather than structure, scrambling the screen reader outline
- Using `placeholder` instead of `label`, so the label disappears after typing
- Mixing decorative and content images with the same `alt` treatment, adding screen reader noise
- Custom controls bound only to mouse events, unreachable by keyboard
- `tabindex="1"` disrupting the natural focus order
- No `viewport` meta, so mobile renders at a 980px virtual width

## Ecosystem

- Validation: htmlhint, W3C Nu validator, axe-core
- Testing: Playwright, Lighthouse CI
- Templating: static site pipelines from Vite, Eleventy, or Astro
- Preloading: `preload` / `prefetch` paired with `as` and `type`
