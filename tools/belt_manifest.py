"""Adds recolour entries to the load-time manifest for the belt casing tiles and the casing borders.

Create Fly cuts a belt casing into fifteen tiles named block/belt/<casing>_casing_<n>, and its meshes use strips of
border (block/encased_border_1). For each casing this mod adds, this builds the same textures by recolouring Create
Fly's own brass tiles and andesite border: every colour is replaced by the colour the casing's own texture has at the
places where the source casing texture has that colour, which is how Create's brass border comes out of its andesite
one. Nothing of Create's art is stored; the manifest holds colour pairs only.

Usage (project folder): python -I tools/belt_manifest.py <create-fly.jar>
Tiles 6, 7, 8, 10 and 11 are plain panels cut straight out of the original sheets and are left as they are.
"""
import collections, io, json, pathlib, sys, zipfile
from PIL import Image

ROOT = pathlib.Path('src/main/resources/assets/createcasing')
MANIFEST = ROOT / 'recolour' / 'blocks.json'
JAR = zipfile.ZipFile(sys.argv[1])
CASINGS = {'copper': 'copper_casing', 'railway': 'railway_casing', 'shadow_steel': 'shadow_steel_casing',
           'refined_radiance': 'refined_radiance_casing', 'creative': 'creative_casing',
           'industrial_iron': 'industrial_iron_block', 'weathered_iron': 'weathered_iron_block', 'zinc': None}
TILES = [1, 2, 3, 4, 5, 9, 12, 13, 14, 15]


def fly(name):
    return Image.open(io.BytesIO(JAR.read(f'assets/create/textures/block/{name}.png'))).convert('RGBA')


def argb(p):
    return 'ff%02x%02x%02x' % p[:3]


def distance(a, b):
    return sum((x - y) ** 2 for x, y in zip(a[:3], b[:3])) ** 0.5


def role_map(base, source, target):
    """Colour of base -> colour of target, through the places where source has the base colour (or its nearest)."""
    where = collections.defaultdict(list)
    for y in range(source.height):
        for x in range(source.width):
            p = source.getpixel((x, y))
            if p[3]:
                where[p].append((x, y))
    known = {}
    for p, cells in where.items():
        known[p] = collections.Counter(target.getpixel(c) for c in cells).most_common(1)[0][0]
    result = {}
    for y in range(base.height):
        for x in range(base.width):
            p = base.getpixel((x, y))
            if p[3] == 0 or p in result:
                continue
            if p in known:
                result[p] = known[p]
                continue
            nearest = min(known, key=lambda k: distance(k, p))
            if distance(nearest, p) < 70:  # a shade the small casing texture lacks
                result[p] = known[nearest]
    return {k: v for k, v in result.items() if k != v}


def entry(identifier, base, mapping):
    return {'id': identifier, 'base': base, 'map': sorted([argb(k), argb(v)] for k, v in mapping.items())}


manifest = json.loads(MANIFEST.read_text(encoding='utf-8'))
ours = lambda e: e['id'].startswith(('createcasing:block/encased_border/', 'createcasing:block/encased_border_2/')) or any(
    e['id'] == f'createcasing:block/belt/{c}_casing_{n}' for c in CASINGS for n in TILES)
manifest['entries'] = [e for e in manifest['entries'] if not ours(e)]
anda, brass = fly('andesite_casing'), fly('brass_casing')
for casing, create_name in CASINGS.items():
    if create_name:
        target = fly(create_name)
    else:
        target = Image.open(ROOT / 'textures/block/casing/zinc.png').convert('RGBA')
    manifest['entries'].append(entry(f'createcasing:block/encased_border/{casing}', 'create:block/encased_border_1',
                                     role_map(fly('encased_border_1'), anda, target)))
    manifest['entries'].append(entry(f'createcasing:block/encased_border_2/{casing}', 'create:block/encased_border_2',
                                     role_map(fly('encased_border_2'), anda, target)))
    for n in TILES:
        manifest['entries'].append(entry(f'createcasing:block/belt/{casing}_casing_{n}',
                                         f'create:block/belt/brass_casing_{n}',
                                         role_map(fly(f'belt/brass_casing_{n}'), brass, target)))
        stale = ROOT / f'textures/block/belt/{casing}_casing_{n}.png'
        if stale.exists():
            stale.unlink()
MANIFEST.write_text(json.dumps(manifest, separators=(',', ':')), encoding='utf-8', newline='\n')
# Check of the method: Create Fly's own brass second border against the andesite one recoloured with brass.
check = role_map(fly('encased_border_2'), anda, brass)
rebuilt = {argb(check.get(fly('encased_border_2').getpixel((x, y)), fly('encased_border_2').getpixel((x, y)))) for x in range(16) for y in range(16)}
print('brass border 2, rebuilt vs real:', sorted(rebuilt), sorted({argb(fly('encased_brass_border_2').getpixel((x, y))) for x in range(16) for y in range(16)}))
print('entries', len(manifest['entries']))
