package com.exacta.reader.ui

import android.os.Build
import android.view.View
import com.exacta.reader.data.Store
import java.lang.reflect.Method

/**
 * Asks the e-ink panel to redraw the screen with a 16-grey waveform (5.2.2).
 *
 * Many Android e-readers give third-party apps a fast black-and-white waveform (DU/A2): the grey edge
 * pixels that smooth a letter are snapped to black or white, so text looks saw-toothed while the same
 * APK is smooth on a phone. KOReader gets clean text by requesting a GC16/GL16 refresh itself through
 * each vendor's hidden API (android-luajit-launcher, device/epd). This does the same: it probes the
 * known APIs once and uses the first one the firmware has. Every call is reflection and fails quietly.
 *
 * Store.epd: 0 leave it to the system, 1 sharp (16 greys, no flash), 2 sharp with a flash (GC16).
 */
object Epd {
    val NAMES = listOf("Mặc định", "Rõ nét", "Rõ nét, có nháy")
    val NOTES = listOf("để máy tự làm tươi", "16 mức xám, không nháy", "16 mức xám, nháy đen mỗi trang")

    private var kind = ""
    private var fn: Method? = null
    private var vri: Method? = null
    private var enumCls: Class<*>? = null

    /** Which vendor API this firmware has: sunxi, rk35, rk30, rk33, qcom, ntx or none. */
    fun platform(): String { probe(); return kind }

    /** The chip and model, for the about tab: tells which API a device should take. */
    fun device(): String = "${Build.MANUFACTURER} ${Build.MODEL} · ${Build.HARDWARE} · ${Build.BOARD}"

    /**
     * Lifts Android's block on hidden framework methods for this app (the meta-reflection way), so the vendor
     * calls below and the listing in [report] can see them. Fails quietly where the system forbids it.
     */
    private var exempted = false
    private fun exempt() {
        if (exempted) return
        exempted = true
        try {
            val forName = Class::class.java.getDeclaredMethod("forName", String::class.java)
            val getMethod = Class::class.java.getDeclaredMethod("getDeclaredMethod", String::class.java, arrayOf<Class<*>>()::class.java)
            val vm = forName.invoke(null, "dalvik.system.VMRuntime") as Class<*>
            val runtime = (getMethod.invoke(vm, "getRuntime", null) as Method).invoke(null)
            val set = getMethod.invoke(vm, "setHiddenApiExemptions", arrayOf<Class<*>>(Array<String>::class.java)) as Method
            set.invoke(runtime, arrayOf("L") as Any)
        } catch (_: Throwable) {
        }
    }

    // Names that speak of e-ink. 5.2.4: "paper" (wallpaper) and "flush" matched hundreds of unrelated names.
    private val WORDS = Regex("(?i)eink|e_ink|epd|tcon|waveform|refreshmode|updatemode|gc16|a2mode|ireader|zhangyue|hwtcon|epaper|inkmode")

    /** What the probe found, gathered once and written two ways: a short screen and a full file. */
    class Found(
        val classes: List<String>,                       // "pkg.Class (jar)"
        val methods: List<Pair<String, List<String>>>,   // owner, signatures
        val services: List<String>, val serviceCount: Int,
        val props: List<String>, val propCount: Int,
        val jarCount: Int,
        val ireader: List<String> = emptyList(),   // 5.2.5: the iReader's settings for this app, before and after
    )

