# template

Rule: [rule.md](../../../rules/code/css/rule.md)

## Purpose

Add a component stylesheet: token references, BEM structure, responsive rules, and motion fallback. Place it at `styles/components/<component-name>.css`.

## Skeleton

```css
@layer components {
  .<block> { display: grid; gap: var(--space-2); padding: var(--space-3); color: var(--color-text); }
  .<block>__<element> { min-width: 0; font-size: clamp(var(--font-size-1), 1.5vw, var(--font-size-3)); }
  .<block>--<modifier> { border-inline-start: 2px solid var(--color-accent); }
  @media (min-width: 48rem) {
    .<block> { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  }
  @media (prefers-reduced-motion: reduce) {
    .<block> * { transition: none; }
  }
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<block>` | Component block name, kebab-case |
| `<element>` / `<modifier>` | BEM element and state modifier |
| `<component-name>` | Style file base name, identical to the block name |

## Filling guide

- Reference only variables already defined in `tokens.css`; when a token is missing, add it in the token layer instead of hard-coding a value in the component.
- Add breakpoints in ascending `min-width` order and keep mobile styles in the default branch.
