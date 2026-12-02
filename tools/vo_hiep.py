"""Hình tướng võ hiệp (8.8.2): chân dung nửa người bốn nam hiệp khách, mặt nghiêng nhẹ (ba phần tư), pixel.

Khung 80 × 80 ô, phóng ×3 không nhòe. Mỗi bộ phận là một khối hình (elip, đa giác, nét) với một chất liệu
và một cách đổ bóng: 'sphere' (tóc, giáp vai), 'skin' (mặt, mịn), 'cyl' (áo, cổ: dải sáng trái, tối phải),
'flat' (sáng mép trên trái, tối mép dưới phải). Bộ phận nằm trên kẻ một nét tối lên bộ phận nằm dưới; cả
hình có viền ngoài.

    python tools/vo_hiep.py          # vẽ hinh_<m>_<mùa>_<bậc>.png, dao_<đạo>_<cấp>[_sau].png vào res
    python tools/vo_hiep.py --sheet  # thêm tấm xem chung (art/vo_hiep_sheet.png)

Bốn hình: 0 Thiếu Hiệp (búi tóc, đuôi tóc, dải lụa), 1 Thư Sinh (mũ nho), 2 Lãng Khách (nón tre, râu lún
phún, khăn quàng), 3 Võ Tăng (đầu trọc, chấm hương, tràng hạt, cà sa).
Năm bậc y phục theo cảnh giới × hai mùa (Xuân Hạ áo mỏng sáng; Thu Đông áo khoác vai, cổ lông).
Đạo cụ theo đạo lộ × ba cấp, hai lớp: dao_<đạo>_<cấp>_sau vẽ trước hình (kiếm, búa sau lưng, vật bay bên
vai), dao_<đạo>_<cấp> vẽ sau hình (thiên nhãn, nắm tay).
"""
import math
import os
import sys

from PIL import Image

W, H = 80, 80
SCALE = 3
LINE = (40, 26, 30)
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'app', 'src', 'main', 'res', 'drawable-nodpi')


def hx(s):
    s = s.lstrip('#')
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def ramp(base):
    """Four tones from one colour: deep, shadow, base, light (shadows lean cool and red, lights warm)."""
    r, g, b = base
    deep = (int(r * 0.45 + 10), int(g * 0.38 + 4), int(b * 0.48 + 16))
    sh = (int(r * 0.72 + 6), int(g * 0.66 + 2), int(b * 0.74 + 12))
    li = (min(255, int(r + (255 - r) * 0.45 + 6)), min(255, int(g + (255 - g) * 0.40 + 4)), min(255, int(b + (255 - b) * 0.30)))
    return [deep, sh, base, li]


# --- Shapes (sets of cells; coordinates are continuous, a cell x covers [x, x + 1)) ---------------

ALL = [(x, y) for y in range(H) for x in range(W)]


def ell(cx, cy, rx, ry):
    return {(x, y) for x, y in ALL if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1}


def rect(x0, y0, x1, y1):
    return {(x, y) for y in range(y0, y1 + 1) for x in range(x0, x1 + 1) if 0 <= x < W and 0 <= y < H}


def poly(pts):
    out = set()
    n = len(pts)
    xs = [p[0] for p in pts]
    ys = [p[1] for p in pts]
    for y in range(max(0, int(min(ys))), min(H, int(max(ys)) + 1)):
        for x in range(max(0, int(min(xs))), min(W, int(max(xs)) + 1)):
            px, py = x + .5, y + .5
            inside = False
            j = n - 1
            for i in range(n):
                xi, yi = pts[i]
                xj, yj = pts[j]
                if (yi > py) != (yj > py) and px < (xj - xi) * (py - yi) / (yj - yi) + xi:
                    inside = not inside
                j = i
            if inside:
                out.add((x, y))
    return out


def seg(x0, y0, x1, y1, w):
    out = set()
    dx, dy = x1 - x0, y1 - y0
    ll = dx * dx + dy * dy or 1
    for y in range(max(0, int(min(y0, y1) - w)), min(H, int(max(y0, y1) + w) + 1)):
        for x in range(max(0, int(min(x0, x1) - w)), min(W, int(max(x0, x1) + w) + 1)):
            t = max(0, min(1, ((x + .5 - x0) * dx + (y + .5 - y0) * dy) / ll))
            if math.hypot(x + .5 - x0 - t * dx, y + .5 - y0 - t * dy) <= w / 2:
                out.add((x, y))
    return out


def mir(m):
    return {(W - 1 - x, y) for x, y in m}


def both(m):
    return m | mir(m)


def pts(*xy):
    return {p for p in xy if 0 <= p[0] < W and 0 <= p[1] < H}


def below(m, y0):
    return {p for p in m if p[1] >= y0}


