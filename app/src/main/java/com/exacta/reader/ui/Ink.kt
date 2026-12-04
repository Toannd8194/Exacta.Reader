package com.exacta.reader.ui

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.BatteryManager
import androidx.core.content.res.ResourcesCompat
import com.exacta.reader.R
import kotlin.math.roundToInt
import java.time.LocalTime

/**
 * The Exacta.OS look on a canvas: Bitter type, black ink on white, rounded cards, a light-gray
 * selection, the nine-cell bar. Sizes are the firmware's pixels (the X4's ~215 ppi) turned into the
 * same physical size on this screen by `u`, times the reader's "Cỡ giao diện"; `W` is the width in
 * those units, so a 300-ppi screen holds more than the firmware's 480.
 */
class Ink(private val context: Context, width: Int) {
    val u = unit(context, width)
    val W = width / u
    private val ui = ResourcesCompat.getFont(context, R.font.bitter_ui) ?: Typeface.SERIF
    private val uiBold = ResourcesCompat.getFont(context, R.font.bitter_ui_bold) ?: Typeface.DEFAULT_BOLD
    private val title = ResourcesCompat.getFont(context, R.font.bitter_title) ?: Typeface.DEFAULT_BOLD

    // 5.1: subpixel positions and full hinting keep the stems of the letters on whole pixels: crisper on e-ink.
    fun paint(size: Float, bold: Boolean = false, big: Boolean = false, color: Int = Color.BLACK) = Paint(textFlags()).apply {
        hinting = Paint.HINTING_ON
        typeface = if (big) title else if (bold) uiBold else ui
        textSize = size * u
        this.color = color
    }

