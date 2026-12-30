"""Reproducible CurseForge export and optional local instance audit."""
import hashlib
import json
import sys
from pathlib import Path
from mod import compile_mod, TARGET
import quests
from zipfile import ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parents[1]
MODS = json.loads((ROOT / 'pack/mods.json').read_text('utf8'))
OUT = ROOT / 'dist/WinterChronicles-0.6.0-alpha.zip'


def manifest(mods):
    for key in ('project', 'file', 'jar'):
        if len({m[key] for m in mods.values()}) != len(mods):
            raise ValueError(key)
    if {'blood-magic', 'botania', 'the-twilight-forest', 'twilight-forest'} & mods.keys():
        raise ValueError('Excluded mod')
    for name in ('thaumcraft', 'industrial-craft', 'better-questing-standard-expansion'):
        if name not in mods:
            raise ValueError(name)
    files = []
    for name, mod in sorted(mods.items()):
        if set(mod['requires']) - mods.keys():
            raise ValueError(name)
        files.append(dict(projectID=mod['project'], fileID=mod['file'], required=True))
    return dict(name='WinterChronicles', author='WinterChronicles', version='0.6.0-alpha',
                manifestType='minecraftModpack', manifestVersion=1, overrides='overrides',
                minecraft=dict(version='1.7.10', modLoaders=[dict(id='forge-10.13.4.1614', primary=True)]),
                files=files)


def build():
    data = manifest(MODS)
    compile_mod()
    if json.loads(quests.OUT.read_text("utf8")) != quests.generate():
        raise ValueError("Run python tools/quests.py")
    OUT.parent.mkdir(exist_ok=True)
    with ZipFile(OUT, 'w') as archive:
        archive.writestr(ZipInfo('manifest.json'), json.dumps(data, indent=2))
        archive.writestr(ZipInfo('overrides/mods/' + TARGET.name), TARGET.read_bytes())
        for file in sorted((ROOT / 'pack/overrides').rglob('*')):
            if file.is_file():
                if file.suffix.lower() not in {'.txt', '.json', '.cfg', '.lang', '.mcmeta'}:
                    raise ValueError(file)
                archive.writestr(ZipInfo(file.relative_to(ROOT / 'pack').as_posix()), file.read_bytes())
    with ZipFile(OUT) as archive:
        if archive.testzip() or json.loads(archive.read('manifest.json')) != data:
            raise ValueError('ZIP')
    print(OUT.name, hashlib.sha256(OUT.read_bytes()).hexdigest())


def audit(folder):
    errors = []
    for mod in MODS.values():
        paths = [base / mod['jar'] for base in (folder, folder / '1.7.10')
                 if (base / mod['jar']).is_file()]
        if len(paths) != 1:
            errors.append(mod['jar'] + ' (missing or duplicate)')
            continue
        path = paths[0]
        if path.stat().st_size != mod['size'] or hashlib.sha256(path.read_bytes()).hexdigest() != mod['sha256']:
            errors.append(path.name)
        else:
            with ZipFile(path) as jar:
                if jar.testzip():
                    errors.append(path.name)
    if errors:
        raise SystemExit('Missing or damaged: ' + ', '.join(errors))
    print('SHA-256 and CRC OK:', len(MODS))


if __name__ == '__main__':
    if len(sys.argv) > 1:
        audit(Path(sys.argv[1]))
    else:
        build()
