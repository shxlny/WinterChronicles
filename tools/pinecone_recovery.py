"""Build a recovery kit with local components and a download manifest."""
import json
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo
from io import BytesIO

from mod import fetch
from pinecone import DEST

META = 'https://pineconemc.github.io/meta/v1'
COMPONENTS = (
    ('org.lwjgl', '2.9.4-nightly-20150209', 'cb54004cecb8b4c4583c1ca6d5591d3b8c24976a2b94810edef5cd79904ecd77'),
    ('net.minecraft', '1.7.10', 'c59b10548c83d72a396067c4dadc837233f5c3ac40e132fc896fed1245e49755'),
    ('net.minecraftforge', '10.13.4.1614', 'ab431a472e8195aeaf34c7a4e1243ba1da8c143f56599a0d7a2b03cbdd38f23b'),
)
SOURCE = Path(__file__).with_name('pinecone-recovery')
OUT = DEST.with_name(DEST.stem + '-Recovery-v3.zip')
LOG4J_FIX = DEST.with_name(DEST.stem + '-Log4j-Fix.zip')
LOG4J_LIBRARIES = {
    'org.apache.logging.log4j:log4j-api:2.0-beta9-fixed',
    'org.apache.logging.log4j:log4j-core:2.0-beta9-fixed',
}
MINECRAFT_PATCH = 'patches/net.minecraft.json'


def write(archive, name, data):
    entry = ZipInfo(name)
    entry.compress_type = ZIP_DEFLATED
    archive.writestr(entry, data)


def build_recovery():
    template = BytesIO()
    with ZipFile(DEST) as original, ZipFile(template, 'w') as profile:
        index = original.read('modrinth.index.json')
        components = []
        for uid, version, digest in COMPONENTS:
            data = fetch(f'pinecone-{uid}-{version}.json', f'{META}/{uid}/{version}.json', digest).read_bytes()
            patch = json.loads(data)
            if (patch['uid'], patch['version']) != (uid, version):
                raise ValueError(f'Incorrect component: {uid}')
            if uid == 'net.minecraft':
                for library in patch['libraries']:
                    if library['name'] in LOG4J_LIBRARIES:
                        artifact = library['downloads']['artifact']
                        artifact['url'] = artifact['url'].replace(
                            'https://elyprismlauncher.github.io/files/maven/',
                            'https://files.prismlauncher.org/maven/',
                        )
                data = json.dumps(patch, indent=2).encode('utf-8')
                with ZipFile(LOG4J_FIX, 'w') as fix:
                    write(fix, MINECRAFT_PATCH, data)
            components.append({'uid': uid, 'version': version, 'important': uid == 'net.minecraft'})
            write(profile, f'patches/{uid}.json', data)
        write(profile, 'mmc-pack.json', json.dumps({'formatVersion': 1, 'components': components}, indent=2))
        write(profile, 'instance.cfg', 'InstanceType=OneSix\nname=WinterChronicles 0.5.1\n'
              'OverrideMemory=true\nMinMemAlloc=512\nMaxMemAlloc=4096\n')
        for name in original.namelist():
            if name.startswith('overrides/'):
                write(profile, '.minecraft/' + name.removeprefix('overrides/'), original.read(name))
    with ZipFile(OUT, 'w') as kit:
        write(kit, 'profile-template.zip', template.getvalue())
        write(kit, 'downloads.json', index)
        cmd = (SOURCE / 'Prepare-WinterChronicles.cmd').read_bytes().replace(b'\r\n', b'\n')
        write(kit, 'Prepare-WinterChronicles.cmd', cmd.replace(b'\n', b'\r\n'))
        write(kit, 'prepare.ps1', (SOURCE / 'prepare.ps1').read_bytes())
    print(OUT)
    print(LOG4J_FIX)


if __name__ == '__main__':
    build_recovery()
