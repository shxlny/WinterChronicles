"""Compile against SRG names using public Forge mappings and local build cache."""
import hashlib
import json
import lzma
import os
from pathlib import Path
import shutil
import subprocess
from urllib.parse import quote
from urllib.request import Request, urlopen
from zipfile import ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parents[1]
CACHE = ROOT / 'run'
TARGET = ROOT / 'dist/WinterChronicles-0.5.1.jar'
FORGE = '1.7.10-10.13.4.1614-1.7.10'


def fetch(name, url, sha):
    path = CACHE / name
    if not path.exists():
        with urlopen(Request(url, headers={"User-Agent": "WinterChronicles-Build/0.5.1"}), timeout=90) as response:
            data = response.read()
        if hashlib.sha256(data).hexdigest() != sha:
            raise ValueError(url)
        path.write_bytes(data)
    if hashlib.sha256(path.read_bytes()).hexdigest() != sha:
        raise ValueError(name)
    return path


def compile_mod():
    CACHE.mkdir(exist_ok=True)
    TARGET.parent.mkdir(exist_ok=True)
    home = Path(os.environ.get('WC_JDK', CACHE / 'jdk'))
    java, javac = [str(home / 'bin' / exe) for exe in ('java', 'javac')]
    if b'1.8.' not in subprocess.check_output([javac, '-version'], stderr=subprocess.STDOUT):
        raise RuntimeError('Set WC_JDK to JDK 8')
    forge = fetch('forge.jar', f'https://maven.minecraftforge.net/net/minecraftforge/forge/{FORGE}/forge-{FORGE}-universal.jar',
                  '00d1ca02192c7efb87da95552ebf247021f1e1d642f86d0a03076314def11529')
    server = fetch('minecraft_server.1.7.10.jar', 'https://launcher.mojang.com/v1/objects/952438ac4e01b4d115c5fc38f891710c4941df29/server.jar',
                   'c70870f00c4024d829e154f7e5f4e885b02dd87991726a3308d81f513972f3fc')
    client = fetch('minecraft_client.1.7.10.jar', 'https://launcher.mojang.com/v1/objects/e80d9b3bf5085002218d4be59e668bac718abbc6/client.jar',
                   'a4fc2284657544e0f4bcc964f927c2fda3e3a205178ed1d5d58883aaf9780cce')
    ss = fetch('ss.jar', 'https://repo.maven.apache.org/maven2/net/md-5/SpecialSource/1.11.4/SpecialSource-1.11.4-shaded.jar',
               'e2cab24b1c12400ad73b15972bb21e4273a0dc7081c8b3c136ddfdd824c78518')
    mappings = CACHE / 'm.srg'
    with ZipFile(forge) as jar:
        mappings.write_bytes(lzma.decompress(jar.read('deobfuscation_data-1.7.10.lzma')))
    cp = []
    for source in (forge, client, server):
        output = CACHE / ('srg-' + source.name)
        if not output.exists():
            subprocess.run([java, '-jar', ss, '-i', source, '-o', output, '-m', mappings], check=True)
        cp.append(str(output))
    mods = json.loads((ROOT / 'pack/mods.json').read_text('utf8'))
    for dependency in ('industrial-craft', 'thaumcraft'):
        artifact = mods[dependency]
        file = artifact['file']
        name = artifact['jar']
        url = f'https://edge.forgecdn.net/files/{file // 1000}/{file % 1000}/{quote(name)}'
        installed = CACHE / 'mods' / name
        if installed.exists() and hashlib.sha256(installed.read_bytes()).hexdigest() == artifact['sha256']:
            cp.append(str(installed))
        else:
            cp.append(str(fetch(name, url, artifact['sha256'])))
    from tempfile import TemporaryDirectory
    with TemporaryDirectory() as temp:
        classes = Path(temp)
        subprocess.run([javac, '-encoding', 'UTF-8', '-cp', os.pathsep.join(cp), '-d', classes,
                        *sorted((ROOT / 'mod/src').glob('*.java'))], check=True)
        shutil.copytree(ROOT / 'mod/resources', classes, dirs_exist_ok=True)
        from quests import research_map
        (classes / 'wc-research.properties').write_bytes(
            ''.join(f'{obj}={key}\n' for obj, key in research_map().items()).encode('ascii'))
        with ZipFile(TARGET, 'w') as archive:
            for path in sorted(classes.rglob('*')):
                if path.is_file():
                    archive.writestr(ZipInfo(path.relative_to(classes).as_posix()), path.read_bytes())


if __name__ == '__main__':
    compile_mod()
