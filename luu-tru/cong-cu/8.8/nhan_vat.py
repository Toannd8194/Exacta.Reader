"""Nhân vật (8.8): 24 cultivators in chibi pixel art (tools/chibi.py), four to each of the six grades,
from a woodcutter to the immortals. Each is built from parts: a big head (hair, headgear, eyes,
beard), a robe with a sash, a cape, sleeves and hands, boots, and what they hold.

    python tools/nhan_vat.py            writes char_00 … char_23 into res/drawable-nodpi (on transparency)
    python tools/nhan_vat.py out.png    a preview sheet (on the frames of their grades)
"""
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from chibi import *  # noqa: E402,F401,F403
import chibi as C  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")


def prop(s, kind, col=None):
    """What the right hand holds (on the viewer's right), drawn in front."""
    if kind == "axe":
        s.line([(24, 26), (25, 12)], WOOD, 1.2, outline=True)
        s.poly([(24, 11), (29, 10), (29, 16), (25, 15)], STEEL)
    elif kind == "book":
        s.rect(21, 20, 26, 25, BLUE)
        s.rect(22, 21, 25, 24, PAPER, outline=False, flat=True)
    elif kind == "broom":
        s.line([(25, 9), (24, 25)], WOOD, 1.2, outline=True)
        s.poly([(22, 24), (26, 24), (28, 30), (20, 30)], YELLOW)
    elif kind == "basket":
        s.ellipse(24.5, 23, 4, 3, TAN)
        s.line([(21.5, 22), (24.5, 17.5), (27.5, 22)], WOOD, 1.0, outline=False, tone=1)
        s.dots([(23, 21), (25, 21)], C.hx("#5aa22e"))
    elif kind == "herbs":
        s.ellipse(24.5, 23, 4, 3, TAN)
        for x in (22.5, 24.5, 26.5):
            s.line([(x, 21), (x + 0.5, 16)], LEAF, 1.2, tone=2)
    elif kind in ("sword", "jade_sword", "flying"):
        blade = STEEL if kind == "sword" else (JADE if kind == "jade_sword" else ICE)
        if kind == "flying":
            s.line([(4, 6), (11, 2)], blade, 1.6, outline=True)
            s.rect(2, 6, 4, 8, GOLD)
            s.sparkle(13, 1, 1)
        else:
            s.line([(24, 25), (28, 7)], blade, 2.2, outline=True)
            s.line([(22, 22), (27, 23)], GOLD, 1.2, outline=True)
    elif kind == "staff":
        s.line([(25, 30), (25, 5)], WOOD, 2.0, outline=True)
        s.ellipse(25, 4.5, 2.2, 2.2, col or GOLD)
    elif kind == "gem_staff":
        s.line([(25, 30), (25, 6)], GOLD, 2.0, outline=True)
        s.poly([(22, 6), (25, 1), (28, 6), (25, 9)], col or PURPLE)
    elif kind == "cauldron":
        s.ellipse(24.5, 24, 4, 3, GOLD)
        s.rect(21, 20.5, 28, 22, GOLD)
        s.line([(23, 19), (23.5, 15)], CLOUD, 1.0, tone=2)
    elif kind == "talisman":
        s.rect(22, 15, 26, 24, YELLOW)
        s.line([(23.5, 17), (24.5, 19), (23.5, 21)], RED, 0.9, tone=1)
    elif kind == "zither":
        s.poly([(18, 24), (30, 20), (31, 22), (19, 26)], WOOD)
        s.line([(20, 24.5), (29.5, 21)], SILVER, 0.6, tone=3)
    elif kind == "sickle":
        s.line([(25, 28), (25, 10)], BLACK, 1.2, outline=True)
        s.poly([(25, 9), (29, 7), (31, 11), (28, 9.5)], RED)
    elif kind == "beads":
        for i in range(6):
            s.ellipse(22 + i * 0.9, 21 + (i % 2) * 0.8, 0.9, 0.9, RED, outline=False)
    elif kind == "lotus":
        s.ellipse(24.5, 21.5, 3.5, 2, PINK)
        s.poly([(22.5, 21), (24.5, 16), (26.5, 21)], PINK)
    elif kind == "halberd":
        s.line([(25, 30), (25, 3)], WOOD, 1.2, outline=True)
        s.poly([(25, 2), (27, 5), (25, 9), (23, 5)], STEEL)
        s.poly([(25.5, 6), (30, 5), (30, 9), (25.5, 8)], STEEL)
    elif kind == "ruyi":
        s.line([(22, 25), (27, 14)], JADE, 1.4, outline=True)
        s.ellipse(27.5, 12.5, 2.5, 2, JADE)
    elif kind == "gourd":
        s.ellipse(25, 22.5, 2.8, 3, ORANGE)
        s.ellipse(25, 18.5, 1.8, 1.8, ORANGE)
        s.rect(24.5, 15.5, 25.5, 16.5, RED, outline=False)


