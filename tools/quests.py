"""Generate Better Questing 3.0.328 NBT JSON from the Russian notebook."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'pack/overrides/config/betterquesting/DefaultQuests.json'


def entries(values):
    return {f'{i}:10': value for i, value in enumerate(values)}


def stack(spec):
    name, _, number = spec.replace('BuildCraft/', 'BuildCraft|').partition('*')
    item, _, meta = name.partition('@')
    return {'id:8': item if ':' in item else 'minecraft:' + item,
            'Count:3': int(number or 1), 'Damage:2': int(meta or 0), 'OreDict:8': ''}


def props(name, desc, icon):
    return {'betterquesting:10': {'name:8': name, 'desc:8': desc, 'icon:10': stack(icon)}}


def generate():
    lines, quests = [], []
    ids = set()
    for row in (ROOT / 'pack/quests.txt').read_text('utf8').splitlines():
        if not row.strip():
            continue
        if row.startswith('#'):
            title, desc, icon = row[1:].split('|')
            nodes = {}
            lines.append({'lineID:3': len(lines), 'order:3': len(lines),
                          'properties:10': props(title, desc, icon), 'quests:9': nodes})
            continue
        key, parent, target, name, desc = row.split('|')
        qid = int(key)
        req = [int(x) for x in parent.split()]
        if qid in ids or not set(req) <= ids:
            raise ValueError(row)
        ids.add(qid)
        idx = len(nodes)
        nodes[f'{idx}:10'] = {'id:3': qid, 'x:3': 16 + idx % 4 * 54,
                              'y:3': 16 + idx // 4 * 54, 'sizeX:3': 24, 'sizeY:3': 24}
        task = {'index:3': 0, 'ignoreNBT:1': 1}
        if target.startswith('?'):
            item = target[1:]
            task = {'index:3': 0, 'taskID:8': 'bq_standard:checkbox'}
            desc += '\n\nОтметь выполнение вручную.'
        elif target.startswith('~'):
            item = 'Thaumcraft:ItemThaumonomicon'
            task = {'index:3': 0, 'taskID:8': 'bq_standard:scoreboard',
                    'scoreName:8': f'wcR{qid}', 'scoreDisp:8': name, 'type:8': 'dummy',
                    'operation:8': 'EQUAL', 'target:3': 1, 'unitConversion:5': 1.0,
                    'unitSuffix:8': ''}
        elif target.startswith('!'):
            mob, count = target[1:].split('*')
            task.update({'taskID:8': 'bq_standard:hunt', 'target:8': mob,
                         'required:3': int(count), 'subtypes:1': 1})
            item = 'iron_sword'
        else:
            kind = 'crafting' if target.startswith('+') else 'retrieval'
            items = target.lstrip('+').split()
            item = items[0].split('*')[0]
            task.update({'allowCraft:1': 1, 'allowSmelt:1': 1} if kind == 'crafting' else
                        {'consume:1': 0, 'groupDetect:1': 1})
            task.update({'taskID:8': 'bq_standard:' + kind,
                         'requiredItems:9': entries(map(stack, items))})
        reward = {'index:3': 0, 'rewardID:8': 'bq_standard:item',
                  'rewards:9': entries([stack('winterchronicles:gift')])}
        quests.append({'questID:3': qid, 'properties:10': props(name, desc, item),
                       'preRequisites:11': req, 'tasks:9': entries([task]), 'rewards:9': entries([reward])})
    return {'build:8': '3.0.328', 'format:8': '2.0.0', 'questDatabase:9': entries(quests),
            'questLines:9': entries(lines), 'questSettings:10': {'betterquesting:10': {
                'pack_name:8': 'WinterChronicles', 'pack_version:3': 3, 'party_enable:1': 1,
                'editMode:1': 0, 'hardcore:1': 0}}}


if __name__ == '__main__':
    OUT.parent.mkdir(exist_ok=True, parents=True)
    OUT.write_bytes(json.dumps(generate(), ensure_ascii=False, indent=2).encode())


def research_map():
    rows = (ROOT / 'pack/quests.txt').read_text('utf8').splitlines()
    return {f'wcR{key}': target[1:] for key, _, target, *_ in
            (row.split('|') for row in rows if row and not row.startswith('#'))
            if target.startswith('~')}
