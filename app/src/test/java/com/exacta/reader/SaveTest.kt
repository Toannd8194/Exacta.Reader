package com.exacta.reader

import com.exacta.reader.data.BatNha
import com.exacta.reader.data.Book
import com.exacta.reader.data.HongHoang
import com.exacta.reader.data.KhaiLo
import com.exacta.reader.data.Mark
import com.exacta.reader.data.NhatKy
import com.exacta.reader.data.Ore
import com.exacta.reader.data.QuyNhat
import com.exacta.reader.data.Store
import com.exacta.reader.data.ThuHai
import com.exacta.reader.data.TienDinh
import com.exacta.reader.data.TienLo
import com.exacta.reader.data.TuLuyen
import com.exacta.reader.data.VongXuyen
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

/**
 * 4.3: everything the app keeps comes back as it was: the state is written, read back from the file,
 * written again, and the two files must say the same. A field written but not read (or the other way)
 * fails here before a reader loses it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SaveTest {
    private val today get() = Store.today()

    /** The JSON with the keys of every object in order, so two files compare by what they say. */
    private fun canon(v: Any?): String = when (v) {
        is JSONObject -> v.keys().asSequence().sorted().joinToString(",", "{", "}") { "\"$it\":" + canon(v.get(it)) }
        is JSONArray -> (0 until v.length()).joinToString(",", "[", "]") { canon(v.get(it)) }
        is String -> JSONObject.quote(v)
        else -> v.toString()
    }

    @Test
    fun everythingSavedIsReadBack() {
        val ctx = RuntimeEnvironment.getApplication()
        val file = File(ctx.filesDir, "exacta-state.json")
        Store.load(ctx)
        // A life with something in every corner: books and marks, the forge in every phase, part two.
        val b = Book("/books/save.epub").apply {
            id = 77; title = "Lưu"; author = "Tác giả"; words = 300_000; wordsRead = 120_000; progress = 0.4; maxProgress = 0.4
            finishDay = -1; lastDay = today - 3; genre = "tiên hiệp"; lang = "vi"
            marks.add(Mark("{\"href\":\"c1.xhtml\"}", 0.123, "Chương một", today))
        }
        Store.books[b.path] = b
        NhatKy.nextId = 78
        Store.daySeconds[today - 1] = 1_800; Store.dayWords[today - 1] = 9_000
        Store.forge.clear()
        Store.forge.add(Ore(1, 5_000))
        Store.forge.add(Ore(3, 50_000, khai = KhaiLo.COND, khaiStart = today - 4, cond = 2, tuLinh = 1))
        Store.forge.add(Ore(4, 0, "", Ore.GOAL_ORE, today - 1, 1, 0, KhaiLo.KIEP, today - 9, 5, 2))
        Store.sealedOres.clear()
        Store.sealedOres.add(Ore(5, 90_000, khai = KhaiLo.TASK, khaiStart = today - 2, cond = 9))
        NhatKy.day(today - 1).apply { hours[22] = 900; sittings.add(1_800); books[77] = 1_800; reread = 400 }
        TuLuyen.gioi = 4
        Store.realmCap = 9
        TienDinh.started = true; TienDinh.gioi = 4; TienDinh.crossDay = today - 30
        TienLo.reset(); TienLo.started = true
        TienLo.check()
        TienLo.bac = 6; TienLo.resTenths = 12_345; TienLo.tienThach = 42; TienLo.halls[1] = 2; TienLo.faction = 1; TienLo.congHien = 70
        VongXuyen.crossed = 2; VongXuyen.boatBook = 77; VongXuyen.boatMonth = TienLo.monthOf(today); VongXuyen.crossDays.add(today - 5)
        BatNha.peak = 650; BatNha.freedDays.add(today - 9); HongHoang.mach = 3; HongHoang.killDays.add(today - 2); ThuHai.tnTotal = 12
        QuyNhat.hnk = 180; QuyNhat.envoys = 3; QuyNhat.envoy = 2; QuyNhat.month = TienLo.monthOf(today)
        Store.touch(); Store.save()
        val first = JSONObject(file.readText())
        assertTrue(Store.restore(file))
        Store.touch(); Store.save()
        val second = JSONObject(file.readText())
        val keys = (first.keys().asSequence() + second.keys().asSequence()).toSortedSet()
        val differ = keys.filter { canon(first.opt(it)) != canon(second.opt(it)) }
            .map { k -> "$k: " + canon(first.opt(k)).take(400) + " | " + canon(second.opt(k)).take(400) }
        assertTrue(differ.joinToString(" ;; "), differ.isEmpty())
        // And what was read is what was written, for the parts most easily lost.
        assertEquals(1, Store.sealedOres.size)
        assertEquals(KhaiLo.TASK, Store.sealedOres[0].khai)
        assertEquals(1, Store.books["/books/save.epub"]?.marks?.size)
        assertEquals(KhaiLo.KIEP, Store.forge.first { it.tier == 4 }.khai)
    }
}
