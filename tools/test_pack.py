import unittest
from build import MODS, OUT, build, manifest


class Pack(unittest.TestCase):
    def test_repeat(self):
        build()
        first = OUT.read_bytes()
        build()
        self.assertEqual(first, OUT.read_bytes())

    def test_dependencies(self):
        for name in ['baubles', 'better-questing', 'industrial-craft']:
            mods = MODS.copy()
            del mods[name]
            with self.assertRaises(ValueError):
                manifest(mods)

    def test_duplicates(self):
        with self.assertRaises(ValueError):
            manifest(dict(MODS, duplicate=MODS['forestry']))
