package com.exacta.reader.data

import com.exacta.reader.game.Treasure
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/**
 * 8.8 Linh thú: 72 spirit beasts, twelve families in six grades (the grades of the treasures). They are
 * met while reading, tamed by reading, raised by reading.
 *
 *  - Gặp: every 2 vạn words read a beast may show its tracks; the higher the grade, the rarer, and the
 *    highest only to one far along (by realm).
 *  - Thuần phục: the tracks hold for some days; read so many days of so many minutes in them and the
 *    beast follows. Missed, it goes. A beast met again when already tamed brings it a level instead.
 *  - Nuôi: the companion grows a level (to 9) with the words read while it walks beside.
 *  - Đồng hành: one at a time, on Home beside the cultivator; each family helps in its own way (kỳ ngộ,
 *    a calmer heart, linh thạch, bí cảnh, the furnace, the alchemy), more with grade and level.
 *  - Sổ linh thú: all 72, those met and those tamed.
 */
object LinhThu {
    const val FAMILIES = 12
    const val GRADES = 6
    const val COUNT = FAMILIES * GRADES

    val FAMILY = arrayOf("Hồ", "Thố", "Lộc", "Hạc", "Quy", "Hổ", "Long", "Phượng", "Lân", "Hùng", "Ngư", "Viên")
    val NAMES = arrayOf(
        arrayOf("Sơn Hồ", "Linh Hồ", "Tam Vĩ Hồ", "Ngũ Vĩ Hồ", "Thất Vĩ Hồ", "Cửu Vĩ Thiên Hồ"),
        arrayOf("Bạch Thố", "Tuyết Thố", "Nguyệt Thố", "Ngọc Thố", "Quế Cung Thố", "Thái Âm Thần Thố"),
        arrayOf("Hoàng Lộc", "Mai Hoa Lộc", "Linh Lộc", "Kim Giác Lộc", "Bạch Ngọc Lộc", "Cửu Sắc Thần Lộc"),
        arrayOf("Bạch Hạc", "Đan Đỉnh Hạc", "Vân Hạc", "Tiên Hạc", "Kim Vũ Hạc", "Thiên Niên Thần Hạc"),
        arrayOf("Thanh Quy", "Lục Mao Quy", "Linh Quy", "Thạch Giáp Quy", "Kim Giáp Quy", "Huyền Vũ"),
        arrayOf("Ly Miêu", "Sơn Hổ", "Kim Văn Hổ", "Xích Diễm Hổ", "Phi Vân Hổ", "Bạch Hổ Thần Quân"),
        arrayOf("Thanh Xà", "Linh Xà", "Giao Long", "Thanh Long", "Kim Long", "Tổ Long"),
        arrayOf("Hoàng Kê", "Cẩm Kê", "Khổng Tước", "Hỏa Điểu", "Kim Ô", "Phượng Hoàng"),
        arrayOf("Mã Câu", "Bạch Câu", "Thiên Mã", "Kỳ Lân Tử", "Hỏa Kỳ Lân", "Thánh Kỳ Lân"),
        arrayOf("Trúc Hùng", "Thực Thiết", "Linh Hùng", "Huyền Hùng", "Bá Hùng", "Thực Thiết Thần Thú"),
        arrayOf("Lý Ngư", "Cẩm Lý", "Kim Lý", "Long Ngư", "Lý Hóa Long", "Bắc Minh Côn"),
        arrayOf("Hầu Tử", "Linh Hầu", "Thông Tí Viên", "Xích Khao Hầu", "Lục Nhĩ Mi Hầu", "Thạch Hầu Thánh"),
    )

    // What each family helps with.
    const val P_KY_NGO = 0
    const val P_CALM = 1
    const val P_LT = 2
    const val P_BI_CANH = 3
    const val P_LO = 4
    const val P_DAN = 5
    val FAMILY_PERK = intArrayOf(P_KY_NGO, P_CALM, P_LT, P_BI_CANH, P_DAN, P_LO, P_LO, P_KY_NGO, P_LT, P_CALM, P_DAN, P_BI_CANH)
    val PERK_TEXT = arrayOf("kỳ ngộ", "tâm ma lắng thêm mỗi ngày đọc từ 30 phút", "linh thạch", "bí cảnh", "lò luyện", "luyện đan")
    val BASE = intArrayOf(3, 5, 7, 10, 13, 16)

    // Meeting and taming, by grade.
    const val MEET_WORDS = 20_000L
    const val MEET_CHANCE = 30
    val WEIGHT = intArrayOf(50, 26, 13, 7, 3, 1)
    /** The realm reached before a grade may be met at all. */
    val MEET_REALM = intArrayOf(0, 0, 1, 2, 4, 6)
    val TAME_DAYS = intArrayOf(1, 2, 3, 4, 5, 7)
    val TAME_MIN = intArrayOf(10, 15, 20, 25, 30, 30)
    val WINDOW = intArrayOf(3, 5, 7, 9, 11, 14)
    const val MAX_LEVEL = 9
    fun levelWords(g: Int) = 10_000L * (2 + g)

    val level = IntArray(COUNT)        // 0 not tamed, 1 … 9
    val seen = BooleanArray(COUNT)
    var companion = -1
    var exp = 0L                       // words toward the companion's next level
    var meetWords = 0L
    var pending = -1                   // the beast whose tracks are found
    var pendingDay = -1L
    var tamed = 0
    var fled = 0
    var last = ""
    var rng: Random = Random.Default
    var started = false

    fun reset() {
        level.fill(0); seen.fill(false); companion = -1; exp = 0; meetWords = 0; pending = -1; pendingDay = -1
        tamed = 0; fled = 0; last = ""; started = false
    }

