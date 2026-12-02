package com.exacta.reader

import android.graphics.Canvas
import android.graphics.RectF
import com.exacta.reader.data.DaoLo
import com.exacta.reader.data.Store
import com.exacta.reader.game.NhanVat
import com.exacta.reader.game.Realm
import com.exacta.reader.ui.Hits
import com.exacta.reader.ui.Ink
import com.exacta.reader.ui.TabActivity

/**
 * 8.8.1 Hình tướng: the cultivator's figure, one of four wuxia heroes, in three tabs: Hiệp khách (choose
 * the hero), Y phục (the five stages of clothes by realm, in the season of today and the other), Đạo cụ
 * (what each road of cultivation carries, in three levels by realm).
 */
class DongHanhActivity : TabActivity() {
    override fun title() = "Hình tướng"
    override fun right() = NhanVat.SEASONS[NhanVat.season()]
    override fun tabs() = listOf("Hiệp khách", "Y phục", "Đạo cụ")

    override fun content(c: Canvas, k: Ink, area: RectF, tab: Int, page: Int, hits: Hits): Int = when (tab) {
        0 -> heroes(c, k, area, hits)
        1 -> clothes(c, k, area)
        else -> pieces(c, k, area)
    }

    private fun me() = NhanVat.model(Store.avatar)

    private fun para(c: Canvas, k: Ink, s: String, x: Float, y: Float, w: Float, p: android.graphics.Paint, max: Int = 3): Float {
        var yy = y
        for (l in k.wrap(s, w, p, max)) {
            k.text(c, l, x, yy, p)
            yy += k.lineH(p)
        }
        return yy
    }

    /** Cells of `cols` × `rows` under `top`, each a figure with two lines under it. */
    private fun cells(c: Canvas, k: Ink, a: RectF, top: Float, n: Int, cols: Int, rows: Int, hits: Hits?,
                      draw: (Int, RectF, Float) -> Unit, tap: ((Int) -> Unit)? = null) {
        val u = k.u
        val gap = 12 * u
        val cw = (a.width() - (cols - 1) * gap) / cols
        val sl = k.lineH(k.small)
        // As tall as the figure the width allows, with its two lines: no empty card below.
        val ch = minOf((a.bottom - top - (rows - 1) * gap) / rows, (cw - 8 * u) / Ink.FIGURE_W + 2 * sl + 10 * u)
        for (i in 0 until n) {
            val x = a.left + (i % cols) * (cw + gap)
            val y = top + (i / cols) * (ch + gap)
            val r = RectF(x, y, x + cw, y + ch)
            val fh = minOf(r.height() - 2 * sl - 10 * u, (r.width() - 8 * u) / Ink.FIGURE_W)
            draw(i, r, fh)
            if (hits != null && tap != null) hits.add(r) { tap(i) }
        }
    }

    private fun figureIn(c: Canvas, k: Ink, r: RectF, fh: Float, look: NhanVat.Look, alpha: Int = 255): Float {
        val fw = fh * Ink.FIGURE_W
        k.figure(c, look, r.centerX() - fw / 2, r.top + 4 * k.u, fh, alpha)
        return r.top + 4 * k.u + fh + 2 * k.u
    }

    // --- Hiệp khách -------------------------------------------------------------------------------

    private fun heroes(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        var y = k.section(c, a.left, a.top, a.width(), "HIỆP KHÁCH · ${NhanVat.NAMES[me()]}")
        y = para(c, k, "Chọn hình tướng của đạo hữu. Y phục đổi theo cảnh giới và theo mùa (Xuân Hạ từ Lập xuân, Thu Đông từ Lập thu); " +
            "bước vào một đạo lộ thì trên tay có đạo cụ của đạo ấy.", a.left, y, a.width(), small) + 10 * u
        cells(c, k, a, y, NhanVat.COUNT, 2, 2, hits, { i, r, fh ->
            if (i == me()) k.card(c, r, selected = true)
            val ty = figureIn(c, k, r, fh, NhanVat.now(i, Store.realmCap))
            k.centeredFit(c, NhanVat.NAMES[i], r.left, r.width(), ty, if (i == me()) sb else small)
            k.centeredFit(c, if (i == me()) "đang dùng" else NhanVat.SAYS[i], r.left + 6 * u, r.width() - 12 * u, ty + sl, small)
        }) { i ->
            Store.avatar = i
            Store.touch()
            refresh()
        }
        return 1
    }

