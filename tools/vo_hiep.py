"""Hình tướng võ hiệp (8.8.1): bốn nam hiệp khách vẽ tay từng ô pixel, toàn thân kiểu chibi võ hiệp.

Mỗi hình là các lớp chữ ASCII 32 × 40 ô (ô '.' là trống), một chữ là một chất liệu. Chữ thường được tô
bóng tự động (sáng từ trên trái, tối ở mép phải và mép dưới); chữ hoa là sắc tối giữ nguyên. Mỗi lớp
có viền tối riêng; cả hình có viền ngoài. Cuối cùng phóng ×4 không nhòe.

    python tools/vo_hiep.py          # vẽ hinh_<m>_<mùa>_<bậc>.png và dao_<đạo>_<cấp>.png vào res
    python tools/vo_hiep.py --sheet  # thêm tấm xem chung (art/vo_hiep_sheet.png)

Bốn hình: 0 Thiếu Hiệp (kiếm khách búi tóc, dải lụa), 1 Thư Sinh (khăn nho, tay áo rộng),
2 Lãng Khách (nón tre, râu lún phún, khăn quàng), 3 Võ Tăng (đầu trọc, tràng hạt, cà sa).
Năm bậc y phục theo cảnh giới × hai mùa (Xuân Hạ áo mỏng; Thu Đông áo choàng cổ lông).
Vật theo đạo lộ × ba cấp vẽ thành lớp riêng, đặt chồng lên hình.
"""
import os
import sys

from PIL import Image

W, H = 40, 44          # the canvas, in cells
OX, OY = 4, 2          # where the 32 × 40 body space sits
SCALE = 4
LINE = (43, 27, 30)
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'app', 'src', 'main', 'res', 'drawable-nodpi')


def hx(s):
    s = s.lstrip('#')
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def ramp(base):
    """Four tones from one colour: deep, shadow, base, light (shadows lean cool, lights lean warm)."""
    r, g, b = base
    deep = (int(r * 0.42 + 8), int(g * 0.40 + 4), int(b * 0.46 + 14))
    sh = (int(r * 0.70 + 4), int(g * 0.68 + 2), int(b * 0.74 + 12))
    li = (min(255, int(r + (255 - r) * 0.42 + 6)), min(255, int(g + (255 - g) * 0.38 + 4)), min(255, int(b + (255 - b) * 0.28)))
    return [deep, sh, base, li]


# --- Materials ------------------------------------------------------------------------------------
# letter → material; upper case of a letter → that material, shadow tone, fixed.
FIXED = {'*': (255, 255, 255), 'e': (34, 24, 36), 'm': (150, 62, 60), 'c': (236, 150, 140), 'o': LINE}
LIGHT = {'j': 'h', 'b': 'a', 'W': 's'}     # fixed light tones
RIM2 = set('alhv')                          # wide shadow band on the right


def mats(m, season, stage):
    """The colours of every material for one model, season and stage."""
    M = MODELS[m]
    base = {
        's': hx('#f2c49b'), 'h': hx('#2a2230'), 'g': hx('#e0b040'), 'q': hx('#5cc0a0'), 'f': hx('#ece6dc'),
        'x': hx('#9aa4b0'), 'y': hx('#9a6a40'), 'z': hx('#f0e8d4'), 'u': hx('#fff2a0'), 'n': hx('#6a3a28'),
        'v': hx('#d8b070'), 'k': hx('#3a3038'), 'p': hx('#4a4450'), 'i': hx('#ddd2bc'),
    }
    base['s'] = hx(M.get('skin', '#f2c49b'))
    robe, trim, sash, accent = [hx(c) for c in M['stages'][stage]]
    if season == 1:        # Thu Đông: deeper cloth
        robe = tuple(int(v * 0.82) for v in robe)
    else:                  # Xuân Hạ: lighter cloth
        robe = tuple(min(255, int(v + (255 - v) * 0.12)) for v in robe)
    base.update({'a': robe, 't': trim, 'r': sash, 'd': accent, 'l': hx(M['cloak'][min(stage, 4)])})
    if season == 1 and stage < 3:
        base['l'] = hx(M['winter'])
    if stage == 4:
        base['p'] = hx('#d8d0c0')
        base['k'] = hx('#e8dcc0')
    elif stage >= 2:
        base['k'] = hx('#2e2a36')
    return {k: ramp(v) for k, v in base.items()}


