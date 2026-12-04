"""Linh thú (8.8): 72 spirit beasts in chibi pixel art (tools/chibi.py): twelve families, each in six
grades, from a common animal to a beast of legend. The grade shows in the beast itself (more tails,
horns, wings, gold, a halo, flames), as well as in its frame.

    python tools/linh_thu.py            writes beast_00 … beast_71 (family * 6 + grade) into res/drawable-nodpi
    python tools/linh_thu.py out.png    a preview sheet on the frames of the grades
"""
import math
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from chibi import *  # noqa: E402,F401,F403
import chibi as C  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")
NOSE = C.hx("#3a2226")
BLUSH = C.hx("#f08a8a")


def aura(s, g, col=None):
    """Behind the beast: from the fifth grade a ring of light, at the sixth flames of qi too."""
    if g >= 4:
        ring = s.m_ellipse(16, 16, 14, 13) & ~s.m_ellipse(16, 16, 12.5, 11.5)
        s.paint(ring, col or (GOLD if g == 4 else QI), outline=False, tone=3)
    if g >= 5:
        for (x, y) in ((4, 6), (28, 6), (3, 22), (29, 22)):
            s.poly([(x - 1.5, y + 2), (x, y - 2.5), (x + 1.5, y + 2)], FIRE)


def stars(s, g):
    if g >= 3:
        s.sparkle(27, 4, 1)
    if g >= 5:
        s.sparkle(4, 27, 1)


def face(s, cx, cy, dark=(30, 22, 34), eye_dx=3, nose=True, blush=True):
    s.eyes(int(cx - eye_dx - 1), int(cx + eye_dx), int(cy), 2, color=dark)
    if nose:
        s.px(int(cx), int(cy + 2), NOSE)
    if blush:
        s.dots([(int(cx - eye_dx - 2), int(cy + 2)), (int(cx + eye_dx + 2), int(cy + 2))], BLUSH)


def gem(s, x, y, g, col=None):
    """A spirit mark on the brow from the third grade."""
    if g >= 2:
        s.ellipse(x, y, 1.2, 1.2, col or (RED if g < 4 else QI), outline=False)
        s.px(x - 0.5, y - 0.5, C.hx("#ffffff"))


def quad_legs(s, col, y=26, xs=(10, 13.5, 18.5, 22)):
    for x in xs:
        s.rect(x - 1.2, y, x + 1.2, y + 3.5, col)


# --- The twelve families ----------------------------------------------------------------------------

def fox(g):
    s = Sprite()
    aura(s, g)
    body = [ORANGE, ORANGE, ORANGE, RED, GOLD, WHITE][g]
    tails = [1, 1, 3, 5, 7, 9][g]
    for k in range(tails):
        ang = math.pi * (1.05 + 0.6 * (k / max(1, tails - 1) if tails > 1 else 0.5))
        tip = (22 + 9 * math.cos(ang + math.pi), 20 - 9 * abs(math.sin(ang + math.pi)) - 2)
        s.poly([(20, 24), (tip[0] - 1.5, tip[1]), (tip[0] + 1.5, tip[1] - 1), (22, 26)], body)
        s.poly([(tip[0] - 1.2, tip[1] + 0.5), (tip[0] + 1.2, tip[1] - 0.8), (tip[0] + 0.5, tip[1] + 2)], WHITE, outline=False)
    s.ellipse(15, 23, 7, 5.5, body)
    s.ellipse(15, 25, 3.5, 3, WHITE, outline=False)
    quad_legs(s, body, 26, (11, 14, 17, 20))
    s.ellipse(15, 13, 7, 6, body)
    for side in (-1, 1):
        s.poly([(15 + side * 2.5, 9), (15 + side * 6, 2.5), (15 + side * 6.5, 10)], body)
        s.poly([(15 + side * 4, 8), (15 + side * 5.6, 4.5), (15 + side * 5.8, 9)], PINK, outline=False)
    s.ellipse(15, 16, 3.5, 2.5, WHITE, outline=False)
    face(s, 15, 12)
    gem(s, 15, 8.5, g)
    stars(s, g)
    return s


