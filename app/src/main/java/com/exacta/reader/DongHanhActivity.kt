package com.exacta.reader

import android.graphics.Canvas
import android.graphics.RectF
import androidx.appcompat.app.AlertDialog
import com.exacta.reader.data.LinhThu
import com.exacta.reader.data.Store
import com.exacta.reader.game.NhanVat
import com.exacta.reader.game.Treasure
import com.exacta.reader.ui.Hits
import com.exacta.reader.ui.Ink
import com.exacta.reader.ui.TabActivity

/**
 * 8.8 Đồng hành: the cultivator's look and the beasts beside them, in four tabs: Hình tướng (24
 * faces, one's own chosen among those the realm has opened), Linh thú (the companion), Sổ linh thú
 * (the 72, met or not), Dấu vết (tracks being followed). Everything framed by its grade.
 */
class DongHanhActivity : TabActivity() {
    override fun title() = "Đồng hành"
    override fun right() = "${LinhThu.ownedCount()}/${LinhThu.COUNT} linh thú"
    override fun tabs() = listOf("Hình tướng", "Linh thú", "Sổ linh thú", "Dấu vết")

    override fun content(c: Canvas, k: Ink, area: RectF, tab: Int, page: Int, hits: Hits): Int = when (tab) {
        0 -> looks(c, k, area, page, hits)
        1 -> companion(c, k, area, hits)
        2 -> book(c, k, area, page, hits)
        else -> tracks(c, k, area)
    }

    private fun para(c: Canvas, k: Ink, s: String, x: Float, y: Float, w: Float, p: android.graphics.Paint, max: Int = 4): Float {
        var yy = y
        for (l in k.wrap(s, w, p, max)) {
            k.text(c, l, x, yy, p)
            yy += k.lineH(p)
        }
        return yy
    }

    /** A grid of framed sprites with a name and a line under each; returns the pages. */
    private fun grid(c: Canvas, k: Ink, a: RectF, top: Float, items: List<Int>, page: Int, per: Int, cols: Int, hits: Hits,
                     draw: (Int, RectF) -> Unit, tap: (Int) -> Unit): Int {
        val u = k.u
        val gap = 12 * u
        val rows = per / cols
        val cw = (a.width() - (cols - 1) * gap) / cols
        val ch = (a.bottom - top - (rows - 1) * gap) / rows
        for ((j, i) in items.drop(page * per).take(per).withIndex()) {
            val x = a.left + (j % cols) * (cw + gap)
            val y = top + (j / cols) * (ch + gap)
            val r = RectF(x, y, x + cw, y + ch)
            draw(i, r)
            hits.add(r) { tap(i) }
        }
        return maxOf(1, (items.size + per - 1) / per)
    }

    // --- Hình tướng ---------------------------------------------------------------------------------

    private fun looks(c: Canvas, k: Ink, a: RectF, page: Int, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        var y = k.section(c, a.left, a.top, a.width(), "HÌNH TƯỚNG · ${NhanVat.NAMES[Store.avatar]}")
        y = para(c, k, "Chọn hình tướng của đạo hữu. Phẩm cao mở khi cảnh giới tới: Huyền từ Trúc Cơ, Địa từ Kim Đan, Thiên từ Hóa Thần, Âm Dương từ Hợp Thể, Hỗn Độn khi thành tiên.",
            a.left, y, a.width(), small, 3) + 10 * u
        return grid(c, k, a, y, (0 until NhanVat.COUNT).toList(), page, 12, 4, hits, { i, r ->
            val open = NhanVat.unlocked(i, Store.realmCap)
            if (i == Store.avatar) k.card(c, r, selected = true)
            val s = minOf(r.width() - 8 * u, r.height() - 2 * sl - 8 * u)
            k.framed(c, "char_%02d".format(i), NhanVat.grade(i), r.centerX() - s / 2, r.top + 4 * u, s, if (open) 255 else 70)
            val ty = r.top + 4 * u + s + 2 * u
            k.centeredFit(c, NhanVat.NAMES[i], r.left, r.width(), ty, if (i == Store.avatar) sb else small)
            k.centeredFit(c, if (open) Treasure.TIER_NAMES[NhanVat.grade(i)] else "mở ở ${NhanVat.REALM_NAME[NhanVat.grade(i)]}", r.left, r.width(), ty + sl, small)
        }) { i ->
            if (NhanVat.unlocked(i, Store.realmCap)) {
                Store.avatar = i
                Store.touch()
                refresh()
            } else toast("${NhanVat.NAMES[i]} mở ở cảnh giới ${NhanVat.REALM_NAME[NhanVat.grade(i)]}")
        }
    }