def above(m, y1):
    return {p for p in m if p[1] <= y1}


# --- The figure: parts back to front --------------------------------------------------------------

class Part:
    def __init__(self, mask, mat, kind, line, tone, low):
        self.mask, self.mat, self.kind, self.line, self.tone, self.low = mask, mat, kind, line, tone, low
        if mask:
            xs = [p[0] for p in mask]
            ys = [p[1] for p in mask]
            self.box = (min(xs), min(ys), max(xs) + 1, max(ys) + 1)
            self.rows = {}
            for x, y in mask:
                lo, hi = self.rows.get(y, (x, x))
                self.rows[y] = (min(lo, x), max(hi, x))


class Fig:
    def __init__(self):
        self.parts = []

    def add(self, mask, mat, kind='flat', line=True, tone=None, low=0):
        if mask:
            self.parts.append(Part(set(mask), mat, kind, line, tone, low))

    def tone(self, p, x, y):
        if p.tone is not None:
            return p.tone
        m = p.mask
        if p.kind == 'sphere':
            x0, y0, x1, y1 = p.box
            rx, ry = (x1 - x0) / 2, (y1 - y0) / 2
            cx, cy = x0 + rx, y0 + ry
            d = math.hypot((x + .5 - cx + .35 * rx) / rx, (y + .5 - cy + .4 * ry) / ry)
            t = 3 if d < .5 else 2 if d < 1.02 else 1 if d < 1.32 else 0
        elif p.kind == 'skin':
            x0, y0, x1, y1 = p.box
            rx, ry = (x1 - x0) / 2, (y1 - y0) / 2
            cx, cy = x0 + rx, y0 + ry
            d = math.hypot((x + .5 - cx + .3 * rx) / rx, (y + .5 - cy + .3 * ry) / ry)
            t = 3 if d < .42 else 2 if d < 1.16 else 1
        elif p.kind == 'cyl':
            lo, hi = p.rows[y]
            wd = hi - lo + 1
            f = (x - lo + .5) / wd
            if wd < 4:
                t = 2 if f < .6 else 1
            else:
                t = 3 if f < .24 else 2 if f < .64 else 1 if (f < .9 or wd < 8) else 0
            if (x, y + 1) not in m:
                t = min(t, 1)
        else:
            if (x + 1, y) not in m or (x, y + 1) not in m:
                t = 1
            elif (x - 1, y) not in m or (x, y - 1) not in m:
                t = 3
            else:
                t = 2
        return max(t, p.low)

    def render(self, pal, ground=False, holes=()):
        top = {}
        for i, p in enumerate(self.parts):
            for c in p.mask:
                top[c] = i
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        px = im.load()
        for (x, y), i in top.items():
            p = self.parts[i]
            if p.mat in FIXED:
                col = FIXED[p.mat]
            else:
                col = pal[p.mat][self.tone(p, x, y)]
            # The line of a part above, laid on this one.
            for n in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                j = top.get(n)
                if j is not None and j > i and self.parts[j].line and self.parts[j].mat != p.mat:
                    col = pal[p.mat][0] if p.mat in pal else LINE
                    break
            px[x, y] = col + (255,)
        for c in holes:
            px[c] = (0, 0, 0, 0)
        out = im.copy()
        op = out.load()
        for y in range(H):
            for x in range(W):
                if px[x, y][3]:
                    continue
                for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                    if 0 <= nx < W and 0 <= ny < H and px[nx, ny][3] == 255:
                        op[x, y] = LINE + (255,)
                        break
        for c in holes:
            op[c] = (0, 0, 0, 0)
        if ground:
            sh = Image.new('RGBA', (W, H), (0, 0, 0, 0))
            sp = sh.load()
            for x, y in ell(30, 62.5, 16, 2.4):
                d = abs(x + .5 - 30) / 16
                sp[x, y] = (54, 44, 56, int(120 * (1 - d * d)))
            sh.alpha_composite(out)
            out = sh
        return out


FIXED = {'*': (255, 252, 240), 'e': (30, 22, 32), 'm': (160, 66, 62), 'c': (240, 150, 136), 'o': LINE}

