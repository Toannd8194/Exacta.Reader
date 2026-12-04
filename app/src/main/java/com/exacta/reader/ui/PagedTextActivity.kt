package com.exacta.reader.ui

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * 5.1: a long text read like a book: laid out into whole pages turned with ‹ Trước / Sau › (or a swipe),
 * never scrolled (a scroll leaves ghosting on e-ink). The text is an asset: blocks split by a blank line,
 * a block that starts with "## " is a heading.
 */
abstract class PagedTextActivity : TabActivity() {
    abstract fun asset(): String
    /** The text itself: the asset, unless a screen builds its own (5.2.3, the e-ink probe). */
    open fun text(): String = assets.open(asset()).bufferedReader(Charsets.UTF_8).readText()
    override fun tabs() = listOf(title())

    private class Line(val s: String, val y: Float, val p: Paint, val head: Boolean)

    private val blocks by lazy {
        text()
            .split(Regex("""\r?\n\s*\r?\n""")).map { it.trim().replace(Regex("""\s*\r?\n\s*"""), " ") }.filter { it.isNotEmpty() }
    }
    private var cache: Pair<String, List<List<Line>>>? = null

    private fun layout(k: Ink, a: RectF): List<List<Line>> {
        val key = "${a.width()}x${a.height()}x${k.u}"
        cache?.let { if (it.first == key) return it.second }
        val u = k.u
        val body = k.ui10
        val bl = k.lineH(body)
        val headH = k.section(null, 0f, 0f, a.width(), "X")
        val pages = mutableListOf<List<Line>>()
        var page = mutableListOf<Line>()
        var y = 0f
        fun next() { pages.add(page); page = mutableListOf(); y = 0f }
        for (b in blocks) {
            if (b.startsWith("## ")) {
                val before = if (page.isEmpty()) 0f else 14 * u
                // A heading keeps at least two lines of its text with it.
                if (y + before + headH + 2 * bl > a.height()) next()
                y += if (page.isEmpty()) 0f else 14 * u
                page.add(Line(b.removePrefix("## ").trim(), y, k.smallBold, true))
                y += headH
                continue
            }
            for (l in k.wrap(b, a.width(), body, 999)) {
                if (y + bl > a.height()) next()
                page.add(Line(l, y, body, false))
                y += bl
            }
            y += bl * 0.45f
        }
        if (page.isNotEmpty()) pages.add(page)
        cache = key to pages
        return pages
    }

    override fun content(c: Canvas, k: Ink, area: RectF, tab: Int, page: Int, hits: Hits): Int {
        val pages = layout(k, area)
        for (l in pages.getOrNull(page) ?: emptyList()) {
            if (l.head) k.section(c, area.left, area.top + l.y, area.width(), l.s)
            else k.text(c, l.s, area.left, area.top + l.y, l.p)
        }
        return pages.size.coerceAtLeast(1)
    }
}