def character(c):
    """One cultivator from its description (a dict)."""
    s = Sprite()
    robe, robe2 = c["robe"], c.get("robe2", c["robe"])
    skin = c.get("skin", SKIN)
    hair = c.get("hair", HAIR_BLACK)
    # Behind everything: a halo, a cape, long hair, a back cloud.
    if c.get("halo"):
        ring = s.m_ellipse(16, 10, 10, 10) & ~s.m_ellipse(16, 10, 8.5, 8.5)
        s.paint(ring, c["halo"], outline=False, tone=3)
    if c.get("cloud"):
        for (x, y, rx) in ((10, 29.5, 5), (16, 30, 6), (22, 29.5, 5)):
            s.ellipse(x, y, rx, 2.2, CLOUD)
    if c.get("cape"):
        s.poly([(10, 16), (22, 16), (26, 29), (6, 29)], c["cape"])
    if c.get("hairstyle") in ("long", "veil"):
        s.poly([(8.5, 9), (23.5, 9), (24, 22), (8, 22)], hair)
    if c.get("hairstyle") == "ponytail":
        s.poly([(21, 6), (26, 8), (26, 16), (23, 13)], hair)
    # Legs and boots.
    if not c.get("cloud"):
        for x in (12, 17):
            s.rect(x, 25, x + 3, 29, c.get("boots", BROWN))
    # The robe: a trapezoid, lighter skirt, a sash.
    s.poly([(10.5, 16), (21.5, 16), (23.5, 27), (8.5, 27)], robe)
    s.poly([(13, 16), (19, 16), (16, 21)], robe2, outline=False, tone=3)
    s.rect(9.5, 20.5, 22.5, 22, c.get("sash", BROWN), outline=False, tone=1)
    s.rect(15, 20, 17, 22.5, c.get("buckle", GOLD))
    # Sleeves and hands.
    for x in (8.2, 23.8):
        s.ellipse(x, 20, 2.4, 3.4, robe)
        s.ellipse(x, 23.2, 1.5, 1.4, skin)
    if c.get("armor"):
        s.poly([(10.5, 16), (21.5, 16), (21, 20), (11, 20)], c["armor"])
        s.ellipse(9, 17.5, 2.6, 2, c["armor"])
        s.ellipse(23, 17.5, 2.6, 2, c["armor"])
    # The head: back hair, the face, bangs, eyes, headgear.
    hs = c.get("hairstyle", "short")
    if hs not in ("bald",):
        s.ellipse(16, 9.5, 7.6, 7, hair)
    s.ellipse(16, 11, 6.6, 6.2, skin)
    if hs in ("short", "bun", "long", "ponytail", "twobuns", "veil"):
        s.poly([(9, 9), (11, 4.5), (16, 3), (21, 4.5), (23, 9), (20, 7.5), (17, 8.5), (14, 7), (11.5, 8.5)], hair)
    if hs == "bun":
        s.ellipse(16, 2.6, 2.6, 2.2, hair)
        if c.get("pin"):
            s.line([(12.5, 3), (19.5, 2)], c["pin"], 0.8, tone=2)
    if hs == "twobuns":
        for x in (10.5, 21.5):
            s.ellipse(x, 4, 2.3, 2.1, hair)
    if hs == "bald":
        s.dots([(14, 6), (16, 5.5), (18, 6)], C.hx("#8a4b33"))
    eye = c.get("eye", (30, 22, 34))
    s.eyes(12, 18, 11, 2, color=eye)
    s.dots([(11, 13), (21, 13)], C.hx("#f08a8a"))
    s.px(16, 14, C.hx("#a0503a"))
    if c.get("beard"):
        s.poly([(11, 13.5), (21, 13.5), (19, 18 + c.get("beard_len", 0)), (16, 19 + c.get("beard_len", 0)), (13, 18 + c.get("beard_len", 0))], c["beard"])
        s.eyes(12, 18, 11, 2, color=eye)
    hg = c.get("headgear")
    if hg == "headband":
        s.rect(9, 6.5, 23, 7.5, c.get("band", RED), outline=False, tone=2)
    elif hg == "scholar":
        s.rect(11, 1.5, 21, 5.5, BLACK)
    elif hg == "straw":
        s.poly([(4, 7), (16, 0.5), (28, 7), (16, 6)], TAN)
    elif hg == "hood":
        s.poly([(8, 13), (9, 4), (16, 1), (23, 4), (24, 13), (22, 8), (16, 6), (10, 8)], c.get("hood", BLACK))
    elif hg == "crown":
        s.poly([(11, 5), (12, 1), (14, 3.5), (16, 0.5), (18, 3.5), (20, 1), (21, 5)], c.get("crown", GOLD))
        s.px(16, 3, C.hx("#e8403a"))
    elif hg == "jade_crown":
        s.rect(13, 1, 19, 4, JADE)
        s.line([(10, 2.5), (22, 2.5)], GOLD, 0.8, tone=2)
    elif hg == "horns":
        for side in (-1, 1):
            s.poly([(16 + side * 4, 6), (16 + side * 6, 2), (16 + side * 10, -0.5), (16 + side * 8, 4), (16 + side * 7, 7)], c.get("horn", BONE))
    elif hg == "helmet":
        s.poly([(8.5, 8), (10, 3), (16, 1), (22, 3), (23.5, 8)], c.get("helm", IRON))
        s.line([(16, 1), (16, 7)], GOLD, 0.8, tone=2)
    elif hg == "flower":
        s.ellipse(21, 4, 1.8, 1.8, PINK)
        s.px(21, 4, C.hx("#fff59a"))
    if hs == "veil":
        s.poly([(9, 6), (23, 6), (25, 20), (7, 20)], WHITE_VEIL, outline=False, tone=3)
        s.ellipse(16, 11, 6.6, 6.2, skin)
        s.eyes(12, 18, 11, 2, color=eye)
    prop(s, c.get("prop", ""), c.get("prop_col"))
    if c.get("sparkle"):
        s.sparkle(4, 4, 1)
        s.sparkle(28, 26, 1)
    return s


