package com.exacta.reader

import com.exacta.reader.ui.PagedTextActivity

/** 5.1 Luật tu tiên: the rules of the road in pages turned like a book (the old popup scrolled). */
class LuatActivity : PagedTextActivity() {
    override fun title() = "Luật Tu Tiên"
    override fun asset() = "text/luat-tu-tien.txt"
}
