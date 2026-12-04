"""Icons (4.2.1): every icon of the app drawn as the Pháp bảo icon is drawn, the one the user holds as the
standard: pixel art on the 32 grid (128 px), each thing a shaded volume with a dark outline, a sparkle
or two, then shown in six greys. Simple and whole: one object, its light from the upper left.

    icart_<name>.png   the drawing in six greys (drawn as it is, on paper)
    ic_<name>.png      its silhouette in black on transparency (tinted white on black buttons)
    (the ten realm marks are the user's own drawings since 4.4; the ones here are only previewed)

    python tools/icon_art.py            writes them all into res/drawable-nodpi
    python tools/icon_art.py out.png    a preview sheet only
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import khoang_thach as K  # noqa: E402
import phap_bao as PB  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")
FONT = os.path.join(ROOT, "app", "src", "main", "res", "font", "bitter_title.ttf")

K.RAMPS[12] = [K._hex(c) for c in ["#4a3c30", "#7a654f", "#a99073", "#d3bd98", "#ecdfc2", "#fffaee"]]   # giấy
K.RAMPS[13] = [K._hex(c) for c in ["#1d4a3c", "#3a7a62", "#5fa688", "#8fcbae", "#c2ead6", "#f0fff6"]]   # ngọc bích, sáng
K.RAMPS[14] = [K._hex(c) for c in ["#3a2218", "#6b4030", "#a86e52", "#d99c78", "#f2c6a2", "#fff0e0"]]   # da
STONE, STEEL, RUBY, IRON, FIRE, CLOUD, NIGHT, QI, GOLD, PINK, WOOD, PAPER, JADE, SKIN = 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14
Z = np.zeros((K.N, K.N))


# --- Parts ------------------------------------------------------------------------------------------

def ball(c, x, y, r, mat, alb=0.9, spec=0.7, ghost=False, ry=None, line=True):
    ry = ry or r
    lay = K.Layer(mat)
    nx, ny = (K.XX + 0.5 - x) / r, (K.YY + 0.5 - y) / ry
    nz = np.sqrt(np.clip(1 - nx ** 2 - ny ** 2, 0, 1))
    n = K.norm(np.stack([nx, ny, nz + 1e-3], -1))
    lay.put(K.ellipse_mask(x, y, r, ry), np.clip(K.shade(n, alb, spec=spec, shin=18, amb=0.35), 0, 1))
    c.paste(lay, line=line, ghost=ghost)
    return lay


def face(c, pts, mat, n=(-0.3, -0.5, 0.8), alb=0.85, spec=0.4, line=True, ghost=False):
    lay = K.Layer(mat)
    lay.facet(pts, K.norm(list(n)), alb, spec=spec, shin=16)
    c.paste(lay, line=line, ghost=ghost)
    return lay


def block(c, x0, y0, x1, y1, d, mat, alb=0.85):
    """A box seen a little from above and the right: front, top and side."""
    lay = K.Layer(mat)
    lay.facet([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], K.norm([-0.1, -0.1, 1.0]), alb, spec=0.3, shin=12)
    lay.facet([(x0, y0), (x0 + d, y0 - d * 0.8), (x1 + d, y0 - d * 0.8), (x1, y0)], K.norm([-0.2, -0.9, 0.4]), alb, spec=0.4, shin=12)
    lay.facet([(x1, y0), (x1 + d, y0 - d * 0.8), (x1 + d, y1 - d * 0.8), (x1, y1)], K.norm([0.9, -0.1, 0.4]), alb, spec=0.2, shin=12)
    c.paste(lay)
    return lay


def stroke(c, pts, mat, v=0.85, w=4, line=True, ghost=False):
    lay = K.Layer(mat)
    lay.put(K.line_mask(pts, w), v)
    c.paste(lay, line=line, ghost=ghost)
    return lay


def ring(c, x, y, r, w, mat, v=0.8, ghost=False, ry=None, line=True):
    ry = ry or r
    lay = K.Layer(mat)
    lay.put(K.ellipse_mask(x, y, r, ry) & ~K.ellipse_mask(x, y, r - w, ry - w * ry / r), v)
    c.paste(lay, line=line, ghost=ghost)


def cloud(c, puffs, mat=CLOUD, ghost=False):
    lay = K.Layer(mat)
    for (x, y, rx, ry) in puffs:
        m = K.ellipse_mask(x, y, rx, ry)
        nx, ny = (K.XX + 0.5 - x) / rx, (K.YY + 0.5 - y) / ry
        nz = np.sqrt(np.clip(1 - nx ** 2 - ny ** 2, 0, 1))
        lay.put(m & ~lay.a, np.clip(K.shade(K.norm(np.stack([nx, ny, nz + 1e-3], -1)), 0.95, spec=0.2, shin=8, amb=0.45), 0, 1))
    c.paste(lay, ghost=ghost)


def roof(c, cx, y, w, h, mat=IRON, ridge=GOLD):
    """A roof with upturned eaves."""
    pts = [(cx - w, y + h), (cx - w * 0.82, y + h * 0.55), (cx - w * 0.5, y), (cx + w * 0.5, y), (cx + w * 0.82, y + h * 0.55),
           (cx + w, y + h), (cx + w * 0.7, y + h * 0.8), (cx - w * 0.7, y + h * 0.8)]
    face(c, pts, mat, n=(-0.2, -0.8, 0.6), alb=0.75, spec=0.5)
    if ridge is not None:
        stroke(c, [(cx - w * 0.5, y + 1), (cx + w * 0.5, y + 1)], ridge, 0.9, line=False)


def tongue(x, b, hh, ww, lean=0.0):
    return [(x - ww, b), (x - ww * 0.7, b - hh * 0.45), (x + lean * ww, b - hh), (x + ww * 0.55, b - hh * 0.5), (x + ww, b)]


def flame(c, x, b, h, w, mat=FIRE, lean=0.0):
    outer = K.Layer(mat)
    outer.put(K.poly_mask(tongue(x, b, h, w, lean)), 0.45)
    c.paste(outer)
    for f, v in ((0.68, 0.72), (0.38, 0.97)):
        inner = K.Layer(mat)
        inner.put(K.poly_mask(tongue(x, b, h * f, w * f * 0.9, lean)) & outer.a, v)
        c.paste(inner, line=False)


def text_mask(s, size, x, y):
    im = Image.new("L", (128, 128), 0)
    d = ImageDraw.Draw(im)
    d.text((x, y), s, fill=255, font=ImageFont.truetype(FONT, size))
    small = im.resize((K.N, K.N), Image.BOX)
    return np.array(small) >= 110


def figure(c, cx, cy, s, robe=STEEL, halo=None):
    """A cultivator sitting in meditation: legs crossed wide, sleeves joined, a light face, a bun of hair."""
    if halo is not None:
        ring(c, cx, cy - 18 * s, 26 * s, 4, halo, ghost=True, line=False)
    ball(c, cx, cy + 28 * s, 40 * s, robe, alb=0.65, ry=13 * s)
    face(c, [(cx - 26 * s, cy + 26 * s), (cx + 26 * s, cy + 26 * s), (cx + 14 * s, cy - 6 * s), (cx - 14 * s, cy - 6 * s)], robe, n=(-0.4, -0.3, 0.85), alb=0.85)
    face(c, [(cx - 12 * s, cy + 10 * s), (cx + 12 * s, cy + 10 * s), (cx + 8 * s, cy + 22 * s), (cx - 8 * s, cy + 22 * s)], CLOUD, alb=0.95, line=False)
    ball(c, cx, cy - 18 * s, 11 * s, SKIN, alb=1.0, spec=0.3)
    hair = K.Layer(NIGHT)
    hair.put(K.ellipse_mask(cx, cy - 22 * s, 11.5 * s, 8 * s) & (K.YY + 0.5 < cy - 22 * s), 0.3)
    c.paste(hair, line=False)
    ball(c, cx, cy - 32 * s, 5 * s, NIGHT, alb=0.5)


def sun(c, x, y, r, rays=8, mat=GOLD, ray_mat=None):
    for j in range(rays):
        a = j * 2 * math.pi / rays
        L = r + (12 if j % 2 == 0 else 8)
        stroke(c, [(x + (r + 4) * math.cos(a), y + (r + 4) * math.sin(a)), (x + L * math.cos(a), y + L * math.sin(a))], ray_mat or mat, 0.95)
    ball(c, x, y, r, mat, alb=1.0, spec=0.9)


def mountains(c, peaks, mat=STONE, snow=True):
    for (x, base, w, h) in peaks:
        lay = K.Layer(mat)
        lay.facet([(x - w, base), (x, base - h), (x, base)], K.norm([-0.6, -0.5, 0.6]), 0.95, spec=0.3, shin=12)
        lay.facet([(x, base - h), (x + w, base), (x, base)], K.norm([0.6, -0.3, 0.7]), 0.6, spec=0.2, shin=12)
        if snow:
            cap = K.poly_mask([(x - w * 0.28, base - h * 0.72), (x, base - h), (x + w * 0.28, base - h * 0.72), (x + w * 0.1, base - h * 0.66),
                               (x - w * 0.05, base - h * 0.74), (x - w * 0.15, base - h * 0.66)]) & lay.a
            lay.put(cap, 0.97, mat=CLOUD)
        c.paste(lay)


# --- The icons --------------------------------------------------------------------------------------

def ic_bequan():
    """Bế quan: the stone door of the quiet room shut, a talisman sealing it, qi turning within."""
    c = K.Canvas()
    block(c, 14, 30, 106, 118, 8, STONE, alb=0.8)
    face(c, [(28, 118), (28, 52), (36, 42), (64, 38), (84, 42), (92, 52), (92, 118)], STONE, n=(-0.1, -0.2, 1.0), alb=0.6)
    stroke(c, [(60, 44), (60, 118)], STONE, 0.25, line=False)
    for y in (64, 92):
        ball(c, 46, y, 3, IRON, line=False)
        ball(c, 74, y, 3, IRON, line=False)
    seal = K.Layer(GOLD)
    seal.facet([(50, 58), (70, 58), (70, 102), (50, 102)], K.norm([-0.2, -0.2, 0.95]), 1.0, spec=0.2, shin=8)
    c.paste(seal)
    stroke(c, [(56, 66), (64, 66), (58, 76), (64, 84), (56, 94)], RUBY, 0.5, line=False)
    ring(c, 102, 22, 10, 3, QI, ghost=True, line=False)
    c.sparkle(102, 22, 5, mat=QI)
    return c


def ic_bicanh():
    c = K.Canvas()
    rk = K.rock([(10, 116), (14, 60), (34, 26), (64, 14), (96, 24), (116, 56), (120, 116)], albedo=0.85, seed=5, cells=7, tilt=0.6, cracks=0.3, dome=14, mat=STONE)
    door = K.poly_mask([(42, 116), (42, 70), (50, 54), (64, 48), (78, 54), (86, 70), (86, 116)])
    rk.v[door & rk.a] = 0.08
    rk.v[K.ring(door) & rk.a] *= 0.7
    c.paste(rk)
    ring(c, 64, 82, 14, 4, QI, ghost=True, line=False)
    ball(c, 64, 82, 5, QI, alb=1.0, line=False)
    cloud(c, [(24, 114, 16, 7), (52, 118, 18, 6), (90, 116, 20, 7)])
    c.sparkle(108, 14, 5, mat=QI)
    return c


def ic_congphap():
    c = K.Canvas()
    face(c, [(30, 22), (98, 22), (98, 106), (30, 106)], PAPER, n=(-0.1, -0.2, 1.0), alb=0.95)
    for y in (40, 52, 64, 76):
        stroke(c, [(42, y), (84 if y != 64 else 72, y)], NIGHT, 0.3, line=False)
    face(c, [(70, 82), (84, 82), (84, 96), (70, 96)], RUBY, alb=0.85, line=False)
    for y in (18, 108):
        ball(c, 64, y, 40, WOOD, alb=0.85, ry=6)
        ball(c, 22, y, 6, GOLD, alb=0.95)
        ball(c, 106, y, 6, GOLD, alb=0.95)
    return c


def ic_dao_bach():
    c = K.Canvas()
    for x in (40, 64, 88):
        face(c, [(x - 5, 96), (x + 5, 96), (x + 3, 118), (x - 3, 118)], GOLD, alb=0.6)
    ring(c, 22, 62, 9, 4, GOLD, v=0.75)
    ring(c, 106, 62, 9, 4, GOLD, v=0.75)
    ball(c, 64, 78, 40, GOLD, alb=0.72, ry=26)
    face(c, [(26, 54), (102, 54), (98, 62), (30, 62)], GOLD, alb=0.9, spec=0.8)
    stroke(c, [(38, 80), (90, 80)], GOLD, 0.35, line=False)
    for (x, ph) in ((50, 0), (66, 2), (82, 1)):
        stroke(c, [(x + 4 * math.sin((y + ph * 8) / 6), y) for y in range(46, 14, -4)], CLOUD, 0.95, ghost=True)
    return c


def ic_dao_phap():
    c = K.Canvas()
    sun(c, 64, 64, 30, rays=8, mat=GOLD)
    lay = K.Layer(GOLD)
    oct_ = K.poly_mask(K._octagon(40, 40, 88, 88, 14))
    lay.put(oct_, 0.8)
    c.paste(lay)
    ball(c, 64, 64, 14, QI, alb=1.0, spec=1.0)
    for (x0, y0, x1, y1) in ((50, 44, 78, 44), (50, 84, 78, 84), (44, 52, 44, 76), (84, 52, 84, 76)):
        stroke(c, [(x0, y0), (x1, y1)], NIGHT, 0.25, line=False)
    return c


def ic_dao_than():
    c = K.Canvas()
    for j in range(5):
        a = math.pi * (1.15 + 0.175 * j)
        stroke(c, [(64 + 40 * math.cos(a), 70 + 40 * math.sin(a)), (64 + 54 * math.cos(a), 70 + 54 * math.sin(a))], QI, 0.9)
    eye = K.Layer(CLOUD)
    em = K.poly_mask([(14, 72)] + [(64 + 50 * math.cos(t), 72 - 24 * math.sin(t)) for t in np.linspace(0, math.pi, 12)][::-1][1:] +
                     [(64 + 50 * math.cos(t), 72 + 24 * math.sin(t)) for t in np.linspace(math.pi, 0, 12)][1:])
    eye.put(em, 0.95)
    c.paste(eye)
    ball(c, 64, 72, 18, QI, alb=0.95, spec=1.0)
    ball(c, 64, 72, 8, NIGHT, alb=0.4, line=False)
    c.dot(58, 66, 1.0, CLOUD)
    return c


def ic_dao_the():
    c = K.Canvas()
    pts = [(64, 10), (106, 24), (100, 80), (64, 118), (28, 80), (22, 24)]
    face(c, pts, IRON, n=(-0.3, -0.4, 0.85), alb=0.85, spec=0.6)
    inner = [(64, 24), (92, 34), (88, 76), (64, 102), (40, 76), (36, 34)]
    face(c, inner, GOLD, n=(-0.2, -0.3, 0.9), alb=0.85, spec=0.9)
    for y in (46, 60, 74):
        stroke(c, [(48, y), (80, y)], IRON, 0.35, line=False)
    stroke(c, [(64, 28), (64, 98)], IRON, 0.5, line=False)
    for (x, y) in ((30, 30), (98, 30), (64, 112)):
        ball(c, x, y, 3.5, GOLD, line=False)
    return c


def ic_daohieu():
    """Đạo hiệu: a jade token on a cord, framed in gold, a star cut in it, a tassel below."""
    c = K.Canvas()
    stroke(c, [(64, 4), (64, 22)], WOOD, 0.7)
    ball(c, 64, 6, 5, GOLD)
    face(c, K._octagon(28, 18, 100, 98, 17), GOLD, n=(-0.3, -0.4, 0.85), alb=0.6, spec=0.7)
    jade = K.Layer(JADE)
    jade.facet(K._octagon(36, 26, 92, 90, 12), K.norm([-0.3, -0.4, 0.85]), 0.62, spec=0.6, shin=24)
    jade.stroke([(42, 36), (52, 30)], 0.95, 4)
    c.paste(jade)
    star = [(64, 38), (69, 53), (84, 58), (69, 63), (64, 78), (59, 63), (44, 58), (59, 53)]
    face(c, star, RUBY, alb=0.7, spec=0.8, line=False)
    stroke(c, [(64, 98), (64, 104)], RUBY, 0.6)
    face(c, [(56, 104), (72, 104), (76, 124), (52, 124)], RUBY, alb=0.8)
    return c


def ic_daolo():
    c = K.Canvas()
    mountains(c, [(64, 112, 58, 92)])
    path = [(40, 112), (70, 98), (48, 84), (72, 68), (56, 54), (64, 36)]
    stroke(c, path, PAPER, 0.98, w=8)
    face(c, [(56, 30), (72, 30), (72, 38), (56, 38)], RUBY, alb=0.9)
    roof(c, 64, 22, 14, 8)
    c.sparkle(64, 8, 6, mat=GOLD)
    cloud(c, [(22, 112, 16, 7), (104, 110, 18, 8)])
    return c


def ic_dongphu():
    """A cave dwelling: a round moon door cut into the mountain, an eave over it, a lamp."""
    c = K.Canvas()
    mountains(c, [(36, 118, 38, 64), (82, 118, 48, 100)])
    ring(c, 64, 92, 24, 6, STONE, v=0.95)
    door = K.Layer(WOOD)
    door.put(K.ellipse_mask(64, 92, 18, 18), 0.6)
    door.put(K.line_mask([(64, 74), (64, 110)], 4), 0.3)
    c.paste(door)
    ball(c, 58, 94, 2.5, GOLD, line=False)
    ball(c, 70, 94, 2.5, GOLD, line=False)
    roof(c, 64, 58, 30, 12)
    ball(c, 98, 76, 5, FIRE, alb=1.0)
    stroke(c, [(98, 66), (98, 71)], WOOD, 0.5, line=False)
    return c


def ic_font():
    c = K.Canvas()
    face(c, [(14, 20), (114, 20), (114, 108), (14, 108)], PAPER, n=(-0.1, -0.2, 1.0), alb=0.95)
    lay = K.Layer(NIGHT)
    lay.put(text_mask("Aa", 78, 18, 6), 0.3)
    c.paste(lay, line=False)
    stroke(c, [(24, 98), (104, 98)], RUBY, 0.7, line=False)
    return c


def ic_forge():
    c = K.Canvas()
    for x in (34, 94):
        face(c, [(x - 5, 100), (x + 5, 100), (x + 4, 120), (x - 4, 120)], IRON, alb=0.6)
    block(c, 22, 44, 98, 104, 10, IRON, alb=0.8)
    face(c, [(40, 104), (40, 76), (48, 64), (60, 62), (72, 64), (80, 76), (80, 104)], NIGHT, alb=0.3, line=True)
    flame(c, 60, 104, 36, 18)
    roof(c, 64, 28, 46, 16, mat=IRON, ridge=GOLD)
    for (x, ph) in ((58, 0), (74, 1)):
        stroke(c, [(x + 4 * math.sin((y + ph * 8) / 6), y) for y in range(26, 2, -4)], CLOUD, 0.9, ghost=True)
    return c


def ic_home():
    c = K.Canvas()
    block(c, 26, 60, 94, 114, 8, PAPER, alb=0.95)
    face(c, [(50, 114), (50, 80), (70, 80), (70, 114)], WOOD, alb=0.75)
    ball(c, 65, 98, 2.5, GOLD, line=False)
    roof(c, 64, 28, 54, 34)
    return c


def ic_library():
    c = K.Canvas()
    face(c, [(10, 112), (118, 112), (118, 120), (10, 120)], WOOD, alb=0.75)
    for (x, w, h, mat) in ((18, 22, 84, RUBY), (42, 20, 92, STEEL), (64, 18, 78, JADE)):
        block(c, x, 112 - h, x + w, 112, 4, mat, alb=0.85)
        stroke(c, [(x + 4, 112 - h + 12), (x + w - 4, 112 - h + 12)], GOLD, 0.9, line=False)
        stroke(c, [(x + 4, 104), (x + w - 4, 104)], GOLD, 0.9, line=False)
    book = K.Layer(GOLD)
    book.facet([(86, 112), (104, 36), (122, 40), (104, 112)], K.norm([0.2, -0.3, 0.9]), 0.75, spec=0.7, shin=16)
    c.paste(book)
    return c


def ic_linhgioi():
    c = K.Canvas()
    rk = K.rock([(18, 70), (110, 70), (92, 92), (70, 118), (52, 110), (36, 90)], albedo=0.7, seed=3, cells=6, tilt=0.6, cracks=0.3, dome=10, mat=STONE)
    c.paste(rk)
    face(c, [(18, 70), (110, 70), (104, 76), (24, 76)], JADE, alb=0.8)
    mountains(c, [(52, 72, 30, 50), (80, 72, 26, 36)])
    cloud(c, [(14, 84, 12, 6), (116, 86, 12, 6), (64, 124, 16, 5)], ghost=False)
    c.sparkle(108, 18, 6, mat=QI)
    c.sparkle(20, 26, 4, mat=QI)
    return c


def ic_more():
    c = K.Canvas()
    for x in (28, 64, 100):
        ball(c, x, 64, 12, JADE, alb=0.95, spec=1.0)
    return c


def ic_nienky():
    c = K.Canvas()
    face(c, [(18, 26), (110, 26), (110, 114), (18, 114)], PAPER, n=(-0.1, -0.2, 1.0), alb=0.95)
    face(c, [(18, 26), (110, 26), (110, 46), (18, 46)], RUBY, alb=0.85)
    for x in (40, 88):
        ring(c, x, 22, 7, 3, STEEL, v=0.85)
    moon = K.Layer(GOLD)
    moon.put(K.ellipse_mask(48, 80, 20, 20) & ~K.ellipse_mask(58, 74, 17, 17), 0.95)
    c.paste(moon)
    for (x, y) in ((80, 62), (96, 62), (80, 80), (96, 80), (80, 98), (96, 98)):
        face(c, [(x - 5, y - 5), (x + 5, y - 5), (x + 5, y + 5), (x - 5, y + 5)], NIGHT, alb=0.4, line=False)
    return c


def ic_page():
    c = K.Canvas()
    face(c, [(26, 12), (86, 12), (104, 30), (104, 116), (26, 116)], PAPER, n=(-0.1, -0.2, 1.0), alb=0.95)
    face(c, [(86, 12), (86, 30), (104, 30)], PAPER, n=(0.5, 0.4, 0.7), alb=0.7)
    for y in (42, 56, 70, 84, 98):
        stroke(c, [(38, y), (92 if y != 98 else 70, y)], NIGHT, 0.3, line=False)
    return c


def ic_refresh():
    c = K.Canvas()
    for (a0, a1) in ((1.08, 1.86), (0.08, 0.86)):
        pts = [(64 + 40 * math.cos(math.pi * t), 64 + 40 * math.sin(math.pi * t)) for t in np.linspace(a0, a1, 18)]
        stroke(c, pts, JADE, 0.8, w=12)
        tip = pts[-1]
        ang = math.pi * a1 + math.pi / 2
        px, py = math.cos(ang - math.pi / 2), math.sin(ang - math.pi / 2)
        head = [(tip[0] + 16 * math.cos(ang), tip[1] + 16 * math.sin(ang)), (tip[0] + 14 * px - 2 * math.cos(ang), tip[1] + 14 * py - 2 * math.sin(ang)),
                (tip[0] - 14 * px - 2 * math.cos(ang), tip[1] - 14 * py - 2 * math.sin(ang))]
        face(c, head, JADE, alb=0.95)
    c.sparkle(64, 64, 8, mat=GOLD)
    return c


def ic_settings():
    c = K.Canvas()
    lay = K.Layer(STEEL)
    th = np.arctan2(K.YY + 0.5 - 64, K.XX + 0.5 - 64)
    rr = np.hypot(K.XX + 0.5 - 64, K.YY + 0.5 - 64)
    teeth = (np.cos(8 * th) > 0.1) & (rr < 54)
    m = ((rr < 42) | teeth) & (rr >= 0)
    n = K.norm(np.stack([(K.XX - 64) / 60, (K.YY - 64) / 60, np.ones_like(K.XX)], -1))
    lay.put(m, np.clip(K.shade(n, 0.85, spec=0.8, shin=20, amb=0.35), 0, 1))
    lay.a &= ~(rr < 14)
    c.paste(lay)
    ring(c, 64, 64, 26, 4, STEEL, v=0.45, line=False)
    return c


def ic_thiendinh():
    c = K.Canvas()
    cloud(c, [(20, 112, 18, 8), (64, 116, 24, 8), (108, 112, 18, 8)])
    face(c, [(26, 104), (102, 104), (106, 114), (22, 114)], PAPER, alb=0.85)
    block(c, 34, 76, 94, 104, 4, RUBY, alb=0.8)
    for x in (44, 60, 76):
        face(c, [(x, 80), (x + 6, 80), (x + 6, 104), (x, 104)], GOLD, alb=0.85, line=False)
    roof(c, 64, 60, 50, 18)
    block(c, 44, 46, 84, 62, 3, RUBY, alb=0.8)
    roof(c, 64, 30, 36, 16)
    roof(c, 64, 10, 22, 14)
    stroke(c, [(64, 2), (64, 10)], GOLD, 0.95)
    return c


def ic_thienkiep():
    c = K.Canvas()
    cloud(c, [(34, 46, 24, 18), (62, 36, 28, 24), (92, 48, 24, 18), (64, 58, 44, 12)], mat=NIGHT)
    bolt = [(66, 60), (48, 92), (62, 92), (50, 124), (84, 82), (68, 82), (80, 60)]
    face(c, bolt, GOLD, alb=1.0, spec=1.0)
    for (x, y) in ((28, 76), (36, 96), (96, 76), (104, 96)):
        stroke(c, [(x, y), (x - 4, y + 10)], QI, 0.85, line=False)
    return c


def ic_tiendo():
    c = K.Canvas()
    sun(c, 64, 70, 16, rays=8)
    for x in (24, 92):
        face(c, [(x, 40), (x + 12, 40), (x + 12, 110), (x, 110)], RUBY, alb=0.85)
    face(c, [(14, 40), (114, 40), (114, 48), (14, 48)], WOOD, alb=0.8)
    roof(c, 64, 12, 60, 26)
    cloud(c, [(20, 114, 18, 8), (64, 118, 26, 7), (108, 114, 18, 8)])
    return c


def ic_toc():
    c = K.Canvas()
    for y in (30, 64, 98):
        ball(c, 22, y, 9, JADE, alb=0.95)
        face(c, [(42, y - 6), (112, y - 6), (112, y + 6), (42, y + 6)], PAPER, n=(-0.1, -0.3, 0.95), alb=0.9)
    return c


def ic_tongmon():
    c = K.Canvas()
    for x in (22, 94):
        face(c, [(x, 48), (x + 12, 48), (x + 12, 116), (x, 116)], RUBY, alb=0.85)
        face(c, [(x - 4, 112), (x + 16, 112), (x + 16, 120), (x - 4, 120)], STONE, alb=0.8)
    face(c, [(12, 50), (116, 50), (116, 58), (12, 58)], WOOD, alb=0.8)
    face(c, [(44, 58), (84, 58), (84, 76), (44, 76)], GOLD, alb=0.9, spec=0.8)
    stroke(c, [(52, 67), (76, 67)], NIGHT, 0.3, line=False)
    roof(c, 64, 18, 62, 30)
    return c


def ic_tuvi():
    c = K.Canvas()
    sun(c, 94, 32, 14, rays=8)
    mountains(c, [(42, 116, 40, 74), (86, 116, 36, 54)])
    cloud(c, [(22, 112, 16, 7), (64, 118, 22, 6), (108, 114, 16, 7)])
    return c


ICONS = {
    "bequan": ic_bequan, "bicanh": ic_bicanh, "congphap": ic_congphap, "dao_bach": ic_dao_bach, "dao_phap": ic_dao_phap,
    "dao_than": ic_dao_than, "dao_the": ic_dao_the, "daohieu": ic_daohieu, "daolo": ic_daolo, "dongphu": ic_dongphu,
    "font": ic_font, "forge": ic_forge, "home": ic_home, "library": ic_library, "linhgioi": ic_linhgioi, "more": ic_more,
    "nienky": ic_nienky, "page": ic_page, "refresh": ic_refresh, "settings": ic_settings, "thiendinh": ic_thiendinh,
    "thienkiep": ic_thienkiep, "tiendo": ic_tiendo, "toc": ic_toc, "tongmon": ic_tongmon, "tuvi": ic_tuvi,
}


def sword_only():
    """Đạo kiếm: the Pháp bảo's sword, without its cloud, a slash of qi behind it."""
    c = K.Canvas()
    qi = K.Layer(QI)
    qi.put(K.line_mask([(16 + 40 * (1 - math.cos(t)), 40 - 36 * math.sin(t)) for t in np.linspace(0.2, 1.4, 14)], 8), 0.75)
    c.paste(qi, line=False, ghost=True)
    blade = K.Layer(STEEL)
    blade.facet([PB.at(0.27, -9), PB.at(0.9, -7), PB.at(1.0, 0), PB.at(0.27, 0)], K.norm([-0.5, -0.6, 0.65]), 0.95, spec=1.1, shin=30)
    blade.facet([PB.at(0.27, 0), PB.at(1.0, 0), PB.at(0.9, 7), PB.at(0.27, 9)], K.norm([0.55, 0.4, 0.7]), 0.55, spec=0.8, shin=30)
    blade.stroke([PB.at(0.3, 0), PB.at(0.96, 0)], 1.0, 4)
    c.paste(blade)
    grip = K.Layer(WOOD)
    grip.facet([PB.at(0.04, -6), PB.at(0.21, -6), PB.at(0.21, 6), PB.at(0.04, 6)], K.norm([-0.2, -0.3, 0.9]), 0.7, spec=0.3, shin=10)
    c.paste(grip)
    gold = K.Layer(GOLD)
    gold.facet([PB.at(0.2, -22), PB.at(0.27, -16), PB.at(0.27, 16), PB.at(0.2, 22), PB.at(0.23, 0)], K.norm([-0.3, -0.5, 0.8]), 0.95, spec=1.0, shin=24)
    px, py = PB.at(0.0, 0)
    gold.put(K.ellipse_mask(px, py, 7, 7), 0.85)
    c.paste(gold)
    c.sparkle(108, 46, 6, mat=QI)
    return c


