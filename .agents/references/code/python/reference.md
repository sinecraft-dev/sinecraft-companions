# reference

- Rule: [rule.md](../../../rules/code/python/rule.md)

## Authoritative sources

- PEP 8: code style; PEP 484 / 526: type and variable annotations
- PEP 621: `pyproject.toml` project metadata
- Python Packaging User Guide: src layout and build backends
- Official documentation for ruff, mypy, and uv

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Type annotations | Not enforced at runtime; checked statically by mypy / pyright |
| `Protocol` | Structural subtyping that replaces inheritance-based interfaces |
| `__all__` | Defines the export surface and the scope of `from pkg import *` |
| Editable install | `pip install -e .` makes the `src` layout importable |

- Put type-only imports under `if TYPE_CHECKING:` to avoid runtime circular imports.

## Common pitfalls

- Mutable default arguments (`def f(x=[])`) share one object across calls.
- When the package is not installed, `import` resolves to a same-named file in the current directory and masks the real package.
- Unpinned dependencies make local and CI resolution diverge.
- Using naive `datetime` for cross-timezone arithmetic.

## Ecosystem

- Quality: `ruff`, `mypy`, `pytest`, `coverage.py`
- Runtime: `pydantic`, `httpx`, `click`, `structlog`
- Engineering: `uv`, `pre-commit`, `nox`
