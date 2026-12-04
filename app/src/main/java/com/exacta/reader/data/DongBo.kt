package com.exacta.reader.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * 6.1 Đồng bộ X4C: the codes from Exacta.OS taken in, and the seal (ấn tín) made for it (docs/Ma-dong-bo.md).
 *
 * A ledger per X4C and day keeps what was already counted; a code adds only what goes beyond it. So the same code
 * twice adds nothing, today's code taken at noon and again at night adds the evening, and a week code after its
 * day codes adds nothing. Day codes are taken for this week only, week codes for the three weeks before it.
 */
object DongBo {
    const val WEEKS = 3

    // "device:day" → seconds, words, longest sitting (minutes), sittings from 30 minutes, as counted.
    private val days = HashMap<String, LongArray>()
    // "device:book" → the furthest permille counted.
    private val marks = HashMap<String, Int>()
    /** The last codes taken, newest first. */
    val log = ArrayList<String>()

    class Result(val ok: Boolean, val text: String)

    fun reset() {
        days.clear(); marks.clear(); log.clear()
    }

    /** The Monday of the week of `day` (epoch days; 1970-01-05 was a Monday). */
    fun monday(day: Long) = day - Math.floorMod(day + 3, 7L)

    private fun date(day: Long) = LocalDate.ofEpochDay(day).let { "${it.dayOfMonth}/${it.monthValue}" }

    /** A code typed in: checked, then counted. */
    fun accept(text: String, today: Long = Store.today()): Result {
        val r = SyncCode.read(text)
        r.error?.let { return Result(false, it) }
        val thisMonday = monday(today)
        return when (val c = r.code) {
            is SyncCode.DayCode -> when {
                c.day > today + 1 -> Result(false, "Mã ngày ${date(c.day)} ở tương lai: xem lại ngày giờ hai máy")
                c.day < thisMonday -> Result(false, "Mã ngày ${date(c.day)} thuộc tuần trước: tuần đã qua chỉ nhận mã tuần")
                else -> take(c.device, listOf(c.day to c.rec), c.books, "Mã ngày ${date(c.day)}")
            }
            is SyncCode.WeekCode -> when {
                monday(c.monday) != c.monday -> Result(false, "Mã tuần sai ngày đầu tuần")
                c.monday >= thisMonday -> Result(false, "Tuần này chưa hết: hãy nhập mã ngày")
                c.monday < thisMonday - 7L * WEEKS -> Result(false, "Mã tuần ${date(c.monday)} đã quá $WEEKS tuần, không nhận nữa")
                else -> take(c.device, c.days.mapIndexedNotNull { i, d -> d?.let { (c.monday + i) to it } }, c.books,
                    "Mã tuần ${date(c.monday)} – ${date(c.monday + 6)}")
            }
            is SyncCode.Seal -> Result(false, "Đây là mã ấn tín của app, để nhập vào X4C")
            else -> Result(false, "Không rõ loại mã")
        }
    }

    private fun take(device: Int, list: List<Pair<Long, SyncCode.Day>>, books: List<SyncCode.Mark>, what: String): Result {
        val matched = books.mapNotNull { m -> find(m.book)?.let { it to m } }
        val main = matched.firstOrNull()?.first
        var addSec = 0L
        var addWords = 0L
        val tuViBefore = Store.tuVi()
        for ((day, rec) in list) {
            val key = "$device:$day"
            val old = days[key] ?: LongArray(4)
            val sec = (rec.minutes * 60L - old[0]).coerceAtLeast(0)
            val words = (rec.words - old[1]).coerceAtLeast(0)
            days[key] = longArrayOf(maxOf(old[0], rec.minutes * 60L), maxOf(old[1], rec.words), maxOf(old[2], rec.longest.toLong()), maxOf(old[3], rec.sittings30.toLong()))
            if (sec > 0 || words > 0) Store.importDay(day, sec, words, rec.slots, main)
            // Sittings: the longest when it grew, and the other ones from 30 minutes.
            var sittings = (rec.sittings30 - old[3]).coerceAtLeast(0).toInt()
            if (rec.longest > old[2]) {
                Store.endSession(rec.longest * 60L)
                if (rec.longest >= 30) sittings--
            }
            repeat(sittings.coerceAtLeast(0)) { Store.endSession(30 * 60L) }
            addSec += sec
            addWords += words
        }
        // The books: only forward. The reader opens them where the X4C left them.
        val moved = ArrayList<String>()
        for ((book, m) in matched) {
            val key = "$device:${m.book}"
            if (m.permille <= (marks[key] ?: -1)) continue
            marks[key] = m.permille
            val p = m.permille / 1000.0
            if (p > book.maxProgress + 0.0005) {
                book.maxProgress = p
                book.locator = ""
                Store.moveTo(book, p)
                moved.add("«${book.title}» tới ${m.permille / 10}%")
            }
        }
        val unknown = books.size - matched.size
        val gained = Store.tuVi() - tuViBefore
        val parts = ArrayList<String>()
        if (addSec > 0 || addWords > 0) parts.add("+${addSec / 60} phút, +${String.format("%,d", addWords).replace(',', '.')} chữ, +${tuViText(gained)}")
        if (moved.isNotEmpty()) parts.add(moved.joinToString(", "))
        if (unknown > 0) parts.add("$unknown cuốn không có trong thư viện")
        val text = if (parts.isEmpty()) "$what: đã nhận trước đây, không thêm gì" else "$what: " + parts.joinToString("; ")
        log.add(0, text)
        while (log.size > 12) log.removeAt(log.size - 1)
        Store.touch()
        return Result(true, text)
    }

    private fun tuViText(v: Long) = if (v >= 1000) com.exacta.reader.game.Realm.van(v) + " vạn tu vi" else "$v tu vi"

    /** A book of the library by the id of its title (or file name). */
    private fun find(id: Int): Book? = Store.books.values.firstOrNull {
        SyncCode.bookId(it.title) == id || SyncCode.bookId(java.io.File(it.path).nameWithoutExtension) == id
    }

    /** The seal (ấn tín) of now, for the X4C. */
    fun seal(): SyncCode.Seal = SyncCode.Seal(
        day = Store.today(),
        level = Store.level(),
        tuViVan = (Store.tuVi() / 10_000).toInt(),
        gioi = if (TienDinh.crossed()) TienDinh.gioi + 1 else 0,
        bac = if (TienLo.opened) TienLo.bac else 0,
        trong = HonDon.trong,
        title = Store.shownTitle().let { if (it < 0) SyncCode.NO_TITLE else it },
        streak = Store.streak(),
        sect = if (TongMon.joined()) TongMon.sect else SyncCode.NO_SECT,
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("days", JSONObject().apply { for ((k, v) in days) put(k, JSONArray().apply { v.forEach { put(it) } }) })
        put("marks", JSONObject().apply { for ((k, v) in marks) put(k, v) })
        put("log", JSONArray(log))
    }

    fun read(o: JSONObject) {
        reset()
        o.optJSONObject("days")?.let { d -> for (k in d.keys()) d.optJSONArray(k)?.let { a -> days[k] = LongArray(4) { a.optLong(it) } } }
        o.optJSONObject("marks")?.let { m -> for (k in m.keys()) marks[k] = m.optInt(k) }
        o.optJSONArray("log")?.let { a -> for (i in 0 until a.length()) log.add(a.optString(i)) }
    }
}