# --- The realm marks --------------------------------------------------------------------------------
# 4.3: drawn on a 64 grid (twice as fine as the other icons), with more to them: the user found the
# 32-grid marks too plain. The ideas stay.

class grid:
    """Draw on another grid for a while (the engine's globals), then go back."""
    def __init__(self, n):
        self.n = n

    def __enter__(self):
        self.old = (K.N, K.SP, K.SCALE, K.YY, K.XX)
        K.N = self.n
        K.SP = 128 / self.n
        K.SCALE = 128 // self.n
        K.YY, K.XX = (np.mgrid[0:K.N, 0:K.N] * K.SP + (K.SP - 1) / 2).astype(float)

    def __exit__(self, *a):
        K.N, K.SP, K.SCALE, K.YY, K.XX = self.old


def motes(c, pts, mat=QI):
    for (x, y) in pts:
        c.dot(x, y, 0.85, mat)


def petals(c, cx, base, ring_, n, length, width, mat=PINK, ghost=False):
    """A row of lotus petals fanned from a base point."""
    for j in range(n):
        f = j / (n - 1) if n > 1 else 0.5
        ang = math.pi * (1.05 + 0.9 * f)
        tip = (cx + length * math.cos(ang) * ring_, base + length * math.sin(ang))
        lay = K._gold(K._petal((cx + (f - 0.5) * 10, base), tip, width, 0.12 * (1 if tip[0] > cx else -1)))
        if mat != GOLD:
            lay.m[lay.a] = mat
        c.paste(lay, ghost=ghost)


