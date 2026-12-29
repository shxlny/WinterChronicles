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

    def test_book(self):
        import json
        import quests
        book = quests.generate()
        self.assertEqual(book, json.loads(quests.OUT.read_text('utf8')))
        ids = {q['questID:3'] for q in book['questDatabase:9'].values()}
        placed = [n['id:3'] for line in book['questLines:9'].values()
                  for n in line['quests:9'].values()]
        self.assertCountEqual(ids, placed)
        self.assertNotIn('minecraft:air', json.dumps(book))
        for q in book['questDatabase:9'].values():
            task = q['tasks:9']['0:10']
            self.assertFalse(task.get('consume:1'))
            self.assertEqual('winterchronicles:gift', q['rewards:9']['0:10']['rewards:9']['0:10']['id:8'])

    def test_archive(self):
        from zipfile import ZipFile
        from io import BytesIO
        build()
        with ZipFile(OUT) as pack:
            jars = [name for name in pack.namelist() if name.endswith('.jar')]
            self.assertEqual(jars, ['overrides/mods/WinterChronicles-0.3.0.jar'])
            with ZipFile(BytesIO(pack.read(jars[0]))) as mod:
                self.assertIn('assets/winterchronicles/bq_themes.json', mod.namelist())
                self.assertNotIn('winterchronicles/WinterProbe.class', mod.namelist())
                self.assertEqual(mod.read('winterchronicles/WinterChronicles.class')[6:8], b'\x004')