    // --- Linh thú ------------------------------------------------------------------------------------

    private fun companion(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val i = LinhThu.companion
        var y = k.section(c, a.left, a.top, a.width(), "LINH THÚ ĐỒNG HÀNH")
        if (i < 0) {
            y = para(c, k, "Chưa có linh thú nào theo bên. Cứ đọc: mỗi 2 vạn chữ có thể gặp dấu vết một linh thú; đọc đủ ngày theo dấu vết là thuần phục được.",
                a.left, y, a.width(), small, 4) + 16 * u
            k.framed(c, "beast_00", 0, a.centerX() - 110 * u, y, 220 * u, 50)
            return 1
        }
        val g = LinhThu.grade(i)
        val s = minOf(a.width() * 0.62f, 360 * u)
        k.framed(c, "beast_%02d".format(i), g, a.centerX() - s / 2, y, s)
        y += s + 10 * u
        k.centeredFit(c, LinhThu.name(i), a.left, a.width(), y, k.big)
        y += k.lineH(k.big)
        k.centeredFit(c, "${LinhThu.gradeName(i)} · họ ${LinhThu.FAMILY[LinhThu.family(i)]} · cấp ${LinhThu.level[i]}/${LinhThu.MAX_LEVEL}", a.left, a.width(), y, sb)
        y += sl + 14 * u
        val need = LinhThu.levelWords(g)
        k.pair(c, "Cấp kế tiếp", if (LinhThu.level[i] >= LinhThu.MAX_LEVEL) "viên mãn" else "${LinhThu.exp / 1000}/${need / 1000} nghìn chữ", a.left, y, a.width())
        y += sl + 4 * u
        k.meter(c, a.left, y, a.width(), if (LinhThu.level[i] >= LinhThu.MAX_LEVEL) 1f else LinhThu.exp.toFloat() / need)
        y += 26 * u
        k.pair(c, "Giúp đạo hữu", LinhThu.perkText(i), a.left, y, a.width(), small, sb)
        y += sl + 14 * u
        para(c, k, "Linh thú lớn lên theo chữ đọc khi đi bên cạnh. Đổi linh thú đồng hành ở tab Sổ linh thú.", a.left, y, a.width(), small, 2)
        return 1
    }

    // --- Sổ linh thú ---------------------------------------------------------------------------------

