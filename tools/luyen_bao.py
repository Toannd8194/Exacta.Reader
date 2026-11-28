"""Luyện bảo (4.1, by grade in 4.2): a treasure in the furnace, six stages for each of the six grades,
in the pixel art of the ores and the pháp bảo (the 32 grid, ramps of six colours). Each grade forges
its own sword out of its own ore:

    0 Hoàng · phàm binh    plain grey iron, an iron bar for a guard, a wooden grip
    1 Huyền · linh khí     tinh thiết, blue steel, a steel guard, a bound grip, one rune
    2 Địa · bảo khí        steel with a gold guard and a ruby set in it, a red tassel
    3 Thiên · pháp bảo     sky iron with an edge of fire, a curled gold guard, flames for a tassel
    4 Âm Dương · tiên khí  a blade of day and night, the Thái Cực as its guard, two breaths of khí
    5 Hỗn Độn · thần khí   a blade of chaos jade, its point there and not there, a golden lotus guard

and the stages:

    1 Phôi liệu      the grade's own ore over the fire
    2 Luyện hỏa      the ore molten into one drop
    3 Đúc phôi       the blank of a blade, hot, a tang below
    4 Khắc trận văn  a rough block of the grade's matter over a circle of runes, runes cut into it
    5 Uẩn linh       the block cut into a jewel, set in a cradle of the grade's metal, light round it
    6 Thành hình     the treasure whole, sealed in its own light on a richer cradle, rays round it

(4.2.1: from the fourth stage no sword: the core may open into any treasure.)

    python tools/luyen_bao.py            writes art_stage_<grade>_<stage> into res/drawable-nodpi
    python tools/luyen_bao.py out.png    a preview sheet only
"""
import math
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import khoang_thach as K  # noqa: E402
from phap_bao import P0, P1, at  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")

# Along the sword: 0 at the pommel, 1 at the point, for each cell of the grid.
_UX, _UY = P1[0] - P0[0], P1[1] - P0[1]
_L = math.hypot(_UX, _UY)
T_AT = ((K.XX + 0.5 - P0[0]) * _UX + (K.YY + 0.5 - P0[1]) * _UY) / (_L * _L)
W_AT = ((K.XX + 0.5 - P0[0]) * (-_UY) + (K.YY + 0.5 - P0[1]) * _UX) / _L


def tongue(x, b, hh, ww, lean=0.0):
    return [(x - ww, b), (x - ww * 0.7, b - hh * 0.45), (x + lean * ww, b - hh), (x + ww * 0.55, b - hh * 0.5), (x + ww, b)]


def fire_layers(cx=64, base=124, h=30, w=40):
    """A bed of coals and three tongues of fire, each with a hotter core: (layer, line, ghost)."""
    out = []
    bed = K.Layer(4)
    m = K.ellipse_mask(cx, base - 2, w * 0.62, 6)
    bed.put(m, 0.42)
    for (x, y) in ((cx - 14, base - 3), (cx + 4, base - 1), (cx + 18, base - 4)):
        bed.put(K.ellipse_mask(x, y, 3, 2) & m, 0.8, mat=5)
    out.append((bed, True))
    for (dx, hh, ww, lean) in ((-w * 0.32, h * 0.75, w * 0.22, -0.3), (w * 0.3, h * 0.7, w * 0.2, 0.3), (0, h, w * 0.28, 0.1)):
        x = cx + dx
        outer = K.Layer(5)
        outer.put(K.poly_mask(tongue(x, base - 4, hh, ww, lean)), 0.45)
        out.append((outer, True))
        mid = K.Layer(5)
        mid.put(K.poly_mask(tongue(x, base - 4, hh * 0.68, ww * 0.62, lean)) & outer.a, 0.72)
        out.append((mid, False))
        core = K.Layer(5)
        core.put(K.poly_mask(tongue(x, base - 4, hh * 0.38, ww * 0.32, lean)) & outer.a, 0.97)
        out.append((core, False))
    return out


def fire(c, **kw):
    for lay, line in fire_layers(**kw):
        c.paste(lay, line=line)


