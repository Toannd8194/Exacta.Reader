package com.exacta.reader.data

/**
 * 6.1: the codes typed between Exacta.OS on the X4C and this app (docs/Ma-dong-bo.md). Pure Kotlin, no Android:
 * the same bits as src/sync/SyncCode.cpp on the X4C. Day and week codes carry the X4C's reading here; the seal
 * (ấn tín) carries the cultivation there.
 */
object SyncCode {
    const val VERSION = 1
    const val DAY = 0
    const val WEEK = 1
    const val SEAL = 2

    /** 2025-01-01 as an epoch day: day 0 of the codes. */
    const val EPOCH = 20089L
    const val SLOTS = 6
    const val DAY_BOOKS = 3
    const val WEEK_BOOKS = 5
    const val NO_TITLE = 127
    const val NO_SECT = 63

    private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
    private const val KEY = "TienThuCac+ExactaOS/1"

    /** A day's reading. `slots`: the six time slots, each 0..7 (its share of the day in sevenths). */
    class Day(val minutes: Int, val words: Long, val longest: Int, val sittings30: Int, val slots: IntArray) {
        override fun equals(other: Any?) = other is Day && minutes == other.minutes && words == other.words &&
            longest == other.longest && sittings30 == other.sittings30 && slots.contentEquals(other.slots)
        override fun hashCode() = minutes
        override fun toString() = "Day($minutes p, $words chữ, dài $longest p, $sittings30 buổi, ${slots.joinToString("")})"
    }

    data class Mark(val book: Int, val permille: Int)

    data class DayCode(val device: Int, val day: Long, val rec: Day, val books: List<Mark>)

    /** `days[i]` is the Monday + i; null when not read. The slots are the week's. */
    class WeekCode(val device: Int, val monday: Long, val days: List<Day?>, val slots: IntArray, val books: List<Mark>)

    data class Seal(
        val day: Long, val level: Int, val tuViVan: Int, val gioi: Int, val bac: Int, val trong: Int,
        val title: Int, val streak: Int, val sect: Int,
    )

    /** A code read: one of [DayCode], [WeekCode], [Seal]; or why not. */
    class Read(val code: Any?, val error: String?)

    // --- The pieces ---------------------------------------------------------------------------------------------

    /** The slot of an hour of the day: 23–2, 3–6, 7–10, 11–14, 15–18, 19–22. */
    fun slotOf(hour: Int) = ((hour + 1) % 24) / 4

    /** Seconds in each slot → the six 0..7 shares. */
    fun shares(seconds: LongArray): IntArray {
        val total = seconds.sum()
        return IntArray(SLOTS) { if (total <= 0) 0 else Math.round(7.0 * seconds[it] / total).toInt().coerceIn(0, 7) }
    }

    /** The 16-bit id of a book by its title: FNV-1a of the ASCII letters (lower case) and digits kept. */
    fun bookId(title: String): Int {
        val norm = java.text.Normalizer.normalize(title, java.text.Normalizer.Form.NFC)
        val bytes = norm.mapNotNull { c ->
            when (c) {
                in 'a'..'z', in '0'..'9' -> c.code.toByte()
                in 'A'..'Z' -> (c.code + 32).toByte()
                else -> null
            }
        }.toByteArray()
        return fnv(FNV_START, bytes) and 0xFFFF
    }

    private const val FNV_START = 0x811C9DC5.toInt()

    private fun fnv(start: Int, bytes: ByteArray): Int {
        var h = start
        for (b in bytes) {
            h = h xor (b.toInt() and 0xFF)
            h *= 0x01000193
        }
        return h
    }

    private class Bits {
        val bits = ArrayList<Boolean>()
        fun put(v: Long, n: Int) {
            for (i in n - 1 downTo 0) bits.add((v ushr i) and 1L == 1L)
        }
        fun put(v: Int, n: Int) = put(v.toLong(), n)
        fun bytes(): ByteArray {
            val out = ByteArray((bits.size + 7) / 8)
            for ((i, b) in bits.withIndex()) if (b) out[i / 8] = (out[i / 8].toInt() or (0x80 ushr (i % 8))).toByte()
            return out
        }
    }

    private class Reader(val bits: List<Boolean>) {
        var at = 0
        fun left() = bits.size - at
        fun get(n: Int): Long {
            if (at + n > bits.size) throw IllegalStateException("short")
            var v = 0L
            repeat(n) { v = (v shl 1) or (if (bits[at++]) 1L else 0L) }
            return v
        }
        fun int(n: Int) = get(n).toInt()
    }

    private fun mac(data: Bits): Int {
        var h = fnv(FNV_START, KEY.toByteArray(Charsets.UTF_8))
        h = fnv(h, data.bytes())
        h = fnv(h, byteArrayOf((data.bits.size and 0xFF).toByte(), ((data.bits.size shr 8) and 0xFF).toByte()))
        return (h xor (h ushr 20)) and 0xFFFFF
    }

    private fun finish(b: Bits): String {
        val m = mac(b)
        val all = Bits().apply { bits.addAll(b.bits); put(m, 20) }
        while (all.bits.size % 5 != 0) all.bits.add(false)
        val sb = StringBuilder()
        for (i in all.bits.indices step 5) {
            var v = 0
            for (j in 0 until 5) v = (v shl 1) or (if (all.bits[i + j]) 1 else 0)
            sb.append(ALPHABET[v])
        }
        return sb.chunked(5).joinToString("-")
    }

