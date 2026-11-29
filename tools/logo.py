"""Logo of Tiên Thư Các (4.4; Vạn Quyển Tiên Đồ before), pixel art on a 64 grid in the style of the
icons: a pavilion of books, three roofs high, standing on clouds; its door open on a book shining;
the full moon behind it, sparks of qi round it; on a tile of night blue.

    python tools/logo.py out.png    a preview sheet only

4.4.1: the app icon is the user's own drawing (tools/logo_user.py, art/logo); this pavilion is kept
only as a sketch and writes nothing without a preview path.
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import icon_art as A  # noqa: E402
import khoang_thach as K  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
G = 64
TILE = (20, 26, 52, 255)

# Tiles of the roofs: dark jade green.
K.RAMPS[15] = [K._hex(c) for c in ["#0b1f26", "#12333a", "#1c4c4f", "#2a6a66", "#4a9184", "#86c2ac"]]
ROOFS = 15


def motif():
    """The pavilion, the moon and the clouds on a transparent 128 frame (the 64 grid ×2)."""
    with A.grid(G):
        c = K.Canvas()
        # The moon and its halo.
        A.ring(c, 92, 34, 28, 4, A.QI, ghost=True, line=False)
        A.ball(c, 92, 34, 22, A.GOLD, alb=1.0, spec=0.6)
        moon = K.Layer(A.GOLD)
        for (x, y, r) in ((84, 28, 4), (98, 42, 3), (96, 26, 2.5)):
            moon.put(K.ellipse_mask(x, y, r, r), 0.62)
        moon.a &= c.a
        c.paste(moon, line=False)
        # Clouds behind the foot.
        A.cloud(c, [(18, 104, 16, 8), (110, 102, 16, 8)])
        # The base: a terrace of white stone, two steps.
        A.block(c, 18, 100, 108, 110, 5, A.CLOUD, alb=0.9)
        A.block(c, 28, 92, 98, 100, 4, A.CLOUD, alb=0.95)
        # Ground floor: red walls, pillars of gold, the door open on a shining book.
        A.block(c, 34, 66, 92, 92, 4, A.RUBY, alb=0.8)
        for x in (38, 84):
            A.face(c, [(x, 68), (x + 4, 68), (x + 4, 92), (x, 92)], A.GOLD, alb=0.9, line=False)
        A.face(c, [(52, 92), (52, 74), (56, 70), (70, 70), (74, 74), (74, 92)], A.NIGHT, alb=0.35)
        glow = K.Layer(A.GOLD)
        glow.put(K.ellipse_mask(63, 84, 9, 7), 0.95)
        c.paste(glow, line=False)
        book = K.Layer(A.PAPER)
        book.facet([(54, 86), (63, 82), (63, 90), (54, 92)], K.norm([-0.3, -0.4, 0.85]), 1.0, spec=0.3, shin=10)
        book.facet([(63, 82), (72, 86), (72, 92), (63, 90)], K.norm([0.3, -0.4, 0.85]), 0.85, spec=0.3, shin=10)
        c.paste(book)
        A.roof(c, 63, 54, 42, 14, mat=ROOFS)
        # Upper floor: a smaller hall, a round window, a second roof, the third.
        A.block(c, 44, 42, 82, 56, 3, A.RUBY, alb=0.8)
        A.ring(c, 63, 49, 5, 2, A.GOLD, v=0.95)
        A.roof(c, 63, 30, 32, 12, mat=ROOFS)
        A.block(c, 52, 22, 74, 32, 2, A.RUBY, alb=0.8)
        A.roof(c, 63, 10, 20, 12, mat=ROOFS)
        A.stroke(c, [(63, 2), (63, 10)], A.GOLD, 0.95, w=3)
        A.ball(c, 63, 3, 2.5, A.GOLD, line=False)
        # Clouds in front of the foot, sparks of qi.
        A.cloud(c, [(28, 116, 20, 8), (64, 120, 26, 7), (102, 116, 20, 8)])
        c.sparkle(16, 20, 6, mat=A.QI)
        c.sparkle(28, 48, 4, mat=A.QI)
        c.sparkle(118, 72, 4, mat=A.GOLD)
        return c.image()


def tile(size, shape="square"):
    """The motif on its night-blue tile, scaled by whole steps of the grid when the size allows."""
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if shape == "circle":
        d.ellipse([0, 0, size - 1, size - 1], fill=TILE)
        room = size * 0.74
    else:
        d.rounded_rectangle([0, 0, size - 1, size - 1], radius=size * 0.22, fill=TILE)
        room = size * 0.86
    m = motif()
    small = m.resize((G, G), Image.NEAREST)
    step = int(room // G)
    art = small.resize((G * step, G * step), Image.NEAREST) if step >= 1 and G * step >= room * 0.8 else m.resize((int(room), int(room)), Image.LANCZOS)
    o = (size - art.width) // 2
    im.alpha_composite(art, (o, o))
    return im


def foreground(size):
    """The adaptive icon's foreground: the motif inside the safe circle, on transparency."""
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    room = size * 0.62
    m = motif()
    step = int(room // G)
    art = m.resize((G, G), Image.NEAREST).resize((G * step, G * step), Image.NEAREST) if step >= 1 else m.resize((int(room), int(room)), Image.LANCZOS)
    o = (size - art.width) // 2
    im.alpha_composite(art, (o, o))
    return im


DENSITIES = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}


def main():
    if len(sys.argv) > 1:
        tiles = [tile(512), tile(192), tile(96, "circle"), tile(48)]
        sheet = Image.new("RGB", (sum(t.width for t in tiles) + 24 * len(tiles), 520), (238, 238, 232))
        x = 0
        for t in tiles:
            sheet.paste(t, (x, 0), t)
            x += t.width + 24
        sheet.save(sys.argv[1])
        return
    print("the app icon is the user's drawing now: run tools/logo_user.py")
    return
    tile(512).save(os.path.join(RES, "drawable-nodpi", "logo.png"))
    for name, f in DENSITIES.items():
        folder = os.path.join(RES, "mipmap-" + name)
        tile(int(48 * f)).save(os.path.join(folder, "ic_launcher.png"))
        tile(int(48 * f), "circle").save(os.path.join(folder, "ic_launcher_round.png"))
        foreground(int(108 * f)).save(os.path.join(folder, "ic_launcher_foreground.png"))
    print("logo")


if __name__ == "__main__":
    main()