    // Made once: callers only read them (a caller that needs another colour copies with Paint(p)).
    val small = paint(SMALL)
    val smallBold = paint(SMALL, bold = true)
    val ui10 = paint(UI10)
    val ui10Bold = paint(UI10, bold = true)
    val ui12Bold = paint(UI12, bold = true)
    val big = paint(BIG, big = true)

    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.FILL }
    val gray = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = LIGHT; style = Paint.Style.FILL }
    val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
    private val strokes = HashMap<Float, Paint>()
    fun stroke(w: Float): Paint = strokes.getOrPut(w) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = w * u }
    }
    val faint by lazy { Paint(stroke(1.2f)).apply { color = LIGHT } }
    private val pixels = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val tints = HashMap<Int, Paint>()

    fun lineH(p: Paint) = p.fontSpacing

    /** Text with its top at y (the firmware draws from the top of the line). */
    fun text(c: Canvas, s: String, x: Float, y: Float, p: Paint) = c.drawText(s, x, y - p.ascent(), p)

    fun centered(c: Canvas, s: String, x: Float, w: Float, y: Float, p: Paint) {
        val q = shrink(s, w, p)
        val t = fit(s, w, q)
        text(c, t, x + (w - q.measureText(t)) / 2, y, q)
    }

    /** The paint, a little smaller (down to 80%) when `s` is too wide for `w`. */
    fun shrink(s: String, w: Float, p: Paint, least: Float = 0.8f): Paint {
        val m = p.measureText(s)
        if (m <= w || m <= 0f) return p
        return Paint(p).apply { textSize = p.textSize * (w / m).coerceAtLeast(least) }
    }

    /** One line from (x, y) within `w`: smaller type first, cut only when that is not enough. */
    fun line(c: Canvas, s: String, x: Float, y: Float, w: Float, p: Paint) {
        val q = shrink(s, w, p)
        text(c, fit(s, w, q), x, y, q)
    }

    fun right(c: Canvas, s: String, xr: Float, y: Float, p: Paint) = text(c, s, xr - p.measureText(s), y, p)

    fun fit(s: String, w: Float, p: Paint): String {
        if (p.measureText(s) <= w) return s
        if (recordCuts) cuts.add(s)
        var n = s.length
        while (n > 0 && p.measureText(s.substring(0, n) + "…") > w) n--
        return s.substring(0, n).trimEnd() + "…"
    }

    /** Word wrap to at most `maxLines`; the last line ends in "…" when text is left over. */
    fun wrap(s: String, w: Float, p: Paint, maxLines: Int): List<String> {
        val words = s.split(' ').filter { it.isNotEmpty() }
        val lines = mutableListOf<String>()
        var cur = ""
        var i = 0
        while (i < words.size) {
            val next = if (cur.isEmpty()) words[i] else "$cur ${words[i]}"
            if (p.measureText(next) <= w || cur.isEmpty()) {
                cur = next
                i++
            } else {
                lines.add(cur)
                cur = ""
                if (lines.size == maxLines) break
            }
        }
        if (cur.isNotEmpty() && lines.size < maxLines) lines.add(cur)
        if (i < words.size && lines.isNotEmpty()) lines[lines.size - 1] = fit(lines.last() + " " + words.drop(i).joinToString(" "), w, p)
        return lines.map { fit(it, w, p) }
    }

    /** One line, or two of even length (breaking at " · " or ", " when both halves fit). */
    fun evenLines(s: String, w: Float, p: Paint): List<String> {
        if (p.measureText(s) <= w) return listOf(s)
        for (mark in listOf(" · ", ", ")) {
            val at = s.indexOf(mark)
            if (at < 0) continue
            val a = s.substring(0, if (mark == ", ") at + 1 else at).trim()
            val b = s.substring(at + mark.length).trim()
            if (p.measureText(a) <= w && p.measureText(b) <= w) return listOf(a, b)
        }
        return wrap(s, w, p, 2)
    }

    fun card(c: Canvas, r: RectF, selected: Boolean = false) {
        val rad = RADIUS * u
        if (selected) c.drawRoundRect(r, rad, rad, gray)
        c.drawRoundRect(inset(r, u), rad, rad, stroke(if (selected) 3f else 2f))
        adorn(c, r)
    }

    /** The realm reached (0 Luyện Khí … 9 Tiên nhân): the cards grow finer with it. */
    val grade get() = com.exacta.reader.game.Realm.realmOf(com.exacta.reader.data.Store.level())

    /**
     * What the cards wear at each realm, only on cards with room for it: nothing in Luyện Khí; dots
     * at the corners from Trúc Cơ; a thin inner line from Nguyên Anh; diamonds from Luyện Hư.
     */
    private fun adorn(c: Canvas, r: RectF) {
        val g = grade
        if (g < 1 || r.width() < 150 * u || r.height() < 70 * u) return
        val i = 9 * u
        val corners = listOf(r.left + i to r.top + i, r.right - i to r.top + i, r.left + i to r.bottom - i, r.right - i to r.bottom - i)
        if (g >= 3) c.drawRoundRect(inset(r, 5 * u), (RADIUS - 3) * u, (RADIUS - 3) * u, hair)
        for ((x, y) in corners) {
            if (g >= 5) diamond(c, x, y, 3.6f * u) else c.drawCircle(x, y, (if (g >= 2) 2.2f else 1.6f) * u, fill)
        }
    }

    private val hair by lazy { Paint(stroke(0.8f)).apply { color = DARK } }

    /** A path around r (inset d), clockwise from the middle of the top edge. */
    private fun ring(r: RectF, d: Float, rad: Float): Path {
        val a = inset(r, d)
        val q = rad.coerceIn(0f, minOf(a.width(), a.height()) / 2)
        return Path().apply {
            moveTo(a.centerX(), a.top)
            lineTo(a.right - q, a.top)
            arcTo(RectF(a.right - 2 * q, a.top, a.right, a.top + 2 * q), -90f, 90f)
            lineTo(a.right, a.bottom - q)
            arcTo(RectF(a.right - 2 * q, a.bottom - 2 * q, a.right, a.bottom), 0f, 90f)
            lineTo(a.left + q, a.bottom)
            arcTo(RectF(a.left, a.bottom - 2 * q, a.left + 2 * q, a.bottom), 90f, 90f)
            lineTo(a.left, a.top + q)
            arcTo(RectF(a.left, a.top, a.left + 2 * q, a.top + 2 * q), 180f, 90f)
            close()
        }
    }

    /**
     * The frame of the book and of the realm on Home: an outer line, a band that inks itself
     * clockwise from the top as the progress (0..1) grows, a mark every tenth along it, an inner
     * line, corner ornaments that grow with the grade (the realm), and a plaque on the top edge.
     */
    fun frame(c: Canvas, r: RectF, grade: Int, progress: Float, label: String? = null) {
        val rad = RADIUS * u
        c.drawRoundRect(r, rad, rad, white)
        c.drawRoundRect(inset(r, u), rad, rad, stroke(2f))
        val band = 7 * u
        val mid = ring(r, u + band / 2 + u, rad - band / 2)
        val pm = android.graphics.PathMeasure(mid, true)
        val len = pm.length
        // The band: gray all round, black as far as the progress.
        c.drawPath(mid, Paint(stroke(band / u)).apply { color = LIGHT; strokeCap = Paint.Cap.BUTT })
        if (progress > 0f) {
            val done = Path()
            pm.getSegment(0f, len * progress.coerceIn(0f, 1f), done, true)
            c.drawPath(done, Paint(stroke(band / u)).apply { strokeCap = Paint.Cap.BUTT })
        }
        // A mark every tenth.
        val pos = FloatArray(2)
        for (t in 1 until 10) {
            pm.getPosTan(len * t / 10f, pos, null)
            c.drawCircle(pos[0], pos[1], 1.6f * u, if (t / 10f <= progress) white else fill)
        }
        val inner = inset(r, 2 * u + band + 2 * u)
        c.drawRoundRect(inner, rad - band, rad - band, stroke(1.2f))
        if (grade >= 4) c.drawRoundRect(inset(inner, 4 * u), rad - band - 4 * u, rad - band - 4 * u, hair)

        // Corners: a dot, a ring, a ring with a heart, a diamond, cloud scrolls, a knot, a star with rays.
        val i = band + 10 * u
        val corners = listOf(Triple(r.left + i, r.top + i, 0), Triple(r.right - i, r.top + i, 1), Triple(r.right - i, r.bottom - i, 2), Triple(r.left + i, r.bottom - i, 3))
        for ((x, y, k) in corners) {
            val sx = if (k == 0 || k == 3) 1f else -1f
            val sy = if (k == 0 || k == 1) 1f else -1f
            when {
                grade <= 0 -> c.drawCircle(x, y, 2.4f * u, fill)
                grade == 1 -> { c.drawCircle(x, y, 4.5f * u, fill); c.drawCircle(x, y, 2f * u, white) }
                grade == 2 -> { c.drawCircle(x, y, 5.5f * u, fill); c.drawCircle(x, y, 3.8f * u, white); c.drawCircle(x, y, 2f * u, fill) }
                grade == 3 -> diamond(c, x, y, 6.5f * u)
                grade == 4 -> {
                    diamond(c, x, y, 6 * u)
                    // Two cloud scrolls along the edges from the corner.
                    c.drawCircle(x + sx * 12 * u, y, 3.5f * u, stroke(1.3f))
                    c.drawCircle(x, y + sy * 12 * u, 3.5f * u, stroke(1.3f))
                }
                grade <= 6 -> {
                    // A knot: a square on its corner holding a square.
                    diamond(c, x, y, 8 * u)
                    diamond(c, x, y, 5 * u, white)
                    diamond(c, x, y, 2.6f * u)
                }
                else -> {
                    starAt(c, x, y, 9 * u)
                    for (j in 0..2) {
                        val a = Math.toRadians(10.0 + j * 35.0)
                        c.drawLine(x + sx * (12 * u * Math.cos(a)).toFloat(), y + sy * (12 * u * Math.sin(a)).toFloat(),
                            x + sx * (18 * u * Math.cos(a)).toFloat(), y + sy * (18 * u * Math.sin(a)).toFloat(), stroke(1.4f))
                    }
                }
            }
        }
        // Marks at the middle of the edges, from Kim Đan.
        if (grade >= 2) {
            val my = r.bottom - band / 2 - 2 * u
            diamond(c, r.centerX(), my, 5 * u, white)
            diamond(c, r.centerX(), my, 5 * u, stroke(1.4f))
            if (grade >= 6) {
                diamond(c, r.left + band / 2 + 2 * u, r.centerY(), 5 * u, white)
                diamond(c, r.left + band / 2 + 2 * u, r.centerY(), 5 * u, stroke(1.4f))
                diamond(c, r.right - band / 2 - 2 * u, r.centerY(), 5 * u, white)
                diamond(c, r.right - band / 2 - 2 * u, r.centerY(), 5 * u, stroke(1.4f))
            }
        }
        // The plaque on the top edge.
        if (label != null) {
            val p = smallBold
            val tw = p.measureText(label) + (if (grade >= 3) 40 else 28) * u
            val pl = RectF(r.centerX() - tw / 2, r.top - u, r.centerX() + tw / 2, r.top + lineH(p) + 8 * u)
            c.drawRoundRect(pl, 8 * u, 8 * u, white)
            c.drawRoundRect(inset(pl, 0.8f * u), 8 * u, 8 * u, stroke(1.8f))
            if (grade >= 3) {
                diamond(c, pl.left + 9 * u, pl.centerY(), 3f * u)
                diamond(c, pl.right - 9 * u, pl.centerY(), 3f * u)
            }
            centered(c, label, pl.left, pl.width(), pl.top + 4 * u, p)
        }
    }

    /** The room inside a frame. */
    fun framed(r: RectF) = inset(r, 2 * u + 7 * u + 2 * u)

    private fun starAt(c: Canvas, cx: Float, cy: Float, rad: Float) {
        val path = Path()
        for (i in 0 until 10) {
            val a = Math.toRadians(-90.0 + i * 36.0)
            val rr = if (i % 2 == 0) rad else rad * 0.45f
            val px = cx + (rr * Math.cos(a)).toFloat()
            val py = cy + (rr * Math.sin(a)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        c.drawPath(path, fill)
    }

    fun inset(r: RectF, d: Float) = RectF(r.left + d, r.top + d, r.right - d, r.bottom - d)

    fun diamond(c: Canvas, cx: Float, cy: Float, rad: Float, p: Paint = fill) {
        val path = Path().apply {
            moveTo(cx, cy - rad); lineTo(cx + rad, cy); lineTo(cx, cy + rad); lineTo(cx - rad, cy); close()
        }
        c.drawPath(path, p)
    }

    // --- Pixel art -------------------------------------------------------------------------

    /** A drawable's id by name, looked up once (getIdentifier is slow, and screens draw often). */
    private fun drawable(name: String): Int = ids.getOrPut(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }

    private fun bitmap(id: Int) = bitmaps.getOrPut(id) {
        BitmapFactory.decodeResource(context.resources, id, BitmapFactory.Options().apply { inScaled = false })
    }

    fun coverBitmap(path: String): Bitmap? {
        if (path.isEmpty() || path == "none") return null
        return covers.getOrPut(path) { if (java.io.File(path).exists()) runCatching { BitmapFactory.decodeFile(path) }.getOrNull() else null }
    }

    fun badge(c: Canvas, species: Int, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val id = drawable("badge_" + species.coerceIn(0, com.exacta.reader.game.Treasure.SPECIES - 1).toString().padStart(2, '0'))
        if (id != 0) c.drawBitmap(bitmap(id), null, RectF(x, y, x + size, y + size), if (alpha >= 255) pixels else Paint(pixels).apply { this.alpha = alpha })
    }

    fun realmIcon(c: Canvas, realm: Int, x: Float, y: Float, size: Float) {
        val id = drawable("realm_${realm.coerceIn(0, 9)}")
        if (id != 0) c.drawBitmap(bitmap(id), null, RectF(x, y, x + size, y + size), pixels)
    }

    /** 4.1: a treasure in the furnace at its stage 1 – 6 (Phôi liệu … Thành hình); 4.2: each grade its own. */
    fun stage(c: Canvas, tier: Int, stage: Int, x: Float, y: Float, size: Float, alpha: Int = 255) =
        art(c, "art_stage_" + tier.coerceIn(0, 5) + "_" + stage.coerceIn(1, 6), x, y, size, alpha)

    /** Six cells, the first `stage` filled: the way from Phôi liệu to Thành hình. */
    fun stageStrip(c: Canvas, x: Float, y: Float, w: Float, h: Float, stage: Int) {
        val g = 4 * u
        val cw = (w - 5 * g) / 6
        for (i in 0 until 6) {
            val r = RectF(x + i * (cw + g), y, x + i * (cw + g) + cw, y + h)
            if (i < stage) c.drawRoundRect(r, 3 * u, 3 * u, fill) else c.drawRoundRect(inset(r, 0.6f * u), 3 * u, 3 * u, stroke(1.3f))
        }
    }

    /** A centred line made smaller to fit, cut only past that. */
    fun centeredFit(c: Canvas, s: String, x: Float, w: Float, y: Float, p: Paint, least: Float = 0.7f) {
        val q = shrink(s, w, p, least)
        centered(c, fit(s, w, q), x, w, y, q)
    }

    /** A grayscale drawing (res/drawable-nodpi/<name>.png) as it is, optionally faded. */
    fun art(c: Canvas, name: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val id = drawable(name)
        if (id == 0) return
        val bmp = bitmap(id)
        // 4.5: pixel art grown larger keeps its square pixels; shrunk, it is smoothed.
        val base = if (size >= bmp.width * 0.98f) blocky else pixels
        val p = if (alpha >= 255) base else Paint(base).apply { this.alpha = alpha }
        c.drawBitmap(bmp, null, RectF(x, y, x + size, y + size), p)
    }

    private val blocky = Paint()

    /**
     * An ore of a grade (each its own stone, from a rough rock to the chaos star); with `bar`, a thin
     * progress bar under it, filled to `percent`.
     */
    fun ore(c: Canvas, tier: Int, percent: Int, x: Float, y: Float, size: Float, bar: Boolean = false, alpha: Int = 255) {
        val art = if (bar) size * 0.84f else size
        art(c, "art_ore_" + tier.coerceIn(0, 5), x + (size - art) / 2, y, art, alpha)
        if (bar) {
            val by = y + size - 5 * u
            c.drawRoundRect(x + size * 0.1f, by, x + size * 0.9f, by + 5 * u, 2.5f * u, 2.5f * u, gray)
            c.drawRoundRect(x + size * 0.1f, by, x + size * 0.1f + size * 0.8f * percent.coerceIn(0, 100) / 100f, by + 5 * u, 2.5f * u, 2.5f * u, fill)
        }
    }

    /**
     * Nine cells in three rising groups (sơ, trung, hậu kỳ) filled to `ninths`, the stage names under,
     * the current one bold. Returns the y below.
     */
    fun realmBar(c: Canvas, x: Float, y: Float, w: Float, ninths: Double, labels: List<String>, here: Int, groups: Int = 3): Float {
        val gg = 8 * u
        val cg = 3 * u
        val n = groups * 3
        val cw = (w - (groups - 1) * gg - groups * 2 * cg) / n
        val gw = 3 * cw + 2 * cg
        val x0 = x + (w - (groups * gw + (groups - 1) * gg)) / 2
        val base = y + 15 * u
        for (i in 0 until n) {
            val g = i / 3
            val hh = (7f + 8f * g / (groups - 1)) * u
            val cx = x0 + g * (gw + gg) + (i % 3) * (cw + cg)
            val r = RectF(cx, base - hh, cx + cw, base)
            val f = (ninths - i).coerceIn(0.0, 1.0).toFloat()
            if (f >= 1f) {
                c.drawRoundRect(r, 3 * u, 3 * u, fill)
            } else {
                c.drawRoundRect(inset(r, 0.5f * u), 3 * u, 3 * u, stroke(if (g == groups - 1) 2f else 1.2f))
                if (f > 0) c.drawRect(cx + u, base - hh + u, cx + u + (cw - 2 * u) * f, base - u, fill)
            }
        }
        val p = small
        val pb = smallBold
        val ly = base + 5 * u
        for (g in 0 until groups) {
            // Too narrow even for smaller type: "đại viên mãn" says "viên mãn" on the bar.
            val word = labels[g].let { if (shrink(it, gw + gg - 2 * u, if (g == here) pb else p, 0.68f).measureText(it) > gw + gg - 2 * u) it.removePrefix("đại ") else it }
            val paint = shrink(word, gw + gg - 2 * u, if (g == here) pb else p, 0.68f)
            val lab = fit(word, gw + gg - 2 * u, paint)
            text(c, lab, x0 + g * (gw + gg) + (gw - paint.measureText(lab)) / 2, ly, paint)
        }
        return ly + lineH(p)
    }

    /** The realm bar of 2.0: three groups of tầng in Luyện Khí, four tiểu cảnh after. */
    fun realmBar(c: Canvas, x: Float, y: Float, w: Float, bar: com.exacta.reader.data.TuLuyen.Bar): Float =
        realmBar(c, x, y, w, bar.cells, bar.labels, bar.here, bar.groups)

    /** A meter: a thin outlined bar filled to `f` (0..1). */
    fun meter(c: Canvas, x: Float, y: Float, w: Float, f: Float, h: Float = 12 * u) {
        val r = RectF(x, y, x + w, y + h)
        c.drawRoundRect(inset(r, 0.6f * u), h / 2, h / 2, stroke(1.4f))
        val v = f.coerceIn(0f, 1f)
        if (v > 0f) c.drawRoundRect(RectF(x, y, x + maxOf(h, w * v), y + h), h / 2, h / 2, fill)
    }

    /** A box ticked or not, for the conditions of a gate. */
    fun check(c: Canvas, x: Float, y: Float, s: Float, met: Boolean) {
        val r = RectF(x, y, x + s, y + s)
        if (met) {
            c.drawRoundRect(r, 3 * u, 3 * u, fill)
            val p = Path().apply { moveTo(x + s * 0.22f, y + s * 0.52f); lineTo(x + s * 0.43f, y + s * 0.72f); lineTo(x + s * 0.8f, y + s * 0.3f) }
            c.drawPath(p, Paint(stroke(2.2f)).apply { color = Color.WHITE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND })
        } else {
            c.drawRoundRect(inset(r, 0.7f * u), 3 * u, 3 * u, stroke(1.6f))
        }
    }

    // --- Controls ------------------------------------------------------------------------------

    /** An outlined button; `selected` fills it black with white text; disabled is gray. */
    fun button(c: Canvas, r: RectF, label: String, p: Paint = ui10Bold, enabled: Boolean = true, selected: Boolean = false) {
        val rad = 10 * u
        if (selected) {
            c.drawRoundRect(r, rad, rad, fill)
        } else {
            c.drawRoundRect(r, rad, rad, white)
            c.drawRoundRect(inset(r, u), rad, rad, if (enabled) stroke(2f) else faint)
        }
        val tp = Paint(p).apply { color = if (selected) Color.WHITE else if (enabled) Color.BLACK else DARK }
        centered(c, label, r.left + 6 * u, r.width() - 12 * u, r.centerY() - lineH(tp) / 2, tp)
    }

    /** One tab of a tab row: the chosen one black with white bold text. */
    fun tab(c: Canvas, r: RectF, label: String, selected: Boolean) {
        val rad = r.height() / 2
        if (selected) {
            c.drawRoundRect(r, rad, rad, fill)
        } else {
            c.drawRoundRect(inset(r, 0.8f * u), rad, rad, stroke(1.6f))
        }
        val p = paint(SMALL + 1f, bold = selected, color = if (selected) Color.WHITE else Color.BLACK)
        // Six tabs in a row: the label shrinks further before it is ever cut.
        val q = shrink(label, r.width() - 10 * u, p, 0.7f)
        centered(c, label, r.left + 5 * u, r.width() - 10 * u, r.centerY() - lineH(p) / 2, q)
    }

    /** The app's logo (res/drawable-nodpi/logo.png). */
    fun logo(c: Canvas, x: Float, y: Float, size: Float) {
        val id = drawable("logo")
        if (id != 0) c.drawBitmap(bitmap(id), null, RectF(x, y, x + size, y + size), pixels)
    }

    /** A drawable icon (res/drawable-nodpi/ic_<name>.png), drawn black. */
    fun icon(c: Canvas, name: String, x: Float, y: Float, size: Float, color: Int = Color.BLACK) {
        // 3.6, 4.2.1: an icon drawn as pixel art in greys (icart_<name>, tools/icon_art.py) keeps its drawing; only a white one is tinted (ic_<name>).
        if (color == Color.BLACK) {
            val art = drawable("icart_$name")
            if (art != 0) {
                c.drawBitmap(bitmap(art), null, RectF(x, y, x + size, y + size), pixels)
                return
            }
        }
        val id = drawable("ic_$name")
        if (id == 0) return
        val p = tints.getOrPut(color) {
            Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = android.graphics.PorterDuffColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN)
            }
        }
        c.drawBitmap(bitmap(id), null, RectF(x, y, x + size, y + size), p)
    }

    /**
     * 5.1: the reader's menu draws plain line icons, not pixel art: solid black strokes, a size s square at x, y.
     * Falls back to [icon] for a name it does not know.
     */
    fun lineIcon(c: Canvas, name: String, x: Float, y: Float, s: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = s * 0.085f
            strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val f = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.FILL }
        fun X(v: Float) = x + v * s
        fun Y(v: Float) = y + v * s
        when (name) {
            "toc" -> for (i in 0..2) {
                val yy = Y(0.24f + i * 0.26f)
                c.drawCircle(X(0.16f), yy, s * 0.06f, f)
                c.drawLine(X(0.34f), yy, X(0.9f), yy, p)
            }
            "font" -> {
                val t = Paint(textFlags()).apply { typeface = uiBold; color = Color.BLACK; textSize = s * 0.78f; textAlign = Paint.Align.CENTER }
                c.drawText("Aa", X(0.5f), Y(0.78f), t)
            }
            "page" -> {
                c.drawRoundRect(RectF(X(0.2f), Y(0.08f), X(0.8f), Y(0.92f)), s * 0.06f, s * 0.06f, p)
                for (i in 0..2) c.drawLine(X(0.34f), Y(0.32f + i * 0.18f), X(0.66f), Y(0.32f + i * 0.18f), p)
            }
            "more" -> for (i in 0..2) c.drawCircle(X(0.2f + i * 0.3f), Y(0.5f), s * 0.085f, f)
            "home" -> {
                val path = android.graphics.Path().apply {
                    moveTo(X(0.1f), Y(0.5f)); lineTo(X(0.5f), Y(0.12f)); lineTo(X(0.9f), Y(0.5f))
                    moveTo(X(0.22f), Y(0.4f)); lineTo(X(0.22f), Y(0.9f)); lineTo(X(0.78f), Y(0.9f)); lineTo(X(0.78f), Y(0.4f))
                    moveTo(X(0.42f), Y(0.9f)); lineTo(X(0.42f), Y(0.64f)); lineTo(X(0.58f), Y(0.64f)); lineTo(X(0.58f), Y(0.9f))
                }
                c.drawPath(path, p)
            }
            "library" -> {
                c.drawRect(X(0.12f), Y(0.14f), X(0.32f), Y(0.88f), p)
                c.drawRect(X(0.4f), Y(0.14f), X(0.6f), Y(0.88f), p)
                val path = android.graphics.Path().apply {
                    moveTo(X(0.68f), Y(0.22f)); lineTo(X(0.84f), Y(0.17f)); lineTo(X(0.94f), Y(0.83f)); lineTo(X(0.78f), Y(0.88f)); close()
                }
                c.drawPath(path, p)
                c.drawLine(X(0.06f), Y(0.92f), X(0.96f), Y(0.92f), p)
            }
            "bequan" -> {
                // A closed door: the cultivator shuts himself in.
                c.drawRoundRect(RectF(X(0.24f), Y(0.08f), X(0.76f), Y(0.92f)), s * 0.05f, s * 0.05f, p)
                c.drawCircle(X(0.62f), Y(0.52f), s * 0.06f, f)
                c.drawLine(X(0.1f), Y(0.92f), X(0.9f), Y(0.92f), p)
            }
            "refresh" -> {
                val r = RectF(X(0.18f), Y(0.18f), X(0.82f), Y(0.82f))
                c.drawArc(r, -60f, 300f, false, p)
                val ax = X(0.5f + 0.32f * 0.5f)
                val ay = Y(0.5f - 0.32f * 0.866f)
                val head = android.graphics.Path().apply {
                    moveTo(ax - s * 0.2f, ay - s * 0.06f); lineTo(ax + s * 0.02f, ay); lineTo(ax - s * 0.08f, ay + s * 0.2f)
                }
                c.drawPath(head, p)
            }
            else -> icon(c, name, x, y, s)
        }
    }

    /** A section title with a rule under it, from x to x + w; returns the y below. */
    fun section(c: Canvas?, x: Float, y: Float, w: Float, title: String): Float {
        val p = smallBold
        if (c != null) {
            text(c, fit(title, w, p), x, y, p)
            c.drawRect(x, y + lineH(p) + 2 * u, x + w, y + lineH(p) + 3 * u, fill)
        }
        return y + lineH(p) + 12 * u
    }

    /** Label on the left, value on the right, one line. */
    fun pair(c: Canvas, label: String, value: String, x: Float, y: Float, w: Float, p: Paint = small, vp: Paint = smallBold) {
        text(c, label, x, y, p)
        right(c, fit(value, w - p.measureText(label) - 16 * u, vp), x + w, y, vp)
    }

    /** A cover image (or a gray block with the title) cropped to fill r. */
    fun cover(c: Canvas, path: String, title: String, r: RectF) {
        val bmp = coverBitmap(path)
        val rad = 6 * u
        if (bmp != null) {
            val scale = maxOf(r.width() / bmp.width, r.height() / bmp.height)
            val sw = r.width() / scale
            val sh = r.height() / scale
            val sx = (bmp.width - sw) / 2
            val sy = (bmp.height - sh) / 2
            c.save()
            c.clipRect(r)
            c.drawBitmap(bmp, android.graphics.Rect(sx.toInt(), sy.toInt(), (sx + sw).toInt(), (sy + sh).toInt()), r, pixels)
            c.restore()
        } else {
            c.drawRoundRect(r, rad, rad, gray)
            val p = if (r.width() < 110 * u) paint(SMALL - 2f, bold = true) else smallBold
            var y = r.top + 10 * u
            for (line in wrap(title, r.width() - 14 * u, p, 6)) {
                if (y + lineH(p) > r.bottom - 6 * u) break
                centered(c, line, r.left, r.width(), y, p)
                y += lineH(p)
            }
        }
        c.drawRoundRect(inset(r, 0.6f * u), rad, rad, stroke(1.4f))
    }

    // --- Small vector marks for the Omega systems --------------------------------------------

    /** Thiên kiếp: a cloud and a bolt. */
    fun bolt(c: Canvas, x: Float, y: Float, s: Float) {
        c.drawCircle(x + s * 0.32f, y + s * 0.34f, s * 0.2f, fill)
        c.drawCircle(x + s * 0.56f, y + s * 0.26f, s * 0.24f, fill)
        c.drawCircle(x + s * 0.76f, y + s * 0.38f, s * 0.17f, fill)
        c.drawRect(x + s * 0.18f, y + s * 0.36f, x + s * 0.9f, y + s * 0.52f, fill)
        val p = Path().apply {
            moveTo(x + s * 0.52f, y + s * 0.5f); lineTo(x + s * 0.34f, y + s * 0.78f); lineTo(x + s * 0.5f, y + s * 0.76f)
            lineTo(x + s * 0.4f, y + s * 1.0f); lineTo(x + s * 0.7f, y + s * 0.66f); lineTo(x + s * 0.54f, y + s * 0.68f)
            lineTo(x + s * 0.66f, y + s * 0.5f); close()
        }
        c.drawPath(p, fill)
    }

    /** Bí cảnh: a moon gate in a wall. */
    fun gate(c: Canvas, x: Float, y: Float, s: Float) {
        c.drawRect(x, y + s * 0.18f, x + s, y + s, fill)
        c.drawCircle(x + s * 0.5f, y + s * 0.6f, s * 0.3f, white)
        c.drawRect(x + s * 0.2f, y + s * 0.6f, x + s * 0.8f, y + s, white)
        val roof = Path().apply { moveTo(x - s * 0.06f, y + s * 0.2f); lineTo(x + s * 0.5f, y); lineTo(x + s * 1.06f, y + s * 0.2f); close() }
        c.drawPath(roof, fill)
        c.drawRect(x + s * 0.47f, y + s * 0.62f, x + s * 0.53f, y + s, fill)
    }

    /** Đạo hiệu: a square seal with a carved frame. */
    fun seal(c: Canvas, x: Float, y: Float, s: Float, on: Boolean = true) {
        val r = RectF(x, y, x + s, y + s)
        if (on) {
            c.drawRoundRect(r, s * 0.14f, s * 0.14f, fill)
            c.drawRoundRect(inset(r, s * 0.14f), s * 0.06f, s * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = s * 0.07f })
            c.drawRect(x + s * 0.3f, y + s * 0.34f, x + s * 0.7f, y + s * 0.42f, white)
            c.drawRect(x + s * 0.3f, y + s * 0.58f, x + s * 0.7f, y + s * 0.66f, white)
            c.drawRect(x + s * 0.46f, y + s * 0.3f, x + s * 0.54f, y + s * 0.7f, white)
        } else {
            c.drawRoundRect(inset(r, s * 0.04f), s * 0.14f, s * 0.14f, stroke(1.4f))
        }
    }

    /** Seven day cells (Monday first): filled when the day counts, outlined today. */
    fun week(c: Canvas, x: Float, y: Float, w: Float, h: Float, met: List<Boolean>, todayIndex: Int) {
        val gap = 4 * u
        val cw = (w - 6 * gap) / 7
        for (i in 0 until 7) {
            val r = RectF(x + i * (cw + gap), y, x + i * (cw + gap) + cw, y + h)
            when {
                met.getOrElse(i) { false } -> c.drawRoundRect(r, 3 * u, 3 * u, fill)
                i < todayIndex -> c.drawRoundRect(r, 3 * u, 3 * u, gray)
                else -> c.drawRoundRect(inset(r, 0.6f * u), 3 * u, 3 * u, stroke(if (i == todayIndex) 2.2f else 1.1f))
            }
        }
    }

    // --- Chrome ----------------------------------------------------------------------------

    /** Clock, a centre text, battery; a rule under. Returns the y below the rule. */
    fun status(c: Canvas, width: Float, centre: String): Float {
        val p = ui10Bold
        val y = STATUS_TEXT_Y * u
        val now = LocalTime.now()
        text(c, "%02d:%02d".format(now.hour, now.minute), MARGIN * u, y, p)
        val battery = batteryPercent()
        val bat = if (battery >= 0) "$battery%" else ""
        right(c, bat, width - MARGIN * u, y, p)
        centered(c, centre, MARGIN * u + 70 * u, width - 2 * MARGIN * u - 140 * u, y, p)
        c.drawRect(MARGIN * u, STATUS_H * u, width - MARGIN * u, STATUS_H * u + u, fill)
        return STATUS_H * u
    }

    /** A page title under the status line, with an optional label on the right. */
    fun title(c: Canvas, width: Float, s: String, right: String? = null) {
        val p = big
        val y = TITLE_TOP * u
        if (right != null) {
            val r = ui10
            right(c, right, width - MARGIN * u, y + (-p.ascent()) - (-r.ascent()), r)
        }
        text(c, fit(s, width - 2 * MARGIN * u - (right?.let { ui10.measureText(it) + 12 * u } ?: 0f), p), MARGIN * u, y, p)
    }

    private fun batteryPercent(): Int {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return -1
        val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        return if (level < 0) -1 else level * 100 / scale.coerceAtLeast(1)
    }

    companion object {
        // Decoded images, shared by every screen (an e-ink app opens few at a time).
        private val bitmaps = HashMap<Int, Bitmap>()
        private val ids = HashMap<String, Int>()
        private val covers = object : LinkedHashMap<String, Bitmap?>(32, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap?>?) = size > 40
        }

        /** Set by the screen tests: every string fit had to cut. */
        var recordCuts = false
        val cuts = LinkedHashSet<String>()

        /** Set by the screen tests to draw at a given density. */
        var dpiOverride = 0f

        /** Pixels per firmware pixel: the screen's real density against the X4's, times the UI size. */
        fun unit(context: Context, width: Int = 0): Float {
            val dm = context.resources.displayMetrics
            val dpi = when {
                dpiOverride > 0f -> dpiOverride
                dm.xdpi in 180f..480f -> dm.xdpi
                dm.densityDpi in 180..480 -> dm.densityDpi.toFloat()
                else -> 300f
            }
            // 1.1: the firmware's sizes read a little small at arm's length on a 6" screen.
            var u = dpi / 215f * 1.1f * com.exacta.reader.data.Store.uiScale.toFloat()
            if (width > 0) u = u.coerceAtMost(width / 380f)  // keep about the firmware's room
            return u.coerceAtLeast(0.6f)
        }

        const val SMALL = 16.7f
        const val UI10 = 20.8f
        const val UI12 = 25f
        const val BIG = 37.5f
        const val MARGIN = 20f
        const val GAP = 14f
        const val RADIUS = 14f
        const val STATUS_TEXT_Y = 14f
        const val STATUS_H = 44f
        const val TITLE_TOP = 56f
        const val CONTENT_TOP = 112f
        val LIGHT = Color.rgb(205, 205, 205)
        val DARK = Color.rgb(60, 60, 60)
        const val TEXT_FLAGS = Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG

        /**
         * 5.1.3 Khử răng cưa (smoothing), two modes. The letters keep their soft grey edges, but every grey is
         * snapped to one of the e-ink panel's own grey levels (Nhẹ 4, Mạnh 16). A grey between two panel levels
         * is what the panel fakes with a dot pattern, the saw teeth along the strokes; a grey on a level is drawn
         * as a flat grey.
         */
        val AA_NAMES = listOf("Nhẹ", "Mạnh")
        val AA_NOTES = listOf("viền chữ 4 mức xám, nét gọn", "viền chữ 16 mức xám, mịn nhất")
        val AA_LEVELS = intArrayOf(4, 16)
        fun aaLevels() = AA_LEVELS[com.exacta.reader.data.Store.khuRang.coerceIn(0, 1)]

        fun textFlags() = TEXT_FLAGS

        private val luts = HashMap<Int, IntArray>()
        private fun lut(n: Int) = luts.getOrPut(n) {
            IntArray(256) { v -> Math.round(Math.round(v * (n - 1) / 255f) * 255f / (n - 1)).coerceIn(0, 255) }
        }
        private val buffers = java.util.WeakHashMap<android.view.View, android.graphics.Bitmap>()

        /**
         * 5.1.3: a canvas view drawn through [draw] into a buffer, its greys snapped to the panel's levels, then
         * put on the screen.
         */
        fun drawSmooth(v: android.view.View, c: Canvas, draw: (Canvas) -> Unit) {
            val w = v.width
            val h = v.height
            if (w <= 0 || h <= 0) return
            var bmp = buffers[v]
            if (bmp == null || bmp.width != w || bmp.height != h) {
                bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                buffers[v] = bmp
            }
            bmp!!.eraseColor(Color.WHITE)
            draw(Canvas(bmp))
            val t = lut(aaLevels())
            val px = IntArray(w)
            for (y in 0 until h) {
                bmp.getPixels(px, 0, w, 0, y, w, 1)
                for (x in 0 until w) {
                    val q = px[x]
                    if (q == -1 || q == -16777216) continue  // white, black
                    px[x] = (0xFF shl 24) or (t[(q shr 16) and 0xFF] shl 16) or (t[(q shr 8) and 0xFF] shl 8) or t[q and 0xFF]
                }
                bmp.setPixels(px, 0, w, 0, y, w, 1)
            }
            c.drawBitmap(bmp, 0f, 0f, null)
        }
    }
}
