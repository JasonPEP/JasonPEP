"""Unit tests for the temperature conversion utilities."""

import unittest

from temperature import celsius_to_fahrenheit


class CelsiusToFahrenheitTests(unittest.TestCase):
    """Tests for :func:`celsius_to_fahrenheit`."""

    def test_freezing_point(self):
        """0 °C is the freezing point of water -> 32 °F."""
        self.assertAlmostEqual(celsius_to_fahrenheit(0), 32.0)

    def test_boiling_point(self):
        """100 °C is the boiling point of water -> 212 °F."""
        self.assertAlmostEqual(celsius_to_fahrenheit(100), 212.0)

    def test_equal_point(self):
        """Celsius and Fahrenheit intersect at -40 degrees."""
        self.assertAlmostEqual(celsius_to_fahrenheit(-40), -40.0)

    def test_non_numeric_input_raises_type_error(self):
        """Non-numeric input must raise TypeError."""
        with self.assertRaises(TypeError):
            celsius_to_fahrenheit("not a number")


if __name__ == "__main__":
    unittest.main()