# --- Canvas ---------------------------------------------------------------------------------------

class Canvas:
    def __init__(self):
        self.c = [[None] * W for _ in range(H)]   # (mat, tone or None for auto, layer)
        self.edge = [[False] * W for _ in range(H)]
        self.n = 0

    def paste(self, rows, x0=0, y0=0, outline=True, body=True):
        """Rows of letters; body=True places them in the 32 × 40 body space."""
        if body:
            x0 += OX
            y0 += OY
        self.n += 1
        mine = set()
        for dy, row in enumerate(rows):
            for dx, ch in enumerate(row):
                if ch in '. ':
                    continue
                x, y = x0 + dx, y0 + dy
                if not (0 <= x < W and 0 <= y < H):
                    continue
                if ch in FIXED:
                    cell = ('#' + ch, 2)
                elif ch in LIGHT:
                    cell = (LIGHT[ch], 3)
                elif ch.isupper():
                    cell = (ch.lower(), 1)
                else:
                    cell = (ch, None)
                self.c[y][x] = (cell[0], cell[1], self.n)
                self.edge[y][x] = False
                mine.add((x, y))
        if outline:
            for (x, y) in mine:
                for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                    if (nx, ny) in mine or not (0 <= nx < W and 0 <= ny < H):
                        continue
                    if self.c[ny][nx] is not None:
                        self.edge[ny][nx] = True

    def render(self, pal, ground=True):
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        px = im.load()

        def mat(x, y):
            if not (0 <= x < W and 0 <= y < H) or self.c[y][x] is None or self.edge[y][x]:
                return None
            return self.c[y][x][0]

        for y in range(H):
            for x in range(W):
                cell = self.c[y][x]
                if cell is None:
                    continue
                m, tone, _ = cell
                if self.edge[y][x]:
                    px[x, y] = pal[m][0] + (255,) if m in pal else LINE + (255,)
                    continue
                if m.startswith('#'):
                    px[x, y] = FIXED[m[1]] + (255,)
                    continue
                if tone is None:
                    tone = 2
                    right = mat(x + 1, y) != m
                    down = mat(x, y + 1) != m
                    right2 = m in RIM2 and mat(x + 2, y) != m
                    left = mat(x - 1, y) != m
                    up = mat(x, y - 1) != m
                    if right or down or right2:
                        tone = 1
                    elif left or (up and m not in 'sa'):
                        tone = 3
                    if m == 's' and mat(x, y - 1) in ('h', 'v', 'd') and not right:
                        tone = 1
                px[x, y] = pal[m][tone] + (255,)
        # The outer line.
        out = im.copy()
        op = out.load()
        for y in range(H):
            for x in range(W):
                if px[x, y][3]:
                    continue
                for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                    if 0 <= nx < W and 0 <= ny < H and px[nx, ny][3] == 255:
                        op[x, y] = LINE + (255,)
                        break
        if ground:
            sh = Image.new('RGBA', (W, H), (0, 0, 0, 0))
            sp = sh.load()
            cy = OY + 40
            for x in range(OX + 5, OX + 27):
                d = abs(x - (OX + 15.5)) / 11
                if d < 1:
                    sp[x, cy] = (60, 50, 60, int(110 * (1 - d * d)))
                    if d < 0.7:
                        sp[x, cy + 1] = (60, 50, 60, int(60 * (1 - d * d)))
            sh.alpha_composite(out)
            out = sh
        return out


def mirror(half):
    """Left halves of 16 letters → full rows of 32."""
    out = []
    for row in half:
        row = row.ljust(16, '.')
        out.append(row + row[::-1])
    return out


# --- The shared body ------------------------------------------------------------------------------