def sphere(cx, cy, rx, ry, albedo, spec=0.6, shin=18, amb=0.35):
    nx, ny = (K.XX + 0.5 - cx) / rx, (K.YY + 0.5 - cy) / ry
    nz = np.sqrt(np.clip(1 - nx ** 2 - ny ** 2, 0, 1))
    n = K.norm(np.stack([nx, ny, nz + 1e-3], -1))
    return np.clip(K.shade(n, albedo, spec=spec, shin=shin, amb=amb), 0, 1)


def paste_split(c, lay, ghost_from=None):
    """A part solid below `ghost_from` along the sword and there and not there beyond it."""
    if ghost_from is None:
        c.paste(lay)
        return
    far = lay.a & (T_AT >= ghost_from)
    g = K.Layer()
    g.v, g.m, g.a = lay.v.copy(), lay.m.copy(), far
    lay.a = lay.a & ~far
    c.paste(lay)
    c.paste(g, ghost=True)


# --- The grades -------------------------------------------------------------------------------------

class Grade:
    def __init__(self, blade, blade2=None, guard=9, curls=True, grip=11, bands=9, pommel=9, gem=None, tassel=None,
                 edge=None, runes=8, rune_n=5, melt=5, melt2=None, ghost=None, half=9, sparkle=8):
        self.blade, self.blade2 = blade, blade2 if blade2 is not None else blade
        self.guard, self.curls, self.grip, self.bands, self.pommel = guard, curls, grip, bands, pommel
        self.gem, self.tassel, self.edge, self.runes, self.rune_n = gem, tassel, edge, runes, rune_n
        self.melt, self.melt2, self.ghost, self.half, self.sparkle = melt, melt2, ghost, half, sparkle


GRADES = [
    Grade(blade=0, guard=4, curls=False, grip=11, bands=None, pommel=4, runes=None, half=8, sparkle=0),
    Grade(blade=2, guard=2, curls=False, grip=11, bands=4, pommel=2, rune_n=1, half=9, sparkle=2),
    Grade(blade=2, guard=9, curls=True, grip=11, bands=9, pommel=9, gem=3, tassel=3, rune_n=3, melt=3, half=9, sparkle=3),
    Grade(blade=2, guard=9, curls=True, grip=11, bands=9, pommel=9, gem=5, tassel=5, edge=5, rune_n=5, half=10, sparkle=5),
    Grade(blade=6, blade2=7, guard=None, grip=7, bands=6, pommel=6, rune_n=5, melt=6, melt2=7, half=10, sparkle=8),
    Grade(blade=10, guard=None, grip=9, bands=10, pommel=9, runes=9, rune_n=5, melt=10, ghost=0.66, half=10, sparkle=9),
]


def blade(c, g, albedo=(0.95, 0.55), ridge=True, point=True, mats=None, ghost=None):
    half = g.half
    m1, m2 = mats if mats is not None else (g.blade, g.blade2)
    up = K.Layer(m1)
    lo = K.Layer(m2)
    if point:
        up.facet([at(0.27, -half), at(0.9, -half * 0.78), at(1.0, 0), at(0.27, 0)], K.norm([-0.5, -0.6, 0.65]), albedo[0], spec=1.1, shin=30)
        lo.facet([at(0.27, 0), at(1.0, 0), at(0.9, half * 0.78), at(0.27, half)], K.norm([0.55, 0.4, 0.7]), albedo[1], spec=0.8, shin=30)
    else:
        up.facet([at(0.16, -half), at(0.92, -half * 0.8), at(0.94, 0), at(0.16, 0)], K.norm([-0.5, -0.6, 0.65]), albedo[0], spec=0.6, shin=14)
        lo.facet([at(0.16, 0), at(0.94, 0), at(0.92, half * 0.8), at(0.16, half)], K.norm([0.55, 0.4, 0.7]), albedo[1], spec=0.5, shin=14)
    lay = K.Layer()
    for part in (up, lo):
        lay.v[part.a], lay.m[part.a] = part.v[part.a], part.m[part.a]
        lay.a |= part.a
    if ridge:
        lay.stroke([at(0.3, 0), at(0.96, 0)], 1.0, 4)
        lay.stroke([at(0.3, 3), at(0.88, 3)], 0.35)
    if g.edge is not None and point:
        e = K.line_mask([at(0.3, -half), at(0.9, -half * 0.78), at(1.0, 0)], 4) & lay.a
        lay.put(e, 0.85, mat=g.edge)
    paste_split(c, lay, ghost)
    return lay