MODELS = [
    {   # 0 Thiếu Hiệp: the young swordsman
        'stages': [  # robe, trim, sash, accent (ribbon, knot)
            ('#a89c88', '#7c705c', '#8a7a5a', '#b04040'),
            ('#4a78b8', '#ece4d2', '#2a3a60', '#c83838'),
            ('#3c64b0', '#e4b440', '#283258', '#d03030'),
            ('#30509c', '#ecc450', '#20284a', '#e03a3a'),
            ('#f4f0e4', '#e4b440', '#8aa8d8', '#e04040'),
        ],
        'cloak': ['#6a5a48', '#2a3a60', '#283258', '#b83434', '#f8f0d8'],
        'winter': '#5c4a40',
    },
    {   # 1 Thư Sinh: the scholar
        'stages': [
            ('#b0a890', '#847c66', '#8a8068', '#3a3440'),
            ('#4a9a88', '#f0ead8', '#2a5a50', '#2a2830'),
            ('#3a8a7a', '#e4b440', '#244a44', '#2a2830'),
            ('#2e7a6e', '#ecc450', '#1e3e3a', '#2a2830'),
            ('#f4f0e4', '#e4b440', '#80c0b0', '#2a2830'),
        ],
        'cloak': ['#6a6250', '#2a5a50', '#244a44', '#6a3a8a', '#f8f0d8'],
        'winter': '#4a5a58',
    },
    {   # 2 Lãng Khách: the wanderer
        'skin': '#e2ad84',
        'stages': [
            ('#9c8c70', '#6e604a', '#5a4a38', '#8a3a2a'),
            ('#a0703a', '#4a3828', '#4a3828', '#9a2e26'),
            ('#94602e', '#e4b440', '#3e2e20', '#a02a22'),
            ('#80502a', '#ecc450', '#342618', '#a82c24'),
            ('#f4f0e4', '#e4b440', '#c09060', '#a83028'),
        ],
        'cloak': ['#5a4a38', '#4a3828', '#3e2e20', '#5a3020', '#f8f0d8'],
        'winter': '#4e4034',
    },
    {   # 3 Võ Tăng: the warrior monk
        'skin': '#eab890',
        'stages': [
            ('#a89878', '#7a6a50', '#7a6a50', '#8a4a30'),
            ('#d88a30', '#a83a28', '#7a4a20', '#b03a2a'),
            ('#e09030', '#e4b440', '#a03a28', '#b8342a'),
            ('#e89a30', '#ecc450', '#b0302a', '#c0302a'),
            ('#f8f0d8', '#e4b440', '#e09030', '#e09030'),
        ],
        'cloak': ['#7a6a50', '#a03a28', '#a03a28', '#b0302a', '#f8f0d8'],
        'winter': '#6a4a30',
    },
]


def mats(m, season, stage):
    M = MODELS[m]
    base = {
        's': hx(M.get('skin', '#f2c49b')), 'h': hx('#2c2432'), 'g': hx('#e4b440'), 'q': hx('#5cc0a0'),
        'f': hx('#eee8de'), 'x': hx('#a4aeba'), 'y': hx('#9a6a40'), 'z': hx('#f2e8cc'), 'u': hx('#fff0a0'),
        'n': hx('#6a3e2c'), 'v': hx('#d8b070'), 'k': hx('#3c3240'), 'p': hx('#4e4856'), 'i': hx('#e4dac6'),
        'w': hx('#2a2630'), 'b': hx('#7a4a2e'),
    }
    robe, trim, sash, accent = [hx(c) for c in M['stages'][stage]]
    if season == 1:
        robe = tuple(int(v * 0.84) for v in robe)
        base['p'] = hx('#5a5262')
    else:
        base['p'] = hx('#7a7080')
        robe = tuple(min(255, int(v + (255 - v) * 0.10)) for v in robe)
    base.update({'a': robe, 't': trim, 'r': sash, 'd': accent, 'l': hx(M['cloak'][stage])})
    if season == 1 and stage < 3:
        base['l'] = hx(M['winter'])
    if stage == 4:
        base['p'] = hx('#dcd4c4')
        base['k'] = hx('#e8dcc0')
        base['i'] = hx('#fffaf0')
    pal = {k: ramp(v) for k, v in base.items()}
    pal['h'] = [hx('#140f18'), hx('#211a26'), hx('#362a38'), hx('#5a4656')]
    if m == 2:
        pal['h'] = [hx('#1a1210'), hx('#2a1e1a'), hx('#44302a'), hx('#6a4c3e')]
    return pal



# --- The portrait: parts back to front ------------------------------------------------------------
# The face turns a little to the viewer's left: the near eye, ear and cheek are on the right.

FACE = ell(38.5, 31, 14.2, 15.5) | poly([(24.5, 32), (26, 41), (30, 46.5), (34.5, 50), (39, 50), (45, 46), (50.5, 39), (52.6, 31)])
BODY = poly([(4, 80), (7, 68), (15, 61), (29, 56.5), (50, 56.5), (64, 61), (73, 68), (76, 80)])


def sparkle(f, x, y, big=False):
    f.add(pts((x, y - 1), (x, y + 1), (x - 1, y), (x + 1, y)), 'u', line=False, tone=3)
    if big:
        f.add(pts((x, y - 2), (x, y + 2), (x - 2, y), (x + 2, y)), 'u', line=False, tone=2)
    f.add(pts((x, y)), '*', line=False)


