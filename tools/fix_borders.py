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
        if casing != 'brass' and 'gearbox_border' in textures and casing_texture and textures['gearbox_border'] != casing_texture:
            textures['gearbox_border'] = casing_texture
            save(p, model)
            changed += 1
    # Encased cogwheels: the casing, or Create Fly's own brass border.
    for p in sorted((MODELS / 'encased_cogwheel' / casing).glob('*.json')):
        model = load(p)
        textures = model.get('textures', {})
        if textures.get('1') == ANDESITE_BORDER:
            textures['1'] = 'create:block/encased_brass_border_1' if casing == 'brass' else textures['0']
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
print('models changed:', changed)
