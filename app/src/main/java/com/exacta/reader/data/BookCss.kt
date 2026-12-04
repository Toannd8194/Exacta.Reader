package com.exacta.reader.data

import android.content.Context
import android.os.Environment
import org.readium.r2.shared.util.AbsoluteUrl
import org.readium.r2.shared.util.Try
import org.readium.r2.shared.util.Url
import org.readium.r2.shared.util.data.Container
import org.readium.r2.shared.util.file.FileResource
import org.readium.r2.shared.util.resource.Resource
import org.readium.r2.shared.util.resource.TransformingContainer
import org.readium.r2.shared.util.resource.map
import java.io.File

/**
 * The fonts of the reader and the CSS the app puts into every chapter as it is read from the book.
 *
 * Readium 3.0 has no rule for the font weight, and its line-height rule loses to a book's own CSS.
 * So: the weight of Bitter is a family per weight (Bitter Light … Bitter ExtraBold, from the static
 * files in assets/fonts), switched live like any font; other fonts are thickened with a text stroke
 * whose width rides on Readium's word-spacing variable (the word spacing itself is reset), so it too
 * changes live. Line height follows Readium's own variable on every text element.
 *
 * Fonts the reader adds (TTF/OTF from ExactaReader/fonts, or picked) are copied to the app and served
 * inside the open book under exacta-fonts/, with @font-face rules in the same CSS.
 */
object BookCss {
    /** The weight steps of 2.4 and before (kept to read old settings): the CSS weight of each. */
    val OLD_STEP_WEIGHT = intArrayOf(300, 400, 500, 600, 700, 800)

    /**
     * 2.5: the weight is a percent of the reader's reference weight (the step they had, 100%), like
     * the font size. Bitter takes the heaviest static face not above the weight asked and a text
     * stroke for the rest; other fonts take a stroke over their own regular face (400).
     */
    private val BITTER_FACES = listOf("Light", "Regular", "Medium", "SemiBold", "Bold", "ExtraBold", "Black")
    private val BITTER_WEIGHT = intArrayOf(300, 400, 500, 600, 700, 800, 900)
    private val BITTER_BOLD = listOf("SemiBold", "Bold", "ExtraBold", "Black", "Black", "Black", "Black")
    const val WEIGHT_MIN = 500
    const val WEIGHT_MAX = 900

    /**
     * The CSS weight asked for now, on the font's own faces (5.2.1): a whole hundred from 300 to 900. The text
     * stroke that thickened between faces is gone: Chrome draws it along the outline with sharp joins, and on
     * the e-ink it showed as saw teeth along the curves of the letters.
     */
    fun weight() = (Math.round(Store.weightRef * Store.weightPct / 100f / 100f) * 100).coerceIn(WEIGHT_MIN, WEIGHT_MAX)

    /** Percents allowed with the reference weight. */
    fun pctMin() = Math.round(WEIGHT_MIN * 100f / Store.weightRef)
    fun pctMax() = Math.round(WEIGHT_MAX * 100f / Store.weightRef)

    /** 5.2.3: five levels, numbered 1 to 5 (CSS weight 500 to 900); level 3 is the old level 5 (700). */
    const val LEVELS = 5
    fun level() = (weight() - WEIGHT_MIN) / 100 + 1
    fun setLevel(n: Int) {
        Store.weightPct = Math.round((WEIGHT_MIN + 100 * (n.coerceIn(1, LEVELS) - 1)) * 100f / Store.weightRef)
    }

    /** One level lighter or heavier. */
    fun stepWeight(d: Int) = setLevel(level() + d)

    fun weightLabel() = "Mức " + level()