def realm0():
    """Luyện Khí: qi drawn in from all round, two streams turning to a bright heart."""
    c = K.Canvas()
    ring(c, 64, 64, 58, 3, QI, ghost=True, line=False)
    for ph, mat, v in ((0.0, QI, 0.8), (math.pi, CLOUD, 0.95)):
        lay = K.Layer(mat)
        for t in np.linspace(0, 1, 160):
            ang = ph - t * 3.2 * math.pi
            r = 12 + 44 * t
            w = 7 - 5 * t
            lay.put(K.ellipse_mask(64 + r * math.cos(ang), 64 + r * math.sin(ang), w, w) & ~lay.a, np.full((K.N, K.N), v - 0.3 * t))
        c.paste(lay)
    ball(c, 64, 64, 12, QI, alb=1.0, spec=1.0)
    c.sparkle(64, 64, 6, mat=CLOUD)
    motes(c, [(16, 30), (112, 24), (104, 108), (22, 104), (60, 6), (122, 70)])
    return c


def realm1():
    """Trúc Cơ: the foundation laid: a stone altar of three steps, a pillar of jade on it, light rising."""
    c = K.Canvas()
    for j in range(7):
        a = math.pi * (1.1 + 0.8 * j / 6)
        stroke(c, [(64 + 30 * math.cos(a), 44 + 30 * math.sin(a)), (64 + 46 * math.cos(a), 44 + 46 * math.sin(a))], GOLD, 0.9, w=3)
    cloud(c, [(16, 118, 14, 6), (112, 118, 14, 6)])
    block(c, 10, 104, 110, 118, 6, STONE, alb=0.75)
    block(c, 22, 92, 98, 104, 5, STONE, alb=0.82)
    block(c, 34, 80, 86, 92, 4, STONE, alb=0.9)
    for x in (20, 44, 68, 92):
        stroke(c, [(x, 106), (x, 116)], STONE, 0.4, w=2, line=False)
    block(c, 48, 30, 72, 80, 6, JADE, alb=0.95)
    face(c, [(52, 38), (68, 38), (68, 72), (52, 72)], JADE, n=(0.2, 0.2, 0.95), alb=0.65, line=False)
    stroke(c, [(60, 42), (60, 68)], GOLD, 0.95, w=3, line=False)
    stroke(c, [(55, 50), (65, 50)], GOLD, 0.95, w=3, line=False)
    stroke(c, [(55, 60), (65, 60)], GOLD, 0.95, w=3, line=False)
    c.sparkle(64, 16, 8, mat=GOLD)
    return c


