package com.exacta.reader.game

import java.time.LocalTime

/**
 * Time told the old way, for the reader: the twelve canh giờ of two hours (Tý from 23
 * to 1, Sửu, Dần…), each of eight khắc of fifteen minutes.
 */
object ThoiThan {
    val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

    /** "Giờ Dần 3 khắc": the canh giờ and the khắc gone by in it; "Đầu giờ Dần" in its first khắc. */
    fun clock(t: LocalTime): String {
        val h = (t.hour + 1) % 24
        val chi = CHI[h / 2]
        val khac = ((h % 2) * 60 + t.minute) / 15
        return if (khac == 0) "Đầu giờ $chi" else "Giờ $chi $khac khắc"
    }

    val CLOCK_STYLES = listOf("Canh giờ (24 giờ)", "24 giờ", "Canh giờ")

    /** 5.2.8: the clock as the reader chose: "Giờ Dần 3 khắc (04:45)", "04:45" or "Giờ Dần 3 khắc". */
    fun clockText(t: LocalTime, style: Int = com.exacta.reader.data.Store.clockStyle): String {
        val h24 = "%02d:%02d".format(t.hour, t.minute)
        return when (style) {
            1 -> h24
            2 -> clock(t)
            else -> clock(t) + " (" + h24 + ")"
        }
    }

    /** 5.2.8: a length of time in hours and minutes, kept short: "64h57p", "12p", "1p". */
    fun span(minutes: Long): String {
        val m = minutes.coerceAtLeast(1)
        return if (m < 60) "${m}p" else "${m / 60}h" + (m % 60).toString().padStart(2, '0') + "p"
    }
}