    /**
     * 5.2.2: a font with a weight axis (an 'fvar' table) draws every level with its own outline. A font with
     * fixed faces cannot: the browser has its regular face and at most a synthetic bold. Those get their
     * weight from a soft shadow either side of each letter (round, a fraction of a pixel), never the sharp
     * text stroke of 2.5 to 5.2.
     */
    fun isVariable(f: File): Boolean = try {
        java.io.RandomAccessFile(f, "r").use { r ->
            r.seek(4)
            val n = r.readUnsignedShort()
            (0 until n.coerceAtMost(64)).any { i ->
                r.seek(12L + 16L * i)
                val tag = ByteArray(4)
                r.readFully(tag)
                String(tag, Charsets.US_ASCII) == "fvar"
            }
        }
    } catch (_: Exception) { false }

    private fun variableFamily() = userFonts().firstOrNull { it.family == Store.fontFamily }?.files?.any { isVariable(it.first) } == true

    /**
     * 5.2.7: a font with fixed faces and a bold file ("Bookerly Bold.ttf" beside "Bookerly.ttf") reads in its bold
     * face from level 4: the real weight, not a drawn one.
     */
    private fun boldFace(): Boolean {
        if (level() < 4) return false
        val font = userFonts().firstOrNull { it.family == Store.fontFamily } ?: return false
        return font.files.none { isVariable(it.first) } && font.files.any { it.second.first && !it.second.second }
    }

    /**
     * The shadow width in CSS px for a font without its own faces: none at level 1. 5.2.7: twice as wide as 5.2.6's
     * (a fraction of a pixel vanished under Khử răng cưa), and smaller again where the bold face takes over.
     */
    fun shadowPx(): Float = when {
        Store.fontFamily == "Bitter" || variableFamily() -> 0f
        boldFace() -> if (level() >= 5) 0.3f else 0f
        else -> floatArrayOf(0f, 0.25f, 0.5f, 0.8f, 1.1f)[level() - 1]
    }

    /** Changing the weight needs the pages built again when the weight is in the chapters' CSS (a shadow). */
    fun weightNeedsRebuild() = Store.fontFamily != "Bitter" && !variableFamily()

    private fun face(w: Int) = BITTER_WEIGHT.indexOfLast { it <= w }.coerceAtLeast(0)

    /** The Readium font family of a Bitter face. */
    private fun bitterName(i: Int) = if (i == 1) "Bitter" else "Bitter " + BITTER_FACES[i]
    fun bitterFamily() = bitterName(face(weight()))

    /** All Bitter families: name, regular face file, bold face file (italics alongside). */
    fun bitterFaces() = BITTER_FACES.indices.map { Triple(bitterName(it), BITTER_FACES[it], BITTER_BOLD[it]) }

    /** Readium's font weight for the fonts other than Bitter (Bitter takes its face by name): weight / 400. */
    fun fontWeight(): Double? = if (variableFamily()) weight() / 400.0 else null

    // --- Fonts the reader adds ------------------------------------------------------------------

    class UserFont(val family: String, val files: List<Pair<File, Pair<Boolean, Boolean>>>)  // file, (bold, italic)

    private lateinit var dir: File

    fun init(context: Context) {
        dir = File(context.filesDir, "fonts").apply { mkdirs() }
        // 5.2.6: the folder to drop fonts into, made at once so the reader sees it on the device.
        runCatching { File(Environment.getExternalStorageDirectory(), "ExactaReader/fonts").mkdirs() }
        // 5.2.6: the fonts packed with the app (Literata, Alegreya, EB Garamond, Aleo, all SIL OFL) join the
        // reader's own once; a family removed afterwards stays removed.
        if (Store.bundledFonts < 1) runCatching {
            for (name in context.assets.list("fonts/extra").orEmpty()) {
                val target = File(dir, name)
                if (!target.exists()) context.assets.open("fonts/extra/$name").use { i -> target.outputStream().use { i.copyTo(it) } }
            }
            Store.bundledFonts = 1
            Store.touch()
        }
    }