def realm2():
    """Kim Đan: the golden pill, a ring of qi round it, flames of light, sparks."""
    c = K.Canvas()
    for j in range(16):
        a = j * math.pi / 8
        L = 50 if j % 2 == 0 else 42
        stroke(c, [(64 + 32 * math.cos(a), 64 + 32 * math.sin(a)), (64 + L * math.cos(a), 64 + L * math.sin(a))], GOLD, 0.95 if j % 2 == 0 else 0.7, w=4 if j % 2 == 0 else 3)
    ring(c, 64, 64, 46, 3, FIRE, ghost=True, line=False)
    back = K.Layer(QI)
    back.put(K.ellipse_mask(64, 66, 40, 11) & ~K.ellipse_mask(64, 66, 34, 7) & (K.YY + 0.5 < 66), 0.85)
    c.paste(back)
    ball(c, 64, 64, 26, GOLD, alb=1.0, spec=1.1)
    band = K.Layer(GOLD)
    band.put(K.ellipse_mask(64, 64, 26, 26) & (np.abs(K.YY + 0.5 - 70 - 0.25 * (K.XX - 64)) < 3), 0.55)
    c.paste(band, line=False)
    front = K.Layer(QI)
    front.put(K.ellipse_mask(64, 66, 40, 11) & ~K.ellipse_mask(64, 66, 34, 7) & (K.YY + 0.5 >= 66), 0.95)
    c.paste(front)
    c.sparkle(52, 52, 5, mat=CLOUD)
    c.sparkle(108, 20, 6, mat=GOLD)
    c.sparkle(18, 108, 5, mat=GOLD)
    return c