def rabbit(g):
    s = Sprite()
    aura(s, g, SKY if g == 4 else None)
    body = [WHITE, WHITE, SKY, JADE, SILVER, ICE][g]
    s.ellipse(23, 23.5, 2.4, 2.4, WHITE)
    s.ellipse(16, 24, 7.5, 5.5, body)
    for x in (12.5, 19.5):
        s.ellipse(x, 28.5, 2.2, 1.3, body)
    for side in (-1, 1):
        s.poly([(16 + side * 1.5, 9), (16 + side * 3, 0.5), (16 + side * 5, 1), (16 + side * 4, 9.5)], body)
        s.line([(16 + side * 3.3, 2.5), (16 + side * 3.6, 8)], PINK, 1.0, tone=2)
    s.ellipse(16, 14, 7, 6, body)
    face(s, 16, 13, eye_dx=2.5)
    if g >= 3:
        # The moon rabbit's pestle and a crescent.
        s.line([(25, 18), (27, 27)], WOOD, 1.2, outline=True)
        s.ellipse(5, 6, 3, 3, GOLD)
        s.ellipse(6.5, 5, 2.6, 2.6, C.ramp("#f4f2ff", "#f4f2ff", "#f4f2ff", "#f4f2ff"), outline=False)
    gem(s, 16, 9.5, g, QI)
    stars(s, g)
    return s


def deer(g):
    s = Sprite()
    aura(s, g)
    body = [TAN, TAN, ORANGE, GOLD, WHITE, SKY][g]
    branches = [0, 1, 2, 3, 3, 4][g]
    s.ellipse(17, 22, 8, 5, body)
    quad_legs(s, body, 25, (11, 14, 20, 23))
    for (x, y) in ((14, 20), (19, 21), (16, 23)):
        s.px(x, y, C.hx("#fff6dc"))
    s.ellipse(13, 12, 6.5, 5.5, body)
    s.ellipse(13, 15.5, 3, 2, WHITE, outline=False)
    for side in (-1, 1):
        s.ellipse(13 + side * 6.5, 9, 2.2, 1.3, body)
    if branches:
        for side in (-1, 1):
            base = (13 + side * 3, 7)
            top = (13 + side * 6, 1)
            ant = GOLD if g >= 4 else WOOD
            s.line([base, top], ant, 1.2, outline=False, tone=1)
            for k in range(branches):
                t = (k + 1) / (branches + 1)
                px, py = base[0] + (top[0] - base[0]) * t, base[1] + (top[1] - base[1]) * t
                s.line([(px, py), (px + side * 2, py - 1.5)], ant, 1.0, tone=1)
    face(s, 13, 11, eye_dx=2.5)
    gem(s, 13, 7.5, g)
    stars(s, g)
    return s


def crane(g):
    s = Sprite()
    aura(s, g)
    body = [WHITE, WHITE, CLOUD, WHITE, GOLD, ICE][g]
    s.line([(14, 25), (13, 30)], RED, 1.0, tone=2)
    s.line([(18, 25), (19, 30)], RED, 1.0, tone=2)
    s.ellipse(16, 20, 7, 6, body)
    s.poly([(20, 17), (28, 14), (27, 22), (21, 23)], body)
    s.poly([(24, 16), (28, 14), (28, 20)], BLACK if g < 4 else PURPLE, outline=False)
    s.line([(14, 16), (12, 9)], body, 2.2, outline=True)
    s.ellipse(11.5, 8, 3.8, 3.3, body)
    s.poly([(7.8, 8.5), (3, 9.5), (7.8, 9.8)], YELLOW)
    s.ellipse(11.5, 5, 1.7, 1.2, RED, outline=False)
    s.eyes(10, 10, 7, 1)
    if g >= 2:
        for k in range(g):
            s.line([(22 + k, 24), (24 + k * 1.5, 29)], body if g < 4 else GOLD, 1.0, tone=2)
    stars(s, g)
    return s


def turtle(g):
    s = Sprite()
    aura(s, g, JADE if g == 4 else None)
    shell = [GREEN, JADE, TEAL, BROWN, GOLD, NAVY][g]
    skin = [LEAF, LEAF, JADE, TAN, TAN, TEAL][g]
    quad_legs(s, skin, 24, (10, 13, 20, 23))
    s.ellipse(26, 22, 3.5, 3, skin)
    s.ellipse(15.5, 20, 9, 6.5, shell)
    for (x, y) in ((12, 18), (16, 16.5), (20, 18), (14, 21.5), (18, 21.5)):
        s.ellipse(x, y, 1.8, 1.4, shell, outline=False, tone=3)
    s.ellipse(26, 18.5, 4.5, 4, skin)
    s.eyes(25, 27, 17, 2)
    if g >= 5:
        # Huyền Vũ: a serpent coiled on the shell.
        s.line([(8, 22), (7, 14), (10, 10), (14, 11)], NAVY, 2.0, outline=True)
        s.ellipse(15, 11, 2.2, 1.8, NAVY)
    gem(s, 26, 15, g)
    stars(s, g)
    return s


