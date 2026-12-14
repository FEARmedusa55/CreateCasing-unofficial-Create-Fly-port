"""Build src/main/resources from the original NeoForge resources kept in reference/.

Usage: python -I tools/make_resources.py <create-fly.jar> <fabric-convention-tags.jar>
Only blocks and items this port registers are emitted. Needs Pillow. Re-run after changing the lists below,
which mirror CCBlocks and CCItems.
"""
import io, json, pathlib, shutil, sys, zipfile
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
GEN = ROOT / 'reference' / 'generated' / 'resources'
MAIN = ROOT / 'reference' / 'resources'
OUT = ROOT / 'src' / 'main' / 'resources'
MOD = 'createcasing'
JAR = zipfile.ZipFile(sys.argv[1])

# ---- what is registered ----

CASINGS = ['andesite', 'brass', 'copper', 'railway', 'shadow_steel', 'refined_radiance', 'creative',
           'industrial_iron', 'weathered_iron', 'zinc']
WOODS = ['oak', 'birch', 'acacia', 'jungle', 'dark_oak', 'mangrove', 'cherry', 'bamboo', 'crimson', 'warped']
SHAFTS = ['brass', 'copper', 'zinc', 'mldeg', 'glass', 'spruce'] + WOODS
COGS = ['andesite', 'brass', 'copper', 'zinc'] + WOODS
CUSTOM_CASINGS = ['creative', 'zinc']

blocks = ['creative_cogwheel'] + [f'{c}_casing' for c in CUSTOM_CASINGS]
blocks += [f'{m}_shaft' for m in SHAFTS]
blocks += [f'{m}_{size}' for m in COGS for size in ('cogwheel', 'large_cogwheel')]
items = list(blocks)
for c in CASINGS:
    if c not in ('andesite', 'brass'):
        blocks += [f'{c}_encased_{part}' for part in ('shaft', 'cogwheel', 'large_cogwheel')]
    blocks += [f'{c}_encased_{m}_shaft' for m in SHAFTS]
    blocks += [f'{c}_encased_{m}_{size}' for m in COGS for size in ('cogwheel', 'large_cogwheel')]
items += ['andesite_sheet', 'zinc_sheet', 'shadow_steel_sheet', 'refined_radiance_sheet', 'industrial_iron_sheet',
          'weathered_iron_sheet', 'chorium_sheet', 'chorium_ingot', 'processing_chorium']

for c in CASINGS:
    if c != 'andesite':
        blocks += [f'{c}_{part}' for part in ('gearbox', 'clutch', 'gearshift', 'encased_chain_drive',
                                              'adjustable_chain_gearshift', 'chain_conveyor')]
        items += [f'{c}_{part}' for part in ('gearbox', 'clutch', 'gearshift', 'encased_chain_drive',
                                             'adjustable_chain_gearshift', 'chain_conveyor')]
        items += [f'vertical_{c}_gearbox']
    if c != 'copper':
        blocks += [f'{c}_encased_fluid_pipe']

for c in CASINGS:
    if c != 'andesite':
        actors = [f'{c}_{part}' for part in (
            'depot', 'press', 'mixer', 'deployer', 'encased_fan', 'mechanical_harvester', 'mechanical_saw',
            'mechanical_drill', 'mechanical_plough', 'mechanical_roller', 'portable_storage_interface')]
        blocks += actors
        items += actors

FLUIDS = ['andesite', 'brass', 'zinc']
for m in FLUIDS:
    parts = [f'{m}_{part}' for part in (
        'fluid_pipe', 'mechanical_pump', 'smart_fluid_pipe', 'fluid_valve', 'valve_handle', 'fluid_tank',
        'hose_pulley', 'item_drain', 'portable_fluid_interface', 'steam_engine', 'steam_whistle', 'spout')]
    items += parts
    blocks += parts + [f'{m}_glass_fluid_pipe'] + [f'{c}_encased_{m}_fluid_pipe' for c in CASINGS]

for c in CASINGS:
    for part in ('configurable_gearbox', 'automatic_clutch'):
        blocks.append(f'{c}_{part}')
        items.append(f'{c}_{part}')

IDS = {f'{MOD}:{n}' for n in blocks + items} | {f'{MOD}:recaser'}


def load(p):
    return json.loads(pathlib.Path(p).read_text(encoding='utf-8'))