FACE = mirror([
    "................",  # 0
    "................",
    "................",
    "................",
    "................",
    "................",  # 5
    "..........ssssss",
    "........ssssssss",
    ".......sssssssss",
    "......ssssssssss",
    "......ssssssssss",  # 10
    ".....sssssssssss",
    ".....sssssssssss",
    ".....sssssssssss",
    "......ssssssssss",
    "......ssssssssss",  # 15
    ".......sssssssss",
    "........ssssssss",
    "..........ssssss",
    ".............sss",
    ".............sss",  # 20
])

EYES = [
    # brows, eyes with a light, mouth, cheeks (in body space, from row 10)
    "........hhh..........hhh........",  # 10
    "................................",
    ".........*e..........*e.........",  # 12
    ".........ee..........ee.........",
    ".........ee..........ee.........",  # 14
    ".......cc..............cc.......",
    "...............mm...............",  # 16
]

BODY = mirror([
    "...........aaiis",  # 19
    "........aaaaaais",  # 20
    "......aaaaaaaaai",
    ".....aaaaaaaaaai",
    ".....aaaaoaaaaaa",
    "....aaaaaoaaaaaa",
    "....aaaaaoaaaaaa",  # 25
    "....aaaaaoaaaaaa",
    "....aaaaaorrrrrr",
    "...aaaaaaorrrrrr",
    "...aaaaaaoaaaaaa",
    "...ttttttoaaaaaa",  # 30
    "....sss..oaaaaaa",
    "....sss..aaaaaaa",
    ".........aaaaaaa",
    "........aaaaaaaa",
    "........tttttttt",  # 35
    "..........pppp..",
    "..........pppp..",
    ".........kkkkk..",
    ".........kkkkk..",
])

COLLAR = [  # the crossed collar, rows 18..27
    "................................",  # 18
    "...........tt.ssss.tt...........",
    "............ttisssitt...........",  # 20
    ".............ttissitt...........",
    "..............ttiitt............",
    "...............tttt.............",
    "................ttt.............",
    ".................ttt............",  # 25
    "..................tt............",
]

KNOT = [  # the sash knot and its ends, rows 27..33
    "...................ddd..........",
    "..................dDDdd.........",
    "...................d.d..........",
    "...................d..d.........",  # 30
    "..................dd..d.........",
    "..................d...dd........",
]


# --- The four models ------------------------------------------------------------------------------

MODELS = [
    {   # 0 Thiếu Hiệp: the young swordsman
        'name': 'Thiếu Hiệp',
        'stages': [  # robe, trim, sash, accent (ribbon, knot)
            ('#a89c88', '#7a705e', '#8a7a5a', '#b04040'),
            ('#4a78b8', '#e8e0d0', '#2a3a60', '#c03838'),
            ('#3c64b0', '#e0b040', '#283258', '#d03030'),
            ('#30509c', '#e8c050', '#20284a', '#e03a3a'),
            ('#f4f0e4', '#e0b040', '#8aa8d8', '#e04040'),
        ],
        'cloak': ['#6a5a48', '#2a3a60', '#283258', '#c03838', '#f8f0d8'],
        'winter': '#5a4a40',
    },
    {   # 1 Thư Sinh: the scholar
        'name': 'Thư Sinh',
        'stages': [
            ('#b0a890', '#827a64', '#8a8068', '#3a3440'),
            ('#4a9a88', '#f0ead8', '#2a5a50', '#2a2830'),
            ('#3a8a7a', '#e0b040', '#244a44', '#2a2830'),
            ('#2e7a6e', '#e8c050', '#1e3e3a', '#2a2830'),
            ('#f4f0e4', '#e0b040', '#80c0b0', '#2a2830'),
        ],
        'cloak': ['#6a6250', '#2a5a50', '#244a44', '#6a3a8a', '#f8f0d8'],
        'winter': '#4a5a58',
    },
    {   # 2 Lãng Khách: the wandering saber
        'name': 'Lãng Khách',
        'skin': '#e2ad84',
        'stages': [
            ('#9c8c70', '#6e604a', '#5a4a38', '#7a3a2a'),
            ('#a0703a', '#4a3828', '#4a3828', '#8a2a24'),
            ('#94602e', '#e0b040', '#3e2e20', '#9a2a22'),
            ('#80502a', '#e8c050', '#342618', '#a02a24'),
            ('#f4f0e4', '#e0b040', '#c09060', '#a03028'),
        ],
        'cloak': ['#5a4a38', '#4a3828', '#3e2e20', '#5a3020', '#f8f0d8'],
        'winter': '#4e4034',
    },
    {   # 3 Võ Tăng: the warrior monk
        'name': 'Võ Tăng',
        'skin': '#eab890',
        'stages': [
            ('#a89878', '#7a6a50', '#7a6a50', '#6a3a28'),
            ('#d88a30', '#a03a28', '#7a4a20', '#6a3a28'),
            ('#e09030', '#e0b040', '#a03a28', '#6a3a28'),
            ('#e89a30', '#e8c050', '#b0302a', '#6a3a28'),
            ('#f8f0d8', '#e0b040', '#e09030', '#8a5030'),
        ],
        'cloak': ['#7a6a50', '#a03a28', '#a03a28', '#b0302a', '#f8f0d8'],
        'winter': '#6a4a30',
    },
]

