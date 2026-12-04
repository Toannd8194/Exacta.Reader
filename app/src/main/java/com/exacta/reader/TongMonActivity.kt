package com.exacta.reader

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.exacta.reader.data.DaoPhap
import com.exacta.reader.data.Store
import com.exacta.reader.data.TongMon
import com.exacta.reader.game.Realm
import com.exacta.reader.ui.Hits
import com.exacta.reader.ui.Ink
import com.exacta.reader.ui.TabActivity
import java.time.LocalDate

/**
 * 2.3 Tông môn, in tabs. 5.2: inside a sect the screen is the sect itself: Đại điện (the sect and one's place in it),
 * Tranh cử (the nine ranks and the election), Nhiệm vụ, Bảo khố, Bí truyền (the sect's own art), Đại bỉ. Outside,
 * the sects that would take the cultivator, and the tán tu's own ways.
 */
class TongMonActivity : TabActivity() {
    override fun title() = if (TongMon.joined()) TongMon.SECTS[TongMon.sect].name else "Tông Môn"
    override fun right() = if (TongMon.joined()) "${TongMon.RANKS[TongMon.rank()]} · ${TongMon.gongs} cống hiến" else if (TongMon.hunted()) "Phản đồ" else "Tán tu"
    // 5.2.3: outside a sect the cultivator simply is a tán tu: one page, no tabs; the sects that would take them
    // open from a small button (or come with a letter of recruitment).
    override fun tabs() = if (TongMon.joined()) listOf("Đại điện", "Tranh cử", "Nhiệm vụ", "Bảo khố", "Bí truyền", "Đại bỉ") else listOf("Tán tu")
    override fun titleInfo(): (() -> Unit) = { waysDialog() }
    internal var picking = false
    private val NL = System.lineSeparator()

    /** What each way gives: in a sect, and as a tán tu. */
    private fun waysDialog() {
        val sectPerk = if (TongMon.joined()) "Ưu đãi riêng của ${TongMon.SECTS[TongMon.sect].name}: ${TongMon.SECTS[TongMon.sect].perk}." else "Mỗi tông một ưu đãi riêng theo đường tu của tông."
        val msg = (listOf(
            "VÀO TÔNG",
            "• $sectPerk",
            "• Bổng ngày và bổng tuần, tăng theo chức.",
            "• Chín bậc từ Ngoại môn tới Tông chủ, lên bằng tranh cử theo một trong ba đường: Công lao, Tỷ thí, Nhân vọng.",
            "• Nhiệm vụ tuần, đại bỉ mỗi quý, đọc trọn sách: lập cống hiến.",
            "• Bảo khố đổi cống hiến lấy ngọc giản, đan phương, khoáng thạch; từ Chân truyền được giảm giá, tới Tông chủ giảm 20%.",
            "• Trấn tông bí truyền ba tầng, chồng thêm lên ưu đãi của tông.",
            "• Đổi lại: bỏ tông là phản tông, mất hết và bị phạt, chức càng cao phạt càng nặng.",
            "",
            "TÁN TU",
        ) + TongMon.TAN_TU_PERKS.map { "• $it." } + listOf(
            "• Thỉnh thoảng có tông gửi thư chiêu mộ: nhận thư thì vào tông kèm ${TongMon.INVITE_GONG} cống hiến.",
            "• Đổi lại: không Bảo khố, bí truyền, Tàng Kinh từ tầng 4.",
        )).joinToString(NL)
        AlertDialog.Builder(this).setTitle("Lợi ích của từng đường").setMessage(msg).setPositiveButton("Đã hiểu", null).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Store.checkRealm()
        super.onCreate(savedInstanceState)
    }

