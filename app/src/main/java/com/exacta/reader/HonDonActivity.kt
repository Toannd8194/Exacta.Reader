package com.exacta.reader

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import com.exacta.reader.data.HonDon
import com.exacta.reader.data.QuyNhat
import com.exacta.reader.data.Store
import com.exacta.reader.game.Realm
import com.exacta.reader.ui.Hits
import com.exacta.reader.ui.Ink
import com.exacta.reader.ui.TabActivity
import java.time.LocalDate

/**
 * 5.0 Hỗn Độn, part three, in three tabs: the nine trọng, the proof of the one at hand (and the button to
 * break it), Khai Thiên (the world and its ages, the end of the road).
 */
class HonDonActivity : TabActivity() {
    override fun title() = "Hỗn Độn"
    override fun right() = if (HonDon.founded()) HonDon.eraName() else "${HonDon.trong}/${HonDon.COUNT} trọng"
    override fun tabs() = listOf("Cửu trọng", "Chứng đạo", "Khai thiên")

    private var armed = false

    override fun onTab(tab: Int) {
        armed = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Store.checkRealm()
        super.onCreate(savedInstanceState)
        if (HonDon.founded() && !HonDon.endSeen) {
            HonDon.endSeen = true
            Store.touch()
            AlertDialog.Builder(this).setTitle("Tiên Thư Các · viên mãn").setMessage(ENDING()).setPositiveButton("Đọc tiếp", null).show()
        }
    }

    override fun content(c: Canvas, k: Ink, area: RectF, tab: Int, page: Int, hits: Hits): Int = when (tab) {
        0 -> nine(c, k, area)
        1 -> proof(c, k, area, hits)
        else -> world(c, k, area, hits)
    }

    private fun para(c: Canvas, k: Ink, s: String, x: Float, y: Float, w: Float, p: Paint, max: Int = 4): Float {
        var yy = y
        for (l in k.wrap(s, w, p, max)) {
            k.text(c, l, x, yy, p)
            yy += k.lineH(p)
        }
        return yy
    }

    private fun meterRow(c: Canvas, k: Ink, label: String, value: String, f: Float, x: Float, y: Float, w: Float): Float {
        val u = k.u
        k.pair(c, label, value, x, y, w)
        val my = y + k.lineH(k.small) + 4 * u
        k.meter(c, x, my, w, f.coerceIn(0f, 1f))
        return my + 24 * u
    }

    private fun date(d: Long) = if (d < 0) "—" else LocalDate.ofEpochDay(d).let { "${it.dayOfMonth}/${it.monthValue}/${it.year}" }

    private fun shown(i: Int, got: Long) = if (i == HonDon.TRIAL_WORDS) "${Realm.van(minOf(got, HonDon.GOAL[i]))} / ${Realm.van(HonDon.GOAL[i])} vạn"
        else "${minOf(got, HonDon.GOAL[i])} / ${HonDon.GOAL[i]}"

    // --- Cửu trọng ----------------------------------------------------------------------------------