    fun family(i: Int) = i / GRADES
    fun grade(i: Int) = i % GRADES
    fun name(i: Int) = NAMES[family(i).coerceIn(0, 11)][grade(i)]
    fun gradeName(i: Int) = Treasure.TIER_NAMES[grade(i)]
    fun owned(i: Int) = level[i] > 0
    fun ownedCount() = level.count { it > 0 }
    fun seenCount() = seen.count { it }
    private fun today() = Store.today()

    /** The companion's help with one kind (percent, or tâm ma points for P_CALM). */
    fun part(kind: Int): Int {
        val c = companion
        if (c < 0 || !owned(c) || FAMILY_PERK[family(c)] != kind) return 0
        return if (kind == P_CALM) 1 + grade(c) / 2 + (if (level[c] >= 5) 1 else 0) else BASE[grade(c)] + level[c] / 2
    }

    fun perkText(i: Int): String {
        val kind = FAMILY_PERK[family(i)]
        val lv = level[i].coerceAtLeast(1)
        return if (kind == P_CALM) "Tâm ma lắng thêm ${1 + grade(i) / 2 + (if (lv >= 5) 1 else 0)} mỗi ngày đọc từ 30 phút"
        else "${PERK_TEXT[kind].replaceFirstChar { it.uppercase() }} +${BASE[grade(i)] + lv / 2}%"
    }

    // --- Meeting ------------------------------------------------------------------------------------

    /** Each page's words: now and then tracks are found. */
    fun onWords(words: Long) {
        if (!started) return
        meetWords += words
        while (meetWords >= MEET_WORDS) {
            meetWords -= MEET_WORDS
            if (rng.nextInt(100) < MEET_CHANCE) meet()
        }
        val c = companion
        if (c >= 0 && owned(c) && level[c] < MAX_LEVEL) {
            exp += words
            while (exp >= levelWords(grade(c)) && level[c] < MAX_LEVEL) {
                exp -= levelWords(grade(c))
                level[c]++
                last = "${name(c)} lên cấp ${level[c]}"
                Store.note(last)
            }
        }
    }

    fun rollGrade(): Int {
        val ok = (0 until GRADES).filter { Store.realmCap >= MEET_REALM[it] }
        var r = rng.nextInt(ok.sumOf { WEIGHT[it] })
        for (g in ok) {
            r -= WEIGHT[g]
            if (r < 0) return g
        }
        return 0
    }

    private fun meet() {
        if (pending >= 0) return
        val i = rng.nextInt(FAMILIES) * GRADES + rollGrade()
        seen[i] = true
        if (owned(i)) {
            if (level[i] < MAX_LEVEL) level[i]++
            last = "${name(i)} lại tìm về: lên cấp ${level[i]}"
        } else {
            pending = i
            pendingDay = today()
            last = "Dấu vết ${name(i)} (${gradeName(i)}): đọc ${TAME_DAYS[grade(i)]} ngày, mỗi ngày từ ${TAME_MIN[grade(i)]} phút để thuần phục"
        }
        Store.note(last)
        Store.touch()
    }

    // --- Taming -------------------------------------------------------------------------------------

    fun tameDays(): Int {
        if (pending < 0) return 0
        return (pendingDay..today()).count { Store.minutes(it) >= TAME_MIN[grade(pending)] }
    }

    fun tameLeft() = if (pending < 0) 0 else (pendingDay + WINDOW[grade(pending)] - today()).toInt().coerceAtLeast(0)

    fun check() {
        if (!started || pending < 0) return
        val i = pending
        if (tameDays() >= TAME_DAYS[grade(i)]) {
            level[i] = 1
            tamed++
            if (companion < 0) companion = i
            pending = -1
            last = "Thuần phục ${name(i)}" + if (companion == i) ": theo bên cạnh đạo hữu" else ""
            Store.note(last)
            Store.touch()
        } else if (today() >= pendingDay + WINDOW[grade(i)]) {
            fled++
            pending = -1
            last = "${name(i)} bỏ đi: chưa đủ ngày đọc để thuần phục"
            Store.note(last)
            Store.touch()
        }
    }

    fun follow(i: Int): Boolean {
        if (!owned(i) || companion == i) return false
        companion = i
        exp = 0
        Store.note("${name(i)} đồng hành")
        Store.touch()
        return true
    }

    // --- Saving -------------------------------------------------------------------------------------

    fun migrate() {
        reset()
        started = true
        Store.touch()
    }

    fun toJson(): JSONObject = JSONObject().put("level", JSONArray().apply { level.forEach { put(it) } })
        .put("seen", JSONArray().apply { seen.forEach { put(it) } }).put("companion", companion).put("exp", exp)
        .put("meet", meetWords).put("pending", pending).put("pendingDay", pendingDay).put("tamed", tamed).put("fled", fled).put("last", last)

    fun read(o: JSONObject) {
        reset()
        started = true
        o.optJSONArray("level")?.let { a -> for (i in 0 until minOf(COUNT, a.length())) level[i] = a.optInt(i) }
        o.optJSONArray("seen")?.let { a -> for (i in 0 until minOf(COUNT, a.length())) seen[i] = a.optBoolean(i) }
        companion = o.optInt("companion", -1); exp = o.optLong("exp"); meetWords = o.optLong("meet")
        pending = o.optInt("pending", -1); pendingDay = o.optLong("pendingDay", -1)
        tamed = o.optInt("tamed"); fled = o.optInt("fled"); last = o.optString("last")
    }
}