# Hair behind the face (drawn first) and in front of it, per model.
HAIR_BACK = {
    0: mirror([
        "................",  # 0
        "................",
        "................",
        "................",
        "..........hhhhhh",
        "........hhhhhhhh",  # 5
        ".......hhhhhhhhh",
        "......hhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",  # 10
        "....hhhhhhhhhhhh",
        "....hhhhhhhhhhhh",
        "....hhhhhhhhhhhh",
    ]),
    1: mirror([
        "................",
        "................",
        "................",
        "................",
        "..........hhhhhh",
        "........hhhhhhhh",
        ".......hhhhhhhhh",
        "......hhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
    ]),
    2: mirror([
        "................",
        "................",
        "................",
        "................",
        "................",
        "........hhhhhhhh",
        ".......hhhhhhhhh",
        "......hhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
        "....hhhhhhhhhhhh",
        "....hhhhhhhhhhhh",
        "....hhhhhhhhhhhh",
        ".....hhhhhhhhhhh",
        ".....hhhhhhhhhhh",
    ]),
    3: [],
}

HAIR_FRONT = {
    0: [  # swept bangs parted in the middle, two long locks framing the face
        "................................",  # 0
        "................................",
        "................................",
        "................................",
        "..........hhhhjjhhhhhh..........",
        "........hhhhjjjhhhhhhhhh........",  # 5
        ".......hhhjjhhhhhhhhhhhhh.......",
        "......hhhhhhhhhhHhhhhhhhhh......",
        ".....hhhhhhhhhhH.Hhhhhhhhhh.....",
        ".....hhhhhhhhhH...HhhhhhhHh.....",
        ".....hhhhh.hhH.....HhhhH.hh.....",  # 10
        ".....hhh....h.......hh....hh....",
        "....hhh....................hh...",
        "....hh......................h...",
        "....hh.....................hh...",
        ".....h.....................hh...",  # 15
        ".....h......................h...",
        "............................h...",
    ],
    1: [  # neat hair under the scholar's cap: a straight fringe and side hair
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",  # 5
        "................................",
        "................................",
        ".....hhhhhhhhhhhhhhhhhhhhhh.....",
        ".....hhhhjjhhhhhhhhhhhhhhhh.....",
        ".....hhhh.hhhh.hhhh.hhhh.hh.....",  # 10
        ".....hh..................hh.....",
        ".....hh..................hh.....",
        ".....hh..................hh.....",
        "......h..................h......",
    ],
    2: [  # messy hair escaping the hat
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",  # 5
        "................................",
        "................................",
        ".....hhhhhhhhhhhhhhhhhhhhhh.....",
        "....hhhhh.hhhhhhhhh.hhhhhhhh....",
        "....hh.h..h.hhh..h...hh.h.hh....",  # 10
        "....hh.....h.........h.....hh...",
        "...hhh......................hh..",
        "...hh........................h..",
        "....h........................h..",
        "....h...........................",
    ],
    3: [],
}

