package com.exacta.reader

import com.exacta.reader.data.LinhThu
import com.exacta.reader.data.Store
import com.exacta.reader.data.TuLuyen
import com.exacta.reader.game.NhanVat
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** 8.8: spirit beasts met, tamed and raised by reading; the looks opened by realm. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LinhThuTest {
    private val today get() = Store.today()

    /** Each call of nextInt gives the next of `values`. */
    private fun seq(vararg values: Int) = object : Random() {
        var k = 0
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int) = values[(k++) % values.size].coerceIn(0, until - 1)
    }

    @Before
    fun clean() {
        Store.daySeconds.clear(); Store.realmCap = 0
        TuLuyen.reset(); TuLuyen.started = true; TuLuyen.lastTick = today - 1
        LinhThu.reset(); LinhThu.started = true
    }

    @Test
    fun aBeastIsMetAndTamedByDaysOfReading() {
        LinhThu.rng = seq(0, 0, 0)                          // meets (0 < 30), the fox family, grade by weight 0 → Hoàng
        LinhThu.onWords(LinhThu.MEET_WORDS)
        assertEquals(0, LinhThu.pending)
        assertTrue(LinhThu.seen[0])
        assertEquals("Sơn Hồ", LinhThu.name(0))
        Store.daySeconds[today] = 5 * 60L
        LinhThu.check()
        assertEquals(0, LinhThu.pending)                    // 5 minutes are not 10
        Store.daySeconds[today] = 12 * 60L
        LinhThu.check()
        assertEquals(-1, LinhThu.pending)
        assertEquals(1, LinhThu.level[0])
        assertEquals(0, LinhThu.companion)                  // the first follows at once
    }

    @Test
    fun tracksGoColdWithoutReading() {
        LinhThu.pending = 7; LinhThu.pendingDay = today - LinhThu.WINDOW[1]
        LinhThu.check()
        assertEquals(-1, LinhThu.pending)
        assertEquals(1, LinhThu.fled)
        assertFalse(LinhThu.owned(7))
    }

    @Test
    fun highGradesWaitForTheRealm() {
        LinhThu.rng = seq(99)                               // the rarest the weights allow
        assertEquals(1, LinhThu.rollGrade())                // Luyện Khí: Hoàng and Huyền only
        Store.realmCap = 6
        assertEquals(5, LinhThu.rollGrade())
    }

    @Test
    fun theCompanionGrowsAndHelps() {
        LinhThu.level[2 * 6 + 3] = 1                        // Kim Giác Lộc, Thiên phẩm: linh thạch
        assertTrue(LinhThu.follow(2 * 6 + 3))
        assertEquals(LinhThu.BASE[3], LinhThu.part(LinhThu.P_LT))
        assertEquals(0, LinhThu.part(LinhThu.P_LO))
        LinhThu.rng = seq(99)                               // no meeting
        LinhThu.onWords(LinhThu.levelWords(3) * 2)
        assertEquals(3, LinhThu.level[2 * 6 + 3])
        assertEquals(LinhThu.BASE[3] + 1, LinhThu.part(LinhThu.P_LT))
    }

    @Test
    fun aBeastMetAgainGrowsALevel() {
        LinhThu.level[0] = 2
        LinhThu.rng = seq(0, 0, 0)
        LinhThu.onWords(LinhThu.MEET_WORDS)
        assertEquals(3, LinhThu.level[0])
        assertEquals(-1, LinhThu.pending)
    }

    @Test
    fun looksOpenByRealm() {
        assertTrue(NhanVat.unlocked(3, 0))
        assertFalse(NhanVat.unlocked(4, 0))
        assertTrue(NhanVat.unlocked(4, 1))
        assertFalse(NhanVat.unlocked(23, 8))
        assertTrue(NhanVat.unlocked(23, 9))
        assertEquals(24, NhanVat.COUNT)
    }

    @Test
    fun savedAndRead() {
        LinhThu.level[10] = 4; LinhThu.seen[11] = true; LinhThu.companion = 10; LinhThu.exp = 1234; LinhThu.pending = 30; LinhThu.pendingDay = today
        val o = JSONObject(LinhThu.toJson().toString())
        LinhThu.reset(); LinhThu.read(o)
        assertEquals(4, LinhThu.level[10])
        assertTrue(LinhThu.seen[11])
        assertEquals(10, LinhThu.companion)
        assertEquals(1234L, LinhThu.exp)
        assertEquals(30, LinhThu.pending)
    }
}
