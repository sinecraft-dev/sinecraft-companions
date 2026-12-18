# reference

Rule: [rule.md](../../../rules/code/react/rule.md)

## Authoritative sources

- Official React documentation (react.dev): Rules of Hooks, the `useEffect` mental model, concurrent features
- Testing Library (testing-library.com): query priority and user-centric assertions
- Vite (vite.dev), Next.js (nextjs.org), MDN (developer.mozilla.org)
- eslint-plugin-react-hooks (npmjs.com/package/eslint-plugin-react-hooks)

## Key concepts

| Concept | Key points |
| ---- | ---- |
| Render is computation | A component function may run many times and must stay pure; side effects belong in effects or event handlers |
| Rules of Hooks | Top level and stable order; put conditional logic inside the Hook |
| Dependency arrays | List every value used in the computation; stale closures become visible through them |
| Minimal state | Derive instead of storing; duplicated state is the root of desynchronization |
| Reference equality | `memo` / `useMemo` / `useCallback` rely on stable references, otherwise they do nothing |
| key semantics | A changed key remounts the node; use an id rather than an index or a random value |

## Common pitfalls

- Syncing derived state inside `useEffect`, causing extra renders and loops
- Missing dependency array entries, so code reads a stale closure
- Using an index as the key, so input values shift after deleting a middle item
- Wrapping a trivial expression in `useMemo`, which adds overhead instead of saving it
- Fetching data or setting state during render
- Over-splitting context, so the whole tree re-renders

## Ecosystem

- Data and state: TanStack Query, Zustand, Redux Toolkit
- Testing: vitest, jest, React Testing Library, Playwright
- Quality: typescript-eslint, eslint-plugin-react-hooks, prettier
- Frameworks: Next.js, Remix, Vite with React Router
