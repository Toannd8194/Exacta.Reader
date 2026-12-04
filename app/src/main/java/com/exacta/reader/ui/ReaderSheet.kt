package com.exacta.reader.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import com.exacta.reader.data.BookCss
import com.exacta.reader.data.Store
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The reader's bottom sheet, as on Exacta.OS: a progress line with the chapter buttons and a
 * track to drag, one panel, and the tabs under it (Mục lục, Chữ, Trang, Khác). Every reading
 * setting lives here; sizes step with − and +. Nothing scrolls: the contents turn a page at a time.
 */
@SuppressLint("ViewConstructor")
class ReaderSheet(context: Context, private val host: Host) : View(context) {
    interface Host {
        fun progress(): Double
        fun progressLabel(): String
        fun seek(progression: Double)
        fun chapter(delta: Int)
        fun toc(): List<Pair<String, Int>>   // title, depth
        fun tocCurrent(): Int
        fun openToc(index: Int)
        fun applyPrefs(rebuild: Boolean)
        fun go(where: String)                // "home", "library", "tuvi"
        fun fonts(): List<Pair<String, String>>  // font id, name shown
        fun addFont()
        fun refreshScreen()
        fun close()
        fun marks(): List<Pair<String, String>>   // 4.3: the pages marked: chapter, where (%)
        fun openMark(index: Int)
        fun removeMark(index: Int)
    }

    var tab = 1
    private var tocPage = -1
    var showMarks = false           // 4.3: the contents tab shows the pages marked instead
    private var markPage = 0
    private var armedMark = -1
    var rangePick = false          // the contents' page numbers as a grid of chapter ranges
    private var rangePage = 0
    var normalHeight = 0           // the sheet's height for the other tabs; the contents take the screen
    private var fontMenu = false
    internal var fontDrop = false     // 5.2.6: the ▾ beside the quick fonts: a short list dropped under the row
    private var fontPage = 0
    private var morePage = 0
    private var ink: Ink? = null
    private val hits = Hits()
    private var track = RectF()
    private var dragging = false
    private var dragP = 0.0
    private var downX = 0f
    private var downY = 0f

    init {
        setBackgroundColor(Color.WHITE)
        isClickable = true
    }

    /** Called when the sheet opens: the contents page shows the current chapter. */
    fun opened() {
        tocPage = -1
        rangePick = false
        fontMenu = false
        fontDrop = false
        fitHeight()
        invalidate()
    }