def guard(c, g, rough=False):
    if rough:
        gl = K.Layer(4)
        gl.facet([at(0.2, -18), at(0.27, -14), at(0.27, 14), at(0.2, 18)], K.norm([-0.3, -0.5, 0.8]), 0.7, spec=0.3, shin=12)
        c.paste(gl)
        return
    if g.guard is None and g.blade2 != g.blade:
        # Âm Dương: the Thái Cực as the guard.
        gx, gy = at(0.235, 0)
        d = K.Layer()
        m = K.ellipse_mask(gx, gy, 17, 17)
        v = sphere(gx, gy, 17, 17, 0.9, spec=0.8)
        dark = (K.XX + 0.5 - gx) + (K.YY + 0.5 - gy) * 0.3 > 0
        d.put(m & dark, v * 0.6 + 0.1, mat=7)
        d.put(m & ~dark, np.maximum(v, 0.55), mat=6)
        for (dx, dy, mat, val) in ((-5, -5, 7, 0.3), (5, 5, 6, 0.9)):
            d.put(K.ellipse_mask(gx + dx, gy + dy, 3.5, 3.5), val, mat=mat)
        c.paste(d)
        return
    if g.guard is None:
        # Hỗn Độn: a lotus of gold for the guard, a pearl of chaos in it.
        for (w, ang) in ((-1, -0.9), (1, 0.9), (-1, -0.4), (1, 0.4)):
            base = at(0.235, 0)
            tip = at(0.235 + 0.08 * abs(ang), 26 * w * (1.2 - abs(ang) * 0.4))
            c.paste(K._gold(K._petal(base, tip, 10, 0.15 * w)))
        gx, gy = at(0.235, 0)
        p = K.Layer(10)
        p.put(K.ellipse_mask(gx, gy, 8, 8), sphere(gx, gy, 8, 8, 0.9, spec=1.0))
        c.paste(p)
        return
    gl = K.Layer(g.guard)
    gl.facet([at(0.2, -22), at(0.27, -16), at(0.27, 16), at(0.2, 22), at(0.23, 0)], K.norm([-0.3, -0.5, 0.8]), 0.95, spec=1.0 if g.guard == 9 else 0.5, shin=24)
    if g.curls:
        for side in (-1, 1):
            cx, cy = at(0.2, 23 * side)
            gl.put(K.ellipse_mask(cx, cy, 6, 6), 0.8)
    c.paste(gl)
    if g.gem is not None:
        gx, gy = at(0.235, 0)
        gm = K.Layer(g.gem)
        gm.put(K.ellipse_mask(gx, gy, 5, 5), sphere(gx, gy, 5, 5, 0.95, spec=1.0))
        c.paste(gm)


def grip(c, g, wrapped=True):
    gr = K.Layer(g.grip)
    gr.facet([at(0.04, -6), at(0.21, -6), at(0.21, 6), at(0.04, 6)], K.norm([-0.2, -0.3, 0.9]), 0.7, spec=0.3, shin=10)
    if wrapped and g.bands is not None:
        for t in (0.08, 0.125, 0.17):
            band = K.line_mask([at(t, -6), at(t, 6)], 4) & gr.a
            gr.put(band, np.full((K.N, K.N), 0.85), mat=g.bands)
    c.paste(gr)
    pm = K.Layer(g.pommel)
    px, py = at(0.0, 0)
    pm.put(K.ellipse_mask(px, py, 7, 7), sphere(px, py, 7, 7, 0.9))
    c.paste(pm)


