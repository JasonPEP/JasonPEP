"""A small, self-contained greeting utility.

Provides :func:`greet`, which returns a friendly greeting string
for a given name.
"""

from __future__ import annotations


def greet(name: str) -> str:
    """Return a friendly greeting for ``name``.

    Args:
        name: The name of the person to greet. Must be a non-empty
            string once surrounding whitespace is removed.

    Returns:
        A friendly greeting string, e.g. ``"Hello, Ada! Great to see you."``

    Raises:
        TypeError: If ``name`` is not a string.
        ValueError: If ``name`` is empty or contains only whitespace.
    """
    if not isinstance(name, str):
        raise TypeError(f"name must be a string, got {type(name).__name__}")
    cleaned = name.strip()
    if not cleaned:
        raise ValueError("name must be a non-empty string")
    return f"Hello, {cleaned}! Great to see you."
