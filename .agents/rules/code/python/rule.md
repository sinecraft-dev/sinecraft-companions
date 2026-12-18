# rule

Knowledge base: [reference.md](../../../references/code/python/reference.md); template: [template.md](../../../templates/code/python/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Service, CLI, and publishable library code on Python 3.11+.

- Knowledge base: [reference.md](../../../references/code/python/reference.md)
- Template: [template.md](../../../templates/code/python/template.md)

## Naming and layout

- Use the `src` layout: `src/<package>/`, `tests/`, and `pyproject.toml` sit side by side.
- Modules and packages are lowercase with underscores; classes use `PascalCase`; constants use `UPPER_SNAKE`; internal symbols take a leading `_`.
- `__init__.py` declares the public API with `__all__`; never re-export an entire subtree implicitly.

## Toolchain

- Create environments with `uv venv` + `uv sync`, or `python -m venv .venv`; never pollute the global interpreter.
- Declare dependencies in `pyproject.toml` (PEP 621) and commit the `uv.lock` lock file with the repository.
- Run `ruff format`, `ruff check`, and `mypy --strict` in CI.

## Testing

- Use `pytest`; name files `tests/test_<module>.py` and functions `test_<behavior>_when_<condition>`.
- Keep fixtures in `conftest.py`; replace external dependencies with fixtures so tests never reach the real network.

## Must

- Give every public function, method, and class attribute a complete type annotation; leave no implicit `Any`.
- Update `pyproject.toml` and the lock file together with any new dependency, and justify it in the commit message.

## Should

- Model data boundaries with `dataclass` or `pydantic` instead of threading bare `dict` through several layers.
- Use `pathlib.Path` for paths and timezone-aware `datetime` for time.

## Prohibited

- `from x import *`, bare `except:`, and `print` as logging in production code.
- Committing `.venv/` or `__pycache__/`, and editing `site-packages` by hand.