def finish(c, g, grade):
    """What only the whole sword has: tassel, breath of khí, motes."""
    px, py = at(0.0, 0)
    if g.tassel is not None:
        tas = K.Layer(g.tassel)
        tas.put(K.line_mask([(px - 2, py + 6), (px - 8, py + 12)], 4), np.full((K.N, K.N), 0.6))
        tas.put(K.poly_mask([(px - 16, py + 10), (px - 6, py + 12), (px - 10, py + 22), (px - 18, py + 20)]), np.full((K.N, K.N), 0.75))
        c.paste(tas)
    if grade == 4:
        for (w, mat) in ((-16, 6), (16, 7)):
            s = K.Layer(mat)
            pts = [at(t, w + 5 * math.sin(t * 9)) for t in np.linspace(0.32, 0.95, 24)]
            s.put(K.line_mask(pts, 4), 0.8)
            s.a &= ~c.a
            c.paste(s, line=False, ghost=True)
    if grade == 5:
        for (x, y, s, mat) in ((112, 40, 1.5, 9), (120, 26, 1, 10), (100, 54, 1, 9), (118, 56, 1.5, 10), (106, 12, 1, 9)):
            mo = K.Layer(mat)
            mo.put(K.poly_mask([(x - s, y - s), (x + s, y - s), (x + s, y + s), (x - s, y + s)]), 0.85)
            mo.a &= ~c.a
            c.paste(mo, line=False, ghost=(x > 110))


def sparks(c, mat=5):
    for (x, y, s) in ((112, 54, 1.5), (120, 44, 1.5), (104, 64, 1.5)):
        sp = K.Layer(mat)
        sp.put(K.poly_mask([(x - s, y - s), (x + s, y - s), (x + s, y + s), (x - s, y + s)]), 0.9)
        sp.a &= ~c.a
        c.paste(sp)


# --- The stages -------------------------------------------------------------------------------------

def stage1(grade):
    """The grade's own ore, raised a little, the fire in front of its foot."""
    ore = K.ORES[grade]().copy()
    base = Image.new("RGBA", ore.size, (0, 0, 0, 0))
    small = ore.resize((24, 24), Image.NEAREST).resize((96, 96), Image.NEAREST)
    base.alpha_composite(small, (16, 4))
    c = K.Canvas()
    fire(c, h=26)
    base.alpha_composite(c.image())
    return base


def stage2(grade):
    g = GRADES[grade]
    c = K.Canvas()
    fire(c, h=34, w=46)
    m = K.ellipse_mask(64, 66, 26, 20) | K.poly_mask([(56, 80), (72, 80), (66, 96), (62, 96)])
    v = sphere(64, 66, 26, 20, 0.95, spec=0.8)
    v = np.where(K.poly_mask([(56, 80), (72, 80), (66, 96), (62, 96)]) & ~K.ellipse_mask(64, 66, 26, 20), 0.85, v)
    drop = K.Layer(g.melt)
    drop.put(m, v)
    if g.melt2 is not None:
        drop.put(m & (K.XX + 0.5 > 64 + 6 * np.sin((K.YY - 66) / 8)), v * 0.6 + 0.1, mat=g.melt2)
    else:
        for (x, y, r) in ((52, 60, 4), (74, 72, 3), (66, 54, 2.5)):
            drop.put(K.ellipse_mask(x, y, r, r) & m, 0.38, mat=4)
    if g.ghost is not None:
        far = drop.a & (K.XX + 0.5 > 80)
        gh = K.Layer()
        gh.v, gh.m, gh.a = drop.v.copy(), drop.m.copy(), far
        drop.a = drop.a & ~far
        c.paste(drop)
        c.paste(gh, ghost=True)
    else:
        c.paste(drop)
    c.sparkle(102, 34, 5, mat=g.melt)
    c.sparkle(28, 40, 4, mat=g.melt)
    return c.image()


def stage3(grade):
    g = GRADES[grade]
    c = K.Canvas()
    fire(c, cx=70, h=24)
    tang = K.Layer(4)
    tang.facet([at(0.02, -4), at(0.17, -4), at(0.17, 4), at(0.02, 4)], K.norm([-0.2, -0.3, 0.9]), 0.6, spec=0.2, shin=10)
    c.paste(tang)
    hot = (g.melt, g.melt2 if g.melt2 is not None else g.melt)
    lay = blade(c, g, albedo=(1.0, 0.85), ridge=False, point=False, mats=hot, ghost=g.ghost)
    cool = (K.XX > 96) & (K.YY < 26) & lay.a
    c.m[cool] = g.blade
    c.sparkle(22, 30, 4, mat=g.melt)
    return c.image()