HEAD = {  # headgear, per model, drawn over the hair; stage-dependent pieces are added in figure()
    0: [  # the topknot and a silk ribbon flying to the right
        "..............hhhh..............",  # 0
        ".............hjjhhh.............",
        ".............hhhhhh.............",
        "..............dddddd............",
        "...................ddd..........",
        ".....................ddd........",  # 5
        "......................ddd.......",
        ".......................dd.......",
    ],
    1: [  # the scholar's soft cap with two trailing bands
        "................................",
        "................................",
        "...........dddddddddd...........",
        ".........ddddddddddddddd........",
        "........dddddddddddddddddd......",
        ".......ddddddddddddddddddd......",  # 5
        ".......dddddddddddddddddddd.....",
        "......ddddddddddddddddddddd.....",
        "......ttttttttttttttttttttt.....",
    ],
    2: [  # the bamboo hat, broad and low
        "...............vv...............",  # 0
        ".............vvvvvv.............",
        "...........vvvvvvvvvv...........",
        ".........vvvvvvvvvvvvvv.........",
        ".......vvvvvvvvvvvvvvvvvv.......",
        ".....vvvvvvvvvvvvvvvvvvvvvv.....",  # 5
        "..vvvvvvvvvvvvvvvvvvvvvvvvvvvv..",
        ".VVVVVVVVVVVVVVVVVVVVVVVVVVVVVV.",
    ],
    3: [  # the bare head, round, with the six marks
        "................................",
        "................................",
        "................................",
        "................................",
        "...........ssssssssss...........",
        ".........ssssssssssssss.........",  # 5
        "........ssssSsSsSsssssss........",
        ".......sssssssssssssssss........",
        "......ssssssSsSsSsssssssss......",
        "......ssssssssssssssssssss......",
    ],
}

HAT_BANDS = [  # the hat's lines (drawn over HEAD[2], no outline)
    "................................",
    "...............yy...............",
    ".............y....y.............",
    "...........y........y...........",
    ".........y............y.........",
    "................................",
]

STUBBLE = [  # 2's stubble and the hat string, rows 14..17
    ".....n......................n...",
    "......n....................n....",
    ".......n..S..........S....n.....",
    "...........S.S.S..S.S.S.........",
]

BEADS = [  # 3's prayer beads, rows 18..26
    "........nn.............nn.......",
    ".........nn...........nn........",
    "..........nn.........nn.........",  # 20
    "...........nn.......nn..........",
    "............nn.....nn...........",
    ".............nnngnnn............",
    "...............nnn..............",
    "................................",  # 25
]

KASAYA = [  # 3's robe sash over the left shoulder, rows 19..34
    "..............................",
    "..........tt..................",  # 20
    "...........tt.................",
    "......tt....tt................",
    "......ttt....tt...............",
    "........tt....tt..............",
    ".........tt....tt.............",  # 25
    "..........tt....tt............",
    "...........tt....tt...........",
    "............tt....tt..........",
    ".............tt....tt.........",
    "..............tt....tt........",  # 30
    "...............tt....tt.......",
    "................tt....tt......",
    ".................tt....tt.....",
    "..................tttttttt....",
]

SLEEVES = mirror([  # the scholar's broad sleeves, longer, rows 26..34
    "...aa...........",
    "..aaaa..........",
    "..aaaaa.........",
    "..aaaaaa........",
    "..aaaaaa........",  # 30
    "..tttttt........",
    "................",
])

SCARF = [  # 2's scarf, rows 19..24
    "..........dddd....dddd..........",
    "..........DDdddddddDDDdd........",  # 20
    "......................ddd.......",
    ".......................dd.......",
    ".......................d........",
]

# --- Stage and season pieces ----------------------------------------------------------------------

