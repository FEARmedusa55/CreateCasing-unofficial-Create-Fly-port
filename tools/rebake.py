"""Fit the original mod's textures to Create Fly's mesh models.

Usage: python -I tools/rebake.py <create-fly.jar> <original NeoForge create jar>

The original textures are laid out for Create 6's box models. Create Fly draws cogwheels, gearboxes, clutches,
gearshifts and chain drives from meshes with differently cut textures. For every texel of a mesh texture, this
finds the point on the mesh it paints, finds the same point on the box model and takes the colour there.

Only this mod's own textures end up in the output (reference/rebaked); the two jars are read for geometry and to
check the method. The output is committed, so building does not need this. Needs Pillow.
"""
import hashlib, io, json, math, pathlib, shutil, sys, zipfile
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
FLY = zipfile.ZipFile(sys.argv[1])
ORIGINAL = zipfile.ZipFile(sys.argv[2])
REFERENCE = [ROOT / 'reference/resources/assets/createcasing', ROOT / 'reference/generated/resources/assets/createcasing']
OUT = ROOT / 'reference/rebaked'

# original box model -> Create Fly mesh model(s)
PAIRS = {
    'cogwheel': ['cogwheel/block'],
    'cogwheel_shaftless': ['cogwheel/shaftless'],
    'large_cogwheel': ['large_cogwheel/block'],
    'large_cogwheel_shaftless': ['large_cogwheel/shaftless'],
}
for folder, names in {'gearbox': ['block', 'item', 'item_vertical'],
                      'clutch': ['block', 'block_powered', 'item'],
                      'gearshift': ['block', 'block_powered', 'item'],
                      'encased_chain_drive': ['single', 'item', 'end_horizontal', 'end_vertical', 'middle_horizontal',
                                              'middle_vertical']}.items():
    for name in names:
        PAIRS[f'{folder}/{name}'] = [f'{folder}/{name}']


def load(jar, path):
    return json.loads(jar.read(f'assets/create/models/{path}.json'))


def chain(jar, path):
    """(textures, first model with geometry) following create: parents."""
    textures, geometry, base = {}, None, {}
    while path:
        model = load(jar, f'block/{path}')
        for key, value in model.get('textures', {}).items():
            textures.setdefault(key, value)
        if geometry is None and ('elements' in model or 'loader' in model):
            geometry = model
        for key, value in model.items():
            base.setdefault(key, value)
        parent = model.get('parent', '')
        path = parent.split('block/', 1)[1] if parent.startswith('create:') else None
    return textures, geometry, base


def resolve(textures, value):
    while isinstance(value, str) and value.startswith('#'):
        value = textures.get(value[1:])
    return value


# ---- geometry ----

def sub(a, b):
    return tuple(x - y for x, y in zip(a, b))