    /** Copies new TTF/OTF files from ExactaReader/fonts on the storage; returns how many. */
    fun importFromStorage(): Int {
        val src = File(Environment.getExternalStorageDirectory(), "ExactaReader/fonts")
        val files = src.listFiles { f -> f.isFile && isFont(f.name) } ?: return 0
        var n = 0
        for (f in files) {
            val target = File(dir, f.name)
            if (!target.exists() || target.length() != f.length()) {
                f.copyTo(target, overwrite = true)
                n++
            }
        }
        return n
    }

    fun importFile(name: String, write: (File) -> Unit): File {
        val target = File(dir, name.substringAfterLast('/'))
        write(target)
        return target
    }

    fun isFont(name: String) = name.endsWith(".ttf", true) || name.endsWith(".otf", true)

    /** The fonts added, grouped by family (from the file names: "Name Bold Italic.ttf"). */
    fun userFonts(): List<UserFont> {
        if (!::dir.isInitialized) return emptyList()
        val files = dir.listFiles { f -> isFont(f.name) }?.sortedBy { it.name } ?: return emptyList()
        return files.groupBy { family(it.name) }.map { (fam, list) ->
            UserFont(fam, list.map { f ->
                val n = f.nameWithoutExtension.lowercase()
                f to ((n.contains("bold") || n.contains("black") || n.contains("heavy")) to (n.contains("italic") || n.contains("oblique")))
            })
        }.sortedBy { it.family.lowercase() }
    }

    private fun family(fileName: String): String {
        var base = fileName.substringBeforeLast('.')
        base = base.replace(Regex("(?i)(bold ?italic|bold ?oblique|semibold|extrabold|black|heavy|medium|light|regular|bold|italic|oblique|book|roman)"), " ")
        return base.replace('_', ' ').replace('-', ' ').replace(Regex(" +"), " ").trim().ifEmpty { fileName.substringBeforeLast('.') }
    }

    fun removeFamily(family: String) {
        userFonts().firstOrNull { it.family == family }?.files?.forEach { it.first.delete() }
    }

    // --- The CSS ------------------------------------------------------------------------------

    private const val TEXT = "body, p, div, li, span, blockquote, dd, dt, td, th, a, em, i, b, strong, font, small, cite, q, section, article, h1, h2, h3, h4, h5, h6"
    private const val SERVE = "https://readium/publication/exacta-fonts/"

    fun style(): String {
        val each = { rule: String -> TEXT.split(", ").joinToString(", ") { rule.replace("&", it) } }
        val sb = StringBuilder("<style id=\"exacta-reader\">")
        // Line height on every text element, following Readium's variable.
        // The :not(#…) parts weigh like ids, so the rule wins over a book's own id or !important rules.
        sb.append(":root:not(#x1):not(#x2)[style*=\"--USER__lineHeight\"] body, :root:not(#x1):not(#x2)[style*=\"--USER__lineHeight\"] body *")
            .append(" { line-height: var(--USER__lineHeight) !important; }")
        // 3.6: the margins in em of the text, not Readium's gutter in px times a factor.
        sb.append(":root:not(#x1):not(#x2)[style*=\"--USER__pageMargins\"] body")
            .append(" { padding-left: calc(var(--USER__pageMargins) * 1em) !important; padding-right: calc(var(--USER__pageMargins) * 1em) !important; }")
        // 5.1.3 Khử răng cưa: the page's greys snapped to the panel's levels (the filter is in [smoothing]).
        sb.append("body { filter: url(#exacta-aa); }")
        // 5.2.2: the weight of a font without its own faces, a soft shadow either side (see [shadowPx]).
        val sh = shadowPx()
        if (sh > 0f) {
            val px = String.format(java.util.Locale.US, "%.2fpx", sh)
            sb.append("body, body * { text-shadow: ").append(px).append(" 0 0 currentColor, -").append(px).append(" 0 0 currentColor !important; }")
        }
        // The fonts the reader added.
        val bold = boldFace()
        for (font in userFonts()) {
            // 5.2.7: the font in use read in its bold face: the bold files stand for every weight, and the regular
            // ones drop out (the italic stays when there is no bold italic).
            val swap = bold && font.family == Store.fontFamily
            val boldItalic = font.files.any { it.second.first && it.second.second }
            for ((file, style) in font.files) {
                if (swap && !style.first && (!style.second || boldItalic)) continue
                val w = if (isVariable(file)) "100 900" else if (swap && style.first) "100 900" else if (style.first) "700" else "400"
                sb.append("@font-face { font-family: \"").append(font.family).append("\"; src: url(\"").append(SERVE)
                    .append(Url.fromDecodedPath(file.name)?.toString() ?: file.name).append("\"); font-weight: ")
                    .append(w).append("; font-style: ").append(if (style.second) "italic" else "normal").append("; }")
            }
        }
        return sb.append("</style>").toString()
    }