PENDANT = [  # stage ≥ 2: a jade pendant on a cord at the left of the sash, rows 28..34
    "............d...................",
    "............d...................",
    "...........qqq..................",  # 30
    "...........qQq..................",
    "............q...................",
    "...........ddd..................",
    "...........d.d..................",
]

GUARDS = [  # stage 3: gold shoulder pieces, rows 19..24
    "................................",
    ".....ggg..................ggg...",  # 20
    "....gggggg..............gggggg..",
    "...gGgGgGg..............gGgGgGg.",
    "...ggggggg..............ggggggg.",
    "....GGGGG................GGGGG..",
]

CROWN = {  # stage ≥ 3: a small gold crown or pin, per model
    0: [
        "..............g..g..............",
        ".............gggggg.............",
        ".............gqggqg.............",
    ],
    1: [
        "...............gg...............",
        "..............gqqg..............",
        ".............gggggg.............",
    ],
    2: [],
    3: [],
}

CLOAK = mirror([  # behind the body, rows 19..39
    "........llllllll",
    "......llllllllll",  # 20
    ".....lllllllllll",
    "....llllllllllll",
    "...lllllllllllll",
    "...lllllllllllll",
    "..llllllllllllll",  # 25
    "..llllllllllllll",
    "..llllllllllllll",
    "..llllllllllllll",
    ".lllllllllllllll",
    ".lllllllllllllll",  # 30
    ".lllllllllllllll",
    ".lllllllllllllll",
    ".lllllllllllllll",
    "lllllllllllllll.",
    "llllllllllllll..",  # 35
    "LLLLLLLLLLLL....",
])

FUR = [  # Thu Đông: the fur collar around the neck, rows 19..22
    ".........fffff......fffff.......",
    ".......ffffffff....ffffffff.....",  # 20
    "......fffffffffffffffffffff.....",
    ".......FfFfFfFfFfFfFfFfFfF......",
]

HALO = [  # stage 4: a ring of light behind the head, rows 0..14 (canvas space, no offset)
    "...........uuuuuuuuuuuuuuuuuu...........",
    ".........uu..................uu.........",
    ".......uu......................uu.......",
    "......u..........................u......",
    ".....u............................u.....",
    "....u..............................u....",  # 5
    "....u..............................u....",
    "...u................................u...",
    "...u................................u...",
    "...u................................u...",
    "...u................................u...",  # 10
    "....u..............................u....",
    "....u..............................u....",
    ".....u............................u.....",
]

SPARKS = [(1, 18), (38, 22), (2, 31), (37, 36), (6, 4), (34, 8)]


def sparkle(cv, x, y):
    cv.paste(["u"], x, y, outline=False, body=False)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        cv.paste(["U"], x + dx, y + dy, outline=False, body=False)


def figure(m, season, stage):
    cv = Canvas()
    if stage == 4:
        cv.paste(HALO, 0, 0, outline=False, body=False)
    if season == 1 or stage >= 3:
        cv.paste(CLOAK, 0, 19)
    cv.paste(HAIR_BACK[m], 0, 0)
    if m == 0:   # the ponytail behind, falling to the right
        cv.paste([
            "...................hhh..",
            "...................hhhh.",
            "....................hhh.",
            "....................Hhh.",
            ".....................Hh.",
            ".....................hH.",
            "......................h.",
        ], 6, 12)
    cv.paste(["SSSSSS"] * 3, 13, 17)        # the neck, under the chin's line
    cv.paste(FACE[:19], 0, 0)
    cv.paste(BODY, 0, 0 + 0) if False else cv.paste(BODY, 0, 19)
    if m == 1:
        cv.paste(SLEEVES, 0, 26)
        cv.paste(["....sss..", "....sss.."], 0, 33, outline=True)
        cv.paste(["....sss.."], 23, 33, outline=True)
        cv.paste(["....sss.."], 23, 34, outline=True)
    cv.paste(COLLAR, 0, 18, outline=False)
    if m == 3:
        cv.paste(KASAYA, 1, 19, outline=False)
    cv.paste(KNOT if m != 3 else [r.replace('d', 'r').replace('D', 'R') for r in KNOT], 0, 27)
    if stage >= 2:
        cv.paste(PENDANT, 0, 28)
    if season == 1:
        cv.paste(FUR, 0, 19)
    if m == 2 and season == 0:
        cv.paste(SCARF, 0, 19)
    if stage >= 3:
        cv.paste(GUARDS, 0, 19)
    if m == 3:
        cv.paste(BEADS, 0, 18)
    cv.paste(HEAD[m], 0, 0) if m == 3 else None
    cv.paste(HAIR_FRONT[m], 0, 0)
    cv.paste(EYES, 0, 10, outline=False)
    if m == 2:
        cv.paste(STUBBLE, 0, 14, outline=False)
    if m != 3:
        cv.paste(HEAD[m], 0, 0)
    if m == 2:
        cv.paste(HAT_BANDS, 0, 0, outline=False)
        if stage >= 2:
            cv.paste(["..gggggggggggggggggggggggggggg.."], 0, 6, outline=False)
    if stage >= 3 and CROWN[m]:
        cv.paste(CROWN[m], 0, 0 if m == 0 else 0)
    if stage == 4:
        for x, y in SPARKS:
            sparkle(cv, x, y)
    return cv.render(mats(m, season, stage))


