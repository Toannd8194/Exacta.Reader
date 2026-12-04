package com.exacta.reader

import android.graphics.Canvas
import android.graphics.RectF
import android.os.Environment
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.exacta.reader.data.BookCss
import com.exacta.reader.data.Library
import com.exacta.reader.data.Store
import com.exacta.reader.game.ThoiThan
import com.exacta.reader.ui.Epd
import com.exacta.reader.ui.HomeView
import com.exacta.reader.ui.Hits
import com.exacta.reader.ui.Ink
import com.exacta.reader.ui.TabActivity
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Cài đặt, in four tabs, each one page: the look (two sub-tabs: Màn hình and E-ink), the cultivation, the library
 * (two sub-tabs: Sách and Font chữ), and about the app (sync with the X4C, backup and restore). The birthday is set
 * in Tu vi (6.1.1). The settings of the page itself live in the reader (tap the middle of a page). Each row shows its value; tapping it offers the choices.
 */
class SettingsActivity : TabActivity() {
    override fun title() = "Cài đặt"
    override fun tabs() = listOf("Giao diện", "Tu tiên", "Thư viện", "Thông tin")

    /** 6.1.1: the sub-tab of Giao diện (0 Màn hình, 1 E-ink) and of Thư viện (0 Sách, 1 Font chữ). */
    var lookSub = 0
    var libSub = 0

    private class Row(val title: String, val value: String, val action: (() -> Unit)?)

    /** A list of choices in a dialog; `onPick` gets the index. */
    private fun choose(title: String, items: List<String>, current: Int, onPick: (Int) -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setSingleChoiceItems(items.toTypedArray(), current) { d, which ->
                onPick(which)
                Store.touch()
                d.dismiss()
                refresh()
            }
            .setNegativeButton("Thôi", null)
            .show()
    }

    private fun onOff(v: Boolean) = if (v) "Bật" else "Tắt"

    private val sizes = listOf(0.85 to "Nhỏ", 1.0 to "Vừa", 1.15 to "Lớn", 1.3 to "Rất lớn")
    private val goals = listOf(0, 15, 30, 45, 60, 90, 120)
    private val idles = listOf(2, 3, 5, 10)
    private val sorts = listOf("Đọc gần đây", "Tên sách", "Tác giả")

    private fun pct(v: Double) = "${(v * 100 + 0.5).toInt()}%"
    private fun num(v: Double) = String.format(Locale.US, "%.1f", v).replace('.', ',')