def figure(m, season, stage):
    f = Fig()
    winter = season == 1
    if stage == 4:   # the halo
        f.add(ell(39, 29, 26, 26) - ell(39, 29, 23.8, 23.8), 'g', 'flat', line=False, tone=3)
        f.add(ell(39, 29, 23.8, 23.8) - ell(39, 29, 22.8, 22.8), 'u', 'flat', line=False, tone=3)
    if stage >= 3:   # the cloak's high collar behind the neck
        f.add(poly([(20, 47), (60, 47), (68, 62), (12, 62)]), 'l', 'cyl')
    hair_back(f, m)

    # Neck and shoulders.
    f.add(poly([(31, 44), (47, 42), (47.5, 60), (31.5, 60)]), 's', 'cyl', low=1)
    f.add(seg(33, 48, 46, 50, 3) & poly([(31, 44), (47, 42), (47.5, 60), (31.5, 60)]), 's', line=False, tone=0 if False else 1)
    f.add(BODY, 'a', 'cyl')
    if not winter:
        f.add(poly([(29.5, 56), (48.5, 56), (40, 71)]), 'i', 'flat', line=False)
        f.add(seg(30.5, 56.5, 41, 70.5, 3.4), 't', 'flat', line=stage > 0)
    f.add(seg(48.5, 56.5, 29, 81, 4.6) & BODY, 't', 'flat', line=stage > 0)
    f.add(seg(20, 66, 17, 80, 1) | seg(61, 66, 64, 80, 1), 'a', line=False, tone=1)
    if stage == 0:   # a patch on the coarse cloth
        f.add(rect(13, 69, 19, 74), 'a', 'flat', tone=1)
        f.add(pts(*[(x, 69) for x in range(13, 20, 2)], *[(x, 74) for x in range(14, 20, 2)]), 'n', line=False, tone=2)
    if stage >= 2:   # gold clouds on the near breast
        for cx, cy in ((57, 69), (63, 73), (54, 75)):
            f.add(ell(cx, cy, 2.6, 1.6) - ell(cx + .8, cy + .6, 1.6, 1), 'g', line=False, tone=3)
    if m == 3:       # the kasaya over the near shoulder
        band = seg(58, 57, 30, 82, 9) & BODY
        f.add(band, 'd', 'flat')
        if stage >= 2:
            f.add(seg(53.5, 55, 25.5, 80, 1.2) & BODY, 'g', line=False, tone=3)
    if winter:       # a mantle over the shoulders, a fur collar
        mant = poly([(4, 80), (7, 68), (15, 61), (29, 57), (32, 63), (25, 80)]) | poly([(76, 80), (73, 68), (64, 61), (50, 57), (48, 63), (56, 80)])
        f.add(mant, 'l', 'cyl')
        f.add(poly([(15, 59), (29, 53.5), (50, 53.5), (65, 59), (67, 64), (61, 66.5), (55, 63.5), (48, 66.5), (40, 63.5),
                    (33, 66.5), (26, 63.5), (19, 66.5), (13, 64)]), 'f', 'flat')
    elif m == 2 and stage < 3:   # the wanderer's scarf
        f.add(poly([(28.5, 50), (49, 48), (52, 58), (28, 60)]) | seg(48, 56, 58, 73, 5.5), 'd', 'flat')
    if stage >= 3:   # shoulder guards
        g = 'x' if stage == 3 else 'g'
        for cx in (12.5, 67.5):
            gd = ell(cx, 65, 10.5, 6.5) & rect(0, 0, 79, 79)
            f.add(gd, g, 'sphere')
            f.add(gd - ell(cx, 64, 10.5, 6.5), 'g' if stage == 3 else 'u', line=False, tone=2)
            f.add(gd & rect(0, 61, 79, 62) - ell(cx, 66.5, 10.5, 6.5), g, line=False, tone=3)
    if m == 3:       # prayer beads round the neck
        for a in range(18, 163, 12):
            t = math.radians(a)
            big = a == 90
            r = 2.6 if big else 2
            f.add(ell(39.5 + 16 * math.cos(t), 55 + 12.5 * math.sin(t), r, r), 'd' if big else 'b', 'sphere')

    # The head.
    f.add(ell(52.6, 36, 2.7, 4.2), 's', 'flat', low=1)
    f.add(pts((53, 35), (53, 36), (53, 37)), 's', line=False, tone=0)
    f.add(FACE | (ell(39, 29, 16, 17.5) if m == 3 else set()), 's', 'skin')
    face(f, m)
    hair(f, m, stage)
    if stage == 4:
        for x, y in ((8, 20), (72, 46), (6, 48), (74, 14), (66, 4)):
            sparkle(f, x, y, big=x < 10)
    return f.render(mats(m, season, stage))


