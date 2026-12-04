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

    private val WORDS = Regex("(?i)eink|e_ink|epd|tcon|waveform|einkmode|refreshmode|updatemode|ebook|paper|flush|gc16|a2mode|ireader|zhangyue")

    /**
     * 5.2.3: what this firmware offers for e-ink, as text for a paged screen the reader can photograph. KOReader
     * has no MediaTek controller, so the iReader's own calls have to be found on the device: classes in the
     * framework jars, methods of the view and surface classes, system services and properties whose names
     * speak of e-ink.
     */
    fun report(ctx: android.content.Context): String {
        exempt()
        probe()
        val out = StringBuilder()
        fun head(s: String) = out.append("\n\n## ").append(s).append("\n\n")
        out.append("## Máy\n\n").append(device()).append(" · Android ").append(Build.VERSION.RELEASE)
            .append(" (API ").append(Build.VERSION.SDK_INT).append(") · API dò được: ").append(kind)
            .append("\n\n").append(Build.FINGERPRINT)
        head("Lớp trong framework")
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
            if (classes.size > 80) break
        }
        out.append(if (classes.isEmpty()) "Không thấy (hoặc không đọc được ${jars.size} tệp jar)." else classes.joinToString("\n\n") { it.replace(".", ". ") })
        head("Hàm trong các lớp hiển thị")
        val owners = listOf("android.view.View", "android.view.ViewRootImpl", "android.view.Surface", "android.view.SurfaceControl",
            "android.view.Window", "android.app.Activity", "android.view.WindowManagerGlobal", "android.view.Display",
            "android.view.ThreadedRenderer", "android.os.PowerManager") + classes.map { it.substringBefore(" (") }.take(12)
        var any = false
        for (o in owners) {
            val cls = try { Class.forName(o) } catch (_: Throwable) { null } ?: continue
            val ms = try { cls.declaredMethods.toList() } catch (_: Throwable) { emptyList() }
            val hit = ms.filter { o in classes.map { c -> c.substringBefore(" (") } || WORDS.containsMatchIn(it.name) }
                .map { m -> m.name + "(" + m.parameterTypes.joinToString(", ") { p -> p.simpleName } + ")" }.distinct().take(40)
            if (hit.isNotEmpty()) {
                any = true
                out.append(o.substringAfterLast('.')).append(": ").append(hit.joinToString(" · ")).append("\n\n")
            }
        }
        if (!any) out.append("Không thấy.")
        head("Dịch vụ hệ thống")
        val services = try {
            @Suppress("UNCHECKED_CAST")
            (Class.forName("android.os.ServiceManager").getMethod("listServices").invoke(null) as Array<String>).toList()
        } catch (_: Throwable) { emptyList() }
        val sHit = services.filter { WORDS.containsMatchIn(it) || it.contains("display", true) }
        out.append(if (sHit.isEmpty()) "Không thấy (đọc được ${services.size} dịch vụ)." else sHit.joinToString(" · "))
        head("Thuộc tính hệ thống")
        val props = try {
            val p = Runtime.getRuntime().exec(arrayOf("getprop"))
            p.inputStream.bufferedReader().readLines().also { p.destroy() }
        } catch (_: Throwable) { emptyList() }
        val pHit = props.filter { WORDS.containsMatchIn(it) }.take(40)
        out.append(if (pHit.isEmpty()) "Không thấy (đọc được ${props.size} dòng)." else pHit.joinToString("\n\n"))
        return out.toString()
    }

    @Synchronized
    private fun probe() {
        if (kind.isNotEmpty()) return
        exempt()
        kind = try {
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