    private fun rows(tab: Int): List<Row> = when (tab) {
        0 -> if (lookSub == 1) einkRows() else {
            val at = sizes.indexOfFirst { abs(it.first - Store.uiScale) < 0.01 }.coerceAtLeast(0)
            val style = Store.homeStyle.coerceIn(0, HomeView.STYLES.size - 1)
            listOf(
                Row("Kiểu Home", HomeView.STYLES[style] + " · " + HomeView.STYLE_NOTES[style]) {
                    choose("Kiểu Home", HomeView.STYLES.mapIndexed { i, s -> "$s\n${HomeView.STYLE_NOTES[i]}" }, style) { Store.homeStyle = it }
                },
                Row("Cỡ giao diện", sizes[at].second + " · chữ và khung của mọi màn, không đổi chữ trong sách") {
                    choose("Cỡ giao diện", sizes.map { it.second }, at) {
                        Store.uiScale = sizes[it].first
                        Store.save()
                        recreate()
                    }
                },
                Row("Giữa thanh trên Home", HOME_CENTRE[Store.homeCentre.coerceIn(0, 1)]) {
                    choose("Giữa thanh trên Home", HOME_CENTRE, Store.homeCentre) { Store.homeCentre = it }
                },
                Row("Câu nói trên Home", onOff(Store.showProverb) + " · một câu tục ngữ đổi mỗi lần về Home") {
                    Store.showProverb = !Store.showProverb
                    Store.touch()
                },
                Row("Đồng hồ khi đọc", ThoiThan.CLOCK_STYLES[Store.clockStyle.coerceIn(0, 2)] + " · " + ThoiThan.clockText(java.time.LocalTime.now())) {
                    choose("Đồng hồ khi đọc", ThoiThan.CLOCK_STYLES.mapIndexed { i, s -> s + " · " + ThoiThan.clockText(java.time.LocalTime.now(), i) }, Store.clockStyle) { Store.clockStyle = it }
                },
            )
        }
        1 -> {
            listOf(
                Row("Mục tiêu đọc mỗi ngày", if (Store.dailyGoal > 0) "${Store.dailyGoal} phút · Home hiện số phút còn thiếu" else "Không đặt") {
                    choose("Mục tiêu đọc mỗi ngày", goals.map { if (it == 0) "Không đặt" else "$it phút" }, goals.indexOf(Store.dailyGoal)) { Store.dailyGoal = goals[it] }
                },
                Row("Nhịp đọc đo được", (if (Store.pace() > 0) "${Store.pace()} chữ một phút" else "Chưa đủ 10 phút đọc") +
                    (if (Store.pageTurns >= 20) " · trung bình ${Store.pageWords / Store.pageTurns} chữ một trang" else "") +
                    " · đếm theo chữ thật của trang, theo cỡ chữ và lề đang dùng", null),
                Row("Ngừng tính giờ đọc sau", "${Store.idleMinutes} phút không chạm màn hình") {
                    choose("Ngừng tính giờ đọc sau", idles.map { "$it phút không chạm" }, idles.indexOf(Store.idleMinutes)) { Store.idleMinutes = idles[it] }
                },
                Row("Tĩnh tâm khi đọc", if (Store.tinhTam) "Bật · đang đọc không hiện gì của trò tu tiên; mọi thứ vẫn tính, xem lại ở Home" else "Tắt · chân trang và kỳ ngộ hiện khi đọc") {
                    Store.tinhTam = !Store.tinhTam
                    Store.touch()
                },
                Row("Báo kỳ ngộ bằng khung nổi", if (Store.kyNgoPopup) "Bật · hiện ở Home; khi đọc chỉ ghi ở chân trang, đóng sách thì gom vào bảng tóm tắt" else "Tắt · chỉ ghi ở chân trang, bảng tóm tắt và Niên kỷ") {
                    Store.kyNgoPopup = !Store.kyNgoPopup
                    Store.touch()
                },
                Row("Chế độ tu", if (Store.chanTu) "Chân Tu · thọ nguyên là thật, cạn là tọa hóa, chuyển thế" else "Tùy Duyên · thọ nguyên chỉ là cảm giác thời gian") { modeDialog() },
                Row("Luật tu tiên", "Cảnh giới, thiên kiếp, bí cảnh, pháp bảo, đạo hiệu") { showRules() },
            )
        }
        2 -> if (libSub == 0) listOf(
            Row("Quét lại thẻ nhớ", "Tìm sách EPUB mới (5 tầng thư mục, bỏ qua Android/)") { rescan() },
            Row("Xếp tab Tất cả theo", sorts[Store.librarySort.coerceIn(0, 2)]) {
                choose("Xếp tab Tất cả theo", sorts, Store.librarySort) { Store.librarySort = it }
            },
            Row("Làm mới bìa sách", "Xóa ảnh bìa đã lưu, lấy lại từ sách khi mở Thư viện") {
                File(filesDir, "covers").deleteRecursively()
                Store.books.values.forEach { it.cover = "" }
                Store.touch()
                toast("Đã xóa ảnh bìa; Thư viện sẽ lấy lại")
            },
            Row("Đếm lại số chữ", "Đếm lại độ dài mọi cuốn khi mở Thư viện (không đổi tu vi)") {
                Store.books.values.forEach { it.words = -1 }
                Store.touch()
                toast("Thư viện sẽ đếm lại")
            },
        ) else listOf(
            // 5.2.8: adding a font, from here: a file picked, or the fonts folder read again.
            Row("Thêm font", "Chọn tệp .ttf/.otf trong máy (chọn được nhiều tệp, vd. Bookerly và Bookerly Bold)") { addFonts() },
            Row("Thư mục font", "Bộ nhớ máy › ExactaReader › fonts: chép tệp vào đây (qua cáp USB), chạm để nhận ngay") {
                val n = runCatching { BookCss.importFromStorage() }.getOrDefault(0)
                toast(if (n > 0) "Đã nhận $n tệp font" else "Không có font mới trong ExactaReader/fonts")
            },
            BookCss.userFonts().let { fonts ->
                Row("Font đã có · ${fonts.size}", if (fonts.isEmpty()) "Chưa có" else fonts.joinToString(" · ") { it.family } + " · chạm để gỡ") {
                    if (fonts.isNotEmpty()) choose("Gỡ font nào?", fonts.map { it.family }, -1) { i -> BookCss.removeFamily(fonts[i].family) }
                }
            },
        )
        else -> listOf(
                Row("Đồng bộ X4C", "Nhập mã ngày, mã tuần từ X4C; xem mã ấn tín để gõ vào X4C") { startActivity(android.content.Intent(this, DongBoActivity::class.java)) },
                Row("Biên niên phát triển", "Từ Exacta.OS trên Xteink X4 · ${BienNienActivity.COUNT} thế hệ, nay là ${BienNienActivity.CURRENT}") { startActivity(android.content.Intent(this, BienNienActivity::class.java)) },
                Row("Sao lưu dữ liệu", "Chép tiến độ, tu vi, pháp bảo, đạo hiệu vào ExactaReader/backup") { backup() },
                Row("Khôi phục từ bản sao lưu", "Thay toàn bộ dữ liệu bằng một bản sao lưu") { restore() },
        )
    }