def save(p, data):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8', newline='\n')


def source(rel):
    """The original file, hand-written resources first."""
    for root in (MAIN, GEN):
        if (root / rel).exists():
            return root / rel
    return None


# The upgraded Ponder scenes survive a re-run.
PONDER = {p.name: p.read_bytes() for p in (OUT / 'assets' / MOD / 'ponder').glob('*.nbt')}

if OUT.exists():
    for d in ('assets', 'data'):
        shutil.rmtree(OUT / d, ignore_errors=True)

# ---- textures and lang ----

A = OUT / 'assets' / MOD
shutil.copytree(MAIN / 'assets' / MOD / 'textures', A / 'textures')
shutil.copytree(MAIN / 'assets' / MOD / 'lang', A / 'lang')


def split(sheet_path, per_side, tiles):
    """Create Fly loads one file per connected-texture tile; the original ships one sheet."""
    with Image.open(sheet_path) as opened:
        sheet = opened.convert('RGBA')
    size = sheet.width // per_side
    out = sheet_path.with_suffix('')
    out.mkdir(exist_ok=True)
    for index, cell in enumerate(tiles, start=1):
        x, y = cell % per_side * size, cell // per_side * size
        sheet.crop((x, y, x + size, y + size)).save(out / f'{index}.png')


OMNI = [1, 2, 3, 8, 9, 10, 11, 12, 13, 16, 17, 18, 19, 20, 21, 24, 25, 26, 27, 28, 29, 30, 32,
        33, 34, 35, 36, 37, 38, 40, 41, 42, 43, 44, 45, 46, 48, 49, 50, 51, 52, 53, 54, 56, 57, 58]
shutil.copytree(ROOT / 'reference/rebaked/textures', A / 'textures', dirs_exist_ok=True)
split(A / 'textures/block/casing/zinc_connected.png', 8, OMNI)
for p in (A / 'textures/block/encased_cogwheel').glob('*_connected.png'):
    split(p, 2, [1, 2, 3])
    p.unlink()

# Fluid tank sheets are 4x4: a rectangle type uses fifteen of the cells, the one without single blocks nine.
for m in FLUIDS:
    split(A / f'textures/block/fluid_tank/{m}_connected.png', 4, [*range(12), 13, 14, 15])
    for folder in ('fluid_tank_top', 'fluid_tank_inner'):
        split(A / f'textures/block/{folder}/{m}_connected.png', 4, [1, 2, 3, 5, 6, 7, 9, 10, 11])

# Create Fly cuts its belt casing into fifteen tiles that the original's one sheet does not line up with. Each tile
# is put together from 8x8 pieces of this mod's sheet: for each quarter of Create's brass tile, the piece that is
# laid out most like it. Only this mod's pixels end up in the result; Create's tile gives the layout and cut-outs.
BELT_CASINGS = ['copper', 'railway', 'shadow_steel', 'refined_radiance', 'creative', 'industrial_iron',
                'weathered_iron', 'zinc']


def brightness(image):
    return [(r * 3 + g * 6 + b) / 10 for r, g, b, a in image.get_flattened_data()]


def unlikeness(a, b, used):
    pairs = [(x, y) for x, y, u in zip(a, b, used) if u]
    mx, my = (sum(p[i] for p in pairs) / len(pairs) for i in (0, 1))
    sx, sy = ((sum((p[i] - m) ** 2 for p in pairs) / len(pairs)) ** 0.5 for i, m in ((0, mx), (1, my)))
    return sum(((x - mx) / (sx + 12) - (y - my) / (sy + 12)) ** 2 for x, y in pairs) / len(pairs) + abs(mx - my) / 200


brass = [Image.open(io.BytesIO(JAR.read(f'assets/create/textures/block/belt/brass_casing_{i}.png'))).convert('RGBA')
         for i in range(1, 16)]
