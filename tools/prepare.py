"""Install the pinned CodeChicken dependency in a CurseForge instance."""
import hashlib
from pathlib import Path
import sys
from urllib.request import urlopen
from build import audit

VERSION = '1.7.10-1.1.3.141'
NAME = f'CodeChickenLib-{VERSION}-universal.jar'
URL = f'https://chickenbones.net/maven/codechicken/CodeChickenLib/{VERSION}/{NAME}'
SHA = '49131e1960b8a968bdaf7806e595a73a9e96f7db1c128aaeb7b25a6a13c2788c'


def prepare(folder):
    audit(folder)
    target = folder / '1.7.10' / NAME
    for base in (folder, target.parent):
        for other in base.glob('CodeChickenLib*.jar'):
            if other != target:
                raise SystemExit(f'Conflicting file: {other}')
    if target.exists():
        data = target.read_bytes()
    else:
        with urlopen(URL, timeout=30) as response:
            data = response.read(2000000)
    if hashlib.sha256(data).hexdigest() != SHA:
        raise SystemExit('Wrong CodeChickenLib SHA-256')
    if not target.exists():
        target.parent.mkdir(exist_ok=True)
        with target.open('xb') as stream:
            stream.write(data)
    print('OK:', target)


if __name__ == '__main__':
    if len(sys.argv) != 2:
        raise SystemExit('Usage: python tools/prepare.py PATH_TO_MODS')
    prepare(Path(sys.argv[1]))