def hair_back(f, m):
    if m == 0:      # the tail of the topknot, flowing behind on the right
        f.add(poly([(48, 8), (58, 8), (66, 15), (69, 29), (66, 43), (61, 33), (57, 19)]), 'h', 'cyl')
        f.add(ell(39, 30, 17, 17.5) & rect(0, 0, 79, 42), 'h', 'sphere')
    elif m == 1:
        f.add(ell(39, 30, 16.8, 17) & rect(0, 0, 79, 40), 'h', 'sphere')
    elif m == 2:    # long loose hair
        f.add(poly([(21, 22), (57, 22), (61, 46), (55, 53), (52, 38), (26, 38), (23, 53), (18, 46)]), 'h', 'cyl')


def hair(f, m, stage):
    if m == 0:
        f.add(ell(39, 28, 16.8, 17.5) & rect(0, 0, 79, 24), 'h', 'sphere')
        f.add(poly([(22.5, 22), (56, 22), (55.5, 31), (52.5, 27), (50, 32), (46.5, 26), (43, 31), (39.5, 25),
                    (35.5, 30.5), (31.5, 25.5), (27.5, 31), (25, 27), (23, 32)]), 'h', 'flat')
        f.add(poly([(21.5, 22), (28, 24), (27, 40), (24.5, 47), (21.5, 40), (20.5, 30)]), 'h', 'cyl')
        f.add(poly([(51, 24), (56.5, 24), (57.5, 40), (55, 47), (52, 38)]), 'h', 'cyl')
        f.add(seg(27, 18, 35, 13.5, 1.6) | seg(41, 13, 45, 13.5, 1.2), 'h', line=False, tone=3)
        f.add(ell(40, 8.5, 6.6, 5.6), 'h', 'sphere')
        f.add(rect(33, 12, 47, 14) & ell(40, 13, 7.5, 3), 'g' if stage >= 3 else 'd', 'flat')
        f.add(poly([(46, 9), (55, 4), (64, 6.5), (58, 11), (48, 13.5)]) | poly([(55, 9), (63, 11), (66, 20), (60, 15)]), 'd', 'flat')
        if stage >= 3:
            f.add(seg(29, 5, 52, 11, 1.8), 'g', 'flat')
            f.add(ell(29, 5, 1.8, 1.8), 'q', 'sphere', line=False)
    elif m == 1:    # neat parted hair under the scholar's cap
        f.add(ell(39, 28, 16.6, 17.3) & rect(0, 0, 79, 27), 'h', 'sphere')
        f.add(poly([(23, 22), (55.5, 22), (55.5, 29), (41.5, 25.5), (39, 29), (36.5, 25.5), (23, 31)]), 'h', 'flat')
        f.add(poly([(22, 24), (27.5, 26), (26.5, 41), (23, 37)]) | poly([(51, 26), (56.5, 25), (56.5, 37), (53, 34)]), 'h', 'cyl')
        cap = ell(39, 21.5, 17.4, 12.5) & rect(0, 0, 79, 23)
        f.add(cap | ell(40, 9, 7.4, 7.2), 'w', 'sphere')
        f.add(rect(20, 20, 58, 23) & ell(39, 22, 18.4, 13.5), 'g' if stage >= 2 else 'd', 'flat')
        f.add(seg(30, 12, 33, 8, 1.4), 'w', line=False, tone=3)
        if stage >= 2:
            f.add(ell(39, 21.5, 2.2, 2.2), 'q', 'sphere', line=False)
    elif m == 2:    # messy hair, conical bamboo hat
        f.add(poly([(23, 24), (56, 24), (55, 33), (52, 28.5), (49, 34), (45.5, 28), (42, 33), (38.5, 27.5),
                    (34.5, 33), (30.5, 27.5), (27, 34), (24, 29)]), 'h', 'flat')
        f.add(poly([(21, 24), (27, 26), (26.5, 42), (23, 48), (20, 40)]) | poly([(51.5, 26), (57, 25), (58, 42), (55, 48), (53, 38)]), 'h', 'cyl')
        f.add(FACE & rect(0, 28, 79, 30) - rect(0, 0, 79, 27), 's', line=False, tone=1)
        cone = poly([(40, 1), (77, 23.5), (3, 23.5)])
        hat = cone | ell(40, 24, 37.5, 3.6)
        f.add(hat, 'v', 'flat')
        for x in (12, 22, 31, 49, 58, 68):
            f.add(seg(40, 3, x, 23, 1) & hat, 'v', line=False, tone=1)
        f.add(cone & rect(0, 18, 79, 20), 'g' if stage >= 2 else 'd', 'flat', line=False, tone=2)
        f.add(seg(4, 26, 76, 26, 1.2) & hat, 'v', line=False, tone=0)
        if stage >= 3:
            f.add(ell(40, 19, 2.2, 2.2), 'q', 'sphere', line=False)
    else:           # the monk: bald, six incense marks, a shine
        for x, y in ((31, 17), (38, 16), (45, 17), (31, 21), (38, 20), (45, 21)):
            f.add(rect(x, y, x + 1, y + 1), 'n', line=False, tone=2)
        f.add(seg(28, 21, 33, 14.5, 2.2), 's', line=False, tone=3)