def tiger(g):
    s = Sprite()
    aura(s, g)
    body = [ORANGE, ORANGE, GOLD, ORANGE, WHITE, WHITE][g]
    stripe = C.hx("#2a1a10") if g < 4 else C.hx("#4a4260")
    if g >= 4:
        for side in (-1, 1):
            s.poly([(16 + side * 4, 18), (16 + side * 13, 10), (16 + side * 12, 20), (16 + side * 6, 23)], CLOUD if g == 4 else GOLD)
    s.line([(23, 24), (27, 21), (28, 16)], body, 2.0, outline=True)
    s.ellipse(16, 23, 7.5, 5.5, body)
    quad_legs(s, body, 26, (11, 14, 18, 21))
    s.ellipse(16, 13, 7.5, 6.5, body)
    for side in (-1, 1):
        s.ellipse(16 + side * 5.5, 7.5, 2.2, 2.2, body)
    s.ellipse(16, 16.5, 3.5, 2.3, WHITE, outline=False)
    for (x, y) in ((13, 8), (16, 7.5), (19, 8)):
        s.line([(x, y), (x, y + 1.5)], body, 0.8, tone=0)
        s.px(x, y, stripe)
        s.px(x, y + 1, stripe)
    for (x, y) in ((11, 21), (16, 20), (21, 21)):
        s.px(x, y, stripe)
        s.px(x, y + 1, stripe)
    face(s, 16, 12.5)
    if g >= 2:
        s.dots([(15, 6), (16, 6), (17, 6), (16, 7)], stripe)   # the 王 on the brow
    stars(s, g)
    return s


def dragon(g):
    s = Sprite()
    aura(s, g)
    body = [GREEN, JADE, TEAL, BLUE, GOLD, CRIMSON][g]
    belly = [LEAF, YELLOW, YELLOW, YELLOW, YELLOW, GOLD][g]
    pts = [(6, 28), (10, 24), (16, 26), (22, 23), (24, 17), (20, 13)]
    s.line(pts, body, 4.2, outline=True)
    s.line(pts, belly, 1.4, tone=2)
    if g >= 3:
        for (x, y) in ((11, 27), (20, 25)):
            s.poly([(x - 1, y), (x - 2.5, y + 3), (x + 1, y + 1)], body)
    s.ellipse(17, 10, 6.5, 5.5, body)
    s.ellipse(12, 12, 3, 2.3, body)
    if g >= 2:
        for side in (-1, 1):
            s.poly([(17 + side * 2, 6), (17 + side * 3.5, 0.5), (17 + side * 4, 6)], GOLD if g >= 3 else BONE)
    if g >= 3:
        s.line([(10, 12), (5, 14)], GOLD, 0.8, tone=2)
        s.line([(10, 13), (6, 17)], GOLD, 0.8, tone=2)
    if g >= 4:
        for (x, y) in ((22, 8), (24, 11), (25, 15)):
            s.poly([(x, y), (x + 3, y - 1), (x + 1.5, y + 1.5)], FIRE if g == 5 else GOLD, outline=False)
    s.eyes(15, 19, 9, 2)
    s.px(10, 12, NOSE)
    if g >= 5:
        s.ellipse(5, 6, 2.5, 2.5, QI)
        s.px(4, 5, C.hx("#ffffff"))
    stars(s, g)
    return s


BONE = C.ramp("#6a5a4a", "#b0a088", "#e6dcc4", "#fffaf0")


def bird(g):
    s = Sprite()
    aura(s, g, FIRE if g >= 3 else None)
    body = [YELLOW, ORANGE, TEAL, RED, GOLD, CRIMSON][g]
    tail = [None, ORANGE, JADE, FIRE, FIRE, GOLD][g]
    if tail:
        n = 2 + g
        for k in range(n):
            ang = math.pi * (0.55 + 0.6 * k / max(1, n - 1))
            end = (19 + 12 * math.cos(ang - math.pi / 2 + 0.6), 22 + 9 * math.sin(ang - math.pi / 2 + 0.6))
            s.line([(18, 22), end], tail, 1.6, outline=True)
            if g >= 2:
                s.ellipse(end[0], end[1], 1.4, 1.4, BLUE if g == 2 else GOLD, outline=False)
    s.rect(13, 25, 14, 29, ORANGE, outline=False)
    s.rect(17, 25, 18, 29, ORANGE, outline=False)
    s.ellipse(15.5, 20, 6.5, 6, body)
    s.ellipse(18, 21, 3.5, 2.5, body, tone=1)
    s.ellipse(14, 12, 5.5, 5, body)
    s.poly([(9, 12), (5.5, 13), (9, 14)], YELLOW if g else ORANGE)
    s.eyes(12, 15, 11, 2)
    if g >= 1:
        n = [0, 2, 3, 3, 4, 5][g]
        for k in range(n):
            s.line([(13 + k, 7), (12 + k * 1.5, 3 - (k % 2))], RED if g < 4 else GOLD, 1.0, tone=2)
    stars(s, g)
    return s


