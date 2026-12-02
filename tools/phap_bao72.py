"""72 pháp bảo (8.8) in chibi pixel art (tools/chibi.py): each of the twelve kinds of the six grades its
own object, as its name says (Treasure.NAMES), in the metals of its grade, on the frame of its grade.

    python tools/phap_bao72.py            writes badge_00 … badge_71 (framed) into res/drawable-nodpi
    python tools/phap_bao72.py out.png    a preview sheet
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

# The metals and accents of each grade: blade, trim, wood, gem.
METAL = [IRON, STEEL, SILVER, STEEL, SILVER, SILVER]
TRIM = [BROWN, TEAL, GOLD, GOLD, BLACK, GOLD]
SHAFT = [WOOD, WOOD, RED, CRIMSON, BLACK, PURPLE]
GEM = [RED, JADE, RED, FIRE, QI, CHAOS]


def P(t, w=0.0, a=(5.0, 27.0), b=(27.0, 5.0)):
    """A point along the diagonal (bottom left to top right), `w` across it."""
    ux, uy = b[0] - a[0], b[1] - a[1]
    L = math.hypot(ux, uy)
    ux, uy = ux / L, uy / L
    return (a[0] + ux * L * t - uy * w, a[1] + uy * L * t + ux * w)


def shine(s, g):
    if g >= 3:
        s.sparkle(27, 27, 1)
    if g >= 4:
        s.sparkle(4, 4, 1)


# --- Shapes used by many -------------------------------------------------------------------------

def blade(s, g, t0=0.32, t1=1.0, w=2.2, curve=0.0, col=None):
    col = col or METAL[g]
    w *= 1.3
    left = [P(t0 + (t1 - t0) * k / 6, -w - curve * math.sin(math.pi * k / 6)) for k in range(7)]
    right = [P(t0 + (t1 - t0) * k / 6, w * (1 - k / 7) - curve * math.sin(math.pi * k / 6) * 0.3) for k in range(7)]
    s.poly(left + [P(t1, 0)] + right[::-1], col)
    s.line([P(t0 + 0.05, -0.3), P(t1 - 0.08, -0.3 - curve * 0.6)], col, 0.7, tone=3)


def hilt(s, g, t=0.3, guard=4.0):
    s.line([P(0.08), P(t - 0.02)], SHAFT[g], 2.6, outline=True)
    s.line([P(t, -guard - 0.5), P(t, guard + 0.5)], TRIM[g], 2.2, outline=True)
    s.ellipse(*P(0.06), 1.5, 1.5, TRIM[g])


def shaft(s, g, t0=0.0, t1=0.75, w=1.4, col=None):
    s.line([P(t0), P(t1)], col or SHAFT[g], w + 1.0, outline=True)


def round_(s, cx, cy, r, col, inner=None, rim=None):
    s.ellipse(cx, cy, r, r, col)
    if inner:
        s.ellipse(cx, cy, r * 0.62, r * 0.62, inner, outline=False)
    if rim:
        ring = s.m_ellipse(cx, cy, r - 0.6, r - 0.6) & ~s.m_ellipse(cx, cy, r - 1.8, r - 1.8)
        s.paint(ring, rim, outline=False, tone=2)


# --- The 72 ------------------------------------------------------------------------------------

def doan_kiem(s, g):
    hilt(s, g, 0.38, 3.5); blade(s, g, 0.4, 0.92, 2.0)


def don_dao(s, g):
    hilt(s, g, 0.32, 3.0); blade(s, g, 0.34, 1.0, 2.4, curve=1.6)


def truong_thuong(s, g):
    shaft(s, g, 0.0, 0.8); s.poly([P(0.78, -2), P(1.0, 0), P(0.78, 2), P(0.74, 0)], METAL[g]); s.ellipse(*P(0.74), 1.4, 1.4, RED)


def cung(s, g):
    pts = [(9 + 10 * math.sin(math.pi * k / 10) * 0.9, 4 + 24 * k / 10) for k in range(11)]
    s.line(pts, SHAFT[g], 2.0, outline=True)
    s.line([(9, 4), (9, 28)], SILVER, 0.6, tone=3)
    s.line([(9, 16), (27, 16)], WOOD, 1.0, outline=False, tone=1)
    s.poly([(26, 14), (30, 16), (26, 18)], METAL[g])


def riu(s, g):
    shaft(s, g, 0.0, 0.95, 1.8); s.poly([P(0.72, 0), P(0.6, 6), P(0.95, 7.5), P(0.95, 0)], METAL[g])


def con(s, g):
    shaft(s, g, -0.05, 1.05, 2.2)
    for t in (0.0, 0.98):
        s.line([P(t - 0.04), P(t + 0.04)], TRIM[g], 2.4, outline=True)


def thiet_thuan(s, g):
    s.poly([(7, 5), (25, 5), (25, 17), (16, 28), (7, 17)], METAL[g])
    s.poly([(10, 8), (22, 8), (22, 16), (16, 24), (10, 16)], TRIM[g])
    s.ellipse(16, 13, 2.5, 2.5, GEM[g])


def cau_liem(s, g):
    shaft(s, g, 0.0, 0.85, 1.6)
    s.line([P(0.82), (24, 4), (29, 8), (27, 12)], METAL[g], 2.0, outline=True)


def thiet_gian(s, g):
    hilt(s, g, 0.3, 3)
    s.line([P(0.32), P(0.98)], METAL[g], 3.4, outline=True)
    for t in (0.45, 0.6, 0.75, 0.9):
        s.line([P(t, -1.6), P(t, 1.6)], METAL[g], 0.8, tone=1)


def phi_trao(s, g):
    s.line([(4, 28), (8, 22), (6, 16), (10, 12)], IRON, 1.0, tone=1)
    s.ellipse(16, 12, 4, 4, METAL[g])
    for k in range(4):
        ang = -math.pi / 2 + (k - 1.5) * 0.45
        s.line([(16 + 3 * math.cos(ang), 12 + 3 * math.sin(ang)), (16 + 9 * math.cos(ang), 12 + 9 * math.sin(ang))], METAL[g], 1.6, outline=True)


def no(s, g):
    s.line([(6, 22), (24, 12)], SHAFT[g], 2.6, outline=True)
    s.line([(14, 8), (20, 18), (24, 24)], METAL[g], 1.8, outline=True)
    s.line([(14, 8), (24, 24)], SILVER, 0.6, tone=3)
    s.poly([(23, 10), (28, 9), (25, 13)], METAL[g])


def song_tiet_con(s, g):
    s.line([(5, 25), (11, 15)], SHAFT[g], 2.4, outline=True)
    s.line([(21, 26), (25, 14)], SHAFT[g], 2.4, outline=True)
    s.line([(11, 14), (16, 9), (21, 10), (25, 13)], METAL[g], 0.8, tone=2)


def song_kiem(s, g):
    for side in (1, -1):
        a, b = ((6, 26), (26, 6)) if side == 1 else ((26, 26), (6, 6))
        s.line([a, ((a[0] + b[0]) / 2 + (b[0] - a[0]) * 0.08, (a[1] + b[1]) / 2 - 2)], METAL[g], 2.2, outline=True)
        s.line([((a[0] + b[0]) / 2 - (b[0] - a[0]) * 0.1, (a[1] + b[1]) / 2 + 3), b], METAL[g], 1.8, outline=True)
    s.ellipse(16, 16, 2, 2, GEM[g])


def thiet_phien(s, g):
    for k in range(9):
        ang = math.pi * (1.1 + 0.8 * k / 8)
        s.line([(16, 26), (16 + 13 * math.cos(ang), 26 + 13 * math.sin(ang))], METAL[g] if k % 2 else TRIM[g], 2.4, outline=True)
    s.ellipse(16, 26, 2, 2, GEM[g])


def phat_tran(s, g):
    s.line([(22, 28), (16, 12)], SHAFT[g], 1.6, outline=True)
    s.ellipse(16, 11, 2, 1.6, TRIM[g])
    for k in range(7):
        s.line([(16, 10), (6 + k * 1.2, 2 + k * 0.4)], WHITE, 1.0, tone=2 + (k % 2))


def phi_tieu(s, g):
    for (x, y) in ((9, 22), (16, 16), (23, 10)):
        s.poly([(x, y - 5), (x + 2, y), (x, y + 5), (x - 2, y)], METAL[g])
        s.line([(x, y + 4), (x, y + 7)], RED, 1.0, tone=2)


def xich_lien(s, g):
    for k in range(9):
        t = k / 8
        x, y = 5 + 22 * t, 16 + 8 * math.sin(t * 5)
        ring = s.m_ellipse(x, y, 1.8, 1.8) & ~s.m_ellipse(x, y, 0.8, 0.8)
        s.paint(ring, METAL[g])
    s.poly([(26, 14), (30, 18), (26, 22)], METAL[g])


def nguyet_nha_san(s, g):
    shaft(s, g, 0.0, 0.85)
    m = s.m_ellipse(*P(0.9), 5, 5) & ~s.m_ellipse(*P(1.02), 4.5, 4.5)
    s.paint(m, METAL[g])
    s.poly([P(-0.05, -2), P(0.05, -2), P(0.05, 2), P(-0.05, 2)], METAL[g])


def ngoc_tieu(s, g):
    s.line([P(0.05), P(0.95)], JADE if g < 4 else METAL[g], 2.6, outline=True)
    for t in (0.35, 0.5, 0.65, 0.8):
        s.px(*P(t), C.hx("#14211c"))
    s.line([P(0.06), P(-0.02, 2), P(-0.06, 4)], RED, 1.0, tone=2)


def linh_dang(s, g):
    s.line([(16, 2), (16, 6)], TRIM[g], 1.0, tone=1)
    s.rect(11, 6, 21, 8, TRIM[g])
    s.ellipse(16, 16, 7, 8, RED)
    s.ellipse(16, 16, 3.5, 5, YELLOW, outline=False)
    s.rect(12, 24, 20, 26, TRIM[g])
    s.line([(16, 26), (16, 30)], RED, 1.0, tone=2)


def phong_linh(s, g):
    s.line([(16, 2), (16, 7)], TRIM[g], 1.0, tone=1)
    s.poly([(10, 14), (13, 7), (19, 7), (22, 14)], METAL[g])
    for x in (12, 16, 20):
        s.line([(x, 14), (x, 21)], SILVER, 0.6, tone=3)
    s.rect(14, 22, 18, 28, PAPER)


def ty_ba(s, g):
    s.ellipse(13, 20, 7, 8, WOOD)
    s.line([(16, 14), (25, 3)], WOOD, 2.2, outline=True)
    s.ellipse(13, 20, 2, 2, BLACK, outline=False)
    for k in range(3):
        s.line([(10 + k, 26), (24 + k * 0.6, 4)], SILVER, 0.5, tone=3)


def ngoc_boi(s, g):
    s.line([(16, 2), (16, 7)], RED, 1.0, tone=2)
    ring = s.m_ellipse(16, 15, 8, 8) & ~s.m_ellipse(16, 15, 3, 3)
    s.paint(ring, JADE)
    s.line([(16, 23), (16, 28)], RED, 1.0, tone=2)
    s.poly([(14, 27), (18, 27), (19, 31), (13, 31)], RED)


def ngoc_tram(s, g):
    s.line([P(0.0), P(0.8)], TRIM[g], 1.4, outline=True)
    s.ellipse(*P(0.85), 3.5, 3.5, JADE)
    s.ellipse(*P(0.85, 3), 2, 2, PINK)


def yen_nguyet_dao(s, g):
    shaft(s, g, 0.0, 0.7, 1.6)
    s.poly([P(0.66, 0), P(0.7, -4), P(0.98, -5), P(1.04, -1), P(0.9, 1.5), P(0.7, 1.5)], METAL[g])
    s.ellipse(*P(0.7, -3), 1.2, 1.2, GEM[g])


def phuong_thien_kich(s, g):
    shaft(s, g, 0.0, 0.85, 1.6)
    s.poly([P(0.85, -1.5), P(1.02, 0), P(0.85, 1.5)], METAL[g])
    for side in (-1, 1):
        m = s.m_ellipse(*P(0.78, side * 3.5), 2.8, 2.8) & ~s.m_ellipse(*P(0.78, side * 4.5), 2.2, 2.2)
        s.paint(m, METAL[g])


def bat_xa_mau(s, g):
    shaft(s, g, 0.0, 0.7, 1.6)
    pts = [P(0.7 + 0.04 * k, 1.5 * math.sin(k * 1.4)) for k in range(8)]
    s.line(pts, METAL[g], 2.0, outline=True)


def luu_tinh_chuy(s, g):
    s.line([(6, 26), (10, 18), (18, 14)], IRON, 0.8, tone=1)
    s.ellipse(22, 10, 5.5, 5.5, METAL[g])
    for ang in range(0, 360, 45):
        a = math.radians(ang)
        s.poly([(22 + 4.5 * math.cos(a - 0.3), 10 + 4.5 * math.sin(a - 0.3)), (22 + 8 * math.cos(a), 10 + 8 * math.sin(a)), (22 + 4.5 * math.cos(a + 0.3), 10 + 4.5 * math.sin(a + 0.3))], METAL[g], outline=False, tone=1)


def song_cau(s, g):
    for x0 in (8, 18):
        s.line([(x0, 28), (x0 + 1, 10), (x0 + 5, 5), (x0 + 7, 9)], METAL[g], 1.8, outline=True)
        s.poly([(x0 - 2, 22), (x0 + 4, 21), (x0 + 1, 24)], TRIM[g])


def tram_ma_dao(s, g):
    shaft(s, g, 0.0, 0.42, 2.0)
    s.line([P(0.42, -3.5), P(0.42, 3.5)], TRIM[g], 1.6, outline=True)
    blade(s, g, 0.44, 1.0, 3.6, curve=1.0)


def lang_nha_bong(s, g):
    shaft(s, g, 0.0, 0.45, 1.8)
    s.line([P(0.45), P(0.98)], WOOD, 4.0, outline=True)
    for t in (0.52, 0.62, 0.72, 0.82, 0.92):
        for side in (-1, 1):
            s.px(*P(t, side * 2.6), C.hx("#dfe6f2"))


def tam_xoa_kich(s, g):
    shaft(s, g, 0.0, 0.75, 1.6)
    s.line([P(0.75, -3.5), P(0.75, 3.5)], METAL[g], 1.4, outline=True)
    for side in (-3.5, 0, 3.5):
        s.line([P(0.75, side), P(0.98 if side == 0 else 0.92, side)], METAL[g], 1.4, outline=True)


def ho_trao(s, g):
    s.ellipse(14, 20, 7, 6, ORANGE)
    for k in range(4):
        x = 9 + k * 3.4
        s.poly([(x, 15), (x + 1.2, 6 + abs(k - 1.5)), (x + 2.4, 15)], METAL[g])
    s.rect(9, 24, 19, 28, BROWN)


def that_tinh_dao(s, g):
    hilt(s, g, 0.3, 3.5); blade(s, g, 0.32, 1.0, 2.6, curve=0.8)
    for k in range(7):
        s.px(*P(0.38 + k * 0.08, -1 - 0.4 * (k % 2)), C.hx("#ffe066"))


def long_dau_quai(s, g):
    s.line([(14, 30), (16, 10)], SHAFT[g], 1.8, outline=True)
    s.ellipse(18, 8, 4.5, 3.5, GOLD)
    s.poly([(20, 6), (26, 4), (23, 9)], GOLD)
    s.px(18, 7, C.hx("#e8403a"))


def kim_cuong_trac(s, g):
    ring = s.m_ellipse(16, 16, 10, 10) & ~s.m_ellipse(16, 16, 6.5, 6.5)
    s.paint(ring, GOLD)
    for ang in range(0, 360, 60):
        a = math.radians(ang)
        s.ellipse(16 + 8.3 * math.cos(a), 16 + 8.3 * math.sin(a), 1.2, 1.2, GEM[g], outline=False)


def ho_lo(s, g):
    s.ellipse(16, 21, 7.5, 7.5, ORANGE if g < 5 else PURPLE)
    s.ellipse(16, 11, 4.5, 4.5, ORANGE if g < 5 else PURPLE)
    s.rect(15, 4, 17, 7, WOOD)
    s.line([(12, 15), (20, 15)], RED, 1.0, tone=2)
    s.line([(19, 15), (24, 18), (23, 24)], RED, 0.8, tone=2)


def bat_quai_kinh(s, g):
    s.poly([(16, 3), (25, 7), (29, 16), (25, 25), (16, 29), (7, 25), (3, 16), (7, 7)], GOLD)
    round_(s, 16, 16, 7.5, SKY)
    for ang in range(0, 360, 45):
        a = math.radians(ang)
        s.px(16 + 10.5 * math.cos(a), 16 + 10.5 * math.sin(a), C.hx("#2a1a10"))


def kim_cang_chu(s, g):
    s.line([(16, 10), (16, 22)], GOLD, 2.0, outline=True)
    s.ellipse(16, 16, 2.4, 2.4, GOLD)
    for y0, d in ((9, -1), (23, 1)):
        for dx in (-3, 0, 3):
            s.line([(16, y0), (16 + dx, y0 + d * 5), (16, y0 + d * 7)], GOLD, 1.0, outline=False, tone=2 + (dx == 0))


def linh_phu(s, g):
    s.rect(10, 3, 22, 29, YELLOW)
    s.line([(13, 7), (19, 7)], RED, 1.0, tone=1)
    s.line([(16, 7), (16, 25), (13, 22), (19, 19)], RED, 1.0, tone=1)
    s.ellipse(16, 13, 2, 2, RED, outline=False)


def tu_kim_bat(s, g):
    s.ellipse(16, 18, 11, 7, PURPLE)
    s.ellipse(16, 15, 9.5, 3, BLACK, outline=False)
    s.line([(7, 19), (25, 19)], GOLD, 0.8, tone=2)
    s.rect(12, 24, 20, 26, GOLD)


def phien_ky(s, g):
    s.line([(7, 30), (7, 2)], SHAFT[g], 1.6, outline=True)
    s.poly([(8, 4), (26, 6), (23, 12), (26, 18), (8, 20)], RED if g < 4 else BLACK)
    s.ellipse(15, 12, 3, 3, GOLD)


def ngoc_tinh_binh(s, g):
    s.ellipse(16, 21, 7, 7.5, WHITE)
    s.rect(14, 8, 18, 14, WHITE)
    s.ellipse(16, 7, 3, 1.5, WHITE)
    s.line([(16, 6), (21, 1)], LEAF, 1.0, tone=2)
    s.line([(18, 4), (22, 5)], LEAF, 1.0, tone=3)
    s.line([(10, 20), (22, 20)], SKY, 0.8, tone=2)


def lien_hoa_dai(s, g):
    s.rect(9, 24, 23, 28, GOLD)
    for k in range(5):
        x = 8 + k * 4
        s.poly([(x, 24), (x + 2, 12 + abs(k - 2) * 2), (x + 4, 24)], PINK)
    s.ellipse(16, 10, 2, 2, GOLD)


def khon_tien_thang(s, g):
    for r in (10, 7.5, 5):
        ring = s.m_ellipse(16, 16, r, r) & ~s.m_ellipse(16, 16, r - 1.6, r - 1.6)
        s.paint(ring, GOLD if r != 7.5 else TAN)
    s.line([(24, 22), (29, 28)], GOLD, 1.4, outline=True)


def phien_thien_an(s, g):
    s.rect(8, 15, 24, 28, GOLD)
    s.poly([(11, 15), (13, 8), (19, 8), (21, 15)], GOLD)
    s.ellipse(16, 6, 3, 2.4, GOLD)
    s.rect(11, 19, 21, 25, RED, outline=False, flat=True)


def lac_bao_kim_tien(s, g):
    round_(s, 16, 16, 11, GOLD)
    s.rect(13, 13, 19, 19, BROWN)
    s.rect(14.5, 14.5, 17.5, 17.5, C.ramp("#f3f1ec", "#f3f1ec", "#f3f1ec", "#f3f1ec"), outline=False)
    for (x, y) in ((16, 8), (16, 24), (8, 16), (24, 16)):
        s.px(x, y, C.hx("#6a3c08"))


def tu_kim_linh(s, g):
    s.line([(16, 2), (16, 6)], GOLD, 1.4, outline=True)
    s.poly([(9, 22), (11, 8), (16, 6), (21, 8), (23, 22)], PURPLE)
    s.rect(7, 21, 25, 24, GOLD)
    s.ellipse(16, 26, 2, 2, GOLD)


def am_duong_kiem(s, g):
    hilt(s, g, 0.32, 3.5)
    blade(s, g, 0.34, 1.0, 2.4, col=WHITE)
    m = s.m_poly([P(0.34, 0), P(1.0, 0), P(0.34, 2.4)])
    s.paint(m, BLACK, outline=False)


def can_khon_quyen(s, g):
    ring = s.m_ellipse(16, 16, 11, 11) & ~s.m_ellipse(16, 16, 7, 7)
    s.paint(ring, GOLD)
    ring2 = s.m_ellipse(16, 16, 9.5, 9.5) & ~s.m_ellipse(16, 16, 8.5, 8.5)
    s.paint(ring2, RED, outline=False)


def hon_thien_lang(s, g):
    pts = [(4 + 24 * k / 12, 16 + 9 * math.sin(k * 0.9)) for k in range(13)]
    s.line(pts, RED, 3.2, outline=True)
    s.line(pts, RED, 1.0, tone=3)


def phong_hoa_luan(s, g):
    for (x, y) in ((11, 20), (21, 12)):
        for ang in range(0, 360, 45):
            a = math.radians(ang)
            s.poly([(x + 5 * math.cos(a - 0.3), y + 5 * math.sin(a - 0.3)), (x + 8.5 * math.cos(a), y + 8.5 * math.sin(a)), (x + 5 * math.cos(a + 0.3), y + 5 * math.sin(a + 0.3))], FIRE, outline=False)
        ring = s.m_ellipse(x, y, 6, 6) & ~s.m_ellipse(x, y, 3.5, 3.5)
        s.paint(ring, GOLD)


def dinh_hai_chau(s, g):
    for (x, y) in ((6, 25), (26, 25), (16, 28)):
        s.poly([(x - 3, y + 2), (x, y - 2), (x + 3, y + 2)], SKY, outline=False, tone=2)
    round_(s, 16, 15, 9, SKY)
    s.ellipse(13, 12, 2.5, 2, WHITE, outline=False)


def ngoc_nhu_y(s, g):
    s.line([(6, 26), (12, 22), (18, 20), (22, 14)], JADE, 2.2, outline=True)
    s.ellipse(24, 10, 5, 4, JADE)
    s.ellipse(24, 10, 2, 1.6, GOLD, outline=False)
    s.ellipse(5.5, 26.5, 2, 2, JADE)


def thai_cuc_do(s, g):
    s.rect(4, 7, 28, 25, PAPER)
    for x in (3, 29):
        s.rect(x - 1, 5, x + 1, 27, WOOD)
    m = s.m_ellipse(16, 16, 6.5, 6.5)
    s.paint(m, WHITE)
    s.paint(m & (s.xx > 16), BLACK, outline=False)
    s.ellipse(16, 13, 1.2, 1.2, BLACK, outline=False)
    s.ellipse(16, 19, 1.2, 1.2, WHITE, outline=False)


def ngu_hoa_phien(s, g):
    s.line([(16, 30), (16, 20)], WOOD, 1.6, outline=True)
    s.ellipse(16, 13, 10, 9, RED)
    for (x, y) in ((11, 11), (16, 8), (21, 11), (13, 16), (19, 16)):
        s.poly([(x - 1.5, y + 2), (x, y - 2), (x + 1.5, y + 2)], FIRE, outline=False)


def dinh_phong_chau(s, g):
    round_(s, 16, 16, 9, CLOUD)
    s.line([(9, 13), (14, 11), (20, 13), (16, 16)], SKY, 1.0, tone=1)
    s.line([(10, 19), (17, 18), (22, 20)], SKY, 1.0, tone=1)


def that_bao_dieu_thu(s, g):
    s.line([(16, 30), (16, 12)], BROWN, 2.2, outline=True)
    s.line([(16, 18), (10, 12)], BROWN, 1.4, outline=True)
    s.line([(16, 16), (22, 10)], BROWN, 1.4, outline=True)
    for (x, y, c) in ((10, 10, RED), (16, 7, BLUE), (22, 8, GOLD), (8, 15, JADE), (24, 14, PURPLE), (13, 12, PINK), (19, 12, ORANGE)):
        s.ellipse(x, y, 1.8, 1.8, c)


def cuu_long_hoa_trao(s, g):
    s.ellipse(16, 18, 11, 11, CRIMSON)
    s.rect(4, 18, 28, 29, C.ramp("#ffffff", "#ffffff", "#ffffff", "#ffffff"), outline=False)
    s.a[18:, :] = s.a[18:, :] & False | s.a[18:, :]
    s.rect(5, 18, 27, 21, GOLD)
    for k in range(5):
        s.poly([(8 + k * 4, 18), (9 + k * 4, 12), (10 + k * 4, 18)], FIRE, outline=False)
    s.ellipse(16, 6, 2, 2, GOLD)


def tu_dien_chuy(s, g):
    shaft(s, g, 0.0, 0.55, 1.8)
    s.ellipse(*P(0.72), 5.5, 5.5, PURPLE)
    s.poly([(24, 2), (20, 8), (23, 8), (19, 14), (27, 6), (24, 6), (27, 2)], YELLOW)


def hien_vien_kiem(s, g):
    hilt(s, g, 0.3, 4.5)
    blade(s, g, 0.32, 1.0, 2.8, col=GOLD)
    for t in (0.45, 0.6, 0.75):
        s.px(*P(t, -0.5), C.hx("#e8403a"))


def ban_co_phu(s, g):
    shaft(s, g, 0.0, 0.95, 2.0)
    s.poly([P(0.6, 0), P(0.5, 8), P(0.98, 9), P(1.0, 0)], BRONZE)
    s.poly([P(0.6, 0), P(0.55, -5), P(0.85, -5.5), P(0.9, 0)], BRONZE)


def dong_hoang_chung(s, g):
    s.ellipse(16, 5, 3, 2, BRONZE)
    s.poly([(9, 26), (10, 9), (16, 6), (22, 9), (23, 26)], BRONZE)
    s.rect(7, 25, 25, 28, GOLD)
    for y in (13, 18):
        s.line([(11, y), (21, y)], GOLD, 0.8, tone=2)
    s.ellipse(16, 21, 2, 2, QI, outline=False)


def hao_thien_thap(s, g):
    for k, (w, y) in enumerate(((10, 25), (8, 19), (6, 13), (4, 8))):
        s.rect(16 - w * 0.7, y - 4, 16 + w * 0.7, y, GOLD)
        s.poly([(16 - w - 1, y - 4), (16, y - 7), (16 + w + 1, y - 4)], RED)
    s.line([(16, 1), (16, 4)], GOLD, 1.0, tone=3)
    s.rect(10, 26, 22, 29, STONE)


def phuc_hy_cam(s, g):
    s.poly([(2, 20), (28, 11), (30, 15), (4, 25)], WOOD)
    for k in range(5):
        s.line([(4, 21 + k * 0.6), (28, 12 + k * 0.6)], SILVER, 0.4, tone=3)
    s.ellipse(8, 22, 1.4, 1.4, GOLD, outline=False)


def con_lon_kinh(s, g):
    round_(s, 16, 15, 10, GOLD)
    round_(s, 16, 15, 7, SKY)
    s.poly([(11, 13), (14, 9), (17, 13)], WHITE, outline=False)
    s.poly([(15, 14), (19, 10), (22, 14)], WHITE, outline=False)
    s.rect(13, 25, 19, 29, GOLD)


def luyen_yeu_ho(s, g):
    s.ellipse(16, 20, 8, 8, PURPLE)
    s.ellipse(16, 10, 5, 4.5, PURPLE)
    s.rect(14.5, 3, 17.5, 6, GOLD)
    for (x, y) in ((8, 6), (24, 5), (25, 11)):
        s.ellipse(x, y, 1.5, 1.5, QI, outline=False)
    s.line([(10, 18), (22, 18)], GOLD, 1.0, tone=2)


def than_nong_dinh(s, g):
    for x in (9, 16, 23):
        s.rect(x - 1, 22, x + 1, 28, BRONZE)
    s.ellipse(16, 18, 10, 7, BRONZE)
    s.rect(5, 11, 27, 13, BRONZE)
    for x in (8, 24):
        ring = s.m_ellipse(x, 8, 2.5, 2.5) & ~s.m_ellipse(x, 8, 1.2, 1.2)
        s.paint(ring, BRONZE)
    s.ellipse(16, 18, 3, 2, JADE, outline=False)


def khong_dong_an(s, g):
    s.rect(7, 14, 25, 28, JADE)
    s.poly([(10, 14), (12, 7), (20, 7), (22, 14)], GOLD)
    s.ellipse(16, 5, 3.5, 2.5, GOLD)
    s.rect(10, 18, 22, 25, RED, outline=False, flat=True)


def nu_oa_thach(s, g):
    cols = [RED, YELLOW, GREEN, BLUE, PURPLE]
    pts = [(8, 12), (14, 5), (23, 7), (27, 15), (22, 26), (11, 26), (5, 19)]
    s.poly(pts, WHITE)
    for k, c in enumerate(cols):
        x0 = 8 + k * 3.6
        m = s.m_poly(pts) & (s.xx >= x0) & (s.xx < x0 + 3.6) & C.erode(s.m_poly(pts))
        s.paint(m, c, outline=False)


def hon_don_chau(s, g):
    round_(s, 16, 16, 10, CHAOS)
    for k in range(3):
        a = k * 2.1
        s.line([(16 + 3 * math.cos(a), 16 + 3 * math.sin(a)), (16 + 8 * math.cos(a + 1), 16 + 8 * math.sin(a + 1))], QI, 1.0, tone=3)
    s.ellipse(13, 13, 2, 1.6, WHITE, outline=False)


def tao_hoa_ngoc_diep(s, g):
    s.rect(9, 3, 23, 29, JADE)
    s.rect(11, 5, 21, 27, JADE, outline=False, tone=3)
    for y in range(8, 26, 3):
        s.line([(13, y), (19, y)], GOLD, 0.6, tone=1)
    s.ellipse(16, 4, 2, 1.4, GOLD)


BRONZE = C.ramp("#3a2a10", "#6e5020", "#a87a30", "#d8ae5c")

DRAW = [
    doan_kiem, don_dao, truong_thuong, cung, riu, con, thiet_thuan, cau_liem, thiet_gian, phi_trao, no, song_tiet_con,
    song_kiem, thiet_phien, phat_tran, phi_tieu, xich_lien, nguyet_nha_san, ngoc_tieu, linh_dang, phong_linh, ty_ba, ngoc_boi, ngoc_tram,
    yen_nguyet_dao, phuong_thien_kich, bat_xa_mau, luu_tinh_chuy, song_cau, tram_ma_dao, lang_nha_bong, tam_xoa_kich, ho_trao, that_tinh_dao, long_dau_quai, kim_cuong_trac,
    ho_lo, bat_quai_kinh, kim_cang_chu, linh_phu, tu_kim_bat, phien_ky, ngoc_tinh_binh, lien_hoa_dai, khon_tien_thang, phien_thien_an, lac_bao_kim_tien, tu_kim_linh,
    am_duong_kiem, can_khon_quyen, hon_thien_lang, phong_hoa_luan, dinh_hai_chau, ngoc_nhu_y, thai_cuc_do, ngu_hoa_phien, dinh_phong_chau, that_bao_dieu_thu, cuu_long_hoa_trao, tu_dien_chuy,
    hien_vien_kiem, ban_co_phu, dong_hoang_chung, hao_thien_thap, phuc_hy_cam, con_lon_kinh, luyen_yeu_ho, than_nong_dinh, khong_dong_an, nu_oa_thach, hon_don_chau, tao_hoa_ngoc_diep,
]


def treasure(i):
    g = i // 12
    s = Sprite()
    DRAW[i](s, g)
    shine(s, g)
    return s.image()


def main():
    ims = [treasure(i) for i in range(72)]
    framed = [C.framed(im, i // 12) for i, im in enumerate(ims)]
    if len(sys.argv) > 1:
        S = 136
        sheet = Image.new("RGB", (12 * (S + 4), 6 * (S + 4)), (255, 255, 255))
        for i, f in enumerate(framed):
            sheet.paste(f, ((i % 12) * (S + 4), (i // 12) * (S + 4)), f)
        sheet.save(sys.argv[1])
        return
    for i, f in enumerate(framed):
        f.save(os.path.join(RES, "badge_%02d.png" % i))
    print("72 treasures")


if __name__ == "__main__":
    main()