    /** 5.2.8 E-ink tab, 6.1.1 the E-ink sub-tab of Giao diện: Khử răng cưa, Làm tươi mực and the screen probe. */
    private fun einkRows() = listOf(
        Row("Khử răng cưa", Ink.AA_NAMES[Store.khuRang] + " · " + Ink.AA_NOTES[Store.khuRang]) {
            choose("Khử răng cưa", Ink.AA_NAMES.mapIndexed { i, s -> s + " · " + Ink.AA_NOTES[i] }, Store.khuRang) {
                Store.khuRang = it
                Store.save()
                recreate()
            }
        },
        Row("Làm tươi mực e-ink", Epd.NAMES[Store.epd] + " · " + Epd.NOTES[Store.epd]) {
            choose("Làm tươi mực e-ink", Epd.NAMES.mapIndexed { i, s -> s + " · " + Epd.NOTES[i] }, Store.epd) { Store.epd = it; Epd.tune(this) }
        },
        Row("Màn e-ink · " + Epd.platform(), Epd.device() + " · chạm để dò") { startActivity(android.content.Intent(this, EpdProbeActivity::class.java)) },
    )

    override fun content(c: Canvas, k: Ink, area0: RectF, tab: Int, page: Int, hits: Hits): Int {
        val u = k.u
        var area = area0
        // 6.1.1: Giao diện and Thư viện open on two sub-tabs each.
        if (tab == 0 || tab == 2) {
            val bh = 50 * u
            val half = (area.width() - 12 * u) / 2
            val sub = if (tab == 0) lookSub else libSub
            (if (tab == 0) listOf("Màn hình", "E-ink") else listOf("Sách", "Font chữ")).forEachIndexed { i, s ->
                val r = RectF(area.left + i * (half + 12 * u), area.top, area.left + i * (half + 12 * u) + half, area.top + bh)
                k.button(c, r, s, k.ui10Bold, selected = i == sub)
                if (i != sub) hits.add(r) {
                    if (tab == 0) lookSub = i else libSub = i
                    this.page = 0
                    refresh()
                }
            }
            area = RectF(area.left, area.top + bh + 16 * u, area.right, area.bottom)
        }
        val rows = rows(tab)
        var top = area.top
        // 5.2.3: one card heads the about tab: the logo on the left; the name, version and a few words on the house
        // on the right.
        val pad = 18 * u
        val s = 112 * u
        val textW = area.width() - 2 * pad - s - pad
        val intro = if (tab == 3) k.wrap(INTRO, textW, k.small, 9) else emptyList()
        val textH = k.lineH(k.ui10Bold) + k.lineH(k.smallBold) + 8 * u + intro.size * k.lineH(k.small)
        val logoH = if (tab == 3) maxOf(s, textH) + 2 * pad + 10 * u else 0f
        if (tab == 3 && page == 0) {
            val card = RectF(area.left, top, area.right, top + logoH - 10 * u)
            k.card(c, card)
            k.logo(c, card.left + pad, card.centerY() - s / 2, s)
            val tx = card.left + pad + s + pad
            var ty = card.centerY() - textH / 2
            k.text(c, "Tiên Thư Các ${BuildConfigInfo.VERSION}", tx, ty, k.ui10Bold); ty += k.lineH(k.ui10Bold)
            k.text(c, BienNienActivity.CURRENT, tx, ty, k.smallBold); ty += k.lineH(k.smallBold) + 8 * u
            for (l in intro) { k.text(c, l, tx, ty, k.small); ty += k.lineH(k.small) }
            top += logoH
        }
        val gap = 10 * u
        // 6.1.1: rows close up a little (to 72) rather than leave one row alone on a second page.
        val fitH = (area.bottom - area.top - logoH + gap) / rows.size.coerceAtLeast(1) - gap
        val rowH = if (fitH < 84 * u && fitH >= 72 * u) fitH else 84 * u
        val perFirst = ((area.bottom - area.top - logoH + gap) / (rowH + gap)).toInt().coerceAtLeast(1)
        val perRest = ((area.bottom - area.top + gap) / (rowH + gap)).toInt().coerceAtLeast(1)
        val from = if (page == 0) 0 else perFirst + (page - 1) * perRest
        var y = top
        for (row in rows.drop(from).take(if (page == 0) perFirst else perRest)) {
            val r = RectF(area.left, y, area.right, y + rowH)
            k.card(c, r)
            val pad = 20 * u
            val tw = r.width() - 2 * pad - if (row.action != null) 30 * u else 0f
            val ty = r.top + (rowH - 84 * u) / 2 + 14 * u
            k.text(c, k.fit(row.title, tw, k.ui10Bold), r.left + pad, ty, k.ui10Bold)
            val vy = ty + 4 * u + k.lineH(k.ui10Bold)
            k.line(c, row.value, r.left + pad, vy, tw, k.small)
            if (row.action != null) {
                k.right(c, "›", r.right - pad, r.centerY() - k.lineH(k.big) / 2, k.big)
                hits.add(r) {
                    row.action.invoke()
                    refresh()
                }
            }
            y += rowH + gap
        }
        return if (rows.size <= perFirst) 1 else 1 + (rows.size - perFirst + perRest - 1) / perRest
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    companion object {
        val HOME_CENTRE = listOf("Đạo hiệu (khi chưa có: ngày âm lịch)", "Ngày dương và âm lịch")
        const val INTRO = "Tiên Thư Các là gác sách dành cho người đọc trên máy e-ink. Mỗi trang sách đọc xong hóa thành linh khí: " +
            "chữ tích thành tu vi, ngày đọc đều đặn thành đạo tâm, buổi đọc dài thành cơ duyên. Từ Luyện Khí lên Hỗn Độn, " +
            "mọi cảnh giới đều do chính việc đọc mở ra. Sách vẫn là chủ, trò tu tiên chỉ là người bạn đồng hành."
    }

    /** 5.2.8: fonts picked from the device, several at once, copied into the app's fonts. */
    private val pickFonts = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNullOrEmpty()) return@registerForActivityResult
        lifecycleScope.launch {
            val n = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                uris.count { uri ->
                    val display = contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                        if (it.moveToFirst()) it.getString(0) else null
                    } ?: return@count false
                    if (!BookCss.isFont(display)) return@count false
                    BookCss.importFile(display) { target -> contentResolver.openInputStream(uri)?.use { i -> target.outputStream().use { i.copyTo(it) } } }
                    true
                }
            }
            toast(if (n > 0) "Đã thêm $n tệp font; chọn ở tab Chữ khi đọc" else "Chỉ nhận tệp .ttf hoặc .otf")
            refresh()
        }
    }

    private fun addFonts() {
        try {
            pickFonts.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream", "*/*"))
        } catch (e: Exception) {
            toast("Máy không mở được trình chọn tệp; hãy chép font vào ExactaReader/fonts")
        }
    }

    private fun rescan() {
        lifecycleScope.launch {
            val files = Library.scan()
            files.forEach { Store.book(it.absolutePath) }
            Store.touch()
            Store.save()
            toast("Tìm thấy ${files.size} cuốn EPUB")
        }
    }

    private fun backupDir() = File(Environment.getExternalStorageDirectory(), "ExactaReader/backup")

    private fun backup() {
        try {
            val name = "exacta-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".json"
            Store.backup(File(backupDir(), name))
            toast("Đã sao lưu: ExactaReader/backup/$name")
        } catch (e: Exception) {
            ExactaApp.log("backup: $e")
            toast("Không sao lưu được (cần quyền đọc thẻ nhớ)")
        }
    }

    private fun restore() {
        val files = backupDir().listFiles { f -> f.name.endsWith(".json") }?.sortedByDescending { it.name } ?: emptyList()
        if (files.isEmpty()) {
            toast("Chưa có bản sao lưu trong ExactaReader/backup")
            return
        }
        choose("Khôi phục bản nào?", files.map { it.name }, -1) { i ->
            AlertDialog.Builder(this)
                .setTitle("Khôi phục ${files[i].name}?")
                .setMessage("Dữ liệu hiện tại (tiến độ, tu vi, pháp bảo, đạo hiệu) sẽ bị thay bằng bản này. Nên sao lưu trước.")
                .setPositiveButton("Khôi phục") { _, _ ->
                    toast(if (Store.restore(files[i])) "Đã khôi phục" else "Không đọc được bản sao lưu")
                    refresh()
                }
                .setNegativeButton("Thôi", null)
                .show()
        }
    }

    private fun showRules() = startActivity(android.content.Intent(this, LuatActivity::class.java))

    /** Tùy Duyên and Chân Tu: the choice is asked twice for Chân Tu. */
    private fun modeDialog() {
        if (Store.chanTu) {
            androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Về Tùy Duyên?")
                .setMessage("Thọ nguyên thôi là thật; cạn cũng không tọa hóa. Đổi lại được bất cứ lúc nào.")
                .setPositiveButton("Về Tùy Duyên") { _, _ -> Store.chanTu = false; Store.touch(); refresh() }
                .setNegativeButton("Giữ Chân Tu", null).show()
            return
        }
        androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Bước vào Chân Tu?")
            .setMessage("Mỗi ngày là một năm; mỗi cảnh giới một hạn thọ nguyên (Luyện Khí 120 năm, Trúc Cơ 250, Kim Đan 500, Nguyên Anh 1.000…). " +
                "Cạn hạn mà chưa lên cảnh giới mới là tọa hóa: chuyển thế, tu lại từ Luyện Khí, nhanh gấp rưỡi tới cảnh giới kiếp trước. " +
                "Pháp bảo, đạo hiệu, Niên kỷ, chữ đã đọc vẫn giữ. Nếu thọ nguyên đã quá nửa, được trả về một nửa.")
            .setPositiveButton("Bước vào Chân Tu") { _, _ -> com.exacta.reader.data.DoKiep.chanTuOn(); refresh() }
            .setNegativeButton("Ở Tùy Duyên", null).show()
    }
}
