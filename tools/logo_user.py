"""App icon (4.4.1): the user's own drawing «Tiên Thư Các · Tiên Nhân» (a pixel book with the Tiên Nhân
seal, in mist), kept in art/logo, used as it is, only scaled for each size:

    art/logo/launcher_1024.png   the square icon on its night tile → ic_launcher, ic_launcher_round, logo
    art/logo/fg_1024.png         the same on transparency → the adaptive icon's foreground, in the safe zone

    python tools/logo_user.py
"""
import os

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
SRC = os.path.join(ROOT, "art", "logo")
DENSITIES = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}


def main():
    launcher = Image.open(os.path.join(SRC, "launcher_1024.png")).convert("RGBA")
    fg = Image.open(os.path.join(SRC, "fg_1024.png")).convert("RGBA")
    launcher.resize((512, 512), Image.LANCZOS).save(os.path.join(RES, "drawable-nodpi", "logo.png"))
    for name, f in DENSITIES.items():
        folder = os.path.join(RES, "mipmap-" + name)
        s = int(48 * f)
        launcher.resize((s, s), Image.LANCZOS).save(os.path.join(folder, "ic_launcher.png"))
        # Round: the same drawing in a circle (its night tile fills the corners).
        r = launcher.resize((s, s), Image.LANCZOS)
        mask = Image.new("L", (s * 4, s * 4), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, s * 4 - 1, s * 4 - 1], fill=255)
        round_ = Image.new("RGBA", (s, s), (0, 0, 0, 0))
        round_.paste(r, (0, 0), mask.resize((s, s), Image.LANCZOS))
        round_.save(os.path.join(folder, "ic_launcher_round.png"))
        # Adaptive foreground: 108 dp, the drawing within the 72 dp safe zone.
        fs = int(108 * f)
        inner = int(fs * 0.70)
        out = Image.new("RGBA", (fs, fs), (0, 0, 0, 0))
        out.alpha_composite(fg.resize((inner, inner), Image.LANCZOS), ((fs - inner) // 2, (fs - inner) // 2))
        out.save(os.path.join(folder, "ic_launcher_foreground.png"))
    print("logo (user's drawing)")


if __name__ == "__main__":
    main()
