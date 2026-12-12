"""Re-cut the original mod's cogwheel textures for Create Fly's cogwheel mesh.

Usage: python -I tools/rebake_cogwheels.py <create-fly.jar> <original NeoForge create jar>

The original textures are laid out for Create 6's box model (one 32x32 sheet). Create Fly draws small cogwheels
from a mesh with two 16x16 textures. For every texel of those two, find the point on the mesh it paints, find the
same point on the box model and take the colour there. Only this mod's own textures end up in the output
(reference/rebaked); the two jars are read for geometry only. It checks itself by rebuilding Create Fly's two
textures from Create Fly's own sheet. Needs Pillow; the output is committed, so building does not need this.
"""
import io, json, math, pathlib, sys, zipfile
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
FLY = zipfile.ZipFile(sys.argv[1])
ORIGINAL = zipfile.ZipFile(sys.argv[2])
SOURCE = ROOT / 'reference/resources/assets/createcasing/textures/block/cogwheel'
OUT = ROOT / 'reference/rebaked/textures/block/cogwheel'
MATERIALS = ['andesite', 'brass', 'copper', 'zinc', 'oak', 'birch', 'acacia', 'jungle', 'dark_oak', 'mangrove',
             'cherry', 'bamboo', 'crimson', 'warped']


def mesh(name):
    """(material, [3D corners in pixels], [texture coordinates in texels], normal) for each face."""
    v, vt, material = [], [], None
    for line in FLY.read(f'assets/create/models/block/{name}.obj').decode().splitlines():
        parts = line.split()
        if not parts:
            continue
        if parts[0] == 'v':
            v.append(tuple(float(x) * 16 for x in parts[1:4]))
        elif parts[0] == 'vt':
            vt.append((float(parts[1]) * 16, (1 - float(parts[2])) * 16))
        elif parts[0] == 'usemtl':
            material = parts[1]
        elif parts[0] == 'f':
            corners = [p.split('/') for p in parts[1:]]
            points = [v[int(c[0]) - 1] for c in corners]
            yield material, points, [vt[int(c[1]) - 1] for c in corners], normal(points)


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


# face -> (normal axis, sign, u axis, u direction, v axis, v direction)
FACES = {'down': (1, -1, 0, 1, 2, -1), 'up': (1, 1, 0, 1, 2, 1), 'north': (2, -1, 0, -1, 1, -1),
         'south': (2, 1, 0, 1, 1, -1), 'west': (0, -1, 2, 1, 1, -1), 'east': (0, 1, 2, -1, 1, -1)}

boxes = json.loads(ORIGINAL.read('assets/create/models/block/cogwheel.json'))['elements']


def sheet_coordinate(point, direction):
    """Where the box model reads the sheet (0..16) for a surface point facing that way."""
    for box in boxes:
        turn = box.get('rotation')
        p, n = point, direction
        if turn and turn.get('angle'):
            p = rotate(point, turn['axis'], -turn['angle'], turn['origin'])
            n = rotate(direction, turn['axis'], -turn['angle'], (0, 0, 0))
        for side, face in box['faces'].items():
            axis, sign, u_axis, u_dir, v_axis, v_dir = FACES[side]
            if face['texture'] != '#1_2' or n[axis] * sign < 0.9:
                continue
            plane = box['to'][axis] if sign > 0 else box['from'][axis]
            if abs(p[axis] - plane) > 0.05 or not all(
                    box['from'][k] - 0.05 <= p[k] <= box['to'][k] + 0.05 for k in (u_axis, v_axis)):
                continue

            def fraction(k, d):
                f = (p[k] - box['from'][k]) / (box['to'][k] - box['from'][k])
                return min(max(f if d > 0 else 1 - f, 0.001), 0.999)

            fu, fv = fraction(u_axis, u_dir), fraction(v_axis, v_dir)
            for _ in range(face.get('rotation', 0) // 90):
                fu, fv = fv, 1 - fu
            u0, v0, u1, v1 = face['uv']
            return u0 + fu * (u1 - u0), v0 + fv * (v1 - v0)
    return None


def barycentric(p, a, b, c):
    d = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
    if abs(d) < 1e-9:
        return None
    w0 = ((b[1] - c[1]) * (p[0] - c[0]) + (c[0] - b[0]) * (p[1] - c[1])) / d
    w1 = ((c[1] - a[1]) * (p[0] - c[0]) + (a[0] - c[0]) * (p[1] - c[1])) / d
    w = (w0, w1, 1 - w0 - w1)
    return w if min(w) >= -1e-6 else None


# (texture, x, y) -> place on the sheet
mapping = {}
for name in ('cogwheel/block', 'cogwheel/shaftless', 'cogwheel/shaftless_cull'):
    for material, points, uvs, facing in mesh(name):
        if material not in ('cogwheel_1', 'cogwheel_2'):
            continue
        for i in range(1, len(points) - 1):
            corners, coords = (points[0], points[i], points[i + 1]), (uvs[0], uvs[i], uvs[i + 1])
            for x in range(16):
                for y in range(16):
                    if (material, x, y) in mapping:
                        continue
                    w = barycentric((x + 0.5, y + 0.5), *coords)
                    if w is None:
                        continue
                    point = tuple(sum(w[k] * corners[k][a] for k in range(3)) for a in range(3))
                    place = sheet_coordinate(point, facing)
                    if place:
                        mapping[material, x, y] = place


def bake(sheet, material):
    out = Image.new('RGBA', (16, 16))
    for (m, x, y), (u, v) in mapping.items():
        if m == material:
            out.putpixel((x, y), sheet.getpixel((int(u / 16 * sheet.width), int(v / 16 * sheet.height))))
    return out


def jar_image(name):
    return Image.open(io.BytesIO(FLY.read(f'assets/create/textures/block/{name}.png'))).convert('RGBA')


sheet = jar_image('cogwheel')
for material in ('cogwheel_1', 'cogwheel_2'):
    expected, got = jar_image(material), bake(sheet, material)
    used = [(x, y) for (m, x, y) in mapping if m == material]
    same = sum(expected.getpixel(p) == got.getpixel(p) for p in used)
    print(f'{material}: {len(used)} texels, {same / max(1, len(used)):.0%} match Create Fly')

OUT.mkdir(parents=True, exist_ok=True)
for name in MATERIALS:
    custom = Image.open(SOURCE / f'{name}.png').convert('RGBA')
    for index in (1, 2):
        bake(custom, f'cogwheel_{index}').save(OUT / f'{name}_{index}.png')
print('baked', len(MATERIALS), 'materials')