    override fun content(c: Canvas, k: Ink, area: RectF, tab: Int, page: Int, hits: Hits): Int {
        if (!TongMon.joined()) return if (picking) choose(c, k, area, hits) else tanTu(c, k, area, hits)
        return when (tab) {
            0 -> sect(c, k, area, hits)
            1 -> election(c, k, area, page, hits)
            2 -> tasks(c, k, area, hits)
            3 -> vault(c, k, area, page, hits)
            4 -> biTruyen(c, k, area, hits)
            else -> contest(c, k, area)
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun para(c: Canvas, k: Ink, s: String, x: Float, y: Float, w: Float, p: Paint, max: Int = 3): Float {
        var yy = y
        for (l in k.wrap(s, w, p, max)) {
            k.text(c, l, x, yy, p)
            yy += k.lineH(p)
        }
        return yy
    }

    /** A card with a title, a tag, lines under it and a button on the right. */
    private fun row(c: Canvas, k: Ink, r: RectF, title: String, tag: String, lines: List<String>, button: String?, enabled: Boolean, hits: Hits, onTap: () -> Unit) {
        val u = k.u
        val pad = 14 * u
        k.card(c, r)
        val bw = if (button != null) 170 * u else 0f
        val tw = r.width() - 2 * pad - (if (bw > 0) bw + pad else 0f)
        var y = r.top + pad
        val tagW = if (tag.isNotEmpty()) k.smallBold.measureText(tag) + 12 * u else 0f
        k.text(c, k.fit(title, tw - tagW, k.ui10Bold), r.left + pad, y, k.ui10Bold)
        if (tag.isNotEmpty()) k.right(c, tag, r.left + pad + tw, y + (k.lineH(k.ui10Bold) - k.lineH(k.smallBold)) / 2, k.smallBold)
        y += k.lineH(k.ui10Bold) + 2 * u
        for (l in lines) {
            if (y + k.lineH(k.small) > r.bottom - pad / 2) break
            y = para(c, k, l, r.left + pad, y, tw, k.small, 2)
        }
        if (button != null) {
            val b = RectF(r.right - pad - bw, r.centerY() - 24 * u, r.right - pad, r.centerY() + 24 * u)
            k.button(c, b, button, k.smallBold, enabled = enabled)
            if (enabled) hits.add(b) { onTap() }
        }
    }

    // --- Not in a sect yet: the sects that would take the cultivator ---------------------------------------

    /** A sect in two lines: the name and its line, then what it asks (or its text). */
    private fun sectCard(c: Canvas, k: Ink, r: RectF, i: Int, best: Boolean, hits: Hits) {
        val u = k.u
        val s = TongMon.SECTS[i]
        val pad = 14 * u
        k.card(c, r, selected = best)
        val tag = s.way + if (best) " · hợp nhất" else ""
        k.right(c, tag, r.right - pad, r.top + pad + (k.lineH(k.ui10Bold) - k.lineH(k.smallBold)) / 2, k.smallBold)
        k.line(c, s.name, r.left + pad, r.top + pad, r.width() - 2 * pad - k.smallBold.measureText(tag) - 10 * u, k.ui10Bold)
        val asks = s.reqs.joinToString(" · ") { TongMon.reqText(s, it).first }.ifEmpty { "Cửa mở cho mọi tán tu" }
        k.line(c, asks, r.left + pad, r.top + pad + k.lineH(k.ui10Bold) + 4 * u, r.width() - 2 * pad, k.small)
        hits.add(r) { joinDialog(i) }
    }

    private fun choose(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val list = if (DaoPhap.awakened() && !TongMon.banned()) TongMon.choices() else emptyList()
        var y = k.section(c, a.left, a.top, a.width(), "${TongMon.openCount()}/36 TÔNG MỞ CỬA · ${list.size} TÔNG CHỊU NHẬN")
        val later = TongMon.nextOpening()?.let { (r, n) -> " Thêm $n tông mở cửa khi tới ${Realm.baseName(r)}." } ?: ""
        val intro = when {
            !DaoPhap.awakened() -> "Linh căn thức tỉnh (Luyện Khí trung kỳ) thì các tông mới nhận đệ tử. Trước đó, đạo hữu là tán tu.$later"
            TongMon.banned() -> "${TongMon.lastLeave}. Tiếng phản đồ còn vang: tới ${date(TongMon.banUntil)} không tông nào nhận.$later"
            else -> "Tông môn mở cửa dần theo cảnh giới, và không phải tông nào cũng nhận: mỗi lúc chỉ ${TongMon.choiceCount()} tông hợp tư chất nhất chịu nhận.$later Chạm một tông để xem."
        }
        y = para(c, k, intro, a.left, y, a.width(), small, 4) + 10 * u
        val gap = 8 * u
        val h = minOf(2 * 14 * u + k.lineH(k.ui10Bold) + 4 * u + k.lineH(small), (a.bottom - y - (list.size - 1) * gap) / list.size.coerceAtLeast(1))
        val back = RectF(a.right - 200 * u, a.bottom - 48 * u, a.right, a.bottom)
        for ((n, i) in list.withIndex()) {
            if (y + h > back.top - gap + u) break
            sectCard(c, k, RectF(a.left, y, a.right, y + h), i, n == 0, hits)
            y += h + gap
        }
        k.button(c, back, "‹ Về tán tu", k.smallBold)
        hits.add(back) { picking = false; refresh() }
        return 1
    }

    private fun joinDialog(i: Int) {
        val s = TongMon.SECTS[i]
        val asks = s.reqs.joinToString("\n") { TongMon.reqText(s, it).let { (t, ok) -> (if (ok) "✓ " else "✗ ") + t } }.ifEmpty { "Không đòi gì." }
        val d = AlertDialog.Builder(this)
            .setTitle("Bái nhập ${s.name}?")
            .setMessage("${s.text}\n\nĐường tu: ${s.way}. Ưu đãi: ${s.perk}.\n\nTông đòi:\n$asks\n\n" +
                "Trong tông có chín bậc, từ Ngoại môn tới Tông chủ, lên bậc bằng tranh cử; có Bảo khố, bí truyền của tông, bổng ngày và bổng tuần. " +
                "Vào tông thì mất ưu đãi tán tu. Bỏ tông là phản tông: mất hết, bị phạt, chức càng cao phạt càng nặng.")
        if (TongMon.canJoin()) d.setPositiveButton("Bái nhập") { _, _ ->
            if (TongMon.join(i)) {
                toast("Đã bái nhập ${s.name}")
                picking = false
                selectTab(0)
            }
            refresh()
        }
        d.setNegativeButton("Suy nghĩ thêm", null).show()
    }

    // --- The sect ---------------------------------------------------------------------------------------

    private fun sect(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val pad = 18 * u
        val s = TongMon.SECTS[TongMon.sect]
        val rank = TongMon.rank()
        val head = RectF(a.left, a.top, a.right, a.top + 2 * pad + 64 * u + 3 * sl + 10 * u)
        k.card(c, head)
        k.icon(c, "tongmon", head.left + pad, head.top + pad, 64 * u)
        val tx = head.left + 2 * pad + 64 * u
        val tw = head.right - pad - tx
        k.text(c, k.fit(s.name, tw, k.ui12Bold), tx, head.top + pad, k.ui12Bold)
        k.text(c, k.fit("${TongMon.RANKS[rank]} · ${s.way} · nhập môn ${date(TongMon.joinDay)} · ${TongMon.daysIn()} ngày", tw, sb), tx, head.top + pad + k.lineH(k.ui12Bold) + 4 * u, sb)
        para(c, k, "Ưu đãi: ${s.perk}", head.left + pad, head.top + pad + 64 * u + 10 * u, head.width() - 2 * pad, small, 3)
        var y = head.bottom + 16 * u

        y = k.section(c, a.left, y, a.width(), "CỐNG HIẾN VÀ THÂN PHẬN")
        k.pair(c, "Cống hiến đang có", "${TongMon.gongs}", a.left, y, a.width()); y += sl + 6 * u
        k.pair(c, "Cống hiến đã nhận", "${TongMon.gongsTotal}", a.left, y, a.width()); y += sl + 6 * u
        val next = when {
            rank >= TongMon.TOP -> "Đã là ${TongMon.RANKS[TongMon.TOP]}"
            TongMon.bid >= 0 -> "Đang tranh cử · ${TongMon.PATHS[TongMon.bidPath]}"
            TongMon.canStand() -> "Ghi danh được: thẻ Tranh cử"
            else -> TongMon.standNeeds().first()
        }
        k.pair(c, if (rank < TongMon.TOP) "Lên ${TongMon.RANKS[rank + 1]}" else "Chức vụ", next, a.left, y, a.width()); y += sl + 6 * u
        k.pair(c, "Bảo khố giảm giá theo chức", "${TongMon.DISCOUNT[rank]}%", a.left, y, a.width()); y += sl + 6 * u
        k.pair(c, "Bổng ngày (đọc từ ${TongMon.DAILY_MINUTES} phút)", "${TongMon.stipend()} linh thạch · đã nhận ${TongMon.paidTotal}", a.left, y, a.width()); y += sl + 6 * u
        k.pair(c, "Bổng lộc tuần (xong cả ba nhiệm vụ)", "${TongMon.SALARY[rank]} linh thạch", a.left, y, a.width()); y += sl + 16 * u

        // The rival.
        y = k.section(c, a.left, y, a.width(), "ĐỐI THỦ ĐỒNG MÔN")
        val mine = Store.tuVi()
        val theirs = TongMon.rivalWords.toLong()
        val card = RectF(a.left, y, a.right, y + 2 * pad + k.lineH(k.ui10Bold) + 3 * sl)
        k.card(c, card, selected = mine > theirs)
        k.text(c, k.fit(TongMon.rivalName, card.width() - 2 * pad - 220 * u, k.ui10Bold), card.left + pad, card.top + pad, k.ui10Bold)
        k.right(c, TongMon.rivalRealm(), card.right - pad, card.top + pad + (k.lineH(k.ui10Bold) - sl) / 2, sb)
        var cy = card.top + pad + k.lineH(k.ui10Bold) + 2 * u
        k.text(c, "Tu vi ${Realm.van(theirs)} vạn · đạo hữu ${Realm.van(mine)} vạn", card.left + pad, cy, small); cy += sl
        val diff = mine - theirs
        k.text(c, if (diff >= 0) "Đạo hữu đang dẫn trước ${Realm.van(diff)} vạn" else "Còn kém ${Realm.van(-diff)} vạn", card.left + pad, cy, sb); cy += sl
        k.line(c, "Tu theo nhịp đọc 30 ngày của đạo hữu, nhanh hơn một phần mười.", card.left + pad, cy, card.width() - 2 * pad, small)
        y = card.bottom + 18 * u

        val b = RectF(a.left, a.bottom - 50 * u, a.right, a.bottom)
        k.button(c, b, "Phản tông (mất cống hiến, bị phạt)", sb)
        hits.add(b) { leaveDialog() }
        return 1
    }

    private fun leaveDialog() {
        val s = TongMon.SECTS[TongMon.sect]
        AlertDialog.Builder(this)
            .setTitle("Phản xuất ${s.name}?")
            .setMessage("Phản đồ phải trả giá, chức càng cao càng nặng:\n• mất toàn bộ ${TongMon.gongsTotal} cống hiến, chức ${TongMon.RANKS[TongMon.rank()]} và bí truyền\n" +
                "• tông truy thu ${TongMon.finePercent()}% linh thạch: ${TongMon.fine()} linh thạch\n• tâm ma +${TongMon.leaveTamMa()}\n" +
                "• ${TongMon.banDays()} ngày không tông nào nhận; ${s.name} không bao giờ nhận lại\n" +
                "• bị truy nã ${TongMon.huntDays()} ngày: chưa được hưởng ưu đãi tán tu\n• ác nghiệp: nghiệp lực −10")
            .setPositiveButton("Phản tông") { _, _ ->
                if (TongMon.leave()) toast("Đã rời ${s.name}")
                selectTab(0)
                refresh()
            }
            .setNegativeButton("Ở lại", null)
            .show()
    }

    private fun date(d: Long) = if (d < 0) "–" else LocalDate.ofEpochDay(d).let { "${it.dayOfMonth}/${it.monthValue}/${it.year}" }

    // --- Weekly tasks -------------------------------------------------------------------------------------

    private fun tasks(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        var y = k.section(c, a.left, a.top, a.width(), "NHIỆM VỤ TUẦN NÀY")
        y = para(c, k, "Mỗi thứ Hai chấp sự đường giao ba việc. Xong việc nào nhận cống hiến việc đó; xong cả ba nhận thêm bổng lộc tuần. Hết tuần chưa nhận là mất.",
            a.left, y, a.width(), small, 3) + 12 * u
        val h = 2 * 14 * u + k.lineH(k.ui10Bold) + 2 * k.lineH(small) + 8 * u
        for ((i, t) in TongMon.tasks.withIndex()) {
            val task = TongMon.TASKS[t]
            val p = TongMon.progress(t)
            val shown = when (t) {
                1 -> "${p / 60} giờ ${p % 60} phút / 5 giờ"
                4, 11 -> "${Realm.van(p.toLong())} / ${Realm.van(task.goal.toLong())} vạn chữ"
                else -> "${minOf(p, task.goal)} / ${task.goal}"
            }
            val claimed = TongMon.claimed.getOrElse(i) { false }
            val (btn, ok) = when {
                claimed -> "Đã nhận" to false
                TongMon.done(i) -> "Nhận ${task.reward}" to true
                else -> "${task.reward} cống hiến" to false
            }
            row(c, k, RectF(a.left, y, a.right, y + h), task.text, if (TongMon.done(i)) "xong" else "", listOf(shown), btn, ok, hits) {
                if (TongMon.claim(i)) toast("Cống hiến +${task.reward}")
                refresh()
            }
            y += h + 10 * u
        }
        y += 8 * u
        val b = RectF(a.left, y, a.right, y + 56 * u)
        val salary = TongMon.SALARY[TongMon.rank()]
        k.button(c, b, when {
            TongMon.bonusClaimed -> "Đã nhận bổng lộc tuần này"
            TongMon.canClaimBonus() -> "Nhận bổng lộc: 50 cống hiến, $salary linh thạch"
            else -> "Bổng lộc tuần: xong và nhận cả ba nhiệm vụ"
        }, k.smallBold, enabled = TongMon.canClaimBonus())
        if (TongMon.canClaimBonus()) hits.add(b) {
            TongMon.claimBonus()
            toast("Bổng lộc: $salary linh thạch")
            refresh()
        }
        return 1
    }

    // --- Bảo khố ------------------------------------------------------------------------------------------

    private fun vault(c: Canvas, k: Ink, a: RectF, page: Int, hits: Hits): Int {
        val u = k.u
        val small = k.small
        var y = k.section(c, a.left, a.top, a.width(), "BẢO KHỐ · ${TongMon.gongs} CỐNG HIẾN")
        y = para(c, k, "Đổi cống hiến lấy ngọc giản, đan phương, khoáng thạch, linh mạch, linh thạch. Món cao cần thân phận cao; chức cao được giảm giá (${TongMon.DISCOUNT[TongMon.rank()]}%).", a.left, y, a.width(), small, 2) + 10 * u
        val wares = TongMon.wares()
        val h = 24 * u + k.lineH(k.ui10Bold) + 2 * u + k.lineH(small)
        val per = ((a.bottom - y) / (h + 8 * u)).toInt().coerceAtLeast(1)
        for ((j, w) in wares.withIndex().drop(page * per).take(per)) {
            val rankOk = TongMon.rank() >= w.minRank
            val btn = if (!rankOk) "Cần ${TongMon.RANKS[w.minRank].lowercase()}" else "Đổi · ${TongMon.priceOf(w)}"
            row(c, k, RectF(a.left, y, a.right, y + h), w.name, "", listOf(w.text), btn, TongMon.canBuy(j), hits) {
                val text = TongMon.buy(j)
                toast(text?.let { "Nhận $it" } ?: "Không đổi được lúc này")
                refresh()
            }
            y += h + 8 * u
        }
        return (wares.size + per - 1) / per
    }

    // --- Tranh cử -------------------------------------------------------------------------------------------

    private fun election(c: Canvas, k: Ink, a: RectF, page: Int, hits: Hits): Int {
        if (page == 1) return ladder(c, k, a)
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val rank = TongMon.rank()
        var y = k.section(c, a.left, a.top, a.width(), "TRANH CỬ · ĐANG LÀ ${TongMon.RANKS[rank].uppercase()}")
        y = para(c, k, "Mỗi bậc phải tranh mới có. Đủ cống hiến, đủ ngày ở tông, đủ cảnh giới thì ghi danh, chọn một trong ba đường; " +
            "kỳ tranh cử bảy ngày, đạt mục tiêu là đắc cử ngay. Thua thì nghỉ ${TongMon.REST_DAYS} ngày. Trang sau: chín bậc của tông.", a.left, y, a.width(), small, 4) + 12 * u
        when {
            rank >= TongMon.TOP -> {
                y = k.section(c, a.left, y, a.width(), "TÔNG CHỦ")
                y = para(c, k, "Đạo hữu đã đứng đầu ${TongMon.SECTS[TongMon.sect].name}: Bảo khố −${TongMon.DISCOUNT[rank]}%, bổng ngày ${TongMon.stipend()}, bổng tuần ${TongMon.SALARY[rank]} linh thạch.", a.left, y, a.width(), small, 3)
            }
            TongMon.bid >= 0 -> {
                val target = TongMon.bid
                y = k.section(c, a.left, y, a.width(), "TRANH ${TongMon.RANKS[target].uppercase()} · ĐƯỜNG ${TongMon.PATHS[TongMon.bidPath].uppercase()}")
                y = para(c, k, TongMon.PATH_NOTES[TongMon.bidPath].replaceFirstChar { it.uppercase() } + ".", a.left, y, a.width(), small, 2) + 8 * u
                val score = TongMon.bidScore()
                val goal = TongMon.bidGoal
                val shown = when (TongMon.bidPath) {
                    TongMon.P_CONG -> "$score / $goal cống hiến"
                    TongMon.P_VO -> "${Realm.van(score)} / ${Realm.van(goal)} vạn chữ"
                    else -> "$score / $goal ngày từ ${TongMon.ducMinutes()} phút"
                }
                k.pair(c, "Tới hôm nay", shown, a.left, y, a.width(), sb, sb); y += sl + 4 * u
                k.meter(c, a.left, y, a.width(), (score.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)); y += 26 * u
                k.pair(c, "Kỳ tranh cử", "${date(TongMon.bidStart)} – ${date(TongMon.bidEnd())} · còn ${(TongMon.bidEnd() - Store.today() + 1).coerceAtLeast(0)} ngày", a.left, y, a.width()); y += sl + 12 * u
                val b = RectF(a.left, a.bottom - 50 * u, a.right, a.bottom)
                k.button(c, b, "Rút lui (nghỉ ${TongMon.REST_DAYS} ngày)", sb)
                hits.add(b) {
                    AlertDialog.Builder(this).setTitle("Rút khỏi tranh cử?").setMessage("Không mất gì, nhưng ${TongMon.REST_DAYS} ngày sau mới ghi danh lại được.")
                        .setPositiveButton("Rút lui") { _, _ -> TongMon.withdraw(); refresh() }.setNegativeButton("Tranh tiếp", null).show()
                }
            }
            TongMon.canStand() -> {
                val target = rank + 1
                y = k.section(c, a.left, y, a.width(), "GHI DANH TRANH ${TongMon.RANKS[target].uppercase()}")
                val h = 2 * 14 * u + k.lineH(k.ui10Bold) + 3 * sl + 6 * u
                for (p in 0..2) {
                    val goal = TongMon.goalOf(p, target)
                    val goalText = when (p) {
                        TongMon.P_CONG -> "Mục tiêu: $goal cống hiến trong 7 ngày"
                        TongMon.P_VO -> "Mục tiêu: ${Realm.van(goal)} vạn chữ trong 7 ngày"
                        else -> "Mục tiêu: $goal ngày đọc từ ${TongMon.ducMinutes(target)} phút trong 7 ngày"
                    }
                    row(c, k, RectF(a.left, y, a.right, y + h), "Đường ${TongMon.PATHS[p]}", "", listOf(goalText, TongMon.PATH_NOTES[p]), "Ghi danh", true, hits) {
                        if (TongMon.stand(p)) toast("Đã ghi danh tranh ${TongMon.RANKS[target]}")
                        refresh()
                    }
                    y += h + 8 * u
                }
            }
            else -> {
                y = k.section(c, a.left, y, a.width(), "TỚI ${TongMon.RANKS[rank + 1].uppercase()} CÒN THIẾU")
                for (l in TongMon.standNeeds()) { k.text(c, k.fit("• $l", a.width(), small), a.left, y, small); y += sl + 4 * u }
            }
        }
        if (TongMon.lastElection.isNotEmpty() && TongMon.bid < 0) {
            y += 10 * u
            para(c, k, "Lần trước: ${TongMon.lastElection}.", a.left, y, a.width(), small, 2)
        }
        return 2
    }

    /** The nine ranks, the one held marked. */
    private fun ladder(c: Canvas, k: Ink, a: RectF): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val rank = TongMon.rank()
        var y = k.section(c, a.left, a.top, a.width(), "CỬU GIAI TÔNG MÔN")
        val h = ((a.bottom - y) / TongMon.RANKS.size).coerceAtMost(2 * sl + 16 * u)
        for (i in TongMon.RANKS.indices) {
            val r = RectF(a.left, y, a.right, y + h - 6 * u)
            if (i == rank) k.card(c, r, selected = true)
            val p = if (i == rank) sb else small
            val asks = if (i == 0) "khi bái nhập" else "${TongMon.RANK_AT[i]} cống hiến · ${TongMon.RANK_DAYS[i]} ngày" +
                if (TongMon.RANK_REALM[i] > 0) " · ${Realm.baseName(TongMon.RANK_REALM[i])}" else ""
            k.pair(c, "${i + 1}. ${TongMon.RANKS[i]}", asks, a.left + 10 * u, y + 4 * u, a.width() - 20 * u, p, p)
            k.text(c, k.fit(TongMon.RANK_NOTES[i], a.width() - 40 * u, small), a.left + 30 * u, y + 4 * u + sl, small)
            y += h
        }
        return 2
    }

    // --- Bí truyền ------------------------------------------------------------------------------------------

    private fun biTruyen(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sl = k.lineH(small)
        val line = TongMon.family()
        var y = k.section(c, a.left, a.top, a.width(), "TRẤN TÔNG BÍ TRUYỀN · TẦNG ${TongMon.biTruyen}/3")
        y = para(c, k, "${TongMon.BI_TRUYEN[line]}: công pháp chỉ đệ tử ${TongMon.WAYS[line].lowercase()} mới được học, chồng lên ưu đãi của tông " +
            "(${TongMon.BI_TRUYEN_TANG[line]}). Mỗi tầng cần một chức vụ và cống hiến; phản tông là mất cả.", a.left, y, a.width(), small, 4) + 12 * u
        val h = 2 * 14 * u + k.lineH(k.ui10Bold) + sl + 4 * u
        for (t in 0 until 3) {
            val learned = TongMon.biTruyen > t
            val now = TongMon.biTruyen == t
            val btn = when {
                learned -> "Đã lĩnh ngộ"
                !now -> "Học tầng trước"
                TongMon.rank() < TongMon.BT_RANK[t] -> "Cần ${TongMon.RANKS[TongMon.BT_RANK[t]].lowercase()}"
                else -> "Học · ${TongMon.BT_PRICE[t]}"
            }
            row(c, k, RectF(a.left, y, a.right, y + h), "Tầng ${t + 1}", if (learned) "đã học" else "",
                listOf("Từ ${TongMon.RANKS[TongMon.BT_RANK[t]]} · ${TongMon.BT_PRICE[t]} cống hiến"), btn, now && TongMon.canLearnBt(), hits) {
                if (TongMon.learnBt()) toast("Lĩnh ngộ ${TongMon.BI_TRUYEN[line]} tầng ${TongMon.biTruyen}")
                refresh()
            }
            y += h + 8 * u
        }
        return 1
    }

    // --- Tán tu ---------------------------------------------------------------------------------------------

    private fun tanTu(c: Canvas, k: Ink, a: RectF, hits: Hits): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        var y = k.section(c, a.left, a.top, a.width(), if (TongMon.hunted()) "PHẢN ĐỒ BỊ TRUY NÃ" else "ĐƯỜNG CỦA TÁN TU")
        y = para(c, k, if (TongMon.hunted()) "Tông cũ còn truy nã tới ${date(TongMon.huntUntil)}: chưa hưởng được ưu đãi nào của tán tu." else
            "Không thầy, không tông, không nhiệm vụ, không tranh cử: tán tu tự đi đường mình, và có những cái lợi riêng.", a.left, y, a.width(), small, 3) + 12 * u
        for (p in TongMon.TAN_TU_PERKS) {
            for (l in k.wrap("• $p", a.width(), small, 2)) { k.text(c, l, a.left, y, small); y += sl }
            y += 6 * u
        }
        y += 10 * u
        k.pair(c, "Linh thạch tự lực mỗi ngày", "${TongMon.tanTuStipend()} · đã nhận ${TongMon.tanTuTotal}", a.left, y, a.width(), sb, sb); y += sl + 6 * u
        k.pair(c, "Đổi lại", "không Bảo khố, bí truyền, Tàng Kinh từ tầng 4", a.left, y, a.width()); y += sl + 18 * u
        // 5.2.3: a sect's letter of recruitment, when one came; then the small button to seek a sect oneself.
        val bh = 48 * u
        val join = RectF(a.right - 250 * u, a.bottom - bh, a.right, a.bottom)
        TongMon.invite()?.let { text ->
            val lines = k.wrap(text, a.width() - 28 * u, small, 3)
            val ch = 14 * u + k.lineH(k.ui10Bold) + 4 * u + lines.size * sl + 10 * u + bh + 14 * u
            val card = RectF(a.left, y, a.right, minOf(y + ch, join.top - 12 * u))
            k.card(c, card, selected = false)
            var cy = card.top + 14 * u
            k.text(c, "THƯ CHIÊU MỘ · còn ${TongMon.inviteUntil - Store.today() + 1} ngày", card.left + 14 * u, cy, k.ui10Bold)
            cy += k.lineH(k.ui10Bold) + 4 * u
            for (l in lines) { k.text(c, l, card.left + 14 * u, cy, small); cy += sl }
            val take = RectF(card.right - 14 * u - 230 * u, card.bottom - 14 * u - bh, card.right - 14 * u, card.bottom - 14 * u)
            val skip = RectF(take.left - 12 * u - 150 * u, take.top, take.left - 12 * u, take.bottom)
            k.button(c, take, "Nhận thư (+${TongMon.INVITE_GONG})", k.smallBold, selected = true)
            k.button(c, skip, "Để sau", k.smallBold)
            hits.add(take) {
                if (TongMon.acceptInvite()) { toast("Đã bái nhập ${TongMon.SECTS[TongMon.sect].name}"); selectTab(0) }
                refresh()
            }
            hits.add(skip) { TongMon.declineInvite(); refresh() }
        }
        k.button(c, join, "Bái nhập tông môn ›", k.smallBold, enabled = TongMon.canJoin())
        hits.add(join) {
            if (TongMon.canJoin()) { picking = true; refresh() }
            else toast(if (TongMon.banned()) "Tiếng phản đồ còn vang: chưa tông nào nhận" else "Linh căn thức tỉnh (Luyện Khí trung kỳ) thì các tông mới nhận")
        }
        return 1
    }