# --- The path pieces (đạo lộ × cấp), drawn over the figure ---------------------------------------

HAND = ["sss", "sss"]   # the right hand (viewer's right), body space (23, 31)


def dao(way, lv):
    cv = Canvas()
    if way == 3:      # Kiếm tu: a sword in its sheath → a jade sword → a golden flying sword
        if lv < 2:
            sc = 'k' if lv == 0 else 'q'
            gd = 'y' if lv == 0 else 'g'
            cv.paste(["yy", "yy", "yy", "yy"], 28, 24)                  # grip
            cv.paste([gd * 4], 27, 28)                                  # guard
            cv.paste([sc + sc] * 10 + [sc.upper() * 2], 28, 29)          # sheath
            cv.paste(["gg"], 28, 38) if lv == 1 else None
            cv.paste(["g"], 28, 23) if lv == 1 else cv.paste(["y"], 28, 23)
            if lv == 1:
                cv.paste(["d", "d", "dd", ".d"], 30, 29, outline=False)   # tassel
            cv.paste(HAND, 27, 30)
        else:
            blade = ["......................gg",
                     ".....................gxg",
                     "....................gxg.",
                     "...................gxg..",
                     "..................gxg...",
                     ".................gxg....",
                     "................gxg.....",
                     "..............g.xg......",
                     "..............ggg.......",
                     ".............gggg.......",
                     "............yy..g.......",
                     "...........yy...........",
                     "..........gg............"]
            cv.paste(blade, 13, 3, body=False)
            for x, y in ((37, 2), (24, 15), (35, 12)):
                sparkle(cv, x, y)
    elif way == 1:    # Thể tu: wraps → iron bracers → gold bracers
        mat = 'z' if lv == 0 else ('x' if lv == 1 else 'g')
        for x in (3, 23):
            cv.paste([mat * 6, mat.upper() * 6], x, 29)
            if lv:
                cv.paste([mat * 6], x, 28)
            cv.paste(HAND, x + 1, 31)
        if lv == 0:
            cv.paste(["dddddddddddddddddd", "..............dd.ddd", "...............d..d"], 7, 7, outline=False)
        if lv == 2:
            for x, y in ((3, 27), (36, 27), (6, 38), (33, 38)):
                sparkle(cv, x, y)
    elif way == 0:    # Pháp tu: a talisman → a book → a floating orb
        if lv == 0:
            cv.paste(["zzz", "zdz", "zzz", "zdz", "zzz", "z.z"], 28, 26)
            cv.paste(HAND, 27, 31)
        elif lv == 1:
            cv.paste(["ddddd", "dzzzz", "dzdzz", "dzzzz", "dzdzz", "dzzzz", "DDDDD"], 26, 26)
            cv.paste(HAND, 26, 31)
        else:
            cv.paste(["..uuu..", ".uuuuu.", "uuu*uuu", "uuuuuuu", ".uuuuu.", "..uuu.."], 31, 22, body=False)
            cv.paste(["g.......g", ".g.....g.", "..ggggg.."], 30, 26, outline=False, body=False)
            cv.paste(HAND, 27, 31)
            for x, y in ((30, 19), (38, 24)):
                sparkle(cv, x, y)
    elif way == 2:    # Thần tu: a lantern → + the third eye → the eye ablaze
        cv.paste(["..y..", ".yyy.", "ddddd", "duuud", "duuud", "ddddd", "..d.."], 26, 29)
        cv.paste(HAND, 26, 30)
        if lv >= 1:
            cv.paste([".q.", "qeq", ".q."], 14, 7, outline=False)
        if lv == 2:
            cv.paste(["u...u...u", ".u..u..u."], 11, 2, outline=False)
            for x, y in ((37, 30), (27, 40)):
                sparkle(cv, x, y)
    elif way == 4:    # Bách nghệ: a hammer → + a gourd → a golden cauldron
        if lv < 2:
            cv.paste(["xxxx", "xxxx", ".yy.", ".yy.", ".yy.", ".yy.", ".yy."], 27, 25)
            cv.paste(HAND, 27, 30)
        if lv == 1:
            cv.paste([".y.", "nnn", ".n.", "nnn", "nnn", "nnn"], 6, 28)
        if lv == 2:
            cv.paste([".g.....g.", "ggggggggg", "gGgGgGgGg", ".ggggggg.", "..g...g.."], 30, 25, body=False)
            cv.paste(["..u...u..", ".u..u..u.", "....u...."], 30, 21, outline=False, body=False)
            cv.paste(HAND, 27, 31)
    pal = mats(0, 0, 2)
    pal['z'] = ramp(hx('#f4ecd4'))
    pal['d'] = ramp(hx('#c03030')) if way != 2 else ramp(hx('#7a3a2a'))
    if way == 0 and lv == 1:
        pal['d'] = ramp(hx('#3a5a9a'))
    if way == 1 and lv == 0:
        pal['d'] = ramp(hx('#c03030'))
    pal['s'] = ramp(hx('#f2c49b'))
    return cv.render(pal, ground=False)


