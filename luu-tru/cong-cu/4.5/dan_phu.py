"""Đan dược and phù chú (8.8): the eighteen items (Treasure.ITEM_NAMES) in chibi pixel art: a pill or
pills on a small dish with a glow, or a talisman of coloured paper with its own sign in cinnabar.

    python tools/dan_phu.py            writes art_item_0 … art_item_17 into res/drawable-nodpi
    python tools/dan_phu.py out.png    a preview sheet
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


def pill(color, n=1, rings=False, glow=None):
    s = Sprite()
    if glow:
        ring = s.m_ellipse(16, 15, 12, 11) & ~s.m_ellipse(16, 15, 10.8, 9.8)
        s.paint(ring, glow, outline=False, tone=3)
    s.ellipse(16, 25, 11, 3.5, WHITE)
    s.ellipse(16, 24.2, 8, 1.8, SKY, outline=False, tone=3)
    spots = {1: [(16, 15)], 2: [(12, 17), (20, 16)], 3: [(11, 19), (21, 19), (16, 13)]}[n]
    r = 7 if n == 1 else (5 if n == 2 else 4.5)
    for (x, y) in spots:
        s.ellipse(x, y, r, r, color)
        s.ellipse(x - r * 0.35, y - r * 0.35, r * 0.3, r * 0.3, C.ramp("#ffffff", "#ffffff", "#ffffff", "#ffffff"), outline=False)
    if rings:
        for k in range(3):
            ring = s.m_ellipse(16, 15, 9 + k * 0.0, 3 + k * 1.5) & ~s.m_ellipse(16, 15, 8, 2 + k * 1.5)
            s.paint(ring & ~s.m_ellipse(16, 15, 6.6, 6.6), GOLD, outline=False, tone=2)
    s.sparkle(26, 6, 1)
    return s


def talisman(paper, sign, ink=RED):
    s = Sprite()
    s.poly([(9, 3), (23, 3), (24, 28), (20, 26), (16, 29), (12, 26), (8, 28)], paper)
    s.rect(11, 5, 21, 7, ink, outline=False, tone=1)
    sign(s, ink)
    return s


def sign_fire(s, ink):
    s.poly([(12, 23), (13, 15), (16, 10), (19, 15), (20, 23)], FIRE)
    s.poly([(14, 22), (15, 17), (16, 14), (17, 17), (18, 22)], YELLOW, outline=False)


def sign_shield(s, ink):
    s.poly([(11, 10), (21, 10), (21, 17), (16, 23), (11, 17)], ink)
    s.poly([(13, 12), (19, 12), (19, 16.5), (16, 20), (13, 16.5)], PAPER, outline=False, tone=3)


def sign_eye(s, ink):
    s.ellipse(16, 16, 5.5, 3.5, WHITE)
    s.ellipse(16, 16, 2, 2, ink)
    s.line([(16, 9), (16, 11)], ink, 0.8, tone=1)


def sign_gate(s, ink):
    s.rect(11, 11, 13, 24, ink, outline=False, tone=1)
    s.rect(19, 11, 21, 24, ink, outline=False, tone=1)
    s.rect(10, 10, 22, 12, ink, outline=False, tone=1)
    s.ellipse(16, 18, 2.5, 3.5, QI, outline=False)


def sign_calm(s, ink):
    s.ellipse(16, 17, 5, 5, ink)
    s.ellipse(16, 17, 3, 3, PAPER, outline=False, tone=3)
    s.line([(16, 10), (16, 24)], ink, 0.8, tone=1)


def sign_thunder(s, ink):
    s.poly([(17, 9), (12, 18), (16, 18), (14, 25), (21, 15), (17, 15), (19, 9)], YELLOW)


def sign_seal(s, ink):
    s.rect(11, 11, 21, 23, ink)
    s.rect(13, 13, 19, 21, PAPER, outline=False, tone=3)
    s.line([(13, 13), (19, 21)], ink, 0.8, tone=1)
    s.line([(19, 13), (13, 21)], ink, 0.8, tone=1)


def sign_coin(s, ink):
    s.ellipse(16, 17, 5.5, 5.5, GOLD)
    s.rect(14.5, 15.5, 17.5, 18.5, BROWN)


def sign_furnace(s, ink):
    s.ellipse(16, 19, 5, 4, ink)
    s.rect(11, 14, 21, 16, ink, outline=False, tone=1)
    for x in (13, 16, 19):
        s.line([(x, 12), (x, 9)], FIRE, 0.8, tone=2)


ITEMS = [
    lambda: pill(QI, 1, glow=QI),                          # Tụ Linh Đan
    lambda: talisman(YELLOW, sign_fire),                   # Thiên Hỏa Phù
    lambda: pill(RED, 1, glow=FIRE),                       # Phá Cảnh Đan
    lambda: talisman(YELLOW, sign_shield),                 # Hộ Lô Phù
    lambda: pill(GREEN, 2),                                # Bồi Nguyên Đan
    lambda: pill(PURPLE, 1),                               # Ngưng Thần Đan
    lambda: pill(PINK, 2),                                 # Hộ Mạch Đan
    lambda: pill(WHITE, 3),                                # Tẩy Tủy Đan
    lambda: pill(GOLD, 1, rings=True, glow=GOLD),          # Cửu Chuyển Kim Đan
    lambda: pill(SKY, 2, glow=SKY),                        # Khai Linh Đan
    lambda: pill(JADE, 3),                                 # Thọ Nguyên Đan
    lambda: talisman(YELLOW, sign_eye),                    # Tầm Bảo Phù
    lambda: talisman(SKY, sign_gate, NAVY),                # Bí Cảnh Phù
    lambda: talisman(WHITE, sign_calm, BLUE),              # Định Thần Phù
    lambda: talisman(PURPLE, sign_thunder, NAVY),          # Dẫn Lôi Phù
    lambda: talisman(YELLOW, sign_seal),                   # Phong Ấn Phù
    lambda: talisman(ORANGE, sign_coin, CRIMSON),          # Tụ Bảo Phù
    lambda: talisman(YELLOW, sign_furnace),                # Luyện Hóa Phù
]


def main():
    ims = [f().image() for f in ITEMS]
    if len(sys.argv) > 1:
        S = 128
        sheet = Image.new("RGB", (9 * (S + 6), 2 * (S + 6)), (250, 248, 242))
        for i, im in enumerate(ims):
            sheet.paste(im, ((i % 9) * (S + 6), (i // 9) * (S + 6)), im)
        sheet.save(sys.argv[1])
        return
    for i, im in enumerate(ims):
        im.save(os.path.join(RES, "art_item_%d.png" % i))
    print("18 items")


if __name__ == "__main__":
    main()