def realm3():
    """Nguyên Anh: the infant spirit sitting in a lotus, a halo behind."""
    c = K.Canvas()
    ring(c, 64, 52, 34, 3, GOLD, ghost=True, line=False)
    for j in range(8):
        a = -math.pi / 2 + (j - 3.5) * 0.32
        stroke(c, [(64 + 38 * math.cos(a), 52 + 38 * math.sin(a)), (64 + 46 * math.cos(a), 52 + 46 * math.sin(a))], GOLD, 0.85, w=3)
    petals(c, 64, 108, 1.15, 5, 40, 11)
    figure(c, 64, 70, 0.72, robe=CLOUD)
    petals(c, 64, 112, 0.85, 4, 30, 10)
    face(c, [(40, 112), (88, 112), (80, 122), (48, 122)], JADE, alb=0.8)
    c.sparkle(104, 18, 6, mat=GOLD)
    return c


def realm4():
    """Hóa Thần: the spirit become a flame of qi, three tongues, on a golden lotus seat."""
    c = K.Canvas()
    ring(c, 64, 58, 50, 3, QI, ghost=True, line=False)
    flame(c, 44, 100, 56, 18, mat=QI, lean=-0.4)
    flame(c, 84, 100, 56, 18, mat=QI, lean=0.4)
    flame(c, 64, 104, 92, 26, mat=QI)
    ball(c, 64, 70, 7, CLOUD, alb=1.0, line=False)
    petals(c, 64, 106, 1.2, 5, 30, 9, mat=GOLD)
    face(c, [(34, 104), (94, 104), (86, 120), (42, 120)], GOLD, alb=0.85, spec=0.9)
    stroke(c, [(42, 112), (86, 112)], GOLD, 0.5, w=2, line=False)
    motes(c, [(20, 36), (108, 28), (114, 80), (14, 84)])
    return c