    private fun header(b: Bits, kind: Int, device: Int) {
        b.put(VERSION, 3)
        b.put(kind, 2)
        b.put(device.coerceIn(0, 1023), 10)
    }

    private fun putDay(b: Bits, day: Long) = b.put((day - EPOCH).coerceIn(0, 16383), 14)

    private fun putCore(b: Bits, d: Day) {
        b.put(d.minutes.coerceIn(0, 1440), 11)
        b.put(((d.words + 50) / 100).coerceIn(0, 8191), 13)
        b.put(((d.longest + 2) / 5).coerceIn(0, 63), 6)
        b.put(d.sittings30.coerceIn(0, 7), 3)
    }

    private fun putSlots(b: Bits, s: IntArray) = s.forEach { b.put(it.coerceIn(0, 7), 3) }

    private fun putMarks(b: Bits, marks: List<Mark>, max: Int, n: Int) {
        val m = marks.take(max)
        b.put(m.size, n)
        for (k in m) {
            b.put(k.book and 0xFFFF, 16)
            b.put(k.permille.coerceIn(0, 1000), 10)
        }
    }

    // --- Writing ------------------------------------------------------------------------------------------------

    fun write(c: DayCode): String = finish(Bits().apply {
        header(this, DAY, c.device)
        putDay(this, c.day)
        putCore(this, c.rec)
        putSlots(this, c.rec.slots)
        putMarks(this, c.books, DAY_BOOKS, 2)
    })

    fun write(c: WeekCode): String = finish(Bits().apply {
        header(this, WEEK, c.device)
        putDay(this, c.monday)
        for (i in 0 until 7) put(if (c.days.getOrNull(i) != null) 1 else 0, 1)
        for (i in 0 until 7) c.days.getOrNull(i)?.let { putCore(this, it) }
        putSlots(this, c.slots)
        putMarks(this, c.books, WEEK_BOOKS, 3)
    })

    fun write(s: Seal): String = finish(Bits().apply {
        header(this, SEAL, 0)
        putDay(this, s.day)
        put(s.level.coerceIn(0, 35), 6)
        put(s.tuViVan.coerceIn(0, 65535), 16)
        put(s.gioi.coerceIn(0, 6), 3)
        put(s.bac.coerceIn(0, 10), 4)
        put(s.trong.coerceIn(0, 9), 4)
        put(s.title.coerceIn(0, NO_TITLE), 7)
        put(s.streak.coerceIn(0, 1023), 10)
        put(s.sect.coerceIn(0, NO_SECT), 6)
    })

    // --- Reading ------------------------------------------------------------------------------------------------

    /** The 5-bit values of a typed code, forgiving case, dashes, spaces, O for 0 and I, L for 1; null if not one. */
    private fun symbols(text: String): IntArray? {
        val out = ArrayList<Int>()
        for (ch in text.uppercase()) {
            if (ch == '-' || ch.isWhitespace()) continue
            val c = when (ch) { 'O' -> '0'; 'I', 'L' -> '1'; else -> ch }
            val v = ALPHABET.indexOf(c)
            if (v < 0) return null
            out.add(v)
        }
        return out.toIntArray()
    }

    fun read(text: String): Read {
        val sym = symbols(text) ?: return Read(null, "Mã có ký tự lạ")
        if (sym.size < 8) return Read(null, "Mã quá ngắn")
        val all = ArrayList<Boolean>(sym.size * 5)
        for (v in sym) for (i in 4 downTo 0) all.add((v shr i) and 1 == 1)
        return try {
            val r = Reader(all)
            val version = r.int(3)
            if (version != VERSION) return Read(null, "Mã của phiên bản khác ($version)")
            val kind = r.int(2)
            val device = r.int(10)
            val code: Any = when (kind) {
                DAY -> {
                    val day = EPOCH + r.get(14)
                    val core = core(r)
                    DayCode(device, day, Day(core[0], core[1].toLong() * 100, core[2] * 5, core[3], slots(r)), marks(r, 2))
                }
                WEEK -> {
                    val monday = EPOCH + r.get(14)
                    val mask = r.int(7)
                    val cores = (0 until 7).map { i -> if ((mask shr (6 - i)) and 1 == 1) core(r) else null }
                    val s = slots(r)
                    val days = cores.map { c -> c?.let { Day(it[0], it[1].toLong() * 100, it[2] * 5, it[3], s) } }
                    WeekCode(device, monday, days, s, marks(r, 3))
                }
                SEAL -> Seal(EPOCH + r.get(14), r.int(6), r.int(16), r.int(3), r.int(4), r.int(4), r.int(7), r.int(10), r.int(6))
                else -> return Read(null, "Không rõ loại mã")
            }
            val data = Bits().apply { bits.addAll(all.subList(0, r.at)) }
            val m = r.int(20)
            if (r.left() >= 5 || all.subList(r.at, all.size).any { it }) return Read(null, "Mã thừa ký tự")
            if (m != mac(data)) return Read(null, "Mã sai: có ký tự gõ nhầm")
            if (code is DayCode && code.rec.minutes > 1440) return Read(null, "Mã sai: quá 24 giờ một ngày")
            Read(code, null)
        } catch (_: IllegalStateException) {
            Read(null, "Mã thiếu ký tự")
        }
    }

    private fun core(r: Reader) = intArrayOf(r.int(11), r.int(13), r.int(6), r.int(3))
    private fun slots(r: Reader) = IntArray(SLOTS) { r.int(3) }
    private fun marks(r: Reader, n: Int) = (0 until r.int(n)).map { Mark(r.int(16), r.int(10)) }
}