def unicorn(g):
    s = Sprite()
    aura(s, g)
    body = [TAN, WHITE, SKY, JADE, FIRE, GOLD][g]
    mane = [BROWN, HAIR_SILVER, BLUE, GREEN, RED, CHAOS][g]
    if g >= 2:
        for side in (-1,):
            s.poly([(17, 17), (27, 8), (28, 16), (21, 21)], CLOUD)
    s.line([(22, 21), (27, 23), (28, 28)], mane, 2.0, outline=True)
    s.ellipse(17, 21, 8, 5, body)
    quad_legs(s, body, 24, (11, 14, 20, 23))
    s.line([(12, 18), (11, 12)], body, 4.5, outline=True)
    s.ellipse(10, 9.5, 5, 4.5, body)
    s.ellipse(6.8, 11.5, 2.5, 2, body)
    s.poly([(12, 5), (16, 8), (15, 15), (13, 11)], mane)
    s.ellipse(12, 5.5, 1.5, 1.8, body)
    if g >= 3:
        s.poly([(9, 6), (8.5, -0.5), (10.5, 5.5)], GOLD)
    s.eyes(9, 9, 8.5, 2)
    s.px(5, 11, NOSE)
    if g >= 4:
        for (x, y) in ((11, 27), (22, 27)):
            s.poly([(x - 2, y + 2), (x, y - 1), (x + 2, y + 2)], FIRE, outline=False)
    stars(s, g)
    return s


def panda(g):
    s = Sprite()
    aura(s, g)
    white = [WHITE, WHITE, WHITE, CLOUD, WHITE, WHITE][g]
    dark = [BLACK, BLACK, BROWN, NAVY, BLACK, PURPLE][g]
    s.ellipse(16, 23, 8, 6, white)
    for x in (10, 22):
        s.ellipse(x, 21, 2.6, 3.5, dark)
    for x in (12, 20):
        s.ellipse(x, 27.5, 2.8, 2, dark)
    s.ellipse(16, 13, 8, 7, white)
    for side in (-1, 1):
        s.ellipse(16 + side * 6, 7, 2.5, 2.5, dark)
        s.ellipse(16 + side * 3, 12.5, 2, 2.5, dark, outline=False)
    s.eyes(12, 19, 12, 1, color=(255, 255, 255))
    s.px(16, 15, NOSE)
    s.dots([(11, 15), (21, 15)], BLUSH)
    if g >= 1:
        s.line([(24, 16), (26, 28)], GREEN, 1.4, outline=True)   # bamboo
        s.ellipse(27, 16, 1.8, 1.2, LEAF, outline=False)
    if g >= 3:
        s.rect(13, 19, 19, 20, RED if g < 5 else GOLD, outline=False)
    gem(s, 16, 8, g - 1)
    stars(s, g)
    return s


def fish(g):
    s = Sprite()
    aura(s, g, SKY if g < 5 else QI)
    body = [ORANGE, RED, GOLD, GOLD, JADE, NAVY][g]
    fin = [YELLOW, WHITE, FIRE, FIRE, GOLD, QI][g]
    s.poly([(22, 17), (30, 10), (28, 17), (30, 24)], fin)
    s.poly([(12, 11), (17, 6), (19, 11)], fin)
    s.poly([(13, 22), (16, 27), (18, 22)], fin)
    s.ellipse(15, 17, 9, 6, body)
    for (x, y) in ((12, 15), (15, 14), (18, 15), (13.5, 18), (16.5, 18)):
        s.ellipse(x, y, 1.4, 1.1, body, outline=False, tone=3)
    if g >= 1:
        s.ellipse(12, 19, 2, 1.4, WHITE, outline=False)
    s.eyes(9, 9, 15, 2)
    if g >= 3:
        s.line([(7, 18), (2, 22)], GOLD, 0.8, tone=2)
        s.line([(7, 16), (2, 13)], GOLD, 0.8, tone=2)
    if g >= 4:
        for side in (-1, 1):
            s.poly([(10, 12), (8 + side * 0, 7), (11, 11)], GOLD)
    if g >= 5:
        for (x, y) in ((4, 5), (8, 3), (25, 28)):
            s.ellipse(x, y, 1.2, 1.2, SKY, outline=False)
    stars(s, g)
    return s