def big(im):
    return im.resize((im.width * SCALE, im.height * SCALE), Image.NEAREST)


def main():
    os.makedirs(RES, exist_ok=True)
    for f in os.listdir(RES):
        if f.startswith(('hinh_', 'dao_')) and f.endswith('.png'):
            os.remove(os.path.join(RES, f))
    figs = {}
    for m in range(4):
        for season in range(2):
            for stage in range(5):
                im = big(figure(m, season, stage))
                figs[m, season, stage] = im
                im.save(os.path.join(RES, f'hinh_{m}_{season}_{stage}.png'), optimize=True)
    daos = {}
    for way in range(5):
        for lv in range(3):
            im = big(dao(way, lv))
            daos[way, lv] = im
            im.save(os.path.join(RES, f'dao_{way}_{lv}.png'), optimize=True)
    if '--sheet' in sys.argv:
        sw, sh = W * SCALE, H * SCALE
        sheet = Image.new('RGBA', (sw * 10, sh * 4 + sh * 3), (250, 248, 240, 255))
        for (m, season, stage), im in figs.items():
            sheet.alpha_composite(im, ((season * 5 + stage) * sw, m * sh))
        for (way, lv), d in daos.items():
            base = figs[way % 4, 0, (0, 2, 4)[lv]].copy()
            base.alpha_composite(d)
            sheet.alpha_composite(base, (way * sw, sh * 4 + lv * sh))
        out = os.path.join(ROOT, 'art', 'vo_hiep_sheet.png')
        os.makedirs(os.path.dirname(out), exist_ok=True)
        sheet.save(out)
        sheet.convert('L').save(os.path.join(ROOT, 'art', 'vo_hiep_sheet_xam.png'))
        print(out)
    print('ok', len(figs), len(daos))


if __name__ == '__main__':
    main()