    fun gather(): Found {
        exempt()
        probe()
        val classes = sortedSetOf<String>()
        val jars = (java.io.File("/system/framework").listFiles() ?: emptyArray()).filter { it.name.endsWith(".jar") } +
            listOf("/system_ext/framework", "/vendor/framework", "/product/framework").flatMap { d ->
                (java.io.File(d).listFiles() ?: emptyArray()).filter { it.name.endsWith(".jar") }
            }
        val names = Regex("(?i)framework|mediatek|mtk|eink|epd|ireader|zhangyue|zy")
        for (jar in jars.filter { names.containsMatchIn(it.name) }) {
            try {
                @Suppress("DEPRECATION")
                val dex = dalvik.system.DexFile(jar.path)
                for (name in dex.entries()) if (WORDS.containsMatchIn(name.substringAfterLast('.'))) classes.add(name + " (" + jar.name + ")")
            } catch (_: Throwable) {
            }
            if (classes.size > 200) break
        }
        val found = classes.map { it.substringBefore(" (") }
        val owners = listOf("android.view.View", "android.view.ViewRootImpl", "android.view.Surface", "android.view.SurfaceControl",
            "android.view.Window", "android.app.Activity", "android.view.WindowManagerGlobal", "android.view.Display",
            "android.view.ThreadedRenderer", "android.os.PowerManager") + found.filter { '$' !in it }.take(20)
        val methods = owners.mapNotNull { o ->
            val cls = try { Class.forName(o) } catch (_: Throwable) { null } ?: return@mapNotNull null
            val ms = try { cls.declaredMethods.toList() } catch (_: Throwable) { emptyList() }
            val hit = ms.filter { o in found || WORDS.containsMatchIn(it.name) }
                .map { m -> m.name + "(" + m.parameterTypes.joinToString(", ") { p -> p.simpleName } + ")" }.distinct().sorted()
            if (hit.isEmpty()) null else o to hit
        }
        val services = try {
            @Suppress("UNCHECKED_CAST")
            (Class.forName("android.os.ServiceManager").getMethod("listServices").invoke(null) as Array<String>).toList()
        } catch (_: Throwable) { emptyList() }
        val props = try {
            val p = Runtime.getRuntime().exec(arrayOf("getprop"))
            p.inputStream.bufferedReader().readLines().also { p.destroy() }
        } catch (_: Throwable) { emptyList() }
        val app = try { com.exacta.reader.ExactaApp.instance } catch (_: Throwable) { null }
        val ir = if (isIreader() && app != null) {
            val pkg = app.packageName
            listOf("Trước:") + ireaderState(pkg) + listOf("", "Xin chữ mịn:") + ireaderSmooth(app) +
                listOf("", "Sau:") + ireaderState(pkg) + listOf("", "Hằng số:") + ireaderConstants()
        } else emptyList()
        return Found(classes.toList(), methods, services.filter { WORDS.containsMatchIn(it) }, services.size,
            props.filter { WORDS.containsMatchIn(it) }, props.size, jars.size, ir)
    }

