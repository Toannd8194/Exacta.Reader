"""Chibi pixel art (8.8): the one style of the whole app, after the user's references (cute pixel
animals, small warriors with big heads): a 32 grid shown ×4, every part a flat colour in three or
four tones (lit along its upper left edge, shaded along its lower right), each part outlined in a
dark line of its own, no gradients, no noise.

    s = Sprite()
    s.ellipse(16, 12, 7, 6, SKIN)                  # cells, from the top left; centre and radii
    s.rect(10, 18, 22, 27, ROBE_RED)
    s.image()                                       # 128 × 128 RGBA

And the six frames of the grades (frame(g)), drawn behind characters, beasts and treasures: the
higher the grade, the richer the frame, so rarity shows even in grey on e-ink.
"""
import math

import numpy as np
from PIL import Image, ImageDraw

N = 32
SCALE = 4
LINE = (43, 27, 30)


def hx(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def ramp(dark, shade, base, light):
    return [hx(dark), hx(shade), hx(base), hx(light)]


# Colours: [deep, shadow, base, light].
SKIN = ramp("#8a4b33", "#d98a62", "#f5bd8f", "#ffe2c4")
SKIN_DARK = ramp("#5a2e1e", "#a3613f", "#c98559", "#e8a97a")
HAIR_BLACK = ramp("#14111c", "#231d2e", "#383047", "#5a4f6e")
HAIR_BROWN = ramp("#3b2216", "#5e3721", "#86522f", "#b07644")
HAIR_WHITE = ramp("#7d7a8a", "#b4b2c2", "#e2e1ea", "#ffffff")
HAIR_RED = ramp("#5a1313", "#8f1f1f", "#c43a2e", "#e86b4f")
HAIR_SILVER = ramp("#4f5872", "#7c88a8", "#b8c4de", "#eef3ff")
RED = ramp("#5c1018", "#9c1e26", "#d23a35", "#f27a5c")
CRIMSON = ramp("#3d0a14", "#6e1222", "#a51d33", "#d9475a")
ORANGE = ramp("#6b2a08", "#b04c12", "#e8792a", "#ffb15c")
GOLD = ramp("#6a3c08", "#b27414", "#e8b230", "#fff08a")
YELLOW = ramp("#7a5a0a", "#c79a1a", "#f4d03c", "#fff59a")
GREEN = ramp("#173d1c", "#2a6a2c", "#47a13e", "#8fd86a")
JADE = ramp("#0f3b33", "#1f6b58", "#3aa585", "#8fe0bd")
TEAL = ramp("#0d3240", "#17596b", "#2a8fa0", "#76d1d9")
BLUE = ramp("#13204a", "#203d84", "#3567c4", "#7aa8f0")
SKY = ramp("#2a4f7c", "#4f86b8", "#86bde6", "#d2ecff")
NAVY = ramp("#0c1024", "#171f45", "#25336b", "#41559a")
PURPLE = ramp("#2a1240", "#4c2172", "#7a3aa8", "#b47ae0")
VIOLET = ramp("#3a1a5c", "#6a35a0", "#9c63d8", "#d6b4ff")
PINK = ramp("#6a1c3e", "#b03a6a", "#e8709c", "#ffb8d2")
BROWN = ramp("#2e1a10", "#5a361f", "#8a5a34", "#b98552")
TAN = ramp("#5e3a1c", "#9a6a3a", "#cfa06a", "#f0d1a0")
WOOD = ramp("#2f1c10", "#55331b", "#7d4e2a", "#a8723e")
STONE = ramp("#3a3640", "#615c68", "#8e8996", "#c4c0ca")
IRON = ramp("#22252e", "#3e4350", "#646b7c", "#9aa2b4")
STEEL = ramp("#2c3446", "#55617a", "#94a3bd", "#e2ebf8")
SILVER = ramp("#555a6a", "#8d93a6", "#c8ccd9", "#ffffff")
WHITE = ramp("#7b7a8c", "#bdbccb", "#ebeaf2", "#ffffff")
CLOUD = ramp("#8a8fb4", "#c2c8e6", "#eef1ff", "#ffffff")
BLACK = ramp("#08070c", "#16131f", "#2a2536", "#4a4260")
PAPER = ramp("#7a6040", "#c8a874", "#efdcb0", "#fff6dc")
FIRE = ramp("#7a1c06", "#d2420e", "#f68a1e", "#ffe066")
QI = ramp("#2e2a7a", "#5257c2", "#8a9cf0", "#d6e2ff")
CHAOS = ramp("#3a0f3a", "#7a1f6a", "#c0408f", "#f2a2d0")
ICE = ramp("#2a5878", "#5a9cc0", "#a6dcf0", "#effcff")
LEAF = ramp("#1c3a12", "#356a1e", "#5aa22e", "#a6dc5a")


class Sprite:
    """A 32 × 32 picture built from parts, back to front."""

    def __init__(self, n=N):
        self.n = n
        self.rgb = np.zeros((n, n, 3))
        self.a = np.zeros((n, n), dtype=bool)
        self.yy, self.xx = np.mgrid[0:n, 0:n] + 0.5

    # --- Masks (in cells; float coordinates, the grid's cell centres at .5) -----------------------

    def m_ellipse(self, cx, cy, rx, ry):
        return ((self.xx - cx) / rx) ** 2 + ((self.yy - cy) / ry) ** 2 <= 1.0

    def m_poly(self, pts):
        im = Image.new("L", (self.n * 4, self.n * 4), 0)
        ImageDraw.Draw(im).polygon([(x * 4, y * 4) for x, y in pts], fill=255)
        return np.array(im.resize((self.n, self.n), Image.BOX)) >= 128

    def m_rect(self, x0, y0, x1, y1):
        return (self.xx >= x0) & (self.xx <= x1) & (self.yy >= y0) & (self.yy <= y1)

    def m_line(self, pts, w=1.0):
        im = Image.new("L", (self.n * 4, self.n * 4), 0)
        ImageDraw.Draw(im).line([(x * 4, y * 4) for x, y in pts], fill=255, width=max(1, int(round(w * 4))), joint="curve")
        return np.array(im.resize((self.n, self.n), Image.BOX)) >= 110

    # --- Painting ---------------------------------------------------------------------------------

    def paint(self, mask, ramp_, outline=True, flat=False, tone=None):
        """A part: outlined in dark, lit along the top and left, shaded along the bottom and right."""
        mask = mask.copy()
        if not mask.any():
            return mask
        inner = erode(mask) if outline else mask
        edge = mask & ~inner
        if tone is not None:
            self.rgb[inner] = ramp_[tone]
        elif flat:
            self.rgb[inner] = ramp_[2]
        else:
            self.rgb[inner] = ramp_[2]
            light = inner & (~shift(inner, 1, 0) | ~shift(inner, 0, 1))
            shade = inner & (~shift(inner, -1, 0) | ~shift(inner, 0, -1)) & ~light
            if erode(erode(inner)).sum() > 6:
                shade |= inner & ~shift(inner, -2, -1) & ~light
            self.rgb[light] = ramp_[3]
            self.rgb[shade] = ramp_[1]
        if outline:
            self.rgb[edge] = LINE
        self.a |= mask
        return mask

    def ellipse(self, cx, cy, rx, ry, r, **kw):
        return self.paint(self.m_ellipse(cx, cy, rx, ry), r, **kw)

    def rect(self, x0, y0, x1, y1, r, **kw):
        return self.paint(self.m_rect(x0, y0, x1, y1), r, **kw)

    def poly(self, pts, r, **kw):
        return self.paint(self.m_poly(pts), r, **kw)

    def line(self, pts, r, w=1.0, tone=2, outline=False):
        return self.paint(self.m_line(pts, w), r, outline=outline, tone=tone)

    def px(self, x, y, color):
        x, y = int(x), int(y)
        if 0 <= x < self.n and 0 <= y < self.n:
            self.rgb[y, x] = color
            self.a[y, x] = True

    def dots(self, pts, color):
        for x, y in pts:
            self.px(x, y, color)

    def sparkle(self, x, y, r, color=(255, 246, 190)):
        """A four-point star, its arms `r` cells, a dark rim so it shows on paper."""
        pts = [(x, y)] + [(x + d, y) for d in range(-r, r + 1) if d] + [(x, y + d) for d in range(-r, r + 1) if d]
        m = np.zeros((self.n, self.n), dtype=bool)
        for px_, py_ in pts:
            if 0 <= px_ < self.n and 0 <= py_ < self.n:
                m[py_, px_] = True
        rim = dilate(m) & ~m & ~self.a
        self.rgb[rim] = LINE
        self.rgb[m] = color
        self.a |= m | rim

    def eyes(self, x0, x1, y, h=2, white=True, color=(30, 22, 34)):
        """Two big dark eyes with a light catch, as chibi faces have."""
        for x in (x0, x1):
            for k in range(h):
                self.px(x, y + k, color)
                self.px(x + 1, y + k, color)
            if white:
                self.px(x, y, (255, 255, 255))

    def image(self, scale=SCALE):
        rgba = np.zeros((self.n, self.n, 4), dtype=np.uint8)
        rgba[..., :3] = np.clip(self.rgb, 0, 255).astype(np.uint8)
        rgba[..., 3] = self.a * 255
        return Image.fromarray(rgba, "RGBA").resize((self.n * scale, self.n * scale), Image.NEAREST)


def shift(m, dy, dx):
    out = np.zeros_like(m)
    n0, n1 = m.shape
    ys, yd = slice(max(dy, 0), n0 + min(dy, 0)), slice(max(-dy, 0), n0 + min(-dy, 0))
    xs, xd = slice(max(dx, 0), n1 + min(dx, 0)), slice(max(-dx, 0), n1 + min(-dx, 0))
    out[ys, xs] = m[yd, xd]
    return out


def erode(m):
    return m & shift(m, 1, 0) & shift(m, -1, 0) & shift(m, 0, 1) & shift(m, 0, -1)


def dilate(m):
    return m | shift(m, 1, 0) | shift(m, -1, 0) | shift(m, 0, 1) | shift(m, 0, -1)


# --- The six frames of the grades -------------------------------------------------------------------

FRAME_COLORS = [STONE, GREEN, BLUE, PURPLE, GOLD, CHAOS]
PLATES = ["#f3f1ec", "#eef6ea", "#e9f0fb", "#f1eafb", "#fdf5dc", "#fbe9f4"]


def frame(g):
    """The frame of grade g (0 – 5): a plate and a border, ornaments added grade by grade."""
    s = Sprite()
    col = FRAME_COLORS[g]
    x0, y0, x1, y1 = 3, 4, 28, 29
    plate = s.m_poly([(x0 + 1, y0), (x1, y0), (x1 + 1, y0 + 1), (x1 + 1, y1), (x1, y1 + 1), (x0 + 1, y1 + 1), (x0, y1), (x0, y0 + 1)])
    s.rgb[plate] = hx(PLATES[g])
    s.a |= plate
    cx, cy = (x0 + x1 + 1) / 2, (y0 + y1 + 1) / 2
    if g >= 4:
        # Light rising behind: rays from the centre.
        n = 12 if g >= 5 else 8
        for k in range(n):
            ang = k * 2 * math.pi / n
            m = s.m_line([(cx + 5 * math.cos(ang), cy + 5 * math.sin(ang)), (cx + 16 * math.cos(ang), cy + 16 * math.sin(ang))], 1.4)
            s.rgb[m & plate] = np.array(hx(PLATES[g])) * 0.7 + np.array(col[3]) * 0.3
    outer = plate & ~erode(plate)
    s.rgb[outer] = LINE
    width = [1, 1, 2, 2, 2, 2][g]
    inner = plate
    for _ in range(width + 1):
        inner = erode(inner)
    band = plate & ~inner & ~outer
    s.rgb[band] = col[2]
    s.rgb[band & ~shift(band, 1, 0)] = col[3]
    if g >= 1:
        s.rgb[inner & ~erode(inner)] = col[1]
    corners = [(x0 + 2, y0 + 2), (x1 - 1, y0 + 2), (x0 + 2, y1 - 1), (x1 - 1, y1 - 1)]
    if g >= 2:
        for x, y in corners:
            for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1), (0, 0)):
                s.px(x + dx, y + dy, LINE)
            s.px(x, y, col[3] if g < 3 else hx("#ffffff"))
    if g >= 3:
        # A crest on top.
        s.poly([(cx - 4, y0 + 1), (cx, y0 - 3), (cx + 4, y0 + 1), (cx, y0 + 3)], col)
        s.px(int(cx), y0 - 1, hx("#ffffff"))
    if g >= 4:
        # Wings at the sides, a gem at the foot.
        for side in (-1, 1):
            ex = x0 if side < 0 else x1 + 1
            s.poly([(ex, cy - 7), (ex + side * 3, cy - 4), (ex + side * 2, cy), (ex + side * 3, cy + 4), (ex, cy + 7)], col)
        s.poly([(cx - 2.5, y1 + 1), (cx, y1 - 1.5), (cx + 2.5, y1 + 1), (cx, y1 + 3)], RED if g == 4 else QI)
    if g >= 5:
        # Flames on the top corners, stars round it.
        for fx in (x0 - 1, x1 - 3):
            s.poly([(fx, y0 + 2), (fx + 1, y0 - 2), (fx + 2.2, y0), (fx + 3.2, y0 - 3), (fx + 4.5, y0 + 2)], FIRE)
        for (x, y) in ((1, 2), (30, 2), (1, 31), (30, 31)):
            s.sparkle(x, y, 1)
    return s.image()


def framed(sprite_img, g, inset=0.12):
    """A sprite on the frame of its grade."""
    f = frame(g)
    W = f.width
    k = int(W * (1 - 2 * inset))
    k -= k % N or 0
    spr = sprite_img.resize((k, k), Image.NEAREST)
    f.alpha_composite(spr, ((W - k) // 2, (W - k) // 2 + 2))
    return f


if __name__ == "__main__":
    import sys
    sheet = Image.new("RGB", (6 * 140, 140), (255, 255, 255))
    for g in range(6):
        fr = frame(g)
        sheet.paste(fr, (g * 140, 6), fr)
    sheet.save(sys.argv[1] if len(sys.argv) > 1 else "frames.png")