def face(f, m):
    # Brows.
    bm, bt = ('n', 1) if m == 3 else ('h', 1)
    f.add(seg(40.5, 28.8, 47.5, 27.8, 1.7) | seg(26.5, 29, 33, 28.6, 1.7), bm, line=False, tone=bt)
    if m == 2:
        f.add(pts((41, 30), (33, 30)), 'h', line=False, tone=1)
    # Eyes: the near one wider. Lash line, iris, glint, a touch of white.
    top = 33 if m != 3 else 34
    rows = 3 if m in (0, 1) else 2
    f.add(seg(40, 32.6, 46.5, 32, 1.3) | pts((47, 33), (46, 33)), 'e', line=False)
    f.add(seg(27.5, 32.8, 33, 32.6, 1.3), 'e', line=False)
    if m == 3:
        f.add(seg(40, 33.6, 46.5, 33, 1.3) | seg(27.5, 33.8, 33, 33.6, 1.3), 'e', line=False)
    f.add(pts((41, top + 1), (45, top), (45, top + 1), (29, top + 1), (32, top + 1)), 'i', line=False, tone=3)
    f.add(rect(42, top, 44, top + rows - 1) | rect(30, top, 31, top + rows - 1), 'n', line=False, tone=0)
    f.add(rect(43, top + rows - 1, 44, top + rows - 1) | pts((31, top + rows - 1)), 'n', line=False, tone=1)
    f.add(pts((42, top), (30, top)), '*', line=False)
    f.add(rect(41, top + rows, 45, top + rows) | rect(29, top + rows, 32, top + rows), 's', line=False, tone=1)
    # Nose (its shade on the right), mouth, cheeks.
    f.add(pts((37, 35), (37, 36), (37, 37), (37, 38)), 's', line=False, tone=1)
    f.add(pts((37, 39), (36, 40), (35, 40)), 's', line=False, tone=0)
    f.add(pts((34, 39)), 's', line=False, tone=3)
    if m in (0, 1):
        f.add(seg(33.5, 44.5, 38.5, 44.5, 1), 'm', line=False)
        f.add(pts((35, 45), (36, 45)), 'c', line=False)
        f.add(pts((28, 40), (29, 40), (45, 40), (46, 40), (47, 40)), 'c', line=False)
    else:
        f.add(seg(33, 44.5, 39, 44.2, 1), 's', line=False, tone=0)
        f.add(pts((35, 45), (36, 45), (37, 45)), 's', line=False, tone=1)
    if m == 2:      # stubble along the jaw and chin
        f.add(pts(*[(x, y) for x, y in ((27, 42), (29, 44), (31, 46), (33, 48), (35, 49), (37, 48), (39, 49), (41, 47),
                                        (43, 46), (45, 44), (47, 42), (49, 40), (30, 47), (34, 47), (38, 46), (42, 45),
                                        (36, 47), (32, 45), (40, 48), (46, 45), (28, 45))]), 'n', line=False, tone=1)
    if m == 3:
        f.add(pts((48, 41), (49, 40), (29, 42)), 's', line=False, tone=1)


# --- The road's pieces (đạo lộ × cấp): a layer behind the figure, a layer in front ---------------