    /**
     * 5.1.3: the SVG filter behind Khử răng cưa, put at the top of every chapter's body: each colour channel to
     * the nearest of the panel's grey levels (Nhẹ 4, Mạnh 16), in sRGB values. Changing the mode rebuilds the pages.
     */
    fun smoothing(): String {
        val n = com.exacta.reader.ui.Ink.aaLevels()
        // Discrete takes n bins of equal width; the bins centred on each level are what nearest-level means,
        // so the table repeats the inner levels: 2n − 2 bins of half width.
        val bins = buildList { for (i in 0 until n) { add(i); if (i in 1 until n - 1) add(i) } }
            .joinToString(" ") { String.format(java.util.Locale.US, "%.4f", it / (n - 1f)) }
        val f = "<feFuncR type=\"discrete\" tableValues=\"$bins\"/><feFuncG type=\"discrete\" tableValues=\"$bins\"/>" +
            "<feFuncB type=\"discrete\" tableValues=\"$bins\"/>"
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"0\" height=\"0\" style=\"position:absolute;width:0;height:0\" aria-hidden=\"true\">" +
            "<filter id=\"exacta-aa\" color-interpolation-filters=\"sRGB\"><feComponentTransfer>$f</feComponentTransfer></filter></svg>"
    }

    private val BODY = Regex("<body[^>]*>", RegexOption.IGNORE_CASE)

    private fun isHtml(url: Url): Boolean {
        val path = url.path?.lowercase() ?: return false
        return path.endsWith(".xhtml") || path.endsWith(".html") || path.endsWith(".htm")
    }

    /** The book's container: the CSS before </head> of every HTML file, and the added fonts served. */
    fun wrap(container: Container<Resource>): Container<Resource> {
        val styled = TransformingContainer(container) { url, resource ->
            if (!isHtml(url)) {
                resource
            } else {
                resource.map { bytes ->
                    val html = String(bytes, Charsets.UTF_8)
                    val at = html.indexOf("</head>", ignoreCase = true)
                    var out = if (at >= 0) html.substring(0, at) + style() + html.substring(at) else style() + html
                    BODY.find(out)?.let { m -> out = out.substring(0, m.range.last + 1) + smoothing() + out.substring(m.range.last + 1) }
                    Try.success(out.toByteArray(Charsets.UTF_8))
                }
            }
        }
        return FontServing(styled)
    }

    private class FontServing(private val inner: Container<Resource>) : Container<Resource> {
        override val sourceUrl: AbsoluteUrl? get() = inner.sourceUrl
        override val entries: Set<Url> get() = inner.entries
        override fun iterator(): Iterator<Url> = inner.iterator()
        override fun close() = inner.close()
        override fun get(url: Url): Resource? {
            val path = url.path
            if (path != null && path.startsWith("exacta-fonts/") && ::dir.isInitialized) {
                val f = File(dir, path.removePrefix("exacta-fonts/"))
                if (f.exists() && f.parentFile == dir) return FileResource(f)
            }
            return inner[url]
        }
    }
}