def realm5():
    """Luyện Hư: the void: a dark sphere holding stars, a moon going round it, a ring there and not."""
    c = K.Canvas()
    ring(c, 64, 64, 58, 3, QI, ghost=True, line=False)
    m, nx, ny, nz, n = K._sphere(64, 64, 38)
    lay = K.Layer(NIGHT)
    v = K.shade(n, 0.55, spec=0.6, shin=30, amb=0.25) + 0.25 * (1 - nz) ** 4
    lay.put(m, np.clip(v, 0, 1))
    c.paste(lay)
    for (x, y) in ((50, 50), (72, 44), (80, 70), (56, 78), (64, 60), (44, 66), (76, 56)):
        c.dot(x, y, 0.95, QI)
    orbit = K.Layer(QI)
    orbit.put(K.ellipse_mask(64, 64, 56, 15) & ~K.ellipse_mask(64, 64, 52, 12) & ~(m & (K.YY + 0.5 < 64)), 0.8)
    c.paste(orbit, line=False, ghost=True)
    moon = K.Layer(CLOUD)
    moon.put(K.ellipse_mask(108, 26, 10, 10) & ~K.ellipse_mask(113, 21, 9, 9), 0.95)
    c.paste(moon)
    c.sparkle(22, 20, 5, mat=QI)
    return c