# --- Stages 4 – 6: the treasure's core, any shape it may open into ---------------------------------
# 4.2.1: from the fourth stage the blank is no sword: a core of the grade's own matter, worked in three
# steps from a rough block on a circle of runes to a jewel in its cradle to a treasure sealed in its
# own light, each grade a little richer than the one below.

class Core:
    def __init__(self, mat, mat2=None, metal=4, prongs=2, halo=None, rays=0, curls=False, lotus=False, ghost=False, runes=8):
        self.mat, self.mat2, self.metal, self.prongs, self.halo = mat, mat2, metal, prongs, halo
        self.rays, self.curls, self.lotus, self.ghost, self.runes = rays, curls, lotus, ghost, runes


CORES = [
    Core(mat=0, metal=4, prongs=2, halo=None, rays=4, runes=0),
    Core(mat=2, metal=2, prongs=3, halo=8, rays=4),
    Core(mat=3, metal=9, prongs=3, halo=3, rays=6, curls=True),
    Core(mat=5, metal=9, prongs=4, halo=5, rays=8, curls=True),
    Core(mat=6, mat2=7, metal=7, prongs=4, halo=8, rays=8),
    Core(mat=10, metal=9, prongs=0, halo=10, rays=8, lotus=True, ghost=True, runes=9),
]


def rune_circle(c, k, cy=108, rx=46, ry=14):
    """The circle of runes on the ground the core floats over."""
    mat = k.runes if k.runes else 0
    lay = K.Layer(mat)
    ring = K.ellipse_mask(64, cy, rx, ry) & ~K.ellipse_mask(64, cy, rx - 6, ry - 5)
    lay.put(ring, 0.8 if k.runes else 0.5)
    c.paste(lay)
    for j in range(6):
        ang = j * math.pi / 3 + 0.3
        x, y = 64 + (rx - 3) * math.cos(ang), cy + (ry - 2.5) * math.sin(ang)
        d = K.Layer(mat)
        d.put(K.ellipse_mask(x, y, 3.5, 3.5), 0.97 if k.runes else 0.15)
        c.paste(d)


def gem_mask(cx, cy, r):
    return K.poly_mask(K._octagon(cx - r, cy - r, cx + r, cy + r, r * 0.42))


def core_layer(k, cx, cy, r, polish):
    """The core: a rough block (polish 0), a cut jewel (1), a jewel lit from within (2)."""
    if polish == 0:
        pts = [(cx - r, cy + r * 0.3), (cx - r * 0.6, cy - r * 0.8), (cx + r * 0.5, cy - r * 0.9), (cx + r, cy - r * 0.1),
               (cx + r * 0.7, cy + r * 0.8), (cx - r * 0.4, cy + r)]
        lay = K.rock(pts, albedo=0.95, seed=7 + k.mat, cells=5, tilt=0.7, cracks=0.2, dome=12, mat=k.mat)
        if k.mat2 is not None:
            dark = lay.a & (K.XX + 0.5 > cx + 4 * np.sin((K.YY - cy) / 6))
            lay.put(dark, lay.v * 0.6 + 0.1, mat=k.mat2)
        return lay
    m = gem_mask(cx, cy, r)
    _, nx, ny, nz, n = K._sphere(cx, cy, r * 1.08)
    v = K.shade(n, 0.82, spec=1.0 + 0.5 * polish, shin=36, trans=0.5, amb=0.28 + 0.12 * polish)
    # The cut: a table on top lit bright, the facets below it a step darker.
    table = K.poly_mask(K._octagon(cx - r * 0.55, cy - r * 0.55, cx + r * 0.3, cy + r * 0.1, r * 0.22))
    v = np.where(table, np.maximum(v, 0.92), v)
    lower = m & (K.YY + 0.5 > cy + r * 0.35)
    v = np.where(lower, v * 0.8, v)
    lay = K.Layer(k.mat)
    lay.put(m, np.clip(v, 0, 1))
    if k.mat2 is not None:
        a = math.radians(24)
        X = nx * math.cos(a) + ny * math.sin(a)
        Y = -nx * math.sin(a) + ny * math.cos(a)
        up = X ** 2 + (Y + 0.5) ** 2 < 0.25
        down = X ** 2 + (Y - 0.5) ** 2 < 0.25
        dark = ((X > 0) & ~down) | up
        dark = np.where(X ** 2 + (Y + 0.5) ** 2 < 0.045, False, dark)
        dark = np.where(X ** 2 + (Y - 0.5) ** 2 < 0.045, True, dark)
        lay.put(m & dark, np.clip(v * 0.5 + 0.1, 0, 1), mat=k.mat2)
        lay.put(m & ~dark, np.clip(np.maximum(v, 0.55), 0, 1), mat=k.mat)
    if k.lotus:
        rr = np.hypot(K.XX + 0.5 - cx, K.YY + 0.5 - cy)
        th = np.arctan2(K.YY + 0.5 - cy, K.XX + 0.5 - cx)
        sw = (np.cos(2 * (th - 1.4 * np.log(rr + 1))) > 0.6) & (rr < r * 0.75)
        lay.v = np.where(sw & m, lay.v * 0.7, lay.v)
    if polish >= 2:
        # Lit from within: a star of light in the heart of it.
        glint = (K.line_mask([(cx - 6, cy - 2), (cx + 6, cy - 2)], 4) | K.line_mask([(cx, cy - 8), (cx, cy + 4)], 4)) & m
        lay.v[glint] = 1.0
    return lay