    /**
     * Mục lục takes the whole screen; the other tabs the lower part. 5.2.6: the menu opens in two steps: first only
     * the bar of tabs (tab −1), then the tab chosen.
     */
    private fun barHeight(): Int = Math.round(BAR * Ink(context, resources.displayMetrics.widthPixels).u)
    private fun fitHeight() {
        val lp = layoutParams ?: return
        val want = when {
            tab < 0 && normalHeight > 0 -> barHeight()
            tab == 0 || normalHeight <= 0 -> android.view.ViewGroup.LayoutParams.MATCH_PARENT
            else -> normalHeight
        }
        if (normalHeight > 0 && lp.height != want) {
            lp.height = want
            layoutParams = lp
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        ink = Ink(context, w)
    }

    override fun onDraw(c: Canvas) = Ink.drawSmooth(this, c) { paintAll(it) }

    private fun paintAll(c: Canvas) {
        val k = ink ?: return
        val u = k.u
        val w = width.toFloat()
        val h = height.toFloat()
        hits.list.clear()
        c.drawRect(0f, 0f, w, 2 * u, k.fill)
        val m = Ink.MARGIN * u

        var y = 12 * u
        if (tab < 0) {
            // Only the bar: no progress line, no panel.
            track = RectF()
        } else if (tab == 0) {
            // Mục lục over the whole screen: its own heading with Đóng, no progress line.
            track = RectF()
            y += 6 * u
            val close = RectF(w - m - 120 * u, y, w - m, y + 48 * u)
            k.text(c, "Mục lục", m, y + (48 * u - k.lineH(k.big)) / 2, k.big)
            k.button(c, close, "Đóng", k.smallBold)
            hits.add(close) { host.close() }
            y += 48 * u + 14 * u
            c.drawRect(m, y, w - m, y + u, k.gray)
            y += 14 * u
        } else {
        // Progress: the label, then ‹ track ›.
        val p = if (dragging) dragP else host.progress()
        val label = if (dragging) "Tới ${(dragP * 100).toInt()}%" else host.progressLabel()
        k.centered(c, label, m, w - 2 * m, y, k.small)
        y += k.lineH(k.small) + 6 * u
        val bh = 48 * u
        val cbw = 128 * u
        val prev = RectF(m, y, m + cbw, y + bh)
        val next = RectF(w - m - cbw, y, w - m, y + bh)
        k.button(c, prev, "‹ Chương", k.smallBold)
        k.button(c, next, "Chương ›", k.smallBold)
        hits.add(prev) { host.chapter(-1) }
        hits.add(next) { host.chapter(+1) }
        val tx0 = prev.right + 26 * u
        val tx1 = next.left - 26 * u
        val ty = y + bh / 2
        track = RectF(tx0 - 10 * u, y - 6 * u, tx1 + 10 * u, y + bh + 6 * u)
        c.drawRoundRect(tx0, ty - 1.5f * u, tx1, ty + 1.5f * u, u, u, k.gray)
        val kx = tx0 + (tx1 - tx0) * p.toFloat().coerceIn(0f, 1f)
        c.drawRoundRect(tx0, ty - 2 * u, kx, ty + 2 * u, 2 * u, 2 * u, k.fill)
        c.drawCircle(kx, ty, 12 * u, k.fill)
        c.drawCircle(kx, ty, 5 * u, k.white)
        y += bh + 12 * u
        c.drawRect(m, y, w - m, y + u, k.gray)
        y += 12 * u
        }

        // The tabs along the bottom, icons only, then Home.
        val tabH = 64 * u
        val tabTop = h - tabH - 6 * u
        c.drawRect(m, tabTop - 8 * u, w - m, tabTop - 7 * u, k.gray)
        val names = listOf("toc", "font", "page", "more", "home")
        val sw = (w - 2 * m) / names.size
        for ((i, name) in names.withIndex()) {
            val slot = RectF(m + i * sw, tabTop, m + (i + 1) * sw, tabTop + tabH)
            val icon = 34 * u
            if (i == tab) c.drawRoundRect(k.inset(slot, 8 * u), 14 * u, 14 * u, k.stroke(2.2f))
            k.lineIcon(c, name, slot.centerX() - icon / 2, slot.centerY() - icon / 2, icon)
            if (i == 4) {
                hits.add(slot) { host.go("home") }
                continue
            }
            hits.add(slot) {
                if (tab == i) {
                    // The open tab again: back to the bar alone.
                    tab = -1
                    fontMenu = false
                    fontDrop = false
                    rangePick = false
                    fitHeight()
                    invalidate()
                } else {
                    tab = i
                    morePage = 0
                    fontMenu = false
                    fontDrop = false
                    rangePick = false
                    fitHeight()
                    invalidate()
                }
            }
        }

        // The panel.
        if (tab < 0) return
        val panel = RectF(m, y, w - m, tabTop - 18 * u)
        when (tab) {
            0 -> contents(c, k, panel)
            1 -> letters(c, k, panel)
            2 -> page(c, k, panel)
            else -> more(c, k, panel)
        }
    }

    // --- Rows ---------------------------------------------------------------------------------

    private fun labelW(k: Ink) = 132 * k.u

    /** A row of choices; the chosen one black. */
    private fun choices(c: Canvas, k: Ink, r: RectF, label: String, items: List<String>, chosen: Int, onPick: (Int) -> Unit) {
        val u = k.u
        val lw = labelW(k)
        val lp = whole(label, lw - 8 * u, label(k))
        k.text(c, label, r.left, r.centerY() - k.lineH(lp) / 2, lp)
        val gap = 8 * u
        val bw = (r.width() - lw - (items.size - 1) * gap) / items.size
        for ((i, item) in items.withIndex()) {
            val b = RectF(r.left + lw + i * (bw + gap), r.top, r.left + lw + i * (bw + gap) + bw, r.bottom)
            k.button(c, b, item, if (i == chosen) k.smallBold else k.small, selected = i == chosen)
            hits.add(b) {
                onPick(i)
                invalidate()
            }
        }
    }

    /**
     * 5.2.4: one type scale for the whole sheet: every label in the regular face, every value, choice and button in
     * the bold face of the same size; only the − + ‹ › signs a little larger, so they read as signs.
     */
    private fun glyph(k: Ink) = k.paint(Ink.SMALL * 1.4f, bold = true)

    /** 5.2.5: the names of the settings a little larger than their values. */
    private var labelPaint: Pair<Ink, Paint>? = null
    private fun label(k: Ink): Paint = labelPaint?.takeIf { it.first === k }?.second
        ?: k.paint(Ink.SMALL * 1.15f).also { labelPaint = k to it }

    /** 5.2.3: a paint that shows [s] whole in [w]: smaller type rather than a cut word. */
    private fun whole(s: String, w: Float, p: Paint): Paint {
        val m = p.measureText(s)
        return if (m <= w || m <= 0f) p else Paint(p).apply { textSize *= w / m }
    }

    /** 5.2.3: a row split in two, for two settings side by side. */
    private fun halves(k: Ink, r: RectF): Pair<RectF, RectF> {
        val gap = 28 * k.u
        val w = (r.width() - gap) / 2
        return RectF(r.left, r.top, r.left + w, r.bottom) to RectF(r.right - w, r.top, r.right, r.bottom)
    }

    /** Label width of a half row. */
    private fun halfLabelW(k: Ink) = 112 * k.u

    /** A value with − and + on either side (and an optional reset in the middle). */
    private fun stepper(c: Canvas, k: Ink, r: RectF, label: String, value: String, onStep: (Int) -> Unit, onReset: (() -> Unit)? = null,
                        lw: Float = labelW(k), bw: Float = 92 * k.u) {
        val u = k.u
        val lp = whole(label, lw - 6 * u, label(k))
        k.text(c, label, r.left, r.centerY() - k.lineH(lp) / 2, lp)
        val minus = RectF(r.left + lw, r.top, r.left + lw + bw, r.bottom)
        val plus = RectF(r.right - bw, r.top, r.right, r.bottom)
        val mid = RectF(minus.right + 8 * u, r.top, plus.left - 8 * u, r.bottom)
        k.button(c, minus, "−", glyph(k))
        k.button(c, plus, "+", glyph(k))
        val vp = whole(value, mid.width() - 10 * u, k.smallBold)
        k.centered(c, value, mid.left, mid.width(), mid.centerY() - k.lineH(vp) / 2, vp)
        hits.add(minus) { onStep(-1); invalidate() }
        hits.add(plus) { onStep(+1); invalidate() }
        if (onReset != null) hits.add(mid) { onReset(); invalidate() }
    }

    private fun rows(k: Ink, panel: RectF, n: Int): List<RectF> {
        val u = k.u
        val rowH = minOf(50 * u, (panel.height() - (n - 1) * 10 * u) / n)
        val gap = if (n > 1) minOf(26 * u, (panel.height() - n * rowH) / (n - 1)) else 0f
        val top = panel.top + maxOf(0f, (panel.height() - n * rowH - (n - 1) * gap) / 2)
        return (0 until n).map { RectF(panel.left, top + it * (rowH + gap), panel.right, top + it * (rowH + gap) + rowH) }
    }

    private fun pct(v: Double) = "${(v * 100).roundToInt()}%"
    private fun num(v: Double) = String.format(Locale.US, "%.1f", v).replace('.', ',')
    private fun em(v: Double) = num(v) + " em"
    private fun step(v: Double, d: Int, by: Double, lo: Double, hi: Double) = (Math.round((v + d * by) / by) * by).coerceIn(lo, hi)

    // --- Tabs ---------------------------------------------------------------------------------

    private fun letters(c: Canvas, k: Ink, panel: RectF) {
        val u = k.u
        val fonts = host.fonts()
        if (fontMenu) {
            fontList(c, k, panel, fonts)
            return
        }
        val r = rows(k, panel, 3)
        // 5.2.6: Font on a row of its own: the two fonts chosen last, one tap each (the current one black), «Tất cả»
        // for the whole list (adding a font is its last line) and «▾» for a short list dropped under the row.
        // Cỡ chữ and Độ đậm side by side below.
        val lw = labelW(k)
        k.text(c, "Font", r[0].left, r[0].centerY() - k.lineH(label(k)) / 2, label(k))
        val ids = fonts.map { it.first }
        val quick = (BookCss.recentFonts() + Store.fontFamily + ids).filter { it in ids }.distinct().take(BookCss.RECENT)
        val gap = 8 * u
        val dropW = 56 * u
        val allW = 96 * u
        val drop = RectF(r[0].right - dropW, r[0].top, r[0].right, r[0].bottom)
        val all = RectF(drop.left - gap - allW, r[0].top, drop.left - gap, r[0].bottom)
        val cw = (all.left - gap - (r[0].left + lw) - (quick.size - 1) * gap) / quick.size.coerceAtLeast(1)
        for ((i, id) in quick.withIndex()) {
            val x = r[0].left + lw + i * (cw + gap)
            val chip = RectF(x, r[0].top, x + cw, r[0].bottom)
            val on = id == Store.fontFamily
            val name = fonts.first { it.first == id }.second
            k.button(c, chip, name, whole(name, cw - 16 * u, if (on) k.smallBold else k.small), selected = on)
            hits.add(chip) { if (!on) chooseFont(id) }
        }
        k.button(c, all, "Tất cả", whole("Tất cả", allW - 14 * u, k.smallBold))
        hits.add(all) {
            fontMenu = true
            fontDrop = false
            fontPage = 0
            invalidate()
        }
        k.button(c, drop, if (fontDrop) "▴" else "▾", glyph(k), selected = fontDrop)
        hits.add(drop) {
            fontDrop = !fontDrop
            invalidate()
        }
        val (sr, wr) = halves(k, r[1])
        val hl = 100 * u
        val hb = 46 * u
        stepper(c, k, sr, "Cỡ chữ", pct(Store.fontSize), { d ->
            Store.fontSize = step(Store.fontSize, d, 0.05, 0.5, 3.0)
            host.applyPrefs(false)
        }, {
            Store.fontSize = 1.0
            host.applyPrefs(false)
        }, hl, hb)
        val weigh = { n: Int ->
            val to = n.coerceIn(1, BookCss.LEVELS)
            if (to != BookCss.level()) {
                BookCss.setLevel(to)
                host.applyPrefs(BookCss.weightNeedsRebuild())
            }
        }
        stepper(c, k, wr, "Độ đậm", "${BookCss.level()}/${BookCss.LEVELS}", { d -> weigh(BookCss.level() + d) }, { weigh(3) }, hl, hb)
        // 5.1.3: smoothing, Nhẹ or Mạnh; the pages are built again with the new filter.
        choices(c, k, r[2], "Khử răng cưa", Ink.AA_NAMES, Store.khuRang) {
            if (Store.khuRang != it) {
                Store.khuRang = it
                host.applyPrefs(true)
            }
        }
        if (fontDrop) fontDropDown(c, k, panel, r[0], fonts, quick)
    }

    /**
     * 5.2.6: the ▾ list: the other fonts used lately, then the rest, as many as fit under the font row, drawn over
     * the rows below. A tap outside it closes it.
     */
    private fun fontDropDown(c: Canvas, k: Ink, panel: RectF, row: RectF, fonts: List<Pair<String, String>>, shown: List<String>) {
        val u = k.u
        val ids = fonts.map { it.first }
        val rest = (BookCss.recentFonts().filter { it in ids } + ids).distinct().filter { it !in shown }
        val box = RectF(row.left + labelW(k), row.bottom + 6 * u, row.right, panel.bottom)
        hits.add(panel) { fontDrop = false; invalidate() }
        val rowH = 48 * u
        val fit = ((box.height() - 8 * u) / rowH).toInt().coerceAtLeast(1)
        val items = rest.take(fit)
        if (items.isEmpty()) {
            fontDrop = false
            return
        }
        box.bottom = box.top + items.size * rowH + 8 * u
        c.drawRect(box, k.white)
        k.card(c, box)
        var y = box.top + 4 * u
        for (id in items) {
            val r = RectF(box.left + 6 * u, y, box.right - 6 * u, y + rowH)
            val name = fonts.first { it.first == id }.second
            k.text(c, name, r.left + 12 * u, r.centerY() - k.lineH(k.small) / 2, whole(name, r.width() - 24 * u, k.small))
            if (id != items.last()) c.drawRect(r.left, r.bottom - u, r.right, r.bottom, k.gray)
            hits.add(r) { fontDrop = false; chooseFont(id) }
            y += rowH
        }
    }

    /** 5.2.6: a font chosen (from the quick row or the list): noted among the recent ones. */
    private fun chooseFont(id: String) {
        val before = BookCss.shadowPx()
        Store.fontFamily = id
        BookCss.noteFont(id)
        fontMenu = false
        host.applyPrefs(BookCss.shadowPx() != before)
        invalidate()
    }

    /** The fonts dropped down over the panel, a page at a time; the current one shaded. */
    private fun fontList(c: Canvas, k: Ink, panel: RectF, fonts: List<Pair<String, String>>) {
        val u = k.u
        val head = RectF(panel.left, panel.top, panel.right, panel.top + 44 * u)
        k.text(c, "Chọn font", head.left, head.centerY() - k.lineH(k.smallBold) / 2, k.smallBold)
        val close = RectF(head.right - 120 * u, head.top, head.right, head.bottom)
        k.button(c, close, "Đóng", k.smallBold)
        hits.add(close) { fontMenu = false; invalidate() }
        val listTop = head.bottom + 10 * u
        val pagerH = 48 * u
        val rowH = 50 * u
        val per = ((panel.bottom - listTop - pagerH - 8 * u) / rowH).toInt().coerceAtLeast(1)
        // The last line adds a font from the device (5.2.2: it was a button beside the box).
        val all = fonts + ("+add" to "+  Thêm font từ máy (.ttf, .otf)")
        val pages = (all.size + per - 1) / per
        fontPage = fontPage.coerceIn(0, pages - 1)
        var y = listTop
        for ((id, name) in all.drop(fontPage * per).take(per)) {
            val r = RectF(panel.left, y, panel.right, y + rowH - 6 * u)
            if (id == "+add") {
                k.button(c, r, name, k.smallBold)
                hits.add(r) { fontMenu = false; invalidate(); host.addFont() }
                y += rowH
                continue
            }
            val on = id == Store.fontFamily
            if (on) k.card(c, r, selected = true) else c.drawRect(r.left, r.bottom + 2 * u, r.right, r.bottom + 3 * u, k.gray)
            k.text(c, (if (on) "✓  " else "    ") + name, r.left + 14 * u, r.centerY() - k.lineH(k.small) / 2, if (on) k.smallBold else k.small)
            hits.add(r) {
                chooseFont(id)
                invalidate()
            }
            y += rowH
        }
        if (pages > 1) pager(c, k, panel, fontPage, pages) { fontPage = it }
    }

    private fun page(c: Canvas, k: Ink, panel: RectF) {
        // 5.2.3: two settings a row, so the sheet is a row shorter.
        val r = rows(k, panel, 3)
        val hl = 100 * k.u
        val hb = 46 * k.u
        val (a0, b0) = halves(k, r[0])
        val (a1, b1) = halves(k, r[1])
        stepper(c, k, a0, "Giãn dòng", em(Store.lineHeight), { d ->
            Store.lineHeight = step(Store.lineHeight, d, 0.1, 1.0, 2.6)
            host.applyPrefs(false)
        }, {
            Store.lineHeight = 1.7
            host.applyPrefs(false)
        }, hl, hb)
        stepper(c, k, b0, "Lề hai bên", em(Store.margins), { d ->
            Store.margins = step(Store.margins, d, 0.1, 0.0, 3.0)
            host.applyPrefs(false)
        }, {
            Store.margins = 1.0
            host.applyPrefs(false)
        }, hl, hb)
        val ps = Store.paraSpacing
        stepper(c, k, a1, "Giãn đoạn", if (ps == null) "Theo sách" else em(ps), { d ->
            Store.paraSpacing = step(ps ?: 0.5, if (ps == null) 0 else d, 0.1, 0.0, 2.5)
            host.applyPrefs(false)
        }, {
            Store.paraSpacing = null
            host.applyPrefs(false)
        }, hl, hb)
        stepper(c, k, b1, "Thụt đầu", if (Store.indentEm <= 0) "Tắt" else em(Store.indentEm), { d ->
            Store.indentEm = step(Store.indentEm, d, 0.5, 0.0, 4.0)
            Store.indent = Store.indentEm > 0
            host.applyPrefs(false)
        }, {
            Store.indentEm = 0.0
            Store.indent = false
            host.applyPrefs(false)
        }, hl, hb)
        choices(c, k, r[2], "Căn chữ", listOf("Đều hai bên", "Trái"), if (Store.justify) 0 else 1) {
            Store.justify = it == 0
            host.applyPrefs(false)
        }
    }

    private fun more(c: Canvas, k: Ink, panel: RectF) {
        val u = k.u
        // Where to go, as four buttons with icons.
        val actions = listOf<Triple<String, String, () -> Unit>>(
            Triple("library", "Thư viện") { host.go("library") },
            Triple("bequan", if (Store.beQuanTarget > 0) "Đang bế quan" else "Bế quan") { host.go("bequan") },
            Triple("refresh", "Làm sạch") { host.refreshScreen() },
        )
        val gap = 10 * u
        val aw = (panel.width() - (actions.size - 1) * gap) / actions.size
        val ah = 60 * u
        for ((i, a) in actions.withIndex()) {
            val r = RectF(panel.left + i * (aw + gap), panel.top, panel.left + i * (aw + gap) + aw, panel.top + ah)
            k.button(c, r, "", k.small)
            val icon = 28 * u
            val total = icon + 4 * u + k.lineH(k.smallBold)
            val iy = r.top + (ah - total) / 2
            k.lineIcon(c, a.first, r.centerX() - icon / 2, iy, icon)
            k.centered(c, a.second, r.left, r.width(), iy + icon + 4 * u, k.smallBold)
            hits.add(r) { a.third() }
        }

        // The options as a list: the name, the value on the right; a tap moves to the next value.
        val footers = listOf("Đầy đủ", "Chỉ %", "Ẩn")
        val refresh = listOf(0, 4, 8, 12, 20)
        val options = listOf<Triple<String, String, () -> Unit>>(
            Triple("Chạm để lật tới", if (Store.swapTaps) "Bên trái" else "Bên phải") { Store.swapTaps = !Store.swapTaps },
            Triple("Chân trang", footers[Store.footerMode.coerceIn(0, 2)]) { Store.footerMode = (Store.footerMode + 1) % 3 },
            Triple("Tên sách đầu trang", if (Store.showHeader) "Hiện" else "Ẩn") { Store.showHeader = !Store.showHeader },
            Triple("Ngắt từ cuối dòng", if (Store.hyphens) "Bật" else "Tắt") { Store.hyphens = !Store.hyphens },
            Triple("Tự làm sạch", if (Store.refreshEvery > 0) "Mỗi ${Store.refreshEvery} trang" else "Tắt") {
                Store.refreshEvery = refresh[(refresh.indexOf(Store.refreshEvery) + 1) % refresh.size]
            },
            Triple("Làm tươi mực", com.exacta.reader.ui.Epd.NAMES[Store.epd.coerceIn(0, 2)]) { Store.epd = (Store.epd + 1) % 3 },
        )
        val top = panel.top + ah + 14 * u
        val cols = 3
        // Every option on the one page: the cards share the room left.
        val rowsN = (options.size + cols - 1) / cols
        val cardH = ((panel.bottom - top - (rowsN - 1) * gap) / rowsN).coerceIn(52 * u, 76 * u)
        val per = options.size
        val pages = 1
        morePage = morePage.coerceIn(0, pages - 1)
        val cw = (panel.width() - (cols - 1) * gap) / cols
        for ((j, o) in options.drop(morePage * per).take(per).withIndex()) {
            val x = panel.left + (j % cols) * (cw + gap)
            val y = top + (j / cols) * (cardH + gap)
            val r = RectF(x, y, x + cw, y + cardH)
            k.card(c, r)
            val pad = 14 * u
            val block = k.lineH(label(k)) + 4 * u + k.lineH(k.smallBold)
            val ty = r.top + (cardH - block) / 2
            val tw = r.width() - 2 * pad - 20 * u
            val np = whole(o.first, tw, label(k))
            val vp = whole(o.second, tw, k.smallBold)
            k.text(c, o.first, r.left + pad, ty, np)
            k.text(c, o.second, r.left + pad, ty + k.lineH(label(k)) + 4 * u, vp)
            k.right(c, "›", r.right - pad, r.centerY() - k.lineH(glyph(k)) / 2, glyph(k))
            hits.add(r) {
                o.third()
                host.applyPrefs(false)
                invalidate()
            }
        }
    }

    private fun pager(c: Canvas, k: Ink, panel: RectF, page: Int, pages: Int, set: (Int) -> Unit) {
        val u = k.u
        val pagerH = 48 * u
        val py = panel.bottom - pagerH
        val bw = 120 * u
        val prev = RectF(panel.left, py, panel.left + bw, panel.bottom)
        val next = RectF(panel.right - bw, py, panel.right, panel.bottom)
        k.button(c, prev, "‹ Trước", k.smallBold, enabled = page > 0)
        k.button(c, next, "Sau ›", k.smallBold, enabled = page < pages - 1)
        k.centered(c, "Trang ${page + 1}/$pages", prev.right, next.left - prev.right, py + (pagerH - k.lineH(k.small)) / 2, k.small)
        hits.add(prev) { if (page > 0) { set(page - 1); invalidate() } }
        hits.add(next) { if (page < pages - 1) { set(page + 1); invalidate() } }
    }

    private fun contents(c: Canvas, k: Ink, whole: RectF) {
        val u = k.u
        // 4.3: two buttons on top: the contents, or the pages marked.
        val sw = RectF(whole.left, whole.top, whole.right, whole.top + 52 * u)
        val half = (sw.width() - 12 * u) / 2
        val a = RectF(sw.left, sw.top, sw.left + half, sw.bottom)
        val b = RectF(a.right + 12 * u, sw.top, sw.right, sw.bottom)
        val n = host.marks().size
        k.button(c, a, "Mục lục", k.smallBold, selected = !showMarks)
        k.button(c, b, "Dấu trang · $n", k.smallBold, selected = showMarks)
        hits.add(a) { if (showMarks) { showMarks = false; armedMark = -1; invalidate() } }
        hits.add(b) { if (!showMarks) { showMarks = true; rangePick = false; invalidate() } }
        val panel = RectF(whole.left, sw.bottom + 14 * u, whole.right, whole.bottom)
        if (showMarks) {
            marks(c, k, panel)
            return
        }
        val toc = host.toc()
        if (toc.isEmpty()) {
            k.text(c, "Sách này không có mục lục.", panel.left, panel.top, k.ui10)
            return
        }
        val pagerH = 56 * u
        val per = TOC_PER_PAGE
        val pages = (toc.size + per - 1) / per
        val current = host.tocCurrent()
        if (tocPage < 0) tocPage = if (current >= 0) current / per else 0
        tocPage = tocPage.coerceIn(0, pages - 1)
        if (rangePick) {
            ranges(c, k, panel, pages, toc.size, current)
            return
        }
        val rowH = (panel.height() - pagerH - 12 * u) / per
        var y = panel.top
        for (i in tocPage * per until minOf(toc.size, (tocPage + 1) * per)) {
            val (title, depth) = toc[i]
            val r = RectF(panel.left, y, panel.right, y + rowH - 6 * u)
            if (i == current) k.card(c, r, selected = true) else c.drawRect(r.left, r.bottom + 2 * u, r.right, r.bottom + 3 * u, k.gray)
            val p = if (i == current) k.ui10Bold else k.ui10
            val x = r.left + 14 * u + depth * 22 * u
            k.text(c, k.fit(title, r.right - 14 * u - x, p), x, r.top + (r.height() - k.lineH(p)) / 2, p)
            hits.add(r) { host.openToc(i) }
            y += rowH
        }
        // The pager; its middle names the entries shown and opens the ranges.
        val py = panel.bottom - pagerH
        val bw = 130 * u
        val prev = RectF(panel.left, py, panel.left + bw, panel.bottom)
        val next = RectF(panel.right - bw, py, panel.right, panel.bottom)
        val mid = RectF(prev.right + 12 * u, py, next.left - 12 * u, panel.bottom)
        k.button(c, prev, "‹ Trước", k.smallBold, enabled = tocPage > 0)
        k.button(c, next, "Sau ›", k.smallBold, enabled = tocPage < pages - 1)
        val from = tocPage * per + 1
        val to = minOf(toc.size, from + per - 1)
        k.button(c, mid, "Mục $from – $to · trang ${tocPage + 1}/$pages  ▾", k.smallBold)
        hits.add(prev) { if (tocPage > 0) { tocPage--; invalidate() } }
        hits.add(next) { if (tocPage < pages - 1) { tocPage++; invalidate() } }
        hits.add(mid) {
            rangePick = true
            rangePage = -1
            invalidate()
        }
    }

    /** 4.3: the pages marked, ten to a page: tap to go there; the cross takes a mark off (tap twice). */
    private fun marks(c: Canvas, k: Ink, panel: RectF) {
        val u = k.u
        val list = host.marks()
        if (list.isEmpty()) {
            var y = panel.top
            for (l in k.wrap("Chưa có dấu trang. Ấn giữ góc phải phía trên của trang sách để đánh dấu; ấn giữ lần nữa để bỏ.", panel.width(), k.ui10, 4)) {
                k.text(c, l, panel.left, y, k.ui10)
                y += k.lineH(k.ui10)
            }
            return
        }
        val pagerH = 56 * u
        val per = TOC_PER_PAGE
        val pages = (list.size + per - 1) / per
        markPage = markPage.coerceIn(0, pages - 1)
        val rowH = (panel.height() - pagerH - 12 * u) / per
        var y = panel.top
        for (i in markPage * per until minOf(list.size, (markPage + 1) * per)) {
            val (title, where) = list[i]
            val r = RectF(panel.left, y, panel.right, y + rowH - 6 * u)
            c.drawRect(r.left, r.bottom + 2 * u, r.right, r.bottom + 3 * u, k.gray)
            val x = RectF(r.right - r.height(), r.top, r.right, r.bottom)
            val p = k.ui10
            val wp = k.ui10Bold
            val ww = wp.measureText(where)
            k.text(c, k.fit(title, x.left - 24 * u - ww - r.left - 14 * u, p), r.left + 14 * u, r.top + (r.height() - k.lineH(p)) / 2, p)
            k.right(c, where, x.left - 14 * u, r.top + (r.height() - k.lineH(wp)) / 2, wp)
            k.button(c, k.inset(x, 4 * u), if (armedMark == i) "Bỏ?" else "✕", k.smallBold, selected = armedMark == i)
            hits.add(RectF(r.left, r.top, x.left, r.bottom)) { armedMark = -1; host.openMark(i) }
            hits.add(x) {
                if (armedMark != i) armedMark = i else { armedMark = -1; host.removeMark(i) }
                invalidate()
            }
            y += rowH
        }
        if (pages > 1) pager(c, k, panel, markPage, pages) { markPage = it }
    }

    /** The contents' pages as ranges of entries (1 – 10, 11 – 20 …), a grid at a time; the current one shaded. */
    private fun ranges(c: Canvas, k: Ink, panel: RectF, pages: Int, entries: Int, current: Int) {
        val u = k.u
        val head = RectF(panel.left, panel.top, panel.right, panel.top + 44 * u)
        k.text(c, "Chọn khoảng mục lục", head.left, head.centerY() - k.lineH(k.ui10Bold) / 2, k.ui10Bold)
        val back = RectF(head.right - 150 * u, head.top, head.right, head.bottom)
        k.button(c, back, "‹ Mục lục", k.smallBold)
        hits.add(back) { rangePick = false; invalidate() }
        val gap = 10 * u
        val cols = 4
        val cellH = 56 * u
        val pagerH = 48 * u
        val gridTop = head.bottom + 14 * u
        val rowsFit = ((panel.bottom - gridTop - pagerH - 12 * u + gap) / (cellH + gap)).toInt().coerceAtLeast(1)
        val per = rowsFit * cols
        val gridPages = (pages + per - 1) / per
        if (rangePage < 0) rangePage = tocPage / per
        rangePage = rangePage.coerceIn(0, gridPages - 1)
        val cw = (panel.width() - (cols - 1) * gap) / cols
        val here = if (current >= 0) current / TOC_PER_PAGE else -1
        for ((j, pg) in (rangePage * per until minOf(pages, (rangePage + 1) * per)).withIndex()) {
            val x = panel.left + (j % cols) * (cw + gap)
            val y = gridTop + (j / cols) * (cellH + gap)
            val r = RectF(x, y, x + cw, y + cellH)
            val from = pg * TOC_PER_PAGE + 1
            val to = minOf(entries, from + TOC_PER_PAGE - 1)
            k.button(c, r, "$from – $to", k.smallBold, selected = pg == tocPage)
            if (pg == here && pg != tocPage) k.diamond(c, r.right - 12 * u, r.top + 12 * u, 5 * u)
            hits.add(r) {
                tocPage = pg
                rangePick = false
                invalidate()
            }
        }
        if (gridPages > 1) pager(c, k, panel, rangePage, gridPages) { rangePage = it }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val u = ink?.u ?: 1f
        when (e.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.x
                downY = e.y
                if (track.contains(e.x, e.y)) {
                    dragging = true
                    dragP = trackValue(e.x)
                    invalidate()
                }
            }
            MotionEvent.ACTION_MOVE -> if (dragging) {
                dragP = trackValue(e.x)
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                if (dragging) {
                    dragging = false
                    host.seek(trackValue(e.x))
                    invalidate()
                } else if (abs(e.x - downX) > 70 * u && (tab == 0 || tab == 3)) {
                    val d = if (e.x < downX) 1 else -1
                    if (tab == 0 && rangePick) rangePage = (rangePage + d).coerceAtLeast(0)
                    else if (tab == 0) tocPage = (tocPage + d).coerceAtLeast(0)
                    else morePage = (morePage + d).coerceAtLeast(0)
                    invalidate()
                } else if (abs(e.x - downX) < 24 * u && abs(e.y - downY) < 24 * u) {
                    hits.list.lastOrNull { it.first.contains(e.x, e.y) }?.second?.invoke()
                }
            }
            MotionEvent.ACTION_CANCEL -> dragging = false
        }
        return true
    }

    companion object {
        /** 5.2.6: the height of the bar of tabs alone, in Ink units (the tabs, their rule, the margins). */
        const val BAR = 92f
        const val TOC_PER_PAGE = 10
    }

    private fun trackValue(x: Float): Double {
        val u = ink?.u ?: 1f
        val x0 = track.left + 10 * u
        val x1 = track.right - 10 * u
        return ((x - x0) / (x1 - x0)).toDouble().coerceIn(0.0, 1.0)
    }
}
