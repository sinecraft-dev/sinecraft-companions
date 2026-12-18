# rule

Knowledge base: [reference.md](../../../references/code/react/reference.md); template: [template.md](../../../templates/code/react/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

`.tsx` / `.jsx` components, custom Hooks, and frontend application code under `app/` or `src/features/`.

## Naming and layout

- Component files are PascalCase (`UserCard.tsx`) with one primary component per file; Hook files are `use-<noun>.ts` and export `use<Noun>`.
- Separate directories into `components` (presentational), `containers` (data fetching), `hooks`, and `lib`; `index` files only re-export.

## Toolchain

| Stage | Command / configuration |
| ---- | ---- |
| typecheck | `tsc --noEmit`, with the `react-jsx` runtime for JSX |
| lint | `eslint --max-warnings 0`, with the `react-hooks` and `react-refresh` plugins enabled |
| format | Prettier, which also decides JSX attribute wrapping |

Reuse the existing Vite / Next.js pipeline for builds instead of hand-maintaining bundler scripts; keep `StrictMode` enabled to surface side-effect problems.

## Testing

- Use React Testing Library with vitest (or jest), querying by accessible names such as `getByRole`; drive interactions with `userEvent`; test behavior, not internal state.

## Must

- Use function components only; call Hooks at the top level of a component or custom Hook, never inside conditions, loops, or callbacks.
- Keep `useEffect` / `useMemo` / `useCallback` dependency arrays complete instead of bypassing them with disable comments.
- Use a stable business id for list `key` values rather than an index; keep state minimal and never store derivable values.

## Should

- Presentational components take props only and never fetch; container components own data and error boundaries, and state is lifted to the nearest common parent; use `useMemo` / `useCallback` only for measured re-render or reference-stability needs.

## Prohibited

- Adding class components, mutating state objects directly, performing side effects during render, using `useEffect` for derivable computation, and using random `key` values that force remounts.
