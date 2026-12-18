# template

## Purpose

Use when adding `src/<package>/<module>.py`; create `tests/test_<module>.py` alongside it.

- Rule: [rule.md](../../../rules/code/python/rule.md)

## Skeleton

```python
"""<One-line responsibility of the module>."""
from __future__ import annotations

import logging

logger = logging.getLogger(__name__)
__all__ = ["<public_function_name>"]


def <public_function_name>(<param_name>: <param_type>) -> <return_type>:
    """<Describe the behavior>; raises `<exception_type>` on failure."""
    if not <precondition>:
        raise <exception_type>("<failure_reason>")
    return <result>
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<One-line responsibility of the module>` | First sentence of the module docstring, starting with a verb |
| `<public_function_name>` | Lowercase with underscores; also listed in `__all__` |

## Filling guide

- Write the test before the implementation; leave no `Any` in type annotations.
- Prefix private helpers with `_` and keep them out of `__all__`.
