"""Icons in pixel art (4.2): every icon of the app on a 64 grid, black and white only.

Each icon (the drawings kept in tools/icon_src, the icons before 4.2) is laid on 64 × 64 cells; a
cell is ink when the drawing covers half of it. Then, as 1-bit pixel art is drawn:

    outline    the cells of ink at the edge of a shape: black
    light      the inner cells along the top and left edge: white, the light from the upper left
    body       the other inner cells: black with one white cell in four, a dark grey made of pixels
    thin parts (lines one or two cells wide) stay black, whole

and two files for each icon:

    icart_<name>.png   the pixel art, white where it is white (drawn as it is on paper)
    ic_<name>.png      its silhouette in black on transparency (tinted white on black buttons)

The realm marks (realm_0 … realm_9) take the pixel art; Pháp bảo's icon is the flying sword of
tools/phap_bao.py in black and white, dithered on the same 64 grid.

    python tools/icon_pixel.py            writes them all into res/drawable-nodpi
    python tools/icon_pixel.py out.png    a preview sheet only
"""
import glob
import os
import shutil
import sys

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")
SRC = os.path.join(ROOT, "tools", "icon_src")
G = 64
OUT = 128          # each cell 2 × 2 pixels in the file


def keep_sources():
    """The drawings before 4.2, kept once, so the pixel art is always made from them."""
    if os.path.isdir(SRC):
        return
    os.makedirs(SRC)
    for p in glob.glob(os.path.join(RES, "ic_*.png")) + glob.glob(os.path.join(RES, "realm_*.png")):
        shutil.copy(p, SRC)


def cells(path, from_luma=False):
    """The drawing on 64 × 64 cells: True where it is ink."""
    im = Image.open(path).convert("RGBA")
    a = np.array(im, dtype=float) / 255
    ink = a[..., 3]
    if from_luma:
        # A drawing in greys on transparency: ink where it is dark enough.
        luma = (0.3 * a[..., 0] + 0.59 * a[..., 1] + 0.11 * a[..., 2])
        ink = ink * (luma < 0.6)
    small = Image.fromarray((ink * 255).astype(np.uint8)).resize((G, G), Image.BOX)
    m = np.array(small) >= 128
    # A cell alone is noise.
    n = sum(np.roll(np.roll(m, dy, 0), dx, 1) for dy in (-1, 0, 1) for dx in (-1, 0, 1) if dy or dx)
    return m & (n > 0)


def shift(m, dy, dx):
    out = np.zeros_like(m)
    ys = slice(max(dy, 0), G + min(dy, 0))
    yd = slice(max(-dy, 0), G + min(-dy, 0))
    xs = slice(max(dx, 0), G + min(dx, 0))
    xd = slice(max(-dx, 0), G + min(-dx, 0))
    out[ys, xs] = m[yd, xd]
    return out


def erode(m):
    return m & shift(m, 1, 0) & shift(m, -1, 0) & shift(m, 0, 1) & shift(m, 0, -1)


def pixel_art(m):
    """Black, white and transparent cells: outline, light, checker body; thin parts whole."""
    inner = erode(m)
    # Parts too thin to have an inside of two cells stay black.
    thick = inner & erode(inner) | inner & (shift(erode(inner), 1, 0) | shift(erode(inner), -1, 0) | shift(erode(inner), 0, 1) | shift(erode(inner), 0, -1))
    yy, xx = np.mgrid[0:G, 0:G]
    light = thick & (~shift(m, 1, 0) | ~shift(m, 0, 1) | ~shift(m, 2, 0) | ~shift(m, 0, 2))
    body = thick & ~light
    black = m & ~(light | body) | body & ~((yy % 2 == 0) & (xx % 2 == 0))
    white = (light | body) & ~black
    return black, white


def to_image(black, white=None):
    rgba = np.zeros((G, G, 4), dtype=np.uint8)
    rgba[black] = (0, 0, 0, 255)
    if white is not None:
        rgba[white & ~black] = (255, 255, 255, 255)
    return Image.fromarray(rgba, "RGBA").resize((OUT, OUT), Image.NEAREST)


def sword():
    """Pháp bảo: the flying sword of tools/phap_bao.py in black and white, ordered dither by its light."""
    sys.path.insert(0, os.path.join(ROOT, "tools"))
    import phap_bao
    im = phap_bao.art().convert("RGBA").resize((G, G), Image.NEAREST)
    a = np.array(im, dtype=float) / 255
    on = a[..., 3] > 0.5
    luma = 0.3 * a[..., 0] + 0.59 * a[..., 1] + 0.11 * a[..., 2]
    bayer = np.array([[0, 2], [3, 1]]) / 4 + 0.125
    yy, xx = np.mgrid[0:G, 0:G]
    th = bayer[yy % 2, xx % 2]
    edge = on & ~erode(on)
    black = on & ((luma < th) | edge)
    white = on & ~black
    return on, black, white


def main():
    keep_sources()
    out = {}
    for p in sorted(glob.glob(os.path.join(SRC, "ic_*.png"))):
        name = os.path.basename(p)[3:-4]
        m = cells(p)
        b, w = pixel_art(m)
        out["icart_" + name] = to_image(b, w)
        out["ic_" + name] = to_image(m)
    for p in sorted(glob.glob(os.path.join(SRC, "realm_*.png"))):
        name = os.path.basename(p)[:-4]
        m = cells(p, from_luma=True)
        b, w = pixel_art(m)
        out[name] = to_image(b, w)
    on, b, w = sword()
    out["icart_phapbao"] = to_image(b, w)
    out["ic_phapbao"] = to_image(on)
    if len(sys.argv) > 1:
        arts = [k for k in sorted(out) if not k.startswith("ic_")]
        cols = 10
        S = 128
        sheet = Image.new("RGB", (cols * (S + 10), ((len(arts) + cols - 1) // cols) * (S + 70)), (238, 238, 232))
        for i, k in enumerate(arts):
            x, y = (i % cols) * (S + 10), (i // cols) * (S + 70)
            sheet.paste(out[k], (x, y), out[k])
            small = out[k].resize((50, 50), Image.LANCZOS)
            sheet.paste(small, (x + 39, y + S + 8), small)
        sheet.save(sys.argv[1])
        return
    for k, im in out.items():
        im.save(os.path.join(RES, k + ".png"))
    print(len(out), "icons")


if __name__ == "__main__":
    main()
