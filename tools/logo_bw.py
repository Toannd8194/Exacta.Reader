"""App icon, 5.2.7: the book with the Tiên Nhân seal (the user's drawing of 4.4.1, kept in art/logo) redrawn for
e-ink in pure black and white: no mist, no stars, no gradients; thick shapes that stay sharp on a 16-grey panel.

Drawn at 4096 px and scaled down, so only the edges carry grey.

    art/logo/bw_launcher_1024.png  the square icon: white tile, black frame → ic_launcher, ic_launcher_round, logo
    art/logo/bw_fg_1024.png        the book alone on transparency → the adaptive icon's foreground (white background)

    python tools/logo_bw.py
"""
import os

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
ART = os.path.join(ROOT, "art", "logo")
DENSITIES = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}
S = 4096
BLACK = (0, 0, 0, 255)
WHITE = (255, 255, 255, 255)


def book(d: ImageDraw.ImageDraw, ox: int, oy: int, k: float):
    """The book, in a 4096 box scaled by k and moved by (ox, oy)."""
    def r(x0, y0, x1, y1):
        return [ox + x0 * k, oy + y0 * k, ox + x1 * k, oy + y1 * k]

    # Pages: a white block with two black edges, set off to the right and below the cover.
    d.rounded_rectangle(r(1060, 760, 3300, 3460), radius=60 * k, fill=BLACK)
    d.rounded_rectangle(r(1110, 810, 3230, 3390), radius=40 * k, fill=WHITE)
    # Lines of the page edge along the bottom and the right.
    for i in range(1, 3):
        y = 3390 - i * 70
        d.line(r(1300, y, 3230 - i * 70, y), fill=BLACK, width=int(22 * k))
        x = 3230 - i * 70
        d.line(r(x, 980, x, 3390 - i * 70), fill=BLACK, width=int(22 * k))
    # The cover: solid black.
    d.rounded_rectangle(r(800, 600, 2960, 3200), radius=90 * k, fill=BLACK)
    # The spine: a white rule and three white bands.
    d.rectangle(r(1180, 600, 1260, 3200), fill=WHITE)
    for y in (1000, 1880, 2760):
        d.rectangle(r(880, y, 1110, y + 110), fill=WHITE)
    # The seal: a thick white ring, a black disc, and in it a white world with its ring (the Tiên Nhân seal).
    cx, cy = 2110, 1900
    d.ellipse(r(cx - 640, cy - 640, cx + 640, cy + 640), fill=WHITE)
    d.ellipse(r(cx - 520, cy - 520, cx + 520, cy + 520), fill=BLACK)
    d.ellipse(r(cx - 210, cy - 210, cx + 210, cy + 210), fill=WHITE)
    # The world's ring: a white ellipse band tilted by drawing it on its own layer.
    return cx, cy


def ring(img: Image.Image, ox: int, oy: int, k: float, cx: int, cy: int):
    layer = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    w, h = 900, 300
    d.ellipse([S / 2 - w / 2, S / 2 - h / 2, S / 2 + w / 2, S / 2 + h / 2], outline=WHITE, width=70)
    layer = layer.rotate(25, resample=Image.BICUBIC)
    # The ring passes behind the world at the top: cut its upper half where it crosses the world.
    cut = ImageDraw.Draw(layer)
    cut.chord([S / 2 - 210, S / 2 - 210, S / 2 + 210, S / 2 + 210], 180, 360, fill=(0, 0, 0, 0))
    layer = layer.resize((int(S * k), int(S * k)), Image.LANCZOS)
    img.alpha_composite(layer, (int(ox + cx * k - S * k / 2), int(oy + cy * k - S * k / 2)))
    d2 = ImageDraw.Draw(img)
    d2.chord([ox + (cx - 210) * k, oy + (cy - 210) * k, ox + (cx + 210) * k, oy + (cy + 210) * k], 180, 360, fill=WHITE)


def draw(tile: bool) -> Image.Image:
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    if tile:
        d.rounded_rectangle([0, 0, S - 1, S - 1], radius=900, fill=BLACK)
        d.rounded_rectangle([150, 150, S - 151, S - 151], radius=760, fill=WHITE)
    # The book spans 800..3300 by 600..3460: centred, a little larger than before.
    k = 1.0
    ox = S / 2 - 2050 * k
    oy = S / 2 - 2030 * k
    cx, cy = book(d, ox, oy, k)
    ring(img, ox, oy, k, cx, cy)
    return img.resize((1024, 1024), Image.LANCZOS)


def main():
    os.makedirs(ART, exist_ok=True)
    launcher = draw(tile=True)
    fg = draw(tile=False)
    launcher.save(os.path.join(ART, "bw_launcher_1024.png"))
    fg.save(os.path.join(ART, "bw_fg_1024.png"))
    launcher.resize((512, 512), Image.LANCZOS).save(os.path.join(RES, "drawable-nodpi", "logo.png"))
    for name, f in DENSITIES.items():
        folder = os.path.join(RES, "mipmap-" + name)
        s = int(48 * f)
        launcher.resize((s, s), Image.LANCZOS).save(os.path.join(folder, "ic_launcher.png"))
        # Round: a white disc with a black rim and the book inside.
        big = Image.new("RGBA", (1024, 1024), (0, 0, 0, 0))
        dd = ImageDraw.Draw(big)
        dd.ellipse([0, 0, 1023, 1023], fill=BLACK)
        dd.ellipse([40, 40, 983, 983], fill=WHITE)
        big.alpha_composite(fg.resize((800, 800), Image.LANCZOS), (112, 112))
        big.resize((s, s), Image.LANCZOS).save(os.path.join(folder, "ic_launcher_round.png"))
        # Adaptive foreground: 108 dp, the book within the 72 dp safe zone; the background is white.
        fs = int(108 * f)
        inner = int(fs * 0.70)
        out = Image.new("RGBA", (fs, fs), (0, 0, 0, 0))
        out.alpha_composite(fg.resize((inner, inner), Image.LANCZOS), ((fs - inner) // 2, (fs - inner) // 2))
        out.save(os.path.join(folder, "ic_launcher_foreground.png"))
    print("logo (black and white)")


if __name__ == "__main__":
    main()
