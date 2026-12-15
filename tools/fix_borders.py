"""Gives each casing's gearboxes, encased cogwheels, chain drives and adjustable chain gearshifts a border of their own.

Create Fly's meshes have border strips (slot encased_border_1, gearbox_border on gearboxes) that stayed Create's grey
andesite ones, or another casing's face, on some of this mod's models. Run from the project folder; it edits the model
JSON under src/main/resources in place and can be run again. (tools/make_resources.py predates the textures that are
built at load time and must not be run any more.)
"""
import json, pathlib

MODELS = pathlib.Path('src/main/resources/assets/createcasing/models/block')
CASINGS = ['brass', 'copper', 'railway', 'shadow_steel', 'refined_radiance', 'creative', 'industrial_iron',
           'weathered_iron', 'zinc']
ANDESITE_BORDER = 'create:block/encased_border_1'


def load(p):
    return json.loads(p.read_text(encoding='utf-8'))


def save(p, model):
    p.write_text(json.dumps(model, indent=2) + '\n', encoding='utf-8', newline='\n')


changed = 0
for casing in CASINGS:
    # Gearboxes: the plain casing as border (Create Fly's brass border for brass, already so).
    casing_texture = None
    for p in sorted((MODELS / 'gearbox' / casing).glob('*.json')):
        model = load(p)
        textures = model.get('textures', {})
        casing_texture = casing_texture or textures.get('andesite_casing')
        pass
    # Encased cogwheels: the casing, or Create Fly's own brass border.
    for p in sorted((MODELS / 'encased_cogwheel' / casing).glob('*.json')):
        model = load(p)
        textures = model.get('textures', {})
        wanted = 'create:block/encased_brass_border_1' if casing == 'brass' else f'createcasing:block/encased_border/{casing}'
        if textures.get('1') != wanted:
            textures['1'] = wanted  # the border colours come from tools/belt_manifest.py
            save(p, model)
            changed += 1
    # Chain drives: the end and middle pieces get the border of the single piece.
    for part in ('encased_chain_drive', 'adjustable_chain_gearshift'):
        single = MODELS / part / casing / 'single.json'
        if not single.exists():
            continue
        border = load(single)['textures']['encased_border_1']
        for p in sorted((MODELS / part / casing).glob('*.json')):
            model = load(p)
            textures = model.get('textures', {})
            if textures.get('encased_border_1') == ANDESITE_BORDER:
                textures['encased_border_1'] = border
                save(p, model)
                changed += 1

# Gearboxes keep Create Fly's mesh (it carries the shaft ends and the recess they stand in), with this casing's own
# border strips. Gearshifts and clutches use the same two border slots.
def borders(casing):
    if casing == 'brass':
        return 'create:block/encased_brass_border_1', 'create:block/encased_brass_border_2'
    return f'createcasing:block/encased_border/{casing}', f'createcasing:block/encased_border_2/{casing}'


for casing in CASINGS:
    border1, border2 = borders(casing)
    face = 'create:block/brass_gearbox' if casing == 'brass' else f'createcasing:block/gearbox/{casing}'
    casing_texture = load(MODELS / 'gearbox' / casing / 'item.json')['textures']['andesite_casing']
    p = MODELS / 'gearbox' / casing / 'block.json'
    save(p, {'loader': 'neoforge:obj', 'flip_v': True, 'automatic_culling': False, 'emissive_ambient': False,
             'model': 'create:models/block/gearbox/block.obj', 'parent': 'block/block',
             'textures': {'andesite_casing': casing_texture, 'encased_border_1': border1, 'gearbox_1': face,
                          'gearbox_2': 'create:block/gearbox_2', 'gearbox_border': border1,
                          'particle': casing_texture}})
    changed += 1
    for name in ('item.json', 'item_vertical.json'):
        p = MODELS / 'gearbox' / casing / name
        model = load(p)
        model['textures'].update({'encased_border_1': border1, 'gearbox_border': border1})
        save(p, model)
        changed += 1
    for part in ('gearshift', 'clutch'):
        for p in sorted((MODELS / part / casing).glob('*.json')):
            model = load(p)
            textures = model.get('textures', {})
            if 'encased_border_1' in textures:
                textures['encased_border_1'] = border1
                textures['encased_border_2'] = border2
                save(p, model)
                changed += 1
print('models changed:', changed)
