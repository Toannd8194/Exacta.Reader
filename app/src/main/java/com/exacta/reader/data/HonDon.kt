package com.exacta.reader.data

import org.json.JSONObject

/**
 * 9.0 Hỗn Độn Khai Thiên, part three and the end of the road. After Quy Nhất the door of Hỗn Độn opens:
 * nine trọng, each a stretch of reading (counted from the day of Quy Nhất) and a proof (chứng đạo) in one
 * way of reading met along the whole road, from the first days of Luyện Khí to the long sittings of the
 * tiên giới. The proof counts from the day the trọng before was broken. All nine broken, the cultivator
 * opens a world of his own and names it (Khai Thiên). That world has no end: every 50 vạn chữ read in it
 * is an age (kỷ nguyên), and the ages go on as long as the books do.
 */
object HonDon {
    const val TITLE = "Khai Thiên Đạo Chủ"
    const val COUNT = 9
    const val ERA_WORDS = 500_000L
    const val NAME_MAX = 28

    /** The nine trọng of Hỗn Độn. */
    val TRONG = arrayOf("Hồng Mông", "Thái Sơ", "Thái Thủy", "Thái Tố", "Thái Cực", "Lưỡng Nghi", "Tứ Tượng", "Bát Quái", "Vô Cực")

    /** Words read since Quy Nhất to break each trọng (cumulative). */
    val WORDS = longArrayOf(300_000, 700_000, 1_200_000, 1_800_000, 2_500_000, 3_300_000, 4_200_000, 5_200_000, 6_400_000)

    /** The proof of each trọng, in a way of reading met on the road; what it calls back. */
    val TRIAL = arrayOf(
        "Đọc 7 ngày liền",
        "15 ngày đọc từ 20 phút",
        "5 buổi đọc liền từ 60 phút",
        "Đọc sách của 4 tác giả",
        "Đọc lại 2 vạn chữ",
        "4 đêm đọc 30 phút sau 22 giờ",
        "Giữ chuỗi 14 ngày liền",
        "3 buổi đọc liền từ 90 phút",
        "30 ngày đọc từ 30 phút",
    )
    val GOAL = longArrayOf(7, 15, 5, 4, 20_000, 4, 14, 3, 30)
    const val TRIAL_WORDS = 4
    val ECHO = arrayOf(
        "Nhớ buổi Luyện Khí: bảy ngày đầu cầm sách, linh khí còn mỏng.",
        "Nhớ buổi Trúc Cơ: ngày nào cũng ngồi xuống, móng đạo mới vững.",
        "Nhớ buổi Kim Đan: ngồi lâu một mạch, đan mới thành.",
        "Nhớ Tàng Kinh Các: đọc nhiều nhà, pháp mới rộng.",
        "Nhớ Vong Xuyên: đọc lại điều đã đọc, nhớ lại điều đã quên.",
        "Nhớ Huyết Nguyệt: đêm khuya trăng đỏ, người tu vẫn thức.",
        "Nhớ Độ Kiếp: chín tầng kiếp, không ngày nào bỏ.",
        "Nhớ Hồng Hoang: buổi đọc dài như cuộc săn.",
        "Nhớ cả con đường: tháng tròn, ngày nào cũng đủ.",
    )

    /** The ages of the world, in turn; past the list they come round again, counted. */
    val ERA = arrayOf("Hồng Hoang kỷ", "Thượng Cổ kỷ", "Trung Cổ kỷ", "Cận Cổ kỷ", "Thái Bình kỷ", "Văn Minh kỷ", "Thư Hương kỷ", "Vạn Pháp kỷ", "Quy Chân kỷ")

    var trong = 0                // trọng broken, 0 … 9
    var since = -1L              // the day the proof of the current trọng counts from
    var khaiDay = -1L            // the day of Khai Thiên
    var world = ""               // the world's name
    var endSeen = false
    var last = ""

    fun reset() {
        trong = 0; since = -1; khaiDay = -1; world = ""; endSeen = false; last = ""
    }

    private fun today() = Store.today()

    fun open() = QuyNhat.united()
    fun founded() = khaiDay >= 0
    fun words(to: Long = today()): Long = if (open()) Store.wordsBetween(QuyNhat.quyDay, to) else 0
    fun from() = if (since >= 0) since else QuyNhat.quyDay

    private fun read(d: Long) = Store.minutes(d) >= 1 || d in Store.sealedDays

