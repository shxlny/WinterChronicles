"""Compare BQ's actual save with the authored tasks and rewards."""
import json
from pathlib import Path
import sys
from quests import generate


def compare(want, got, path=''):
    if isinstance(want, dict):
        for key, value in want.items():
            if key not in got:
                raise ValueError(f'{path}/{key} missing')
            compare(value, got[key], path + '/' + str(key))
    elif want != got:
        raise ValueError(f'{path}: {want!r} != {got!r}')


def verify(world):
    saved = json.loads((world / 'betterquesting/QuestDatabase.json').read_text('utf8'))
    for table, field in [('questDatabase:9', 'questID:3'), ('questLines:9', 'lineID:3')]:
        found = {row[field]: row for row in saved[table].values()}
        source = generate()[table]
        if len(found) != len(source):
            raise ValueError(table)
        for row in source.values():
            if field == 'lineID:3':
                for record in [row, found[row[field]]]:
                    record['quests:9'] = {v['id:3']: v for v in record['quests:9'].values()}
            compare(row, found[row[field]], str(row[field]))
        print(table, len(found), 'OK')


if __name__ == '__main__':
    verify(Path(sys.argv[1]))