def dao(way, lv):
    back, front = Fig(), Fig()
    pal = mats(0, 0, 2)
    pal['z'] = ramp(hx('#f4ecd4'))
    if way == 3:      # Kiếm tu: on the back, hilt over the shoulder → a jade sword → a golden flying sword
        if lv < 2:
            back.add(seg(30, 82, 62, 38, 5.4), 'y' if lv == 0 else 'q', 'cyl')
            back.add(seg(57, 45, 61.5, 39, 5.6), 'n' if lv == 0 else 'g', 'flat')
            back.add(seg(58, 35, 67, 41, 2.6), 'n' if lv == 0 else 'g', 'flat')
            back.add(seg(63, 37, 71, 25, 3), 'w', 'flat')
            back.add({p for p in seg(63, 37, 71, 25, 3) if (p[0] + p[1]) % 3 == 0}, 'w', line=False, tone=3)
            back.add(ell(71.5, 24, 2.4, 2.4), 'g' if lv else 'n', 'sphere')
            if lv == 1:
                back.add(seg(72, 25, 76, 34, 1.8) | seg(76, 34, 74, 40, 2.4), 'd', 'flat')
        else:
            back.add(seg(70, 64, 70, 16, 5), 'g', 'cyl')
            back.add(poly([(67.5, 64), (72.5, 64), (70, 70)]), 'g', 'flat')
            back.add(seg(70, 62, 70, 18, 1), 'u', line=False, tone=3)
            back.add(seg(64, 15, 76, 15, 3), 'g', 'flat')
            back.add(seg(70, 13, 70, 5, 3), 'w', 'flat')
            back.add(ell(70, 4, 2.2, 2.2), 'd', 'sphere')
            for x, y in ((63, 30), (77, 44), (64, 56), (76, 22)):
                sparkle(back, x, y)
    elif way == 0:    # Pháp tu: floating by the shoulder: a talisman → a book → an orb
        if lv == 0:
            paper = poly([(62, 26), (72, 28), (69, 52), (59, 50)])
            back.add(paper, 'u', 'flat')
            back.add(seg(66.5, 30, 64, 47, 1.2) | seg(62, 34, 70, 35.5, 1.2) | seg(61, 41, 69, 42.5, 1.2) | ell(64.5, 46, 1.6, 1.6), 'd', line=False, tone=1)
        elif lv == 1:
            back.add(poly([(58, 40), (68, 36), (78, 40), (78, 52), (68, 48), (58, 52)]), 'z', 'flat')
            back.add(seg(68, 37, 68, 48, 1.2), 'z', line=False, tone=0)
            back.add(poly([(57, 51), (68, 47), (79, 51), (79, 54), (68, 50), (57, 54)]), 'd', 'flat')
            for y in (41, 44):
                back.add(seg(60, y + 1, 66, y - 1, 1) | seg(70, y - 1, 76, y + 1, 1), 'z', line=False, tone=1)
        else:
            back.add(ell(68, 40, 7.2, 7.2), 'u', 'sphere')
            back.add(ell(68, 40, 11, 3.4) - ell(68, 40, 8.6, 1.8) - (ell(68, 40, 7.2, 7.2) & rect(0, 0, 79, 39)), 'g', line=False, tone=3)
            back.add(pts((65, 36), (66, 36), (65, 37)), '*', line=False)
            for x, y in ((60, 28), (77, 30), (75, 52), (60, 52)):
                sparkle(back, x, y)
    elif way == 2:    # Thần tu: a lantern on a string → + the third eye → the eye ablaze
        back.add(seg(68, 18, 68, 36, 1), 'w', line=False, tone=2)
        back.add(ell(68, 46, 6, 8), 'd', 'sphere')
        back.add(rect(63, 37, 73, 39) | rect(63, 53, 73, 55), 'g', 'flat')
        back.add(rect(66, 42, 69, 50), 'u', line=False, tone=3)
        back.add(seg(68, 56, 68, 62, 1.4), 'd', line=False, tone=1)
        if lv >= 1:
            front.add(ell(37, 29.6, 2, 3.2), 'q' if lv == 1 else 'u', 'flat')
            front.add(pts((37, 29), (37, 30)), 'e', line=False)
        if lv == 2:
            for x, y in ((37, 22), (31, 24), (43, 24)):
                front.add(pts((x, y), (x, y - 1)), 'u', line=False, tone=3)
            for x, y in ((77, 38), (59, 58), (77, 56)):
                sparkle(back, x, y)
    elif way == 1:    # Thể tu: a raised fist: cloth wraps → iron bracer → gold bracer
        arm = poly([(57, 70), (70, 69), (73, 80), (55, 80)])
        fist = ell(63.5, 66, 6.6, 6)
        front.add(arm, 's', 'cyl', low=1)
        front.add(fist, 's', 'sphere', low=1)
        front.add(seg(58.5, 63.5, 68.5, 63.5, 1) | seg(63.5, 61, 63.5, 66, 1) | seg(59, 67, 64, 67, 1), 's', line=False, tone=0)
        if lv == 0:
            front.add(arm | (fist & rect(0, 61, 79, 72) - rect(0, 0, 61, 65)), 'z', 'cyl')
            front.add({p for p in arm if p[1] % 2 == 1}, 'z', line=False, tone=1)
            front.add(seg(71, 71, 77, 63, 2) | seg(72, 73, 78, 70, 2), 'd', 'flat')
        else:
            g = 'x' if lv == 1 else 'g'
            guard = poly([(55.5, 70), (71.5, 68.5), (74, 80), (54, 80)])
            front.add(guard, g, 'cyl')
            front.add(rect(54, 70, 75, 71) & guard, 'g' if lv == 1 else 'u', line=False, tone=2)
            front.add(pts((58, 75), (64, 75), (70, 75)), 'w' if lv == 1 else 'd', line=False, tone=2)
        if lv == 2:
            for x, y in ((53, 58), (76, 56), (51, 74), (77, 70)):
                sparkle(front, x, y)
    elif way == 4:    # Bách nghệ: a hammer on the back → + a gourd → a golden cauldron
        if lv < 2:
            back.add(seg(52, 82, 17, 36, 3.4), 'y', 'cyl')
            head = poly([(23, 30), (11, 25), (6, 35), (18, 40)])
            back.add(head, 'x', 'flat')
            back.add(seg(11, 26.5, 7.5, 34, 1.2) & head, 'x', line=False, tone=3)
        if lv == 1:
            back.add(seg(69, 40, 69, 44, 1), 'd', line=False, tone=2)
            back.add(ell(69, 46, 3.4, 3.2) | ell(69, 54, 5, 5.4), 'y', 'sphere')
            back.add(rect(65, 48, 72, 49) & ell(69, 49, 5, 3), 'd', line=False, tone=2)
        if lv == 2:
            body = ell(67, 44, 9, 7.4) & rect(0, 43, 79, 79)
            back.add(seg(60, 49, 59, 56, 2.2) | seg(74, 49, 75, 56, 2.2) | seg(67, 50, 67, 56, 2.2), 'g', 'flat')
            back.add(body, 'g', 'sphere')
            back.add(rect(56, 40, 78, 43), 'g', 'flat')
            back.add(seg(59, 40, 59, 35, 2.2) | seg(75, 40, 75, 35, 2.2), 'g', 'flat')
            back.add(rect(60, 46, 74, 46) & body, 'd', line=False, tone=1)
            for x, y in ((63, 33), (68, 31), (72, 34)):
                back.add(pts((x, y), (x, y - 1), (x, y - 2)), 'u', line=False, tone=3)
            for x, y in ((77, 28), (56, 30)):
                sparkle(back, x, y)
    return (back.render(pal) if back.parts else None), (front.render(pal) if front.parts else None)


