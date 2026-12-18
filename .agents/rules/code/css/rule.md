# rule

Knowledge base: [reference.md](../../../references/code/css/reference.md); template: [template.md](../../../templates/code/css/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

`*.css`, CSS Modules, `@layer` cascade layers, and design token files; preprocessor-specific syntax is excluded.

## Naming and layout

- Order: `styles/tokens.css` (tokens), then `base.css` (reset and typography), then `layout.css`, then `components/<component-name>.css`.
- Choose one naming scheme for the whole project: BEM (`block__element--modifier`) or utilities (atomic classes); name tokens `--<category>-<semantic>-<variant>`.

## Toolchain

| Stage | Command / configuration |
| ---- | ---- |
| lint | Stylelint with `stylelint-config-standard`, `stylelint --max-warnings 0` |
| format | Prettier; property order comes from the Stylelint `order` rule, not manual alignment |
| compatibility | `browserslist` plus PostCSS / autoprefixer, with prefixes driven by targets |

Required rules: unknown properties, duplicate selectors, shorthand overrides, `!important` count, and hard-coded colors and dimensions (token checks). CSS has no type checking stage, so the token contract is enforced by lint rules and review.

## Testing

- Cover key components and theme switching with Playwright visual snapshot regression; capture interaction states such as hover and focus-visible separately.

## Must

- Fix layer order at the entry point with `@layer reset, tokens, base, layout, components, utilities;` and assign every rule to its layer.
- Size with `rem`, viewport heights with `dvh` / `svh`, fluid text with `clamp()`; reference tokens only for colors and spacing.
- Build responsive styles mobile first with `min-width` breakpoints only, and keep breakpoint values in the token file.

## Should

- Lower reset specificity with `:where()`; prefer logical properties (`margin-inline`, `inset-block`) over directional ones; provide a fallback for `prefers-reduced-motion`.

## Prohibited

- `!important` (except for third-party overrides with a stated reason), ID selectors, descendant selectors deeper than three levels, fixed `px` font sizes, inline styles, and chained `@import` loading.