    private fun machine() = device() + " · Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ") · API dò được: " + kind

    /** The whole of it, for the file the reader copies to a computer. */
    fun full(f: Found): String = buildString {
        appendLine("Tiên Thư Các · Dò màn e-ink"); appendLine(machine()); appendLine(Build.FINGERPRINT); appendLine()
        appendLine("== Lớp (${f.classes.size}, trong ${f.jarCount} tệp jar)"); f.classes.forEach { appendLine(it) }; appendLine()
        appendLine("== Hàm"); f.methods.forEach { (o, ms) -> appendLine(o); ms.forEach { appendLine("    $it") } }; appendLine()
        appendLine("== Dịch vụ (${f.services.size}/${f.serviceCount})"); f.services.forEach { appendLine(it) }; appendLine()
        appendLine("== Thuộc tính (${f.props.size}/${f.propCount})"); f.props.forEach { appendLine(it) }
        if (f.ireader.isNotEmpty()) { appendLine(); appendLine("== iReader (EinkAPI cho app này)"); f.ireader.forEach { appendLine(it) } }
    }

    /** A short summary for the screen: the device, how many of each, and the few names that matter most. */
    fun short(f: Found, file: String?): String = buildString {
        append("## Máy\n\n").append(machine())
        append("\n\n## Tìm thấy\n\n")
        append("${f.classes.size} lớp · ${f.methods.sumOf { it.second.size }} hàm · ${f.services.size} dịch vụ · ${f.props.size} thuộc tính")
        val top = f.classes.map { it.substringBefore(" (").substringAfterLast('.') }.filter { '$' !in it }.distinct().take(8)
        if (top.isNotEmpty()) append("\n\nLớp: ").append(top.joinToString(" · "))
        val calls = f.methods.flatMap { (o, ms) -> ms.filter { WORDS.containsMatchIn(it) }.map { o.substringAfterLast('.') + "." + it.substringBefore('(') } }.distinct().take(8)
        if (calls.isNotEmpty()) append("\n\nHàm: ").append(calls.joinToString(" · "))
        if (f.services.isNotEmpty()) append("\n\nDịch vụ: ").append(f.services.take(6).joinToString(" · "))
        if (f.ireader.isNotEmpty()) {
            append("\n\n## iReader\n\n")
            append(f.ireader.filter { it.startsWith("getPackageFontAntiAlias") || it.startsWith("getPackageTextStroke") ||
                it.startsWith("getPackageFontBold") || it.contains("→") || it.endsWith(":") }.joinToString("\n\n"))
        }
        append("\n\n## Gửi kết quả\n\n")
        append(if (file != null) "Bản đầy đủ đã ghi vào $file. Cắm máy vào máy tính, chép tệp ấy ra rồi gửi lại, không cần chụp màn hình."
            else "Không ghi được tệp đầy đủ: chụp trang này là đủ.")
    }

    // --- iReader (MediaTek MT8168, 5.2.5) ------------------------------------------------------------------
    //
    // The iReader firmware has its own API, android.eink.api.EinkAPI (found by the probe of 5.2.3). It keeps a
    // setting per app for the text: anti-aliasing of the font, a forced bold, a text stroke, contrast, refresh
    // mode. Its canvas hooks (android.ireader.IreaderCanvas.drawText) apply them to every app it does not know,
    // which is how the same APK draws saw-toothed letters on the iReader and smooth ones on a phone. The fix is
    // to ask for our own package: anti-aliasing on, no forced bold, no stroke.

    private const val EINK_API = "android.eink.api.EinkAPI"
    private const val EINK_MODE = "android.eink.api.EinkMode"
    private val instances = HashMap<Class<*>, Any?>()

    private fun cls(name: String): Class<*>? = try { Class.forName(name) } catch (_: Throwable) { null }

    /** An object to call [cls]'s instance methods on: a static field of its own type, or a new one. */
    private fun instance(c: Class<*>): Any? = instances.getOrPut(c) {
        c.declaredFields.firstOrNull { java.lang.reflect.Modifier.isStatic(it.modifiers) && it.type == c }
            ?.let { f -> f.isAccessible = true; f.get(null) }
            ?: c.declaredConstructors.firstOrNull { it.parameterTypes.isEmpty() }?.let { k -> k.isAccessible = true; k.newInstance() }
            ?: c.declaredConstructors.firstOrNull { it.parameterTypes.size == 1 && it.parameterTypes[0] == android.content.Context::class.java }
                ?.let { k -> k.isAccessible = true; k.newInstance(com.exacta.reader.ExactaApp.instance) }
    }

    /** Calls method [name] of [c] with [args] (static or on [instance]); throws what it throws. */
    private fun call(c: Class<*>, name: String, vararg args: Any?): Any? {
        val m = c.declaredMethods.firstOrNull { it.name == name && it.parameterTypes.size == args.size } ?: throw NoSuchMethodException(name)
        m.isAccessible = true
        val target = if (java.lang.reflect.Modifier.isStatic(m.modifiers)) null else instance(c)
        return m.invoke(target, *args)
    }

    private fun tryCall(c: Class<*>, name: String, vararg args: Any?): String = try {
        call(c, name, *args).toString()
    } catch (e: Throwable) {
        val t = (e as? java.lang.reflect.InvocationTargetException)?.targetException ?: e
        "lỗi " + t.javaClass.simpleName + (t.message?.let { ": " + it.take(80) } ?: "")
    }

    fun isIreader() = cls(EINK_API) != null

    private val IREADER_READS = listOf("getPackageFontAntiAlias", "getPackageFontBold", "getPackageTextStroke", "getPackageMode",
        "getPackageRegal", "getPackageContrast", "getPackageRefreshFreq", "getPackageAntiFlicker", "packageHasConfig", "isInWhiteList")

    /** What the iReader holds for this app now, one line per setting. */
    fun ireaderState(pkg: String): List<String> {
        val c = cls(EINK_API) ?: return emptyList()
        return IREADER_READS.map { "$it = " + tryCall(c, it, pkg) } +
            listOf("getSystemRefreshMode = " + tryCall(c, "getSystemRefreshMode"), "getAppConfig = " + tryCall(c, "getAppConfig", pkg))
    }

    /** Asks the iReader for smooth text in this app: anti-aliasing on, no forced bold, no stroke. Returns each answer. */
    fun ireaderSmooth(ctx: android.content.Context): List<String> {
        exempt()
        val c = cls(EINK_API) ?: return emptyList()
        val pkg = ctx.packageName
        return listOf(
            "setPackageFontAntiAlias(true) → " + tryCall(c, "setPackageFontAntiAlias", pkg, true),
            "setPackageFontBold(false) → " + tryCall(c, "setPackageFontBold", pkg, false),
            "setPackageTextStroke(0) → " + tryCall(c, "setPackageTextStroke", pkg, 0),
        )
    }

    /** The same for the app in front (the firmware's own per-focus calls), when ours is in front. */
    private fun ireaderFocus() {
        val c = cls(EINK_API) ?: return
        tryCall(c, "setFocusPackageFontAntiAlias", true)
        tryCall(c, "setFocusPackageFontBold", false)
        tryCall(c, "setFocusPackageTextStroke", 0)
    }

    /** Called when a screen of ours comes to the front: the per-app text settings, when Làm tươi mực is on. */
    fun tune(ctx: android.content.Context) {
        if (Store.epd == 0 || !isIreader()) return
        try {
            ireaderSmooth(ctx)
            ireaderFocus()
        } catch (_: Throwable) {
        }
    }

    /** The named int constants of the iReader's e-ink classes, to learn its refresh modes. */
    fun ireaderConstants(): List<String> = listOf(EINK_MODE, EINK_API, "android.eink.EPDCDevice", "android.eink.view.EpdcStash")
        .mapNotNull { cls(it) }.flatMap { c ->
            c.declaredFields.filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && (it.type == Int::class.javaPrimitiveType || it.type == String::class.java) }
                .mapNotNull { f -> try { f.isAccessible = true; c.simpleName + "." + f.name + " = " + f.get(null) } catch (_: Throwable) { null } }
        }

    /** The post (refresh) mode of a view, as EinkMode reads it. */
    fun postMode(v: View): String = cls(EINK_MODE)?.let { tryCall(it, "getPostMode", v) } ?: "–"

    /** 16-grey refresh on the iReader: EinkMode.setPostMode with the GC16 (flash) or GL16 constant, when it has them. */
    private fun ireaderPost(root: View, flash: Boolean) {
        val c = cls(EINK_MODE) ?: return
        val consts = c.declaredFields.filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && it.type == Int::class.javaPrimitiveType }
        val want = if (flash) listOf("GC16") else listOf("GL16", "GLR16", "GC16")
        val f = want.firstNotNullOfOrNull { w -> consts.firstOrNull { it.name.uppercase().contains(w) } } ?: return
        f.isAccessible = true
        tryCall(c, "setPostMode", root, f.getInt(null))
        root.invalidate()
    }

    @Synchronized
    private fun probe() {
        if (kind.isNotEmpty()) return
        exempt()
        kind = (if (cls(EINK_API) != null) "ireader" else null) ?: try {
            val m = Class.forName("android.view.ViewRootImpl").getDeclaredMethod("setRefreshMode", Int::class.javaPrimitiveType)
            m.isAccessible = true
            fn = m
            vri = View::class.java.getMethod("getViewRootImpl")
            "sunxi"
        } catch (_: Throwable) { null }
            ?: try {
                fn = Class.forName("android.os.EinkManager").getDeclaredMethod("sendOneFullFrame"); "rk35"
            } catch (_: Throwable) { null }
            ?: try {
                val e = Class.forName("android.view.View\$EINK_MODE")
                fn = View::class.java.getMethod("requestEpdMode", e, Boolean::class.javaPrimitiveType)
                enumCls = e
                "rk30"
            } catch (_: Throwable) { null }
            ?: try {
                fn = View::class.java.getMethod("setByEinkUpdateMode", Integer.TYPE); "rk33"
            } catch (_: Throwable) { null }
            ?: try {
                val i = Integer.TYPE
                fn = View::class.java.getMethod("refreshScreen", i, i, i, i, i); "qcom"
            } catch (_: Throwable) { null }
            ?: try {
                val i = Integer.TYPE
                fn = View::class.java.getMethod("postInvalidateDelayed", java.lang.Long.TYPE, i, i, i, i, i); "ntx"
            } catch (_: Throwable) { null }
            ?: "none"
    }

    /** Redraw [view]'s window sharply after [delay] ms, the time a page needs to lay out. */
    fun sharpen(view: View, delay: Long = 300) {
        val mode = Store.epd
        if (mode == 0) return
        view.postDelayed({ apply(view.rootView, mode == 2) }, delay)
    }

    private fun apply(root: View, flash: Boolean) {
        probe()
        if (kind == "ireader") { ireaderPost(root, flash); return }
        val f = fn ?: return
        val w = root.width
        val h = root.height
        try {
            when (kind) {
                "sunxi" -> {
                    // GC16 with no-merge flashes; GL16 keeps 16 greys without the flash. The mode sticks,
                    // so it goes back to the system's own a moment after this frame.
                    val target = vri?.invoke(root) ?: return
                    f.invoke(target, if (flash) Int.MIN_VALUE + 0x04 else 0x20)
                    root.invalidate()
                    root.postDelayed({ runCatching { f.invoke(target, 0) } }, 400)
                }
                "rk35" -> f.invoke(root.context.getSystemService("eink"))
                "rk30" -> {
                    val name = if (flash) "EPD_FULL" else "EPD_PART"
                    val v = enumCls?.enumConstants?.firstOrNull { (it as Enum<*>).name == name }
                        ?: enumCls?.enumConstants?.firstOrNull { (it as Enum<*>).name == "EPD_FULL" } ?: return
                    f.invoke(root, v, true)
                    root.invalidate()
                }
                "rk33" -> { f.invoke(null, 1); root.invalidate() }
                "qcom" -> f.invoke(root, 0, 0, w, h, if (flash) 32 + 2 else 2)
                "ntx" -> f.invoke(root, 0L, 0, 0, w, h, if (flash) 32 + 2 else 6)
            }
        } catch (_: Throwable) {
        }
    }
}