def cradle_front(c, k, cx, cy, r, rich):
    """What holds the jewel, in front of it: a cup of the grade's metal, its claws, a stem and a base."""
    if k.lotus:
        n = 4 if rich else 2
        for j in range(n):
            side = -1 if j % 2 == 0 else 1
            reach = 18 + 8 * (j // 2)
            tip = (cx + side * (r + reach * 0.6), cy + r * 0.2 - 4 * (j // 2))
            c.paste(K._gold(K._petal((cx + side * 4, cy + r + 6), tip, 9, 0.25 * side)), ghost=(side > 0 and rich))
        c.paste(K._gold([(cx - 9, cy + r + 4), (cx + 9, cy + r + 4), (cx + 7, cy + r + 12), (cx + 18, cy + r + 20), (cx - 18, cy + r + 20), (cx - 7, cy + r + 12)]))
        return
    metal = K.Layer(k.metal)
    alb = 0.7
    # The cup: a thin crescent holding the jewel's foot, two short claws at its rim.
    cup = K.ellipse_mask(cx, cy + r * 0.8, r * 0.85, r * 0.36) & ~K.ellipse_mask(cx, cy + r * 0.5, r * 0.78, r * 0.4)
    metal.put(cup, np.clip(K.shade(K.norm(np.stack([(K.XX - cx) / r, -0.3 * np.ones_like(K.XX), np.ones_like(K.XX)], -1)), alb, spec=0.9, shin=20), 0, 1))
    for side in (-1, 1):
        metal.put(K.line_mask([(cx + side * r * 0.82, cy + r * 0.62), (cx + side * r * 0.98, cy + r * 0.2)], 4), 0.85)
    # Stem and base; a second step and ornaments when rich.
    sy = cy + r + 2
    metal.facet([(cx - 5, sy), (cx + 5, sy), (cx + 5, sy + 8), (cx - 5, sy + 8)], K.norm([-0.3, -0.2, 0.9]), alb, spec=0.6, shin=16)
    metal.facet([(cx - 16, sy + 8), (cx + 16, sy + 8), (cx + 20, sy + 15), (cx - 20, sy + 15)], K.norm([-0.2, -0.6, 0.8]), alb, spec=0.8, shin=20)
    if rich:
        metal.facet([(cx - 24, sy + 15), (cx + 24, sy + 15), (cx + 28, sy + 21), (cx - 28, sy + 21)], K.norm([-0.1, -0.3, 0.95]), alb * 0.85, spec=0.6, shin=20)
        if k.curls:
            for side in (-1, 1):
                metal.put(K.ellipse_mask(cx + side * 30, sy + 12, 5, 5), 0.8)
    c.paste(metal)
    if rich and k.metal == 9:
        jewels = K.Layer(k.mat)
        for x in (cx - 12, cx + 12):
            jewels.put(K.ellipse_mask(x, sy + 18, 2.6, 2.6), 0.9)
        c.paste(jewels, line=False)


def halo(c, k, cx, cy, r, solid):
    if k.halo is None:
        return
    lay = K.Layer(k.halo)
    lay.put(K.ellipse_mask(cx, cy, r + 10, r + 10) & ~K.ellipse_mask(cx, cy, r + 5, r + 5), 0.8)
    c.paste(lay, line=False, ghost=not solid)


def rays(c, k, cx, cy, r):
    if k.halo is None or not k.rays:
        return
    for j in range(k.rays):
        ang = j * 2 * math.pi / k.rays - math.pi / 2
        far = r + (28 if j % 2 == 0 else 21)
        p0 = (cx + (r + 13) * math.cos(ang), cy + (r + 13) * math.sin(ang))
        p1 = (cx + far * math.cos(ang), cy + far * math.sin(ang))
        lay = K.Layer(k.halo)
        lay.put(K.line_mask([p0, p1], 4), 0.95)
        c.paste(lay)


def paste_core(c, lay, ghost):
    if not ghost:
        c.paste(lay)
        return
    far = lay.a & (K.XX + 0.5 > 72)
    g = K.Layer()
    g.v, g.m, g.a = lay.v.copy(), lay.m.copy(), far
    lay.a = lay.a & ~far
    c.paste(lay)
    c.paste(g, ghost=True)


def stage4(grade):
    """Khắc trận văn: a rough block of the grade's matter over a circle of runes, runes cut into it."""
    k = CORES[grade]
    c = K.Canvas()
    rune_circle(c, k)
    lay = core_layer(k, 64, 56, 26, 0)
    marks = K.line_mask([(50, 46), (56, 54), (50, 62)], 4) | K.line_mask([(70, 44), (76, 52), (70, 60)], 4) | K.line_mask([(58, 70), (70, 70)], 4)
    if k.runes:
        lay.put(marks & lay.a, 0.97, mat=k.runes)
    else:
        lay.v[marks & lay.a] = 0.15
    paste_core(c, lay, k.ghost)
    if grade:
        c.sparkle(108, 26, 5, mat=k.halo or 0)
    return c.image()


def stage5(grade):
    """Uẩn linh: the block cut into a jewel, set in its cradle, a breath of light round it."""
    k = CORES[grade]
    c = K.Canvas()
    cx, cy, r = 64, 50, 22
    halo(c, k, cx, cy, r, solid=False)
    paste_core(c, core_layer(k, cx, cy, r, 1), k.ghost)
    cradle_front(c, k, cx, cy, r, rich=False)
    if grade:
        c.sparkle(106, 22, 5, mat=k.halo or 0)
    return c.image()


def stage6(grade):
    """Thành hình: the treasure whole, sealed in its own light on a richer cradle, waiting to be opened."""
    k = CORES[grade]
    c = K.Canvas()
    cx, cy, r = 64, 46, 24
    rays(c, k, cx, cy, r)
    halo(c, k, cx, cy, r, solid=True)
    paste_core(c, core_layer(k, cx, cy, r, 2), k.ghost)
    cradle_front(c, k, cx, cy, r, rich=True)
    c.sparkle(16, 18, 6, mat=k.halo or 0)
    c.sparkle(114, 16, 5, mat=k.halo or 0)
    if grade >= 3:
        c.sparkle(116, 84, 4, mat=k.halo or 0)
        c.sparkle(12, 80, 4, mat=k.halo or 0)
    return c.image()


STAGES = [stage1, stage2, stage3, stage4, stage5, stage6]


def main():
    ims = [[f(t) for f in STAGES] for t in range(6)]
    if len(sys.argv) > 1:
        S = 192
        sheet = Image.new("RGB", (6 * (S + 12), 6 * (S + 12)), (238, 238, 232))
        for t in range(6):
            for s, im in enumerate(ims[t]):
                big = im.resize((S, S), Image.NEAREST)
                sheet.paste(big, (s * (S + 12), t * (S + 12)), big)
        sheet.save(sys.argv[1])
        return
    for old in range(1, 7):
        p = os.path.join(RES, "art_stage_%d.png" % old)
        if os.path.exists(p):
            os.remove(p)
    for t in range(6):
        for s, im in enumerate(ims[t]):
            im.save(os.path.join(RES, "art_stage_%d_%d.png" % (t, s + 1)))
    print("luyen bao")


if __name__ == "__main__":
    main()
