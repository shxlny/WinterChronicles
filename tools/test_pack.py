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

    def test_nested_and_duplicate(self):
        import hashlib
        import tempfile
        from pathlib import Path
        from unittest.mock import patch
        from zipfile import ZipFile
        from build import audit
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            nested = root / '1.7.10'
            nested.mkdir()
            path = nested / 'example.jar'
            with ZipFile(path, 'w') as archive:
                archive.writestr('x', 'abc')
            data = path.read_bytes()
            mod = dict(jar=path.name, size=len(data), sha256=hashlib.sha256(data).hexdigest())
            with patch('build.MODS', {'example': mod}):
                audit(root)
                (root / path.name).write_bytes(data)
                with self.assertRaises(SystemExit):
                    audit(root)
                path.unlink()
                mod['sha256'] = '0' * 64
                with self.assertRaises(SystemExit):
                    audit(root)