    /** The proof of trọng `i` so far, counted from [from]. */
    fun progress(i: Int = trong, to: Long = today()): Long {
        if (!open() || i !in 0 until COUNT) return 0
        val days = from()..to
        fun run(): Long {
            var best = 0
            var n = 0
            for (d in days) if (read(d)) { n++; best = maxOf(best, n) } else n = 0
            return best.toLong()
        }
        fun sittings(sec: Int) = days.sumOf { d -> NhatKy.days[d]?.sittings?.count { it >= sec } ?: 0 }.toLong()
        return when (i) {
            0, 6 -> run()
            1 -> days.count { Store.minutes(it) >= 20 }.toLong()
            2 -> sittings(60 * 60)
            3 -> days.flatMap { d -> NhatKy.days[d]?.books?.filterValues { it >= 60 }?.keys ?: emptySet() }.toSet()
                .mapNotNull { NhatKy.bookById(it) }.map { NhatKy.key(it.author) }.filter { it.isNotEmpty() }.toSet().size.toLong()
            4 -> days.sumOf { d -> NhatKy.days[d]?.let { it.reread + it.back } ?: 0L }
            5 -> days.count { d -> (NhatKy.days[d]?.let { NhatKy.nightSeconds(it) } ?: 0) >= 30 * 60 }.toLong()
            7 -> sittings(90 * 60)
            else -> days.count { Store.minutes(it) >= 30 }.toLong()
        }
    }

    fun wordsMet() = trong < COUNT && words() >= WORDS[trong]
    fun proofMet() = trong < COUNT && progress() >= GOAL[trong]
    fun ready() = open() && trong < COUNT && wordsMet() && proofMet()

    /** Break the current trọng. */
    fun breakThrough(): Boolean {
        if (!ready()) return false
        last = "Phá ${TRONG[trong]} trọng"
        trong++
        since = today()
        Store.note("Hỗn Độn: $last" + if (trong == COUNT) ", cửu trọng viên mãn: Khai Thiên được rồi" else "")
        Store.touch()
        return true
    }

    fun canFound() = open() && trong >= COUNT && !founded()

    /** Khai Thiên: the world takes its name. A blank name takes the one of the house. */
    fun found(name: String): Boolean {
        if (!canFound()) return false
        val n = name.trim().replace(Regex("\\s+"), " ")
        if (n.length > NAME_MAX) return false
        world = n.ifEmpty { "Tiên Thư giới" }
        khaiDay = today()
        endSeen = false
        last = "Khai Thiên: $world"
        Store.note("Khai Thiên: đạo hữu mở $world. Đạo hiệu «$TITLE»")
        Store.touch()
        return true
    }

    fun worldWords(to: Long = today()): Long = if (founded()) Store.wordsBetween(khaiDay, to) else 0
    fun era(): Int = (worldWords() / ERA_WORDS).toInt()
    fun eraName(n: Int = era()): String = ERA[n % ERA.size] + if (n >= ERA.size) " thứ ${n / ERA.size + 1}" else ""
    fun eraLeft(): Long = ERA_WORDS - worldWords() % ERA_WORDS

    /** Two lines for Home: (text, bold). */
    fun homeLines(): List<Pair<String, Boolean>> = when {
        founded() -> listOf("$world · ${eraName()}" to true, "Còn ${com.exacta.reader.game.Realm.van(eraLeft())} vạn chữ tới kỷ sau" to false)
        trong >= COUNT -> listOf("Hỗn Độn cửu trọng viên mãn" to true, "Vào Hỗn Độn › Khai thiên" to false)
        ready() -> listOf("Sẵn sàng phá ${TRONG[trong]} trọng" to true, "Vào Hỗn Độn › Chứng đạo" to false)
        else -> {
            val w = (WORDS[trong] - words()).coerceAtLeast(0)
            listOf("Hỗn Độn · tới ${TRONG[trong]} trọng" to true,
                (if (w > 0) "Còn ${com.exacta.reader.game.Realm.van(w)} vạn chữ" else "Chứng đạo: ${TRIAL[trong]}") to false)
        }
    }

    fun toJson(): JSONObject = JSONObject().put("trong", trong).put("since", since).put("khai", khaiDay).put("world", world)
        .put("endSeen", endSeen).put("last", last)

    fun read(o: JSONObject) {
        reset()
        trong = o.optInt("trong").coerceIn(0, COUNT); since = o.optLong("since", -1); khaiDay = o.optLong("khai", -1)
        world = o.optString("world"); endSeen = o.optBoolean("endSeen"); last = o.optString("last")
    }
}
