package com.exacta.reader.game

import com.exacta.reader.data.DaoLo

/**
 * 8.8.1 Hình tướng (8.8.2: half-length portraits, the face turned a little): four wuxia heroes in pixel art (tools/vo_hiep.py). Their clothes follow
 * the realm in five stages and the season of the solar year in two (Xuân Hạ from Lập xuân, Thu Đông from
 * Lập thu); the road of cultivation (DaoLo) adds its piece in three levels by realm.
 *
 * Drawings: hinh_<model>_<season>_<stage> and, laid over them, dao_<way>_<level> (in front) and
 * dao_<way>_<level>_sau (behind: a sword on the back, things floating by the shoulder); all 240 × 240 (80 × 80 cells ×3).
 */
object NhanVat {
    val NAMES = arrayOf("Thiếu Hiệp", "Thư Sinh", "Lãng Khách", "Võ Tăng")
    val SAYS = arrayOf(
        "Kiếm khách trẻ búi tóc, dải lụa đỏ bay theo gió.",
        "Nho sinh khăn đen, tay áo rộng, bụng chứa vạn quyển.",
        "Kẻ lang bạt nón tre, râu lún phún, khăn quàng bạc màu.",
        "Võ tăng đầu trọc sáu chấm hương, tràng hạt quanh cổ.",
    )
    val COUNT = NAMES.size

    val SEASONS = arrayOf("Xuân Hạ", "Thu Đông")

    /** Five stages of clothes, by the highest realm opened. */
    val STAGES = arrayOf("Áo vải thô", "Áo nhuộm viền", "Viền vàng, ngọc bội", "Giáp vai, áo choàng", "Tiên y, hào quang")
    val STAGE_SHORT = arrayOf("Vải thô", "Nhuộm viền", "Viền vàng", "Giáp vai", "Tiên y")
    val STAGE_FROM = intArrayOf(0, 2, 4, 6, 9)      // the realm each stage opens at
    private val STAGE_OF = intArrayOf(0, 0, 1, 1, 2, 2, 3, 3, 3, 4)

    /** Three levels of the road's piece. */
    val LEVELS = arrayOf("Nhập môn", "Tiểu thành", "Đại thành")
    val LEVEL_FROM = intArrayOf(0, 4, 7)

    /** What each road carries, by level (DaoLo.WAYS order: Pháp, Thể, Thần, Kiếm, Bách nghệ). */
    val PIECES = arrayOf(
        arrayOf("Lá bùa", "Quyển sách", "Linh châu bay"),
        arrayOf("Vải quấn tay", "Hộ uyển sắt", "Hộ uyển vàng"),
        arrayOf("Đèn lồng", "Thiên nhãn", "Thiên nhãn sáng"),
        arrayOf("Kiếm vỏ gỗ", "Ngọc kiếm", "Phi kiếm vàng"),
        arrayOf("Búa rèn", "Búa và hồ lô", "Đỉnh vàng"),
    )

    fun model(i: Int) = if (i in 0 until COUNT) i else 0

    fun stage(realmCap: Int) = STAGE_OF[realmCap.coerceIn(0, 9)]

    fun level(realmCap: Int) = when {
        realmCap < 4 -> 0
        realmCap < 7 -> 1
        else -> 2
    }

    /** 0 Xuân Hạ (Lập xuân … Đại thử), 1 Thu Đông (Lập thu … Đại hàn): by the solar term of the day. */
    fun season(d: Int, m: Int, y: Int): Int = if (Lunar.solarTerm(d, m, y) in 9..20) 1 else 0

    fun season(): Int {
        val t = java.time.LocalDate.now()
        return season(t.dayOfMonth, t.monthValue, t.year)
    }

    fun base(model: Int, season: Int, stage: Int) = "hinh_${model(model)}_${season.coerceIn(0, 1)}_${stage.coerceIn(0, 4)}"
    fun piece(way: Int, level: Int) = if (way in 0..4) "dao_${way}_${level.coerceIn(0, 2)}" else null

    /** The cultivator as they stand today. */
    fun now(model: Int, realmCap: Int) = Look(model(model), season(), stage(realmCap), DaoLo.way, level(realmCap))

    data class Look(val model: Int, val season: Int, val stage: Int, val way: Int, val level: Int) {
        val base get() = base(model, season, stage)
        val piece get() = piece(way, level)
    }
}