    private fun book(c: Canvas, k: Ink, a: RectF, page: Int, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val fam = page.coerceIn(0, LinhThu.FAMILIES / 2 - 1)
        val y = k.section(c, a.left, a.top, a.width(),
            "SỔ LINH THÚ · ĐÃ GẶP ${LinhThu.seenCount()} · THUẦN ${LinhThu.ownedCount()}/${LinhThu.COUNT}")
        val list = (fam * 2 * 6 until fam * 2 * 6 + 12).toList()
        grid(c, k, a, y, list, 0, 12, 3, hits, { i, r ->
            val have = LinhThu.owned(i)
            val met = LinhThu.seen[i]
            if (i == LinhThu.companion) k.card(c, r, selected = true)
            val s = minOf(r.width() - 8 * u, r.height() - 2 * sl - 6 * u)
            if (have || met) k.framed(c, "beast_%02d".format(i), LinhThu.grade(i), r.centerX() - s / 2, r.top + 3 * u, s, if (have) 255 else 110)
            else {
                // Not met: only its frame, faint, and a question.
                k.art(c, "frame_" + LinhThu.grade(i), r.centerX() - s / 2, r.top + 3 * u, s, 60)
                k.centered(c, "?", r.left, r.width(), r.top + 3 * u + s / 2 - k.lineH(k.big) / 2, k.big)
            }
            val ty = r.top + 3 * u + s + 2 * u
            k.centeredFit(c, if (met || have) LinhThu.name(i) else "?", r.left, r.width(), ty, if (have) sb else small)
            k.centeredFit(c, if (have) "cấp ${LinhThu.level[i]}" else Treasure.TIER_NAMES[LinhThu.grade(i)], r.left, r.width(), ty + sl, small)
        }) { i ->
            if (LinhThu.owned(i)) {
                AlertDialog.Builder(this)
                    .setTitle(LinhThu.name(i))
                    .setMessage("${LinhThu.gradeName(i)} · cấp ${LinhThu.level[i]}\n${LinhThu.perkText(i)}")
                    .setPositiveButton(if (i == LinhThu.companion) "Đang đồng hành" else "Cho đồng hành") { _, _ -> LinhThu.follow(i); refresh() }
                    .setNegativeButton("Đóng", null)
                    .show()
            } else toast(if (LinhThu.seen[i]) "${LinhThu.name(i)}: đã gặp, chưa thuần phục" else "Chưa gặp linh thú này")
        }
        return LinhThu.FAMILIES / 2
    }

    // --- Dấu vết -------------------------------------------------------------------------------------

    private fun tracks(c: Canvas, k: Ink, a: RectF): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        var y = k.section(c, a.left, a.top, a.width(), "DẤU VẾT")
        val i = LinhThu.pending
        if (i >= 0) {
            val g = LinhThu.grade(i)
            val s = minOf(a.width() * 0.5f, 280 * u)
            k.framed(c, "beast_%02d".format(i), g, a.centerX() - s / 2, y, s, 150)
            y += s + 10 * u
            k.centeredFit(c, "${LinhThu.name(i)} · ${LinhThu.gradeName(i)}", a.left, a.width(), y, k.ui12Bold)
            y += k.lineH(k.ui12Bold) + 10 * u
            val need = LinhThu.TAME_DAYS[g]
            val got = LinhThu.tameDays()
            k.pair(c, "Ngày đọc từ ${LinhThu.TAME_MIN[g]} phút", "${minOf(got, need)}/$need", a.left, y, a.width())
            y += sl + 4 * u
            k.meter(c, a.left, y, a.width(), got.toFloat() / need)
            y += 26 * u
            k.pair(c, "Dấu vết còn", "${LinhThu.tameLeft()} ngày", a.left, y, a.width())
            y += sl + 16 * u
        } else {
            y = para(c, k, "Chưa có dấu vết nào. Mỗi 2 vạn chữ đọc có thể gặp một linh thú; phẩm càng cao càng hiếm, phẩm Địa trở lên chỉ hiện khi cảnh giới đủ cao.",
                a.left, y, a.width(), small, 4) + 16 * u
        }
        y = k.section(c, a.left, y, a.width(), "CÁCH THUẦN PHỤC")
        for (g in 0 until LinhThu.GRADES) {
            k.pair(c, Treasure.TIER_NAMES[g], "${LinhThu.TAME_DAYS[g]} ngày × ${LinhThu.TAME_MIN[g]} phút trong ${LinhThu.WINDOW[g]} ngày", a.left, y, a.width())
            y += sl + 4 * u
        }
        y += 10 * u
        k.pair(c, "Đã thuần phục · đã bỏ đi", "${LinhThu.tamed} · ${LinhThu.fled}", a.left, y, a.width(), small, sb)
        if (LinhThu.last.isNotEmpty()) para(c, k, LinhThu.last, a.left, y + sl + 10 * u, a.width(), sb, 2)
        return 1
    }

    private fun toast(s: String) = android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show()
}
