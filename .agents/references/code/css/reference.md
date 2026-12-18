# reference

Rule: [rule.md](../../../rules/code/css/rule.md)

## Authoritative sources

- MDN CSS (developer.mozilla.org/docs/Web/CSS): property and compatibility reference
- W3C CSS Working Group (w3.org/Style/CSS): specifications and drafts
- web.dev (web.dev/learn/css): cascade, layout, and responsive practice
- Stylelint (stylelint.io), Can I Use (caniuse.com)

## Key concepts

| Concept | Key points |
| ---- | ---- |
| Cascade | Origin and importance, then `@layer` order, then specificity, then source order decide the winner |
| Specificity | `(id, class, type)`; unlayered styles beat any style inside `@layer` |
| Custom properties | Inherited and mutable at runtime; fall back with `var(--x, <default>)` |
| Containing block and box model | Standardize on `box-sizing: border-box`; percentages resolve against the containing block |
| Layout | flex for one dimension, grid for two, container queries for parent-driven adaptation |
| Units | `rem` follows the root font size, `dvh` / `svh` handle mobile viewports, `clamp()` produces fluid text |

## Common pitfalls

- A specificity war that ends in `!important`
- Unlayered styles outranking `@layer` styles, defeating the layering
- `100vh` squeezed by the mobile address bar; use `dvh` instead
- flex and grid children defaulting to `min-width: auto`, so content overflows
- `z-index` doing nothing without positioning or a stacking context
- Transitions not applying when `display` changes from `none`

## Ecosystem

- Quality: stylelint, prettier
- Build: PostCSS / autoprefixer, Lightning CSS
- Approaches: Sass (nesting and functions), Tailwind (atomic classes)
- Regression: Playwright visual snapshots
