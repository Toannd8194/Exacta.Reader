package com.exacta.reader

import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.Typeface
import android.text.InputType
import android.widget.EditText
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import com.exacta.reader.data.DongBo
import com.exacta.reader.data.Store
import com.exacta.reader.data.SyncCode
import com.exacta.reader.data.TienLo
import com.exacta.reader.data.TongMon
import com.exacta.reader.data.TuLuyen
import com.exacta.reader.data.HonDon
import com.exacta.reader.game.DaoHieu
import com.exacta.reader.game.Realm
import com.exacta.reader.ui.Hits
import com.exacta.reader.ui.Ink
import com.exacta.reader.ui.TabActivity

/**
 * 6.1 Đồng bộ X4C: the day and week codes of Exacta.OS typed in, and the seal (ấn tín) to type into the X4C
 * (docs/Ma-dong-bo.md).
 */
class DongBoActivity : TabActivity() {
    override fun title() = "Đồng bộ X4C"
    override fun tabs() = listOf("Nhập mã", "Ấn tín")

    override fun content(c: Canvas, k: Ink, area: RectF, tab: Int, page: Int, hits: Hits): Int =
        if (tab == 0) codes(c, k, area, page, hits) else seal(c, k, area)

    private fun codes(c: Canvas, k: Ink, area: RectF, page: Int, hits: Hits): Int {
        val u = k.u
        val pad = 20 * u
        var y = area.top
        if (page == 0) {
            val intro = k.wrap(INTRO, area.width() - 2 * pad, k.small, 6)
            val card = RectF(area.left, y, area.right, y + 2 * pad + intro.size * k.lineH(k.small))
            k.card(c, card)
            var ty = card.top + pad
            for (l in intro) { k.text(c, l, card.left + pad, ty, k.small); ty += k.lineH(k.small) }
            y = card.bottom + 14 * u
            val b = RectF(area.left, y, area.right, y + 76 * u)
            k.button(c, b, "Nhập mã từ X4C", k.ui10Bold)
            hits.add(b) { ask() }
            y = b.bottom + 18 * u
        }
        val rowH = k.lineH(k.small) * 2 + 24 * u
        val gap = 10 * u
        val perFirst = ((area.bottom - y + gap) / (rowH + gap)).toInt().coerceAtLeast(0)
        val perRest = ((area.height() + gap) / (rowH + gap)).toInt().coerceAtLeast(1)
        val log = DongBo.log.ifEmpty { listOf("Chưa nhập mã nào.") }
        val from = if (page == 0) 0 else perFirst + (page - 1) * perRest
        for (s in log.drop(from).take(if (page == 0) perFirst else perRest)) {
            val r = RectF(area.left, y, area.right, y + rowH)
            k.card(c, r)
            var ty = r.top + 12 * u
            for (l in k.wrap(s, r.width() - 2 * pad, k.small, 2)) { k.text(c, l, r.left + pad, ty, k.small); ty += k.lineH(k.small) }
            y += rowH + gap
        }
        return if (log.size <= perFirst) 1 else 1 + (log.size - perFirst + perRest - 1) / perRest
    }

    private fun seal(c: Canvas, k: Ink, area: RectF): Int {
        val u = k.u
        val pad = 22 * u
        val s = DongBo.seal()
        val code = SyncCode.write(s)
        // The code, large, in its groups of five, two groups a line.
        val groups = code.split("-")
        val lines = groups.chunked(2).map { it.joinToString("  ") }
        val p = k.paint(Ink.BIG * 1.05f, bold = true).apply { typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) }
        val lh = k.lineH(p) + 6 * u
        val card = RectF(area.left, area.top, area.right, area.top + 2 * pad + k.lineH(k.smallBold) + 10 * u + lines.size * lh)
        k.card(c, card, selected = false)
        var y = card.top + pad
        k.text(c, "Mã ấn tín hôm nay", card.left + pad, y, k.smallBold)
        y += k.lineH(k.smallBold) + 10 * u
        for (l in lines) { k.centered(c, l, card.left, card.width(), y, p); y += lh }
        y = card.bottom + 18 * u
        val rows = ArrayList<Pair<String, String>>()
        rows.add("Cảnh giới" to Realm.name(s.level) + " · " + Realm.van(Store.tuVi()) + " vạn tu vi")
        if (s.gioi > 0) rows.add("Giới" to TuLuyen.GIOI[s.gioi - 1] + (if (s.bac > 0) " · " + TienLo.VI[s.gioi - 1][(s.bac - 1).coerceIn(0, 8)] + " (bậc ${s.bac})" else ""))
        if (s.trong > 0) rows.add("Hỗn Độn" to HonDon.TRONG[(s.trong - 1).coerceIn(0, 8)] + " (trọng ${s.trong})")
        rows.add("Đạo hiệu" to if (s.title == SyncCode.NO_TITLE) "chưa có" else DaoHieu.NAMES[s.title])
        rows.add("Tông môn" to if (s.sect == SyncCode.NO_SECT) "Tán tu" else TongMon.SECTS[s.sect].name)
        rows.add("Chuỗi ngày" to "${s.streak} ngày")
        for ((t, v) in rows) {
            if (y + k.lineH(k.small) > area.bottom - 3 * k.lineH(k.small)) break
            k.text(c, t, area.left + pad, y, k.smallBold)
            k.text(c, k.fit(v, area.width() - 2 * pad - 190 * u, k.small), area.left + pad + 190 * u, y, k.small)
            y += k.lineH(k.small) + 6 * u
        }
        y += 12 * u
        for (l in k.wrap(SEAL_NOTE, area.width() - 2 * pad, k.small, 3)) { k.text(c, l, area.left + pad, y, k.small); y += k.lineH(k.small) }
        return 1
    }

    private fun ask() {
        val box = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            typeface = Typeface.MONOSPACE
            textSize = 22f
            hint = "XXXXX-XXXXX-…"
            minLines = 2
        }
        val frame = FrameLayout(this).apply {
            val m = (20 * resources.displayMetrics.density).toInt()
            setPadding(m, m / 2, m, 0)
            addView(box)
        }
        AlertDialog.Builder(this)
            .setTitle("Nhập mã ngày hoặc mã tuần")
            .setView(frame)
            .setPositiveButton("Nhận") { _, _ ->
                val r = DongBo.accept(box.text.toString())
                Store.save()
                AlertDialog.Builder(this)
                    .setTitle(if (r.ok) "Đã nhận" else "Chưa nhận được")
                    .setMessage(r.text)
                    .setPositiveButton(if (r.ok) "Thu nhận" else "Xem lại") { _, _ -> if (!r.ok) ask() }
                    .show()
                refresh()
            }
            .setNegativeButton("Thôi", null)
            .show()
    }

    companion object {
        const val INTRO = "Đọc trên X4C, mỗi ngày có đọc X4C sinh một mã ngày (Tu vi › Đồng bộ). Nhập ở đây để cộng phút, " +
            "chữ, tu vi và tiến độ sách. Mã ngày chỉ nhận trong tuần này; sang thứ Hai, X4C gộp tuần qua thành mã tuần " +
            "(giữ ba tuần). Nhập trùng không cộng hai lần."
        const val SEAL_NOTE = "Nhập mã này vào X4C (Đồng bộ › Nhập ấn tín) để X4C hiện đúng cảnh giới, đạo hiệu và giới của đạo hữu."
    }
}
