"""Unit tests for the greeting utility."""

import unittest

from greeting import greet


class GreetTests(unittest.TestCase):
    def test_greets_simple_name(self):
        self.assertEqual(greet("Ada"), "Hello, Ada! Great to see you.")

    def test_greets_full_name(self):
        self.assertEqual(
            greet("Ada Lovelace"), "Hello, Ada Lovelace! Great to see you."
        )

    def test_strips_surrounding_whitespace(self):
        self.assertEqual(greet("  Ada  "), "Hello, Ada! Great to see you.")

    def test_preserves_internal_whitespace(self):
        self.assertEqual(
            greet("Ada  Lovelace"), "Hello, Ada  Lovelace! Great to see you."
        )

    def test_empty_string_raises_value_error(self):
        with self.assertRaises(ValueError):
            greet("")

    def test_whitespace_only_raises_value_error(self):
        with self.assertRaises(ValueError):
            greet("   \t ")

    def test_non_string_name_raises_type_error(self):
        for bad in (None, 42, ["Ada"], {"name": "Ada"}):
            with self.subTest(name=bad):
                with self.assertRaises(TypeError):
                    greet(bad)


if __name__ == "__main__":
    unittest.main()