for casing in BELT_CASINGS:
    with Image.open(A / f'textures/block/belt_casing/{casing}.png') as opened:
        sheet = opened.convert('RGBA')
    pieces = []
    for x in range(sheet.width - 7):
        for y in range(sheet.height - 7):
            piece = sheet.crop((x, y, x + 8, y + 8))
            if all(p[3] > 127 for p in piece.get_flattened_data()):
                pieces.append((piece, brightness(piece)))
    (A / 'textures/block/belt').mkdir(exist_ok=True)
    for index, tile in enumerate(brass, start=1):
        out = Image.new('RGBA', tile.size)
        for corner in ((x, y) for x in range(0, tile.width, 8) for y in range(0, tile.height, 8)):
            quarter = tile.crop((*corner, corner[0] + 8, corner[1] + 8))
            used = [p[3] > 127 for p in quarter.get_flattened_data()]
            if not any(used):
                continue
            wanted = brightness(quarter)
            piece = min(pieces, key=lambda c: unlikeness(wanted, c[1], used))[0].copy()
            piece.putalpha(quarter.getchannel('A'))
            out.paste(piece, corner)
        out.save(A / f'textures/block/belt/{casing}_casing_{index}.png')

# ---- models ----

# Create Fly's cogwheels and casings are meshes with numbered texture slots; the original used box models with
# named slots. Each entry: original parent -> (Create Fly model, {original slot: [Create Fly slots]}).
MESHES = {
}
for suffix in ('', '_top', '_bottom', '_top_bottom'):
    MESHES[f'create:block/encased_cogwheel/block{suffix}'] = (f'encased_cogwheel/block{suffix}', {
        'casing': ['0'], 'side': ['2'], '1': ['3'], '4': ['5']})
    MESHES[f'create:block/encased_large_cogwheel/block{suffix}'] = (f'encased_large_cogwheel/block{suffix}', {
        'casing': ['casing'], 'side': ['side_1', 'side_2'], '1': ['stripped_spruce_log_top'], '4': ['gearbox']})
MESHES['create:block/encased_shaft/block'] = ('encased_shaft/block', {'casing': ['3'], 'opening': ['2']})
for axis in ('x', 'z'):
    MESHES[f'create:block/belt_cover/andesite_belt_cover_{axis}'] = (f'belt_cover/andesite_belt_cover_{axis}', {
        '1': ['cover'], '0': ['encased_border_1']})
MESHES['create:block/chain_conveyor/block'] = ('chain_conveyor/block', {'0': ['conveyor_casing']})


def fly_model(path):
    return json.loads(JAR.read(f'assets/create/models/block/{path}.json'))


def remesh(model):
    """The same model expressed against Create Fly's mesh for its parent."""
    path, slots = MESHES[model['parent']]
    base = fly_model(path)
    out = {k: v for k, v in base.items() if k != 'textures'}
    textures = dict(base.get('textures', {}))
    for key, value in model.get('textures', {}).items():
        for new in slots.get(key, [key]):
            textures[new] = value
            if new in ('side_1', 'side_2') and '_connected' in value:  # one tile of the sheet the original used
                textures[new] = value + '/3'
    out['textures'] = textures
    return out


for root in (GEN, MAIN):
    base = root / 'assets' / MOD / 'models'
    for p in base.rglob('*.json'):
        model = load(p)
        if model.get('parent') == 'create:block/chain_conveyor/wheel':  # part of the shaft model in Create Fly
            continue
        if model.get('parent') in MESHES:
            model = remesh(model)
        if p.parent.name == 'creative_cogwheel' or p.name == 'creative_cogwheel.json':
            textures = model.get('textures', {})
            if textures:
                textures.setdefault('particle', next(v for v in textures.values() if not v.startswith('#')))
        save(A / 'models' / p.relative_to(base), model)
# Mesh models with textures re-cut by rebake.py replace the box models.
shutil.copytree(ROOT / 'reference/rebaked/models', A / 'models', dirs_exist_ok=True)

# Some re-cut textures put a casing in the shaft's slots, which paints the shaft ends in item models black.
for p in (A / 'models').rglob('*.json'):
    model = load(p)
    textures = model.get('textures', {})
    wrong = [k for k in ('axis', 'axis_top') if k in textures and textures[k] != f'create:block/{k}']
    for k in wrong:
        textures[k] = f'create:block/{k}'
    if wrong:
        save(p, model)

# Create Fly draws a valve handle wholly in its renderer, so the block itself is only break particles; a static model
# as the original has would sit inside the turning one.
for m in FLUIDS:
    save(A / 'models' / 'block' / f'{m}_valve_handle_particle.json',
         {'textures': {'particle': f'{MOD}:block/valve_handle/{m}'}})

