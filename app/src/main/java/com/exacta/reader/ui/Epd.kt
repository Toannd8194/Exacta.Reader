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

    @Synchronized
    private fun probe() {
        if (kind.isNotEmpty()) return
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