def realm6():
    """Hợp Thể: body and spirit as one: the Thái Cực, the eight trigrams round it."""
    c = K.Canvas()
    for j in range(8):
        a = j * math.pi / 4 - math.pi / 2
        cx, cy = 64 + 54 * math.cos(a), 64 + 54 * math.sin(a)
        tx, ty = -math.sin(a), math.cos(a)
        for k0 in range(3):
            r = 54 - 6 + k0 * 5
            px, py = 64 + r * math.cos(a), 64 + r * math.sin(a)
            broken = (j >> k0) & 1
            if broken:
                stroke(c, [(px - 7 * tx, py - 7 * ty), (px - 2 * tx, py - 2 * ty)], NIGHT, 0.3, w=3, line=False)
                stroke(c, [(px + 2 * tx, py + 2 * ty), (px + 7 * tx, py + 7 * ty)], NIGHT, 0.3, w=3, line=False)
            else:
                stroke(c, [(px - 7 * tx, py - 7 * ty), (px + 7 * tx, py + 7 * ty)], NIGHT, 0.3, w=3, line=False)
    m, nx, ny, nz, n = K._sphere(64, 64, 34)
    a = math.radians(24)
    X = nx * math.cos(a) + ny * math.sin(a)
    Y = -nx * math.sin(a) + ny * math.cos(a)
    up = X ** 2 + (Y + 0.5) ** 2 < 0.25
    down = X ** 2 + (Y - 0.5) ** 2 < 0.25
    dark = ((X > 0) & ~down) | up
    dark = np.where(X ** 2 + (Y + 0.5) ** 2 < 0.045, False, dark)
    dark = np.where(X ** 2 + (Y - 0.5) ** 2 < 0.045, True, dark)
    v = K.shade(n, 0.85, spec=0.9, shin=60, amb=0.3)
    lay = K.Layer()
    lay.put(m & dark, np.clip(v * 0.5 + 0.1, 0, 1), mat=NIGHT)
    lay.put(m & ~dark, np.clip(np.maximum(v, 0.55), 0, 1), mat=CLOUD)
    c.paste(lay)
    return c