# ---- blockstates, items ----

missing = []
for name in blocks:
    rel = pathlib.Path('assets') / MOD / 'blockstates' / f'{name}.json'
    p = source(rel)
    if p is None:
        missing.append(str(rel))
        continue
    state = load(p)
    if name.endswith('_valve_handle'):
        state = {'variants': {'': {'model': f'{MOD}:block/{name}_particle'}}}
    save(OUT / rel, state)
items.append('recaser')
# The recaser is its body, its roll and the wrench's cog; the original also spins the last two.
save(A / 'models' / 'item' / 'recaser' / 'gear.json', {
    'parent': 'create:item/wrench/gear', 'display': load(A / 'models' / 'item' / 'recaser' / 'item.json')['display']})
save(A / 'items' / 'recaser.json', {'model': {'type': 'minecraft:composite', 'models': [
    {'type': 'minecraft:model', 'model': f'{MOD}:item/recaser/{part}'} for part in ('item', 'roll', 'gear')]}})
for name in [i for i in items if i != 'recaser']:
    if not (A / 'models' / 'item' / f'{name}.json').exists():
        missing.append(f'item model {name}')
        continue
    save(A / 'items' / f'{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{MOD}:item/{name}'}})
for name in blocks:
    rel = pathlib.Path('data') / MOD / 'loot_table' / 'blocks' / f'{name}.json'
    p = source(rel)
    if p is None:
        missing.append(str(rel))
        continue
    table = load(p)
    for pool in table.get('pools', []):
        pool.pop('bonus_rolls', None)
        conditions = pool.pop('conditions', None)
        if conditions:
            conditions = [{'type': c.pop('condition'), **c} for c in conditions]
            pool['condition'] = conditions[0] if len(conditions) == 1 else \
                {'type': 'minecraft:all_of', 'terms': conditions}
    save(OUT / rel, table)

# ---- tags ----

known_tags = set()
for n in [n for jar in sys.argv[1:] for n in zipfile.ZipFile(jar).namelist()]:
    if n.startswith('data/') and '/tags/item/' in n and n.endswith('.json'):
        namespace, path = n[len('data/'):].split('/tags/item/')
        known_tags.add(f'{namespace}:{path[:-5]}')

tags = {}
for root in (GEN, MAIN):
    for p in (root / 'data').glob('*/tags/**/*.json'):
        rel = p.relative_to(root)
        tags.setdefault(rel, []).extend(load(p)['values'])
# Some items the original tags do not exist in Create Fly (shadow steel, refined radiance).
create_items = {f'create:{n[len("assets/create/items/"):-5]}' for n in JAR.namelist()
                if n.startswith('assets/create/items/') and n.endswith('.json')}


def tag_name(rel):
    return f'{rel.parts[1]}:{"/".join(rel.parts[4:])[:-5]}'


def present(ref, kind):
    if ref.startswith('#'):
        return kind != 'item' or ref[1:] in known_tags or ref.startswith('#minecraft:')
    if ref.startswith(MOD + ':'):
        return ref in IDS
    if ref.startswith('create:'):
        return ref in create_items
    return True


pending = dict(tags)
while pending:  # a tag that refers to another of ours has to wait for it
    progressed = False
    for rel, values in list(pending.items()):
        kind = rel.parts[3]
        ours = {tag_name(r) for r in pending if r.parts[3] == kind and r != rel}
        refs = [v['id'] if isinstance(v, dict) else v for v in values]
        if any(x.startswith('#') and x[1:] in ours for x in refs):
            continue
        kept = []
        for v, ref in zip(values, refs):
            if present(ref, kind) and v not in kept:
                kept.append(v)
        if kept:
            save(OUT / rel, {'values': kept})
            if kind == 'item':
                known_tags.add(tag_name(rel))
        del pending[rel]
        progressed = True
    if not progressed:
        sys.exit(f'tags refer to each other: {list(pending)}')

# ---- recipes ----


def ingredient(i):
    if isinstance(i, list):
        return [ingredient(x) for x in i]
    if isinstance(i, dict):
        if 'item' in i:
            return i['item']
        if 'tag' in i:
            return '#' + i['tag']
    return i


