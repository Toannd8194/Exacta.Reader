package com.exacta.reader.game

/**
 * 8.8 Nhân vật: 24 cultivators drawn in chibi pixel art (char_00 … char_23, tools/nhan_vat.py), four to
 * each of the six grades. Each may be the cultivator's own hình tướng once the realm is high enough
 * for its grade; the same faces play the master and the rival of the sect and the envoys of the giới.
 */
object NhanVat {
    val NAMES = arrayOf(
        "Tiều Phu", "Thư Sinh", "Tiểu Đồng", "Thôn Nữ",
        "Ngoại Môn Đệ Tử", "Dược Đồng", "Lãng Khách", "Nữ Hiệp",
        "Nội Môn Sư Huynh", "Đan Sư", "Phù Sư", "Cầm Sư",
        "Trưởng Lão", "Kiếm Tu", "Ma Tu", "Thiền Sư",
        "Tông Chủ", "Ma Tôn", "Thánh Nữ", "Võ Thánh",
        "Tiên Quân", "Ma Đế", "Thiên Nữ", "Lão Tổ",
    )
    val COUNT = NAMES.size

    /** The realm (Store.realmCap) that opens a grade as one's own look. */
    val UNLOCK_REALM = intArrayOf(0, 1, 2, 4, 6, 9)
    val REALM_NAME = arrayOf("Luyện Khí", "Trúc Cơ", "Kim Đan", "Hóa Thần", "Hợp Thể", "Tiên nhân")

    fun grade(i: Int) = i / 4
    fun unlocked(i: Int, realmCap: Int) = realmCap >= UNLOCK_REALM[grade(i)]

    /** The sect's master: a face of the fourth and fifth grades, one to each sect. */
    fun master(sect: Int) = intArrayOf(12, 15, 16, 13, 18, 19)[((sect % 6) + 6) % 6]

    /** A rival: a face of the second and third grades, kept by the rival's name. */
    fun rival(name: String) = 4 + ((name.hashCode() % 8) + 8) % 8

    /** The envoy of each giới (Quy Nhất). */
    val ENVOY = intArrayOf(20, 21, 18, 19, 23, 16)
}