def realm7():
    """Đại Thừa: the wheel of the great vehicle in gold: rim, eight spokes ending in knobs, a lotus hub."""
    c = K.Canvas()
    for j in range(8):
        a = j * math.pi / 4 + math.pi / 8
        stroke(c, [(64 + 46 * math.cos(a), 64 + 46 * math.sin(a)), (64 + 56 * math.cos(a), 64 + 56 * math.sin(a))], FIRE, 0.85, w=3, ghost=True, line=False)
    ring(c, 64, 64, 44, 8, GOLD, v=0.9)
    ring(c, 64, 64, 34, 3, GOLD, v=0.6, line=False)
    for j in range(8):
        a = j * math.pi / 4
        stroke(c, [(64 + 12 * math.cos(a), 64 + 12 * math.sin(a)), (64 + 36 * math.cos(a), 64 + 36 * math.sin(a))], GOLD, 0.8, w=4)
        ball(c, 64 + 50 * math.cos(a), 64 + 50 * math.sin(a), 6, GOLD, alb=1.0, spec=1.0)
    for j in range(8):
        a = j * math.pi / 4 + math.pi / 8
        lay = K._gold(K._petal((64, 64), (64 + 15 * math.cos(a), 64 + 15 * math.sin(a)), 5, 0))
        c.paste(lay)
    ball(c, 64, 64, 7, RUBY, alb=1.0, spec=1.0)
    return c


def realm8():
    """Phi Thăng: through the thunder cloud, a beam of light rising, a bolt striking down."""
    c = K.Canvas()
    stroke(c, [(64, 126), (64, 2)], QI, 0.95, w=20, ghost=True, line=False)
    stroke(c, [(64, 126), (64, 2)], CLOUD, 1.0, w=6, line=False)
    cloud(c, [(22, 74, 20, 13), (46, 64, 22, 18), (82, 64, 22, 18), (106, 74, 20, 13), (64, 80, 46, 10)], mat=NIGHT)
    face(c, [(76, 80), (58, 104), (70, 104), (58, 126), (92, 96), (78, 96), (90, 80)], GOLD, alb=1.0, spec=1.0)
    face(c, [(34, 82), (26, 98), (32, 98), (26, 112), (40, 94), (34, 94), (40, 82)], GOLD, alb=0.9, spec=0.8)
    c.sparkle(64, 16, 9, mat=GOLD)
    motes(c, [(52, 34), (78, 26), (58, 46), (72, 48)], mat=CLOUD)
    return c


def realm9():
    """Tiên nhân: a star of light over the clouds, its halo and rays, a palace of the immortals far off."""
    c = K.Canvas()
    for j in range(12):
        a = j * math.pi / 6
        L = 58 if j % 2 == 0 else 50
        stroke(c, [(64 + 40 * math.cos(a), 46 + 40 * math.sin(a)), (64 + L * math.cos(a), 46 + L * math.sin(a))], GOLD, 0.9, w=3)
    ring(c, 64, 46, 34, 3, GOLD, ghost=True, line=False)
    star = [(64, 6), (72, 36), (102, 46), (72, 56), (64, 86), (56, 56), (26, 46), (56, 36)]
    face(c, star, GOLD, alb=1.0, spec=1.0)
    small = [(64, 26), (68, 42), (84, 46), (68, 50), (64, 66), (60, 50), (44, 46), (60, 42)]
    face(c, small, CLOUD, alb=1.0, spec=0.6, line=False)
    cloud(c, [(22, 104, 22, 11), (60, 100, 28, 14), (100, 106, 24, 11), (64, 116, 48, 8)])
    return c


REALMS = [realm0, realm1, realm2, realm3, realm4, realm5, realm6, realm7, realm8, realm9]


def grey(im):
    """4.5: icons keep their colours (the app's chibi style); e-ink shows them in its own greys."""
    return im


def silhouette(im):
    sil = Image.new("RGBA", im.size, (0, 0, 0, 0))
    sil.putalpha(im.getchannel("A"))
    return sil


def build():
    out = {}
    for name, f in ICONS.items():
        im = f().image()
        out["icart_" + name] = grey(im)
        out["ic_" + name] = silhouette(im)
    for name, im in (("dao_kiem", sword_only().image()), ("phapbao", PB.art())):
        out["icart_" + name] = grey(im)
        out["ic_" + name] = silhouette(im)
    # 4.4: the realm marks (realm_0 … realm_9) are the user's own drawings, used as they are; the
    # realm functions here are kept only for the preview with a path argument.
    if len(sys.argv) > 1:
        with grid(64):
            for i, f in enumerate(REALMS):
                out["realm_%d" % i] = grey(f().image())
    return out


def main():
    out = build()
    if len(sys.argv) > 1:
        arts = [k for k in sorted(out) if not k.startswith("ic_")]
        cols = 10
        S = 128
        sheet = Image.new("RGB", (cols * (S + 10), ((len(arts) + cols - 1) // cols) * (S + 66)), (255, 255, 255))
        for i, k in enumerate(arts):
            x, y = (i % cols) * (S + 10), (i // cols) * (S + 66)
            sheet.paste(out[k], (x, y), out[k])
            small = out[k].resize((48, 48), Image.LANCZOS)
            sheet.paste(small, (x + 40, y + S + 6), small)
        sheet.save(sys.argv[1])
        return
    for k, im in out.items():
        im.save(os.path.join(RES, k + ".png"))
    print(len(out), "icons")


if __name__ == "__main__":
    main()
