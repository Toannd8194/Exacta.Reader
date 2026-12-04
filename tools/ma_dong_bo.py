"""Reference encoder for the sync codes (docs/Ma-dong-bo.md), written apart from SyncCode.kt and SyncCode.cpp.

It prints the shared samples that SyncCodeTest.kt and the X4C self-test must reproduce:

    python tools/ma_dong_bo.py
"""
import unicodedata

ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
KEY = "TienThuCac+ExactaOS/1"
EPOCH = 20089


def fnv(h, data):
    for b in data:
        h ^= b
        h = (h * 0x01000193) & 0xFFFFFFFF
    return h


def book_id(title):
    t = unicodedata.normalize("NFC", title)
    kept = "".join(c.lower() for c in t if ("a" <= c.lower() <= "z" and c.isascii()) or ("0" <= c <= "9"))
    return fnv(0x811C9DC5, kept.encode("ascii")) & 0xFFFF


class Bits:
    def __init__(self):
        self.b = []

    def put(self, v, n):
        for i in range(n - 1, -1, -1):
            self.b.append((v >> i) & 1)

    def bytes(self):
        out = bytearray((len(self.b) + 7) // 8)
        for i, bit in enumerate(self.b):
            if bit:
                out[i // 8] |= 0x80 >> (i % 8)
        return bytes(out)


def finish(bits):
    h = fnv(0x811C9DC5, KEY.encode())
    h = fnv(h, bits.bytes())
    n = len(bits.b)
    h = fnv(h, bytes([n & 0xFF, (n >> 8) & 0xFF]))
    mac = (h ^ (h >> 20)) & 0xFFFFF
    allb = Bits()
    allb.b = list(bits.b)
    allb.put(mac, 20)
    while len(allb.b) % 5:
        allb.b.append(0)
    s = "".join(ALPHABET[int("".join(map(str, allb.b[i:i + 5])), 2)] for i in range(0, len(allb.b), 5))
    return "-".join(s[i:i + 5] for i in range(0, len(s), 5))


def header(b, kind, device):
    b.put(1, 3)
    b.put(kind, 2)
    b.put(device, 10)


def core(b, minutes, words, longest, s30):
    b.put(min(minutes, 1440), 11)
    b.put(min((words + 50) // 100, 8191), 13)
    b.put(min((longest + 2) // 5, 63), 6)
    b.put(min(s30, 7), 3)


def marks(b, ms, n):
    b.put(len(ms), n)
    for book, pm in ms:
        b.put(book, 16)
        b.put(pm, 10)


def day_code(device, day, rec, slots, ms):
    b = Bits()
    header(b, 0, device)
    b.put(day - EPOCH, 14)
    core(b, *rec)
    for s in slots:
        b.put(s, 3)
    marks(b, ms, 2)
    return finish(b)


def week_code(device, monday, days, slots, ms):
    b = Bits()
    header(b, 1, device)
    b.put(monday - EPOCH, 14)
    for d in days:
        b.put(1 if d else 0, 1)
    for d in days:
        if d:
            core(b, *d)
    for s in slots:
        b.put(s, 3)
    marks(b, ms, 3)
    return finish(b)


def seal_code(day, level, van, gioi, bac, trong, title, streak, sect):
    b = Bits()
    header(b, 2, 0)
    b.put(day - EPOCH, 14)
    for v, n in ((level, 6), (van, 16), (gioi, 3), (bac, 4), (trong, 4), (title, 7), (streak, 10), (sect, 6)):
        b.put(v, n)
    return finish(b)


if __name__ == "__main__":
    pid = book_id("Phàm Nhân Tu Tiên")
    print("bookId", hex(pid))
    print("DAY ", day_code(517, EPOCH + 700, (47, 12345, 35, 1), (0, 1, 2, 0, 0, 4), [(pid, 523)]))
    d = lambda m, w, l=0, s=0: (m, w, l, s)
    print("WEEK", week_code(517, EPOCH + 691, [d(30, 9000, 30, 1), None, d(61, 15000, 45, 1), None, None, d(12, 2000), None],
                            (1, 0, 5, 0, 0, 1), [(pid, 480), (0x1234, 1000)]))
    print("SEAL", seal_code(EPOCH + 700, 14, 187, 0, 0, 0, 5, 23, 2))