def recipe(r, step=False):
    t = r['type']
    if t == 'create:cutting':
        r.setdefault('processing_time', 100)
    if 'key' in r:
        r['key'] = {k: ingredient(v) for k, v in r['key'].items()}
    elif t == 'minecraft:crafting_shapeless':
        r['ingredients'] = [ingredient(i) for i in r['ingredients']]
    elif t == 'create:filling' and step:
        fluid = r['ingredients'][1]  # millibuckets to droplets
        return {'type': t, 'ingredient': '$ingredient',
                'fluid_ingredient': {'type': 'fluid_stack', 'amount': fluid['amount'] * 81, 'fluid': fluid['fluid']},
                'result': '$result'}
    elif t in ('create:pressing', 'create:cutting'):
        if 'ingredients' in r:
            r['ingredient'] = ingredient(r.pop('ingredients')[0])
        if step:
            r['ingredient'], r['results'] = '$ingredient', ['$result']
    elif t in ('create:deploying', 'create:item_application'):
        if 'ingredients' in r:
            target, held = r.pop('ingredients')
            r['target'], r['ingredient'] = ingredient(target), ingredient(held)
        if step:
            r['target'], r['results'] = '$ingredient', ['$result']
    elif t == 'create:sequenced_assembly':
        r['ingredient'] = ingredient(r['ingredient'])
        r['sequence'] = [recipe(s, step=True) for s in r['sequence']]
        if 'results' in r:
            first, *junk = r.pop('results')
            r['result'] = first
            if junk:
                r['junks'] = junk
    return r


def references(node):
    if isinstance(node, dict):
        for v in node.values():
            yield from references(v)
    elif isinstance(node, list):
        for v in node:
            yield from references(v)
    elif isinstance(node, str):
        yield node


def results(r):
    out = r.get('result', r.get('results', []))
    out = out if isinstance(out, list) else [out]
    return [o['id'] if isinstance(o, dict) else o for o in out]


emitted, skipped_tags = set(), set()
for root in (MAIN, GEN):
    base = root / 'data' / MOD / 'recipe'
    for p in base.rglob('*.json'):
        rel = p.relative_to(base)
        r = load(p)
        if rel in emitted or not any(x in IDS for x in results(r)):
            continue
        r = recipe(r)
        refs = set(references(r))
        bad = {x for x in refs if x.startswith(MOD + ':') and x not in IDS and x != r['type']}
        unknown = {x[1:] for x in refs if x.startswith('#') and x[1:] not in known_tags
                   and not x.startswith('#minecraft:')}
        if bad or unknown:
            skipped_tags |= unknown
            continue
        emitted.add(rel)
        save(OUT / 'data' / MOD / 'recipe' / rel, r)

for root in (MAIN, GEN):
    base = root / 'data' / MOD / 'advancement' / 'recipes'
    for p in base.rglob('*.json'):
        d = load(p)
        rewards = d.get('rewards', {}).get('recipes', [])
        if not rewards or not all((OUT / 'data' / MOD / 'recipe' / (x.split(':')[1] + '.json')).exists() for x in rewards):
            continue
        tagged = {x[1:] if x.startswith('#') else x for x in references(d['criteria']) if x.startswith('#')}
        if tagged - known_tags:
            continue
        for c in d.get('criteria', {}).values():
            conditions = c.get('conditions', {})
            if c.get('trigger') == 'minecraft:recipe_unlocked' and 'recipe' in conditions:
                conditions['recipes'] = conditions.pop('recipe')
            for item in conditions.get('items', []):
                if isinstance(item.get('items'), dict):
                    item['items'] = ingredient(item['items'])
        save(OUT / 'data' / MOD / 'advancement' / 'recipes' / p.relative_to(base), d)

# Ponder scenes for the blocks Create has no version of. Run porting/UpgradeStructures.java on them afterwards.
(A / 'ponder').mkdir(exist_ok=True)
for scene in ('creative_cogwheel', 'configurable_gearbox', 'auto_clutch'):
    name = f'{scene}.nbt'
    (A / 'ponder' / name).write_bytes(PONDER.get(name) or (MAIN / 'assets' / MOD / 'ponder' / name).read_bytes())
shutil.copy(MAIN / 'logo.png', OUT / 'logo.png')
print('blocks', len(blocks), 'items', len(items), 'recipes', len(emitted))
print('tags not found, recipes skipped:', sorted(skipped_tags))
print('missing:', missing[:20], len(missing))
