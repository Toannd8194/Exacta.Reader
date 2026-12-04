package com.exacta.reader

import com.exacta.reader.ui.Epd
import com.exacta.reader.ui.PagedTextActivity

/** 5.2.3: what the firmware offers for e-ink, in pages, for the reader to photograph (no adb on the iReader). */
class EpdProbeActivity : PagedTextActivity() {
    override fun title() = "Dò màn e-ink"
    override fun asset() = ""
    override fun text() = Epd.report(this)
}