def monkey(g):
    s = Sprite()
    aura(s, g)
    fur = [BROWN, TAN, GOLD, RED, GOLD, SILVER][g]
    s.line([(22, 25), (27, 22), (27, 16), (25, 14)], fur, 1.6, outline=True)
    s.ellipse(16, 23, 6.5, 5.5, fur)
    s.ellipse(16, 24, 3.5, 3.5, TAN, outline=False)
    quad_legs(s, fur, 26, (12.5, 19.5))
    for x in (9, 23):
        s.ellipse(x, 21, 2, 3, fur)
    s.ellipse(16, 13, 7, 6.5, fur)
    for side in (-1, 1):
        s.ellipse(16 + side * 7.5, 13, 2.2, 2.4, fur)
        s.ellipse(16 + side * 7.5, 13, 1.2, 1.3, SKIN, outline=False)
    s.ellipse(16, 14, 5, 4.5, SKIN, outline=False)
    s.eyes(13, 18, 12, 2)
    s.px(16, 15, NOSE)
    if g >= 2:
        s.rect(10, 7, 22, 8, GOLD, outline=False)   # the golden circlet
    if g >= 4:
        s.line([(6, 28), (8, 4)], GOLD, 1.6, outline=True)   # the staff
    if g >= 5:
        for (x, y) in ((6, 29), (26, 29)):
            s.ellipse(x, y, 4, 1.8, CLOUD)
    stars(s, g)
    return s


FAMILIES = [fox, rabbit, deer, crane, turtle, tiger, dragon, bird, unicorn, panda, fish, monkey]

NAMES = [
    ["Sơn Hồ", "Linh Hồ", "Tam Vĩ Hồ", "Ngũ Vĩ Hồ", "Thất Vĩ Hồ", "Cửu Vĩ Thiên Hồ"],
    ["Bạch Thố", "Tuyết Thố", "Nguyệt Thố", "Ngọc Thố", "Quế Cung Thố", "Thái Âm Thần Thố"],
    ["Hoàng Lộc", "Mai Hoa Lộc", "Linh Lộc", "Kim Giác Lộc", "Bạch Ngọc Lộc", "Cửu Sắc Thần Lộc"],
    ["Bạch Hạc", "Đan Đỉnh Hạc", "Vân Hạc", "Tiên Hạc", "Kim Vũ Hạc", "Thiên Niên Thần Hạc"],
    ["Thanh Quy", "Lục Mao Quy", "Linh Quy", "Thạch Giáp Quy", "Kim Giáp Quy", "Huyền Vũ"],
    ["Ly Miêu", "Sơn Hổ", "Kim Văn Hổ", "Xích Diễm Hổ", "Phi Vân Hổ", "Bạch Hổ Thần Quân"],
    ["Thanh Xà", "Linh Xà", "Giao Long", "Thanh Long", "Kim Long", "Tổ Long"],
    ["Hoàng Kê", "Cẩm Kê", "Khổng Tước", "Hỏa Điểu", "Kim Ô", "Phượng Hoàng"],
    ["Mã Câu", "Bạch Câu", "Thiên Mã", "Kỳ Lân Tử", "Hỏa Kỳ Lân", "Thánh Kỳ Lân"],
    ["Trúc Hùng", "Thực Thiết", "Linh Hùng", "Huyền Hùng", "Bá Hùng", "Thực Thiết Thần Thú"],
    ["Lý Ngư", "Cẩm Lý", "Kim Lý", "Long Ngư", "Lý Hóa Long", "Bắc Minh Côn"],
    ["Hầu Tử", "Linh Hầu", "Thông Tí Viên", "Xích Khao Hầu", "Lục Nhĩ Mi Hầu", "Thạch Hầu Thánh"],
]


def main():
    ims = [[FAMILIES[f](g).image() for g in range(6)] for f in range(12)]
    if len(sys.argv) > 1:
        S = 136
        sheet = Image.new("RGB", (6 * (S + 6), 12 * (S + 6)), (255, 255, 255))
        for f in range(12):
            for g in range(6):
                fr = C.framed(ims[f][g], g)
                sheet.paste(fr, (g * (S + 6), f * (S + 6)), fr)
        sheet.save(sys.argv[1])
        return
    for f in range(12):
        for g in range(6):
            ims[f][g].save(os.path.join(RES, "beast_%02d.png" % (f * 6 + g)))
    # The six frames of the grades, drawn by the app behind characters and beasts.
    for g in range(6):
        C.frame(g).save(os.path.join(RES, "frame_%d.png" % g))
    print("72 beasts, 6 frames")


if __name__ == "__main__":
    main()
