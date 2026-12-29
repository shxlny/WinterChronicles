"""Export a local Pinecone MC import archive with pinned upstream downloads."""
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
from urllib.parse import quote
from zipfile import ZipFile, ZipInfo

from build import MODS, OUT, build
from mod import CACHE, fetch
from prepare import NAME, SHA, URL

DEST = OUT.with_name(OUT.stem + '-PineconeMC.mrpack')


def checked_file(name, url, sha):
    # Reuse a verified client cache if present. A clean checkout downloads
    # the same upstream files, keeping third-party binaries out of the pack.
    for directory in (CACHE / 'client/mods', CACHE / 'mods'):
        for folder in (directory, directory / '1.7.10'):
            path = folder / name
            if path.is_file():
                data = path.read_bytes()
                if hashlib.sha256(data).hexdigest() == sha:
                    return data
    return fetch(name, url, sha).read_bytes()


def file_entry(path, url, data, server=True):
    return {
        'path': path,
        'hashes': {
            'sha1': hashlib.sha1(data).hexdigest(),
            'sha512': hashlib.sha512(data).hexdigest(),
        },
        'env': {'client': 'required', 'server': 'required' if server else 'unsupported'},
        'downloads': [url],
        'fileSize': len(data),
    }


def curseforge_entry(mod):
    name = mod['jar']
    file = mod['file']
    url = f'https://edge.forgecdn.net/files/{file // 1000}/{file % 1000}/{quote(name)}'
    data = checked_file(name, url, mod['sha256'])
    if len(data) != mod['size']:
        raise ValueError(f'Unexpected file size: {name}')
    return file_entry('mods/' + name, url, data, server=not mod['clientOnly'])


def export():
    build()
    with ThreadPoolExecutor(max_workers=8) as pool:
        files = list(pool.map(curseforge_entry, (MODS[key] for key in sorted(MODS))))
    files.append(file_entry('mods/1.7.10/' + NAME, URL, checked_file(NAME, URL, SHA)))
    with ZipFile(OUT) as source, ZipFile(DEST, 'w') as archive:
        manifest = json.loads(source.read('manifest.json'))
        minecraft = manifest['minecraft']
        forge = next(loader['id'] for loader in minecraft['modLoaders'] if loader['primary'])
        index = {
            'formatVersion': 1,
            'game': 'minecraft',
            'versionId': manifest['version'],
            'name': manifest['name'],
            'summary': 'Зимняя сборка с квестами, Thaumcraft и IC2',
            'dependencies': {'minecraft': minecraft['version'], 'forge': forge.removeprefix('forge-')},
            'files': files,
        }
        archive.writestr(ZipInfo('modrinth.index.json'), json.dumps(index, ensure_ascii=False, indent=2).encode())
        for entry in source.namelist():
            if entry.startswith('overrides/'):
                archive.writestr(ZipInfo(entry), source.read(entry))
    with ZipFile(DEST) as archive:
        if archive.testzip() or json.loads(archive.read('modrinth.index.json')) != index:
            raise ValueError(f'Invalid pack: {DEST}')
    print(f'{DEST.name} · {len(files)} downloads · {hashlib.sha256(DEST.read_bytes()).hexdigest()}')


if __name__ == '__main__':
    export()