    // --- Đại bỉ ---------------------------------------------------------------------------------------------

    private fun contest(c: Canvas, k: Ink, a: RectF): Int {
        val u = k.u
        val small = k.small
        val sb = k.smallBold
        val sl = k.lineH(small)
        val q = TongMon.quarterOf(Store.today())
        val from = maxOf(TongMon.quarterStart(q), TongMon.joinDay)
        val end = TongMon.quarterStart(q + 1) - 1
        var y = k.section(c, a.left, a.top, a.width(), "TÔNG MÔN ĐẠI BỈ · MỖI QUÝ")
        y = para(c, k, "Cuối mỗi quý, chữ đọc trong quý của đạo hữu đọ với bảy đồng môn (mỗi người đọc như một người đều tay 7.000 chữ một ngày, hơn kém tùy tài). " +
            "Hạng nhất 200 cống hiến và một ngọc giản; hạng 2 – 3: 120 và một đan phương; 4 – 5: 60; còn lại 20.", a.left, y, a.width(), small, 4) + 12 * u
        k.pair(c, "Quý này (tới ${date(end)})", "${Realm.van(Store.wordsBetween(from, Store.today()))} vạn chữ", a.left, y, a.width(), sb, sb)
        y += sl + 6 * u
        val days = (Store.today() - from + 1).coerceAtLeast(1)
        k.pair(c, "Người đều tay tới hôm nay", "${Realm.van(7_000L * days)} vạn chữ", a.left, y, a.width())
        y += sl + 18 * u
        y = k.section(c, a.left, y, a.width(), if (TongMon.lastTable.isEmpty()) "CHƯA CÓ KỲ ĐẠI BỈ NÀO" else "KỲ TRƯỚC · BẠN HẠNG ${TongMon.lastRank}/8")
        val rowH = sl + 14 * u
        for ((i, pair) in TongMon.lastTable.withIndex()) {
            val me = pair.first == "Bạn"
            val r = RectF(a.left, y, a.right, y + rowH)
            if (me) k.card(c, r, selected = true)
            val p = if (me) sb else small
            k.text(c, "${i + 1}. ${pair.first}", a.left + 12 * u, y + 7 * u, p)
            k.right(c, "${Realm.van(pair.second)} vạn", a.right - 12 * u, y + 7 * u, p)
            y += rowH
        }
        return 1
    }
}
