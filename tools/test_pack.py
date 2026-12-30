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
            self.assertTrue(q['rewards:9']['0:10']['rewards:9'])
        quests_by_id = {q['questID:3']: q for q in book['questDatabase:9'].values()}
        self.assertEqual('OR', quests_by_id[577]['properties:10']['betterquesting:10']['questLogic:8'])
        self.assertEqual([575, 576], quests_by_id[577]['preRequisites:11'])
        self.assertEqual('wcF_feast', quests_by_id[580]['tasks:9']['0:10']['scoreName:8'])
        self.assertEqual(2, len(quests_by_id[554]['tasks:9']))

    def test_routes(self):
        import quests
        book = quests.generate()
        parents = {q['questID:3']: q['preRequisites:11'] for q in book['questDatabase:9'].values()}
        for page in book['questLines:9'].values():
            nodes = {n['id:3']: (n['x:3'] + n['sizeX:3'] / 2, n['y:3'] + n['sizeY:3'] / 2)
                     for n in page['quests:9'].values()}
            for key, (x, y) in nodes.items():
                for src in parents[key]:
                    if src not in nodes:
                        continue
                    dx, dy = nodes[src][0] - x, nodes[src][1] - y
                    for other, (u, v) in nodes.items():
                        if other in (key, src):
                            continue
                        t = ((u - x) * dx + (v - y) * dy) / (dx * dx + dy * dy)
                        if 0 < t < 1:
                            self.assertGreaterEqual(max(abs(x + t*dx - u), abs(y + t*dy - v)), 14,
                                                    (src, key, other))

    def test_font(self):
        import quests
        rows = (quests.ROOT / 'mod/resources/wc-cyrillic.txt').read_text('utf8').splitlines()
        alphabet = 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ'
        self.assertCountEqual([row[0] for row in rows], alphabet + alphabet.lower())
        for row in rows:
            letter, width, *pixels = row.split()
            self.assertEqual(len(pixels), 8, letter)
            self.assertTrue(0 < max(int(bits, 16) for bits in pixels) < 2 ** int(width))

    def test_archive(self):
        from zipfile import ZipFile
        from io import BytesIO
        build()
        with ZipFile(OUT) as pack:
            jars = [name for name in pack.namelist() if name.endswith('.jar')]
            self.assertEqual(jars, ['overrides/mods/WinterChronicles-0.6.0.jar'])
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
            with ZipFile(BytesIO(pack.read('overrides/mods/WinterChronicles-0.6.0.jar'))) as mod:
                rows = mod.read('wc-research.properties').decode('ascii').splitlines()
        keys = dict(row.split('=') for row in rows)
        self.assertEqual(keys['wcR305'], 'NITOR')
        self.assertEqual(len(set(keys.values())), 18)
        scores = {q['tasks:9']['0:10']['scoreName:8']
                  for q in quests.generate()['questDatabase:9'].values()
                  if 'scoreName:8' in q['tasks:9']['0:10']}
        self.assertEqual({k for k in scores if k.startswith('wcR')}, set(keys))
        self.assertEqual(scores - set(keys), {'wcF_' + name for name in
            ('camp', 'post', 'lamp', 'street', 'shop', 'arch', 'tea', 'feast')})
        self.assertTrue(all(len(key) <= 16 for key in scores))