BONE = C.ramp("#6a5a4a", "#b0a088", "#e6dcc4", "#fffaf0")
WHITE_VEIL = C.ramp("#c9c8d6", "#dcdbe6", "#f0f0f6", "#ffffff")

# Four to each grade: (name, title as shown, description).
CHARACTERS = [
    # Hoàng · phàm nhân
    dict(name="Tiều Phu", robe=BROWN, hair=HAIR_BROWN, headgear="headband", band=GREEN, beard=HAIR_BROWN, prop="axe"),
    dict(name="Thư Sinh", robe=BLUE, robe2=WHITE, headgear="scholar", prop="book"),
    dict(name="Tiểu Đồng", robe=GREEN, hairstyle="twobuns", prop="broom"),
    dict(name="Thôn Nữ", robe=PINK, robe2=WHITE, hairstyle="long", hair=HAIR_BROWN, headgear="flower", prop="basket"),
    # Huyền · ngoại môn
    dict(name="Ngoại Môn Đệ Tử", robe=STEEL, robe2=WHITE, hairstyle="bun", prop="sword"),
    dict(name="Dược Đồng", robe=TEAL, headgear="headband", band=LEAF, prop="herbs"),
    dict(name="Lãng Khách", robe=TAN, cape=BROWN, headgear="straw", prop="sword"),
    dict(name="Nữ Hiệp", robe=RED, robe2=WHITE, hairstyle="ponytail", hair=HAIR_BLACK, headgear="headband", band=RED, prop="sword"),
    # Địa · nội môn
    dict(name="Nội Môn Sư Huynh", robe=WHITE, robe2=SKY, hairstyle="bun", pin=JADE, sash=JADE, prop="jade_sword"),
    dict(name="Đan Sư", robe=ORANGE, robe2=YELLOW, hairstyle="bun", beard=HAIR_BLACK, prop="cauldron"),
    dict(name="Phù Sư", robe=PURPLE, robe2=VIOLET, headgear="scholar", prop="talisman"),
    dict(name="Cầm Sư", robe=TEAL, robe2=WHITE, hairstyle="long", headgear="flower", prop="zither"),
    # Thiên · chân truyền, trưởng lão
    dict(name="Trưởng Lão", robe=TAN, robe2=GOLD, hairstyle="bun", hair=HAIR_WHITE, beard=HAIR_WHITE, beard_len=3, prop="staff", prop_col=JADE),
    dict(name="Kiếm Tu", robe=WHITE, robe2=SKY, cape=SKY, hairstyle="long", prop="flying"),
    dict(name="Ma Tu", robe=BLACK, robe2=CRIMSON, cape=CRIMSON, headgear="hood", hood=BLACK, eye=(220, 40, 50), prop="sickle"),
    dict(name="Thiền Sư", robe=ORANGE, robe2=YELLOW, hairstyle="bald", skin=SKIN, prop="beads", sash=RED),
    # Âm Dương · tông chủ, tôn giả
    dict(name="Tông Chủ", robe=PURPLE, robe2=GOLD, cape=GOLD, headgear="crown", sash=GOLD, prop="gem_staff", prop_col=PURPLE),
    dict(name="Ma Tôn", robe=BLACK, robe2=RED, cape=CRIMSON, headgear="horns", horn=BONE, eye=(230, 50, 50), armor=IRON, prop="sickle"),
    dict(name="Thánh Nữ", robe=WHITE, robe2=PINK, hairstyle="veil", hair=HAIR_SILVER, prop="lotus", halo=GOLD),
    dict(name="Võ Thánh", robe=RED, armor=GOLD, cape=RED, headgear="helmet", helm=GOLD, beard=HAIR_BLACK, prop="halberd"),
    # Hỗn Độn · tiên nhân
    dict(name="Tiên Quân", robe=WHITE, robe2=GOLD, cape=GOLD, headgear="jade_crown", hairstyle="bun", halo=GOLD, prop="ruyi", cloud=True, sparkle=True),
    dict(name="Ma Đế", robe=BLACK, robe2=CRIMSON, cape=FIRE, headgear="horns", horn=GOLD, eye=(255, 90, 40), armor=CRIMSON, halo=FIRE, prop="gem_staff", prop_col=RED, sparkle=True),
    dict(name="Thiên Nữ", robe=PINK, robe2=WHITE, hairstyle="long", headgear="flower", halo=QI, cape=SKY, prop="lotus", cloud=True, sparkle=True),
    dict(name="Lão Tổ", robe=WHITE, robe2=JADE, hairstyle="bald", beard=HAIR_WHITE, beard_len=5, halo=GOLD, prop="gourd", cloud=True, sparkle=True),
]


def main():
    ims = [character(c).image() for c in CHARACTERS]
    if len(sys.argv) > 1:
        S = 136
        sheet = Image.new("RGB", (8 * (S + 8), 3 * (S + 8)), (255, 255, 255))
        for i, im in enumerate(ims):
            f = C.framed(im, i // 4)
            sheet.paste(f, ((i % 8) * (S + 8), (i // 8) * (S + 8)), f)
        sheet.save(sys.argv[1])
        return
    for i, im in enumerate(ims):
        im.save(os.path.join(RES, "char_%02d.png" % i))
    print(len(ims), "characters")


if __name__ == "__main__":
    main()
