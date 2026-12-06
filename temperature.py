"""Temperature conversion utilities.

Provides a helper to convert temperatures from degrees Celsius to
degrees Fahrenheit, along with clear validation of the input.
"""


def celsius_to_fahrenheit(c):
    """Convert a temperature in degrees Celsius to degrees Fahrenheit.

    Args:
        c: The temperature in degrees Celsius. Must be a real number
           (``int`` or ``float``). Booleans are not treated as numbers.

    Returns:
        The temperature in degrees Fahrenheit, computed as ``c * 9 / 5 + 32``.

    Raises:
        TypeError: If ``c`` is not a numeric value.
    """
    if isinstance(c, bool) or not isinstance(c, (int, float)):
        raise TypeError(
            "celsius_to_fahrenheit() expects a number, "
            f"got {type(c).__name__!s}"
        )
    return c * 9 / 5 + 32