    // --- Y phục -----------------------------------------------------------------------------------

    private fun clothes(c: Canvas, k: Ink, a: RectF): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val now = NhanVat.stage(Store.realmCap)
        val season = NhanVat.season()
        var y = k.section(c, a.left, a.top, a.width(), "Y PHỤC · ${NhanVat.STAGES[now].uppercase()}")
        y = para(c, k, "Năm bậc y phục mở theo cảnh giới. Hàng trên là mùa này (${NhanVat.SEASONS[season]}), hàng dưới là mùa kia.",
            a.left, y, a.width(), small) + 10 * u
        val way = DaoLo.way
        cells(c, k, a, y, 10, 5, 2, null, { i, r, fh ->
            val st = i % 5
            val se = if (i < 5) season else 1 - season
            val open = st <= now
            if (st == now && i < 5) k.card(c, r, selected = true)
            val look = NhanVat.Look(me(), se, st, way, NhanVat.level(NhanVat.STAGE_FROM[st]))
            val ty = figureIn(c, k, r, fh, look, if (open) 255 else 80)
            k.centeredFit(c, NhanVat.STAGE_SHORT[st], r.left, r.width(), ty, if (st == now) sb else small)
            k.centeredFit(c, if (open) NhanVat.SEASONS[se] else "từ ${Realm.baseName(NhanVat.STAGE_FROM[st])}", r.left, r.width(), ty + sl, small)
        })
        return 1
    }

    // --- Đạo cụ -----------------------------------------------------------------------------------

    private fun pieces(c: Canvas, k: Ink, a: RectF): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val lv = NhanVat.level(Store.realmCap)
        val way = DaoLo.way
        var y = k.section(c, a.left, a.top, a.width(), if (way >= 0) "ĐẠO CỤ · ${DaoLo.WAYS[way].name.uppercase()}" else "ĐẠO CỤ")
        y = para(c, k, if (way >= 0) "Đạo cụ của ${DaoLo.WAYS[way].name} lớn theo cảnh giới: Nhập môn, Tiểu thành từ ${Realm.baseName(NhanVat.LEVEL_FROM[1])}, " +
            "Đại thành từ ${Realm.baseName(NhanVat.LEVEL_FROM[2])}."
            else "Chưa bước vào đạo lộ nào. Chọn đạo ở Đạo lộ thì trên tay có đạo cụ của đạo ấy.", a.left, y, a.width(), small) + 10 * u
        val stage = NhanVat.stage(Store.realmCap)
        val season = NhanVat.season()
        // Five roads × three levels; the road walked first, the others faint.
        val order = (if (way >= 0) listOf(way) else emptyList()) + (0..4).filter { it != way }
        cells(c, k, a, y, 15, 5, 3, null, { i, r, fh ->
            val w = order[i % 5]
            val l = i / 5
            val mine = w == way
            val open = mine && l <= lv
            if (mine && l == lv) k.card(c, r, selected = true)
            val ty = figureIn(c, k, r, fh, NhanVat.Look(me(), season, stage, w, l), if (open || way < 0) 255 else 90)
            k.centeredFit(c, NhanVat.PIECES[w][l], r.left, r.width(), ty, if (mine && l == lv) sb else small)
            k.centeredFit(c, "${DaoLo.WAYS[w].name} · bậc ${l + 1}", r.left, r.width(), ty + sl, small)
        })
        return 1
    }
}
