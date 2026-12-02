package com.exacta.reader

import com.exacta.reader.game.NhanVat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 8.8.1: the hình tướng follows the realm, the solar season and the road. */
class NhanVatTest {
    @Test fun seasons() {
        assertEquals(1, NhanVat.season(15, 1, 2027))   // Tiểu hàn: Thu Đông
        assertEquals(0, NhanVat.season(10, 2, 2027))   // after Lập xuân
        assertEquals(0, NhanVat.season(1, 8, 2027))    // Đại thử
        assertEquals(1, NhanVat.season(12, 8, 2027))   // after Lập thu
        assertEquals(1, NhanVat.season(3, 12, 2026))
    }

    @Test fun stagesAndLevels() {
        assertEquals(listOf(0, 0, 1, 1, 2, 2, 3, 3, 3, 4), (0..9).map { NhanVat.stage(it) })
        assertEquals(listOf(0, 0, 0, 0, 1, 1, 1, 2, 2, 2), (0..9).map { NhanVat.level(it) })
        for (st in 0..4) assertEquals(st, NhanVat.stage(NhanVat.STAGE_FROM[st]))
        for (l in 0..2) assertEquals(l, NhanVat.level(NhanVat.LEVEL_FROM[l]))
    }

    @Test fun names() {
        assertEquals(0, NhanVat.model(13))             // an 8.8 look falls back to the first hero
        assertEquals("hinh_2_1_3", NhanVat.base(2, 1, 3))
        assertEquals("dao_3_2", NhanVat.piece(3, 2))
        assertNull(NhanVat.piece(-1, 0))
    }
}
