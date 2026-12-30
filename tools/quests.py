"""Generate Better Questing 3.0.328 NBT JSON from the Russian notebook."""
import json
from graphlib import TopologicalSorter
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


def task_for(target, qid, index, name):
    task = {'index:3': index}
    if target.startswith('?'):
        task['taskID:8'] = 'bq_standard:checkbox'
        return target[1:], task
    if target.startswith(('~', '^')):
        if target.startswith('^'):
            key, item = target[1:].split()
            score = 'wcF_' + key
        else:
            item = 'Thaumcraft:ItemThaumonomicon'
            score = f'wcR{qid}'
        task.update({'taskID:8': 'bq_standard:scoreboard', 'scoreName:8': score,
                     'scoreDisp:8': name, 'type:8': 'dummy', 'operation:8': 'EQUAL',
                     'target:3': 1, 'unitConversion:5': 1.0, 'unitSuffix:8': ''})
        return item, task
    if target.startswith('%'):
        spec, icon = target[1:].split()
        kind, count = spec.split('*')
        if kind == 'XP':
            task.update({'taskID:8': 'bq_standard:xp', 'amount:3': int(count),
                         'isLevels:1': 1, 'consume:1': 0})
        elif kind.startswith('break:'):
            block = {'blockID:8': 'minecraft:' + kind[6:], 'amount:3': int(count), 'meta:3': 0}
            task.update({'taskID:8': 'bq_standard:block_break', 'blocks:9': entries([block])})
        else:
            task.update({'taskID:8': 'bq_standard:meeting', 'amount:3': int(count), 'range:3': 6,
                         'target:8': kind, 'ignoreNBT:1': 1, 'subtypes:1': 1})
        return icon, task
    task['ignoreNBT:1'] = 1
    if target.startswith('!'):
        mob, count = target[1:].split('*')
        task.update({'taskID:8': 'bq_standard:hunt', 'target:8': mob,
                     'required:3': int(count), 'subtypes:1': 1})
        return 'iron_sword', task
    crafting = target.startswith('+')
    items = target.lstrip('+').split()
    task.update({'allowCraft:1': 1, 'allowSmelt:1': 1} if crafting else
                {'consume:1': 0, 'groupDetect:1': 1})
    task['taskID:8'] = 'bq_standard:crafting' if crafting else 'bq_standard:retrieval'
    task['requiredItems:9'] = entries(map(stack, items))
    return items[0].split('*')[0].split('@32767')[0], task


def generate():
    lines, quests = [], {}
    positions = {}
    for page, grid in enumerate((ROOT / 'pack/routes.txt').read_text().strip().split('\n\n')):
        for y, row in enumerate(grid.splitlines()):
            for x, key in enumerate(row.split()):
                if key == '.':
                    continue
                if int(key) in positions:
                    raise ValueError('Duplicate marker ' + key)
                positions[int(key)] = (page, x, y)
    for row in (ROOT / 'pack/quests.txt').read_text('utf8').splitlines():
        if not row.strip():
            continue
        if row.startswith('#'):
            title, desc, icon = row[1:].split('|')
            nodes = {}
            lines.append({'lineID:3': len(lines), 'order:3': len(lines),
                          'properties:10': props(title, desc, icon), 'quests:9': nodes})
            continue
        key, parent, target, name, desc, *bonus = row.split('|')
        qid = int(key)
        page, x, y = positions[qid]
        if page != len(lines) - 1 or qid in quests or len(bonus) > 1:
            raise ValueError(row)
        req = [int(n) for n in parent.replace('/', ' ').split()]
        choice = '/' in parent
        checks = [task_for(spec, qid, i, name) for i, spec in enumerate(target.split('&'))]
        if target.startswith('?'):
            desc += '\n\nОтметь выполнение вручную.'
        elif target.startswith('^'):
            desc += '\n\nАвтопроверка раз в 3 с. До каждого блока — не больше трёх по каждой оси.'
        elif target.startswith('~'):
            desc += '\n\nЗачёт за исследование в Таумономиконе.'
        elif target.startswith('+'):
            desc += '\n\nИзготовь после открытия задания.'
        elif target.startswith('%'):
            if not target.startswith(('%XP', '%break:')):
                desc += '\n\nДержись в пределах шести блоков от цели.'
        elif not target.startswith('!'):
            desc += '\n\nПроверка в инвентаре. Предметы остаются у тебя.'
        if choice:
            desc += '\n\nДостаточно одной из входящих веток.'
        milestone = target.startswith('^') or qid in (1, 33, 309, 356, 547, 588)
        size = 32 if milestone else 24
        nodes[f'{len(nodes)}:10'] = {'id:3': qid, 'x:3': 28 + x * 48 - size // 2,
                                    'y:3': 28 + y * 44 - size // 2, 'sizeX:3': size, 'sizeY:3': size}
        properties = props(name, desc, checks[0][0])
        properties['betterquesting:10'].update({'isMain:1': int(milestone),
                                             'questLogic:8': 'OR' if choice else 'AND'})
        rewards = (bonus[0] if bonus else 'winterchronicles:gift').split()
        reward = {'index:3': 0, 'rewardID:8': 'bq_standard:item',
                  'rewards:9': entries(map(stack, rewards))}
        quests[qid] = {'questID:3': qid, 'properties:10': properties,
                       'preRequisites:11': req, 'tasks:9': entries(t for _, t in checks),
                       'rewards:9': entries([reward])}

    if positions.keys() != quests.keys():
        raise ValueError('Unused markers')
    order = TopologicalSorter({k: q['preRequisites:11'] for k, q in quests.items()})
    for key in order.static_order():
        quest = quests[key]
        details = quest['properties:10']['betterquesting:10']
        sources = []
        for parent in quest['preRequisites:11']:
            page = positions[parent][0]
            if page != positions[key][0]:
                chapter = lines[page]['properties:10']['betterquesting:10']['name:8']
                label = quests[parent]['properties:10']['betterquesting:10']['name:8']
                sources.append(f'«{label}» ({chapter})')
        if sources:
            details['desc:8'] += '\n\nИз других глав — ' + ', '.join(sources) + '.'
    # Present the fair next to the starting chapter while keeping published line IDs.
    fair = positions[580][0]
    for order_index, line in enumerate([lines[0], lines[fair], *lines[1:fair], *lines[fair + 1:]]):
        line['order:3'] = order_index
    return {'build:8': '3.0.328', 'format:8': '2.0.0', 'questDatabase:9': entries(quests.values()),
            'questLines:9': entries(lines), 'questSettings:10': {'betterquesting:10': {
                'pack_name:8': 'WinterChronicles', 'pack_version:3': 5, 'party_enable:1': 1,
                'editMode:1': 0, 'hardcore:1': 0}}}


if __name__ == '__main__':
    OUT.parent.mkdir(exist_ok=True, parents=True)
    OUT.write_bytes(json.dumps(generate(), ensure_ascii=False, indent=2).encode())


def research_map():
    rows = (ROOT / 'pack/quests.txt').read_text('utf8').splitlines()
    return {f'wcR{key}': target[1:] for key, _, target, *_ in
            (row.split('|') for row in rows if row and not row.startswith('#'))
            if target.startswith('~')}
