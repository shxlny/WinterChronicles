"""Create the in-place Windows upgrade for the published 0.5.1 instance."""
from zipfile import ZipFile
from mod import TARGET
from pinecone_recovery import SOURCE, write
from quests import OUT

DEST = TARGET.with_name(TARGET.stem + '-Pinecone-Update.zip')


def build_update():
    with ZipFile(DEST, 'w') as kit:
        write(kit, TARGET.name, TARGET.read_bytes())
        write(kit, OUT.name, OUT.read_bytes())
        write(kit, 'update.ps1', (SOURCE / 'update.ps1').read_bytes())
        for mode in ('Install', 'Window', 'Borderless'):
            command = f"""@echo off
setlocal
set "WC_KIT=%~dp0"
powershell.exe -NoProfile -Command "try {{ & ([ScriptBlock]::Create([IO.File]::ReadAllText((Join-Path $env:WC_KIT 'update.ps1')))) -Folder $env:WC_KIT -Mode '{mode}' }} catch {{ [Console]::Error.WriteLine($_.Exception.Message); exit 1 }}"
pause
"""
            write(kit, mode + '.cmd', command.replace('\n', '\r\n').encode('ascii'))
    print(DEST)


if __name__ == '__main__':
    build_update()
