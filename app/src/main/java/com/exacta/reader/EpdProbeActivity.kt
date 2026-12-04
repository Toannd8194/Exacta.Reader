package com.exacta.reader

import android.os.Environment
import com.exacta.reader.ui.Epd
import com.exacta.reader.ui.PagedTextActivity
import java.io.File

/**
 * 5.2.3: what the firmware offers for e-ink (no adb on the iReader). 5.2.4: the screen keeps to a short summary;
 * everything goes to ExactaReader/do-eink.txt, to copy to a computer instead of photographing pages.
 */
class EpdProbeActivity : PagedTextActivity() {
    override fun title() = "Dò màn e-ink"
    override fun asset() = ""
    override fun text(): String {
        val f = Epd.gather()
        val file = try {
            File(Environment.getExternalStorageDirectory(), "ExactaReader/do-eink.txt").apply {
                parentFile?.mkdirs()
                writeText(Epd.full(f))
            }.let { "ExactaReader/do-eink.txt" }
        } catch (_: Exception) {
            try {
                File(getExternalFilesDir(null), "do-eink.txt").apply { writeText(Epd.full(f)) }.absolutePath
            } catch (_: Exception) { null }
        }
        return Epd.short(f, file)
    }
}