def normal(points):
    a, b = sub(points[1], points[0]), sub(points[2], points[0])
    n = (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
    length = math.sqrt(sum(x * x for x in n)) or 1
    return tuple(x / length for x in n)


def rotate(point, axis, degrees, origin):
    i, j = {'x': (1, 2), 'y': (2, 0), 'z': (0, 1)}[axis]
    c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    p = list(sub(point, origin))
    p[i], p[j] = c * p[i] - s * p[j], s * p[i] + c * p[j]
    return tuple(x + o for x, o in zip(p, origin))


def mesh(path, flip_v):
    """(texture key, [corners in pixels], [texture coordinates 0..1], normal) for each face of a mesh model."""
    folder = 'assets/create/' + path.rsplit('/', 1)[0]
    lines = FLY.read('assets/create/' + path).decode().splitlines()
    keys, name = {}, None
    for line in lines:
        if line.startswith('mtllib '):
            for entry in FLY.read(f'{folder}/{line.split()[1]}').decode().splitlines():
                parts = entry.split()
                if parts[:1] == ['newmtl']:
                    name = parts[1]
                elif parts[:1] == ['map_Kd']:
                    keys[name] = parts[1].lstrip('#')
    v, vt, material = [], [], None
    for line in lines:
        parts = line.split()
        if not parts:
            continue
        if parts[0] == 'v':
            v.append(tuple(float(x) * 16 for x in parts[1:4]))
        elif parts[0] == 'vt':
            y = float(parts[2])
            vt.append((float(parts[1]), 1 - y if flip_v else y))
        elif parts[0] == 'usemtl':
            material = keys[parts[1]]
        elif parts[0] == 'f':
            corners = [p.split('/') for p in parts[1:]]
            points = [v[int(c[0]) - 1] for c in corners]
            yield material, points, [vt[int(c[1]) - 1] for c in corners], normal(points)


# face -> (normal axis, sign, u axis, u direction, v axis, v direction)
FACES = {'down': (1, -1, 0, 1, 2, -1), 'up': (1, 1, 0, 1, 2, 1), 'north': (2, -1, 0, -1, 1, -1),
         'south': (2, 1, 0, 1, 1, -1), 'west': (0, -1, 2, 1, 1, -1), 'east': (0, 1, 2, -1, 1, -1)}


def sheet_coordinate(boxes, point, direction):
    """The (texture slot, u, v) layers the box model shows at a surface point facing that way, top first."""
    found = []
    for box in boxes:
        turn = box.get('rotation')
        p, n = point, direction
        if turn and turn.get('angle'):
            p = rotate(point, turn['axis'], -turn['angle'], turn['origin'])
            n = rotate(direction, turn['axis'], -turn['angle'], (0, 0, 0))
        for side, face in box['faces'].items():
            axis, sign, u_axis, u_dir, v_axis, v_dir = FACES[side]
            if abs(n[axis]) < 0.9:
                continue
            low, high = ([min(box['from'][k], box['to'][k]) for k in range(3)],
                         [max(box['from'][k], box['to'][k]) for k in range(3)])
            if not all(low[k] - 0.05 <= p[k] <= high[k] + 0.05 for k in (u_axis, v_axis)):
                continue
            distance = abs(p[axis] - (high[axis] if sign > 0 else low[axis]))
            score = (n[axis] * sign < 0, distance)  # prefer a face looking the same way, then the nearest
            if distance > 2.05:
                continue

            def fraction(k, d):
                f = (p[k] - low[k]) / (high[k] - low[k] or 1)
                return min(max(f if d > 0 else 1 - f, 0.001), 0.999)

            fu, fv = fraction(u_axis, u_dir), fraction(v_axis, v_dir)
            for _ in range(face.get('rotation', 0) // 90):
                fu, fv = fv, 1 - fu
            u0, v0, u1, v1 = face.get('uv', (0, 0, 16, 16))
            found.append((score, (face['texture'].lstrip('#'), u0 + fu * (u1 - u0), v0 + fv * (v1 - v0))))
    found.sort(key=lambda entry: entry[0])
    return tuple(layer for score, layer in found if score[0] == found[0][0][0])


def barycentric(p, a, b, c):
    d = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
    if abs(d) < 1e-9:
        return None
    w0 = ((b[1] - c[1]) * (p[0] - c[0]) + (c[0] - b[0]) * (p[1] - c[1])) / d
    w1 = ((c[1] - a[1]) * (p[0] - c[0]) + (a[0] - c[0]) * (p[1] - c[1])) / d
    w = (w0, w1, 1 - w0 - w1)
    return w if min(w) >= -1e-6 else None


def jar_image(jar, ref):
    ns, path = ref.split(':') if ':' in ref else ('minecraft', ref)
    name = f'assets/{ns}/textures/{path}.png'
    return Image.open(io.BytesIO(jar.read(name))).convert('RGBA') if name in jar.namelist() else None


MAPPINGS = {}


def mapping(original, fly_model):
    """For a mesh: texture key -> (size, {texel: layers})."""
    if (original, fly_model) not in MAPPINGS:
        _, geometry, _ = chain(ORIGINAL, original)
        textures, fly_geometry, fly_base = chain(FLY, fly_model)
        boxes = geometry['elements']
        out = {}
        for key, points, uvs, facing in mesh(fly_geometry['model'].split(':')[1], fly_base.get('flip_v', False)):
            default = resolve(textures, textures.get(key))
            image = default and jar_image(FLY, default)
            size = image.width if image else 16
            texels = out.setdefault(key, (size, {}))[1]
            for i in range(1, len(points) - 1):
                corners = (points[0], points[i], points[i + 1])
                coords = tuple((u * size, v * size) for u, v in (uvs[0], uvs[i], uvs[i + 1]))
                for x in range(size):
                    for y in range(size):
                        if (x, y) in texels:
                            continue
                        w = barycentric((x + 0.5, y + 0.5), *coords)
                        if w is None:
                            continue
                        point = tuple(sum(w[k] * corners[k][a] for k in range(3)) for a in range(3))
                        place = sheet_coordinate(boxes, point, facing)
                        if place:
                            texels[x, y] = place
        MAPPINGS[original, fly_model] = out
    return MAPPINGS[original, fly_model]


def sample(image, u, v):
    return image.getpixel((min(int(u / 16 * image.width), image.width - 1),
                           min(int(v / 16 * image.height), image.height - 1)))


def shade(layers, sources):
    for slot, u, v in layers:
        if sources.get(slot) is not None:
            colour = sample(sources[slot], u, v)
            if colour[3]:
                return slot, colour
    return None, (0, 0, 0, 0)


def bake(size, texels, sources):
    out = Image.new('RGBA', (size, size))
    for xy, layers in texels.items():
        out.putpixel(xy, shade(layers, sources)[1])
    return out


def check(original, fly_model):
    """Rebuild Create Fly's own textures from the original's and report how close that comes."""
    o_textures, _, _ = chain(ORIGINAL, original)
    f_textures, _, _ = chain(FLY, fly_model)
    sources = {}
    for key, value in o_textures.items():
        value = resolve(o_textures, value)
        sources[key] = value and (jar_image(ORIGINAL, value) or jar_image(FLY, value))
    report = []
    for key, (size, texels) in sorted(mapping(original, fly_model).items()):
        expected = jar_image(FLY, resolve(f_textures, f_textures[key]))
        if not expected or not texels:
            continue
        got = bake(size, texels, sources)
        same = sum(expected.getpixel(p) == got.getpixel(p) for p in texels)
        report.append(f'{key} {same / len(texels):.0%}')
    print(f'{original}: {", ".join(report)}')


# ---- this mod's models ----

def ours(path):
    for root in REFERENCE:
        p = root / f'models/{path}.json'
        if p.exists():
            return json.loads(p.read_text(encoding='utf-8'))


def texture_file(ref):
    path = ref.split(':')[1]
    for root in REFERENCE:
        p = root / f'textures/{path}.png'
        if p.exists():
            return Image.open(p).convert('RGBA')


def flatten(model):
    """Follow our own parents; returns (create parent, textures)."""
    textures = dict(model.get('textures', {}))
    parent = model.get('parent', '')
    while parent.startswith('createcasing:'):
        model = ours(parent.split(':')[1])
        for key, value in model.get('textures', {}).items():
            textures.setdefault(key, value)
        parent = model.get('parent', '')
    return parent, textures


def save_texture(image):
    name = hashlib.sha1(image.tobytes()).hexdigest()[:12]
    image.save(OUT / f'textures/block/rebaked/{name}.png')
    return f'createcasing:block/rebaked/{name}'


FLY_TEXTURES = [n for n in FLY.namelist() if n.startswith('assets/create/textures/block/') and n.endswith('.png')]
IMAGES = {}
STAND_INS = {}


def matching_fly_texture(expected, size):
    """A texture Create Fly already has that shows exactly these texels, so nothing of Create's needs copying."""
    for name in FLY_TEXTURES:
        if name not in IMAGES:
            IMAGES[name] = Image.open(io.BytesIO(FLY.read(name))).convert('RGBA')
        image = IMAGES[name]
        if image.size == (size, size) and all(image.getpixel(xy) == colour for xy, colour in expected.items()):
            return 'create:' + name[len('assets/create/textures/'):-4]


def fill_holes(image, fly_image):
    """Where a mesh is wider than the box model, spread the nearest colour so that no gaps show."""
    size = image.width
    holes = {(x, y) for x in range(size) for y in range(size)
             if fly_image.getpixel((x, y))[3] and not image.getpixel((x, y))[3]}
    while holes:
        found = {}
        for x, y in holes:
            for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                if 0 <= nx < size and 0 <= ny < size and image.getpixel((nx, ny))[3]:
                    found[x, y] = image.getpixel((nx, ny))
                    break
        if not found:
            return
        for xy, colour in found.items():
            image.putpixel(xy, colour)
        holes -= found.keys()


def rebake_model(original, fly_model, overrides):
    o_textures, _, _ = chain(ORIGINAL, original)
    o_textures.update(overrides)
    f_textures, fly_geometry, fly_base = chain(FLY, fly_model)
    sources, refs = {}, {}
    for key in overrides:  # only slots this mod changes; the rest stay Create Fly's own
        value = resolve(o_textures, o_textures[key])
        if not value:
            continue
        image = texture_file(value) if value.startswith('createcasing:') else \
            jar_image(FLY, value) or jar_image(ORIGINAL, value)
        if image:
            sources[key], refs[key] = image, value
    theirs = {key for key, ref in refs.items() if not ref.startswith('createcasing:')}
    casing = next((ref for ref in refs.values() if 'casing' in ref), overrides.get('particle'))
    casing_image = texture_file(casing) if casing and casing.startswith('createcasing:') else None
    textures = dict(f_textures)
    for key, (size, texels) in mapping(original, fly_model).items():
        custom = {xy: layers for xy, layers in texels.items() if any(slot in sources for slot, _, _ in layers)}
        if len(custom) * 2 <= len(texels):
            continue  # mostly a part the original mod does not retexture (shafts): leave Create's
        # Where the whole texture is just one of the originals, point at that, so connected textures still apply.
        for slot, image in sources.items():
            if image.size == (size, size) and all(
                    shade(layers, sources) == (slot, image.getpixel(xy)) for xy, layers in custom.items()):
                textures[key] = refs[slot]
                break
        else:
            out = bake(size, custom, sources)
            if any(shade(layers, sources)[0] in theirs for layers in custom.values()):
                found = matching_fly_texture({xy: out.getpixel(xy) for xy in custom}, size)
                if not found:
                    STAND_INS[original, key] = STAND_INS.get((original, key), 0) + 1
                textures[key] = found or casing
                continue
            if casing_image:  # texels the box model does not cover
                for x in range(size):
                    for y in range(size):
                        if (x, y) not in custom and (x, y) in texels:
                            out.putpixel((x, y), sample(casing_image, x * 16 / size, y * 16 / size))
            if 'cogwheel' in original:
                fill_holes(out, jar_image(FLY, resolve(f_textures, f_textures[key])))
            textures[key] = save_texture(out)
    particle = resolve(textures, textures.get('particle'))
    if particle:
        textures['particle'] = particle
    result = {k: v for k, v in fly_base.items() if k not in ('textures', 'parent', 'elements')}
    # Fly's models only override some display slots; without this parent the held and hotbar views are wrong.
    result['parent'] = 'block/block'
    result['textures'] = textures
    return result


shutil.rmtree(OUT, ignore_errors=True)
(OUT / 'textures/block/rebaked').mkdir(parents=True)
for original, fly_models in PAIRS.items():
    check(original, fly_models[0])

count = 0
for root in reversed(REFERENCE):
    base = root / 'models'
    for p in base.rglob('*.json'):
        parent, textures = flatten(json.loads(p.read_text(encoding='utf-8')))
        original = parent.split('create:block/', 1)[-1]
        if original not in PAIRS:
            continue
        model = rebake_model(original, PAIRS[original][0], textures)
        out = OUT / 'models' / p.relative_to(base)
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps(model, indent=2) + '\n', encoding='utf-8', newline='\n')
        count += 1
for (original, key), n in sorted(STAND_INS.items()):
    print(f'no exact texture, plain casing used: {original} {key} in {n} models')
print('models', count, 'textures', len(list((OUT / 'textures/block/rebaked').glob('*.png'))))