    private fun nine(c: Canvas, k: Ink, a: RectF): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val h = HonDon
        var y = k.section(c, a.left, a.top, a.width(), "HỖN ĐỘN CỬU TRỌNG")
        y = para(c, k, "Sau Quy Nhất, cửa Hỗn Độn mở. Mỗi trọng cần đủ chữ đọc từ ngày Quy Nhất và một lần chứng đạo: một lối đọc đã gặp trên " +
            "đường tu, đếm từ ngày phá trọng trước. Phá đủ chín trọng thì Khai Thiên.", a.left, y, a.width(), small, 4) + 14 * u
        y = meterRow(c, k, "Chữ từ ngày Quy Nhất", "${Realm.van(h.words())} / ${Realm.van(HonDon.WORDS.last())} vạn",
            h.words().toFloat() / HonDon.WORDS.last(), a.left, y, a.width())
        for (i in 0 until HonDon.COUNT) {
            val now = i == h.trong
            val p = if (now) sb else small
            val v = when {
                i < h.trong -> "đã phá"
                now -> "đang tu · ${Realm.van(HonDon.WORDS[i])} vạn"
                else -> "${Realm.van(HonDon.WORDS[i])} vạn"
            }
            k.pair(c, "${i + 1} · ${HonDon.TRONG[i]} trọng", v, a.left, y, a.width(), p, p)
            y += sl + 2 * u
            k.text(c, k.fit(HonDon.TRIAL[i], a.width() - 24 * u, small), a.left + 24 * u, y, small)
            y += sl + 8 * u
        }
        return 1
    }

    // --- Chứng đạo ----------------------------------------------------------------------------------

    private fun proof(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val h = HonDon
        if (h.trong >= HonDon.COUNT) {
            var y = k.section(c, a.left, a.top, a.width(), "CỬU TRỌNG VIÊN MÃN")
            y = para(c, k, "Chín trọng Hỗn Độn đã phá: Hồng Mông tới Vô Cực. " +
                if (h.founded()) "Đạo hữu đã Khai Thiên: ${h.world}." else "Sang tab Khai thiên để mở thế giới của riêng mình.", a.left, y, a.width(), small, 4)
            return 1
        }
        val i = h.trong
        var y = k.section(c, a.left, a.top, a.width(), "${HonDon.TRONG[i].uppercase()} TRỌNG · ${i + 1}/${HonDon.COUNT}")
        y = para(c, k, HonDon.ECHO[i], a.left, y, a.width(), sb, 2) + 14 * u
        val w = h.words()
        y = meterRow(c, k, "Chữ từ ngày Quy Nhất", "${Realm.van(minOf(w, HonDon.WORDS[i]))} / ${Realm.van(HonDon.WORDS[i])} vạn",
            w.toFloat() / HonDon.WORDS[i], a.left, y, a.width())
        val got = h.progress()
        y = meterRow(c, k, "Chứng đạo: ${HonDon.TRIAL[i]}", shown(i, got), got.toFloat() / HonDon.GOAL[i], a.left, y, a.width())
        y = para(c, k, "Chứng đạo đếm từ ${date(h.from())}. Đủ cả hai thì phá trọng; phá rồi, trọng sau đếm lại từ hôm đó. " +
            "Không có hạn ngày, không mất gì khi chậm.", a.left, y, a.width(), small, 3) + 14 * u
        if (h.last.isNotEmpty()) para(c, k, "Gần nhất: ${h.last}.", a.left, y, a.width(), small, 1)
        val bh = 60 * u
        val bottom = RectF(a.left, a.bottom - bh, a.right, a.bottom)
        if (h.ready()) {
            k.button(c, bottom, if (armed) "Chạm lần nữa: phá ${HonDon.TRONG[i]} trọng" else "Phá ${HonDon.TRONG[i]} trọng", k.ui10Bold, selected = armed)
            hits.add(bottom) {
                if (!armed) armed = true else { armed = false; h.breakThrough() }
                refresh()
            }
        } else k.button(c, bottom, if (h.wordsMet()) "Còn chứng đạo" else "Còn ${Realm.van(HonDon.WORDS[i] - w)} vạn chữ", sb, enabled = false)
        return 1
    }

    // --- Khai thiên ---------------------------------------------------------------------------------

    private fun world(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val h = HonDon
        var y = a.top
        if (!h.founded()) {
            y = k.section(c, a.left, y, a.width(), "KHAI THIÊN")
            y = para(c, k, "Phá đủ chín trọng, đạo hữu mở một thế giới của riêng mình và đặt tên cho nó. Đạo hiệu «${HonDon.TITLE}». " +
                "Thế giới ấy lớn lên theo từng chữ đọc: mỗi ${Realm.van(HonDon.ERA_WORDS)} vạn chữ là một kỷ nguyên, không bao giờ hết.",
                a.left, y, a.width(), small, 5) + 16 * u
            y = meterRow(c, k, "Trọng đã phá", "${h.trong} / ${HonDon.COUNT}", h.trong.toFloat() / HonDon.COUNT, a.left, y, a.width())
            val bh = 60 * u
            val bottom = RectF(a.left, a.bottom - bh, a.right, a.bottom)
            if (h.canFound()) {
                k.button(c, bottom, "Khai thiên", k.ui10Bold, selected = true)
                hits.add(bottom) { nameDialog() }
            } else k.button(c, bottom, "Khai thiên cần phá đủ chín trọng", sb, enabled = false)
            return 1
        }
        val pad = 20 * u
        val lines = k.wrap(ENDING(), a.width() - 2 * pad, small, 7)
        val r = RectF(a.left, y, a.right, y + 2 * pad + k.lineH(k.big) + 8 * u + lines.size * sl)
        k.card(c, r, selected = true)
        k.centeredFit(c, h.world, r.left + pad, r.width() - 2 * pad, r.top + pad, k.big)
        var ty = r.top + pad + k.lineH(k.big) + 8 * u
        for (l in lines) { k.centered(c, l, r.left, r.width(), ty, small); ty += sl }
        y = r.bottom + 18 * u
        y = k.section(c, a.left, y, a.width(), "KỶ NGUYÊN · ${h.eraName().uppercase()}")
        val inEra = HonDon.ERA_WORDS - h.eraLeft()
        y = meterRow(c, k, "Tới ${h.eraName(h.era() + 1)}", "${Realm.van(inEra)} / ${Realm.van(HonDon.ERA_WORDS)} vạn",
            inEra.toFloat() / HonDon.ERA_WORDS, a.left, y, a.width())
        for ((l, v) in listOf(
            "Ngày Khai Thiên" to date(h.khaiDay),
            "Chữ đọc trong thế giới" to "${Realm.van(h.worldWords())} vạn",
            "Kỷ nguyên đã qua" to "${h.era()}",
            "Ngày Quy Nhất" to date(QuyNhat.quyDay),
        )) {
            k.pair(c, l, v, a.left, y, a.width())
            y += sl + 4 * u
        }
        return 1
    }

    private fun nameDialog() {
        val input = android.widget.EditText(this).apply { hint = "Tiên Thư giới"; setSingleLine() }
        AlertDialog.Builder(this).setTitle("Đặt tên thế giới").setView(input)
            .setPositiveButton("Khai thiên") { _, _ ->
                if (HonDon.found(input.text.toString())) {
                    HonDon.endSeen = true
                    Store.touch()
                    AlertDialog.Builder(this).setTitle("Tiên Thư Các · viên mãn").setMessage(ENDING()).setPositiveButton("Đọc tiếp", null).show()
                } else toast("Tên dài quá (tối đa ${HonDon.NAME_MAX} chữ)")
                refresh()
            }.setNegativeButton("Thôi", null).show()
    }

    private fun toast(s: String) = android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show()

    companion object {
        /** The last words of the road. */
        fun ENDING() = "Từ trang sách đầu tiên ở Luyện Khí, qua Linh giới, Lục Giới Môn, sáu giới quy về một, chín trọng Hỗn Độn, " +
            "đạo hữu mở ${HonDon.world.ifEmpty { "một thế giới" }}. Con đường tu tới đây là tận cùng; từ nay mỗi chữ đọc là một ngày của " +
            "thế giới ấy, kỷ nguyên nối kỷ nguyên, chừng nào sách còn mở."
    }
}
