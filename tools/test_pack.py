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
            self.assertEqual(jars, ['overrides/mods/WinterChronicles-0.5.1.jar'])
            with ZipFile(BytesIO(pack.read(jars[0]))) as mod:
                self.assertIn('assets/winterchronicles/bq_themes.json', mod.namelist())
                self.assertNotIn('winterchronicles/WinterProbe.class', mod.namelist())
                self.assertNotIn('winterchronicles/SnowCoverProbe.class', mod.namelist())
                self.assertNotIn('winterchronicles/FestiveContentProbe.class', mod.namelist())
                self.assertIn('winterchronicles/CalendarScreen.class', mod.namelist())
                for lang in ('ru_RU', 'en_US'):
                    locale = mod.read('assets/winterchronicles/lang/' + lang + '.lang').decode()
                    line = next(row for row in locale.splitlines() if row.startswith('wc.calendar.login='))
                    rendered = line % (7, 31)
                    self.assertIn('7', rendered)
                    self.assertIn('31', rendered)
                self.assertIn('assets/winterchronicles/textures/blocks/electric_garland_on.png', mod.namelist())
                self.assertEqual(mod.read('winterchronicles/WinterChronicles.class')[6:8], b'\x004')

    def test_mod_coverage(self):
        import json
        import quests
        coverage = json.loads((quests.ROOT / 'pack/coverage.json').read_text('utf8'))
        self.assertEqual(set(coverage), set(MODS) | {'winterchronicles'})
        ids = {q['questID:3'] for q in quests.generate()['questDatabase:9'].values()}
        for name, examples in coverage.items():
            if name in {'dummycore', 'codechickencore'}:
                self.assertEqual(examples, 'library')
            else:
                self.assertIsInstance(examples, list)
                self.assertTrue(examples and set(examples) <= ids, name)

    def test_research(self):
        import quests
        from io import BytesIO
        from zipfile import ZipFile
        build()
        with ZipFile(OUT) as pack:
            with ZipFile(BytesIO(pack.read('overrides/mods/WinterChronicles-0.5.1.jar'))) as mod:
                rows = mod.read('wc-research.properties').decode('ascii').splitlines()
        keys = dict(row.split('=') for row in rows)
        self.assertEqual(keys['wcR305'], 'NITOR')
        self.assertEqual(len(set(keys.values())), 18)
        scores = {q['tasks:9']['0:10']['scoreName:8']
                  for q in quests.generate()['questDatabase:9'].values()
                  if 'scoreName:8' in q['tasks:9']['0:10']}
        self.assertEqual(scores, set(keys))
        self.assertTrue(all(len(key) <= 16 for key in scores))