def big(im):
    return im.resize((im.width * SCALE, im.height * SCALE), Image.NEAREST)


def main():
    os.makedirs(RES, exist_ok=True)
    for fn in os.listdir(RES):
        if fn.startswith(('hinh_', 'dao_')) and fn.endswith('.png'):
            os.remove(os.path.join(RES, fn))
    figs = {}
    for m in range(4):
        for season in range(2):
            for stage in range(5):
                im = big(figure(m, season, stage))
                figs[m, season, stage] = im
                im.save(os.path.join(RES, f'hinh_{m}_{season}_{stage}.png'), optimize=True)
    daos = {}
    for way in range(5):
        for lv in range(3):
            b, fr = dao(way, lv)
            b = big(b) if b else None
            fr = big(fr) if fr else None
            daos[way, lv] = (b, fr)
            if b:
                b.save(os.path.join(RES, f'dao_{way}_{lv}_sau.png'), optimize=True)
            if fr:
                fr.save(os.path.join(RES, f'dao_{way}_{lv}.png'), optimize=True)
    if '--sheet' in sys.argv:
        sw, sh = W * SCALE, H * SCALE
        sheet = Image.new('RGBA', (sw * 10, sh * 7), (250, 248, 240, 255))
        for (m, season, stage), im in figs.items():
            sheet.alpha_composite(im, ((season * 5 + stage) * sw, m * sh))
        for (way, lv), (b, fr) in daos.items():
            cell = Image.new('RGBA', (sw, sh), (0, 0, 0, 0))
            if b:
                cell.alpha_composite(b)
            cell.alpha_composite(figs[way % 4, 0, (0, 2, 4)[lv]])
            if fr:
                cell.alpha_composite(fr)
            sheet.alpha_composite(cell, (way * sw, sh * 4 + lv * sh))
        out = os.path.join(ROOT, 'art', 'vo_hiep_sheet.png')
        os.makedirs(os.path.dirname(out), exist_ok=True)
        sheet.save(out)
        sheet.convert('L').save(os.path.join(ROOT, 'art', 'vo_hiep_sheet_xam.png'))
        close = Image.new('RGBA', (sw * 4, sh * 2), (250, 248, 240, 255))
        for m in range(4):
            for season in range(2):
                close.alpha_composite(figs[m, season, 1 + season], (m * sw, season * sh))
        close.save(os.path.join(os.environ.get('VH_OUT', ROOT), 'vo_hiep_close.png'))
        print(out)
    print('ok', len(figs), len(daos))


if __name__ == '__main__':
    main()
