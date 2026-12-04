package com.exacta.reader

import com.exacta.reader.data.Book
import com.exacta.reader.data.DongBo
import com.exacta.reader.data.Store
import com.exacta.reader.data.SyncCode
import com.exacta.reader.data.SyncCode.Day
import com.exacta.reader.data.SyncCode.DayCode
import com.exacta.reader.data.SyncCode.Mark
import com.exacta.reader.data.SyncCode.WeekCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** 6.1: the codes shared with Exacta.OS (docs/Ma-dong-bo.md), and the ledger that counts each day once. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SyncCodeTest {
    private val today get() = Store.today()
    private val monday get() = DongBo.monday(today)

    private fun day(min: Int, words: Long, longest: Int = 0, s30: Int = 0) = Day(min, words, longest, s30, intArrayOf(0, 0, 7, 0, 0, 0))

    @Before
    fun clean() {
        Store.books.clear(); Store.daySeconds.clear(); Store.dayWords.clear(); Store.hourSeconds.fill(0)
        Store.totalWords = 0; Store.totalSeconds = 0; Store.bonusTuVi = 0; Store.tuViLoss = 0
        DongBo.reset()
    }

    /**
     * The shared samples: the X4C encodes the same records at its Đồng bộ screen and checks it gets these strings
     * (src/sync/SyncCode.cpp, SAMPLE_*). Changing the format changes them on both sides.
     */
    @Test
    fun samples() {
        assertEquals(0xC2B6, SyncCode.bookId("Phàm Nhân Tu Tiên"))   // "phmnhntutin"
        assertEquals(SAMPLE_DAY, SyncCode.write(DayCode(517, 20089 + 700, Day(47, 12_345, 35, 1, intArrayOf(0, 1, 2, 0, 0, 4)), listOf(Mark(0xC2B6, 523)))))
        assertEquals(SAMPLE_WEEK, SyncCode.write(WeekCode(517, 20089 + 691, listOf(day(30, 9000, 30, 1), null, day(61, 15_000, 45, 1), null, null, day(12, 2000), null),
            intArrayOf(1, 0, 5, 0, 0, 1), listOf(Mark(0xC2B6, 480), Mark(0x1234, 1000)))))
        assertEquals(SAMPLE_SEAL, SyncCode.write(SyncCode.Seal(20089 + 700, 14, 187, 0, 0, 0, 5, 23, 2)))
        File("build/sync-samples.txt").writeText(listOf(SyncCode.bookId("Phàm Nhân Tu Tiên").toString(16), SAMPLE_DAY, SAMPLE_WEEK, SAMPLE_SEAL).joinToString("\n"))
    }

    @Test
    fun roundTripAndTypos() {
        val c = DayCode(9, 20500, Day(1440, 819_100, 315, 7, intArrayOf(7, 7, 7, 7, 7, 7)), listOf(Mark(1, 0), Mark(65535, 1000), Mark(77, 999)))
        val s = SyncCode.write(c)
        assertEquals(c, SyncCode.read(s).code)
        // Forgiving: lower case, no dashes, O for 0, L for 1.
        assertEquals(c, SyncCode.read(s.lowercase().replace("-", " ").replace('0', 'o').replace('1', 'l')).code)
        // One symbol changed anywhere: refused.
        for (i in s.indices) {
            if (s[i] == '-') continue
            val wrong = s.substring(0, i) + (if (s[i] == 'Z') 'Y' else 'Z') + s.substring(i + 1)
            assertNotNull("symbol $i", SyncCode.read(wrong).error)
        }
        assertNotNull(SyncCode.read(s.dropLast(1)).error)
        assertNotNull(SyncCode.read(s + "0").error)
        assertEquals(26, SyncCode.write(DayCode(1, 20500, day(10, 100), listOf(Mark(1, 1)))).replace("-", "").length)
    }

    @Test
    fun eachDayCountsOnce() {
        val b = Store.book("/sdcard/Pham Nhan Tu Tien.epub").apply { title = "Phàm Nhân Tu Tiên"; words = 1_000_000 }
        val id = SyncCode.bookId(b.title)
        val noon = SyncCode.write(DayCode(3, today, day(20, 5000, 20, 0), listOf(Mark(id, 100))))
        assertTrue(DongBo.accept(noon).ok)
        assertEquals(20 * 60L, Store.daySeconds[today])
        assertEquals(5000L, Store.totalWords)
        assertEquals(0.1, b.maxProgress, 1e-9)
        // The same code again: nothing more.
        DongBo.accept(noon)
        assertEquals(5000L, Store.totalWords)
        // At night, the day's code has grown: only the evening counts.
        assertTrue(DongBo.accept(SyncCode.write(DayCode(3, today, day(50, 12_000, 30, 1), listOf(Mark(id, 250))))).ok)
        assertEquals(50 * 60L, Store.daySeconds[today])
        assertEquals(12_000L, Store.totalWords)
        assertEquals(0.25, b.maxProgress, 1e-9)
        // Another X4C counts on its own.
        DongBo.accept(SyncCode.write(DayCode(4, today, day(10, 1000), emptyList())))
        assertEquals(13_000L, Store.totalWords)
    }

    @Test
    fun weekAfterItsDaysAddsNothing() {
        val last = monday - 7
        // Six day codes would have been taken last week (here: straight into the ledger by a week of single days).
        val days = (0 until 6).map { day(30, 6000, 30, 1) } + null
        val week = SyncCode.write(WeekCode(3, last, days, intArrayOf(0, 0, 7, 0, 0, 0), emptyList()))
        assertTrue(DongBo.accept(week).ok)
        assertEquals(36_000L, Store.totalWords)
        assertEquals(6 * 30 * 60L, (0 until 7).sumOf { Store.daySeconds[last + it] ?: 0L })
        // The same week again, or with its days: nothing more.
        assertTrue(DongBo.accept(week).ok)
        assertEquals(36_000L, Store.totalWords)
    }

    @Test
    fun timeRules() {
        // A day of last week: only its week code is taken.
        assertFalse(DongBo.accept(SyncCode.write(DayCode(3, monday - 1, day(30, 6000), emptyList()))).ok)
        // A future day.
        assertFalse(DongBo.accept(SyncCode.write(DayCode(3, today + 3, day(30, 6000), emptyList()))).ok)
        // This week as a week: not over yet.
        assertFalse(DongBo.accept(SyncCode.write(WeekCode(3, monday, List(7) { null }, IntArray(6), emptyList()))).ok)
        // Three weeks back is the last taken; four is lost.
        assertTrue(DongBo.accept(SyncCode.write(WeekCode(3, monday - 21, listOf(day(5, 100)) + List(6) { null }, IntArray(6), emptyList()))).ok)
        assertFalse(DongBo.accept(SyncCode.write(WeekCode(3, monday - 28, listOf(day(5, 100)) + List(6) { null }, IntArray(6), emptyList()))).ok)
        // A week code must start on a Monday; a seal is not taken here.
        assertFalse(DongBo.accept(SyncCode.write(WeekCode(3, monday - 9, List(7) { null }, IntArray(6), emptyList()))).ok)
        assertFalse(DongBo.accept(SyncCode.write(DongBo.seal())).ok)
    }

    @Test
    fun ledgerIsSaved() {
        DongBo.accept(SyncCode.write(DayCode(3, today, day(20, 5000), emptyList())))
        val json = DongBo.toJson()
        DongBo.reset()
        DongBo.read(json)
        DongBo.accept(SyncCode.write(DayCode(3, today, day(20, 5000), emptyList())))
        assertEquals(5000L, Store.totalWords)
    }

    companion object {
        // From tools/ma_dong_bo.py, the reference written apart.
        const val SAMPLE_DAY = "4G51B-R1F0F-CE850-4E2PT-1D1T5-C"
        const val SAMPLE_WEEK = "5G51B-7907G-2T321-X0JRJ-81G0A-004A0-5C5DK-R0J6K-X1ZRG-G"
        const val SAMPLE_SEAL = "6001B-RE02X-G00A1-E2P47-M"
    }
}
