package com.exacta.reader

import com.exacta.reader.ui.PagedTextActivity

/**
 * Biên niên: how the app came to be, told as one story (5.1) in pages turned like a book: from Exacta.OS on the
 * Xteink X4 to the generations of Tiên Thư Các. The story is assets/text/bien-nien.txt; the list of eras
 * below names the versions (Settings shows the newest).
 */
class BienNienActivity : PagedTextActivity() {
    private class Era(val name: String, val title: String, val text: String)

    override fun title() = "Biên Niên"
    override fun right() = "Bản ${BuildConfigInfo.VERSION}"
    override fun asset() = "text/bien-nien.txt"

    companion object {
        /** The newest generation's name, for Settings. */
        val CURRENT get() = GENERATIONS.last().title
        val COUNT get() = GENERATIONS.size

        private val PAST = listOf(
            Era("Khởi nguyên", "CrossPoint 2.0.0",
                "Tách firmware mã nguồn mở CrossPoint cho Xteink X4 Classic, gọt thành Exacta.OS: hệ điều hành đọc sách nhẹ, menu gọn, chạy nhanh."),
            Era("Linh Thú", "trò chơi đầu tiên",
                "Đọc sách nuôi linh thú: mỗi trang đọc là thức ăn, linh thú lớn dần theo chữ. Mầm mống của trò tu tiên."),
            Era("Beta 9", "Nhập đạo",
                "Linh thú hóa thành con đường tu tiên: cảnh giới theo chữ đọc, linh thạch, kỳ ngộ, bế quan, thiên phú và trang trí."),
            Era("Beta 11", "Trúc Cơ Vấn Đạo",
                "Thêm thiên kiếp chặn cửa đại cảnh giới, bí cảnh mỗi tuần, tầng công pháp theo sách, và hợp luyện pháp bảo."),
            Era("Omega.v1", "Vạn Pháp Quy Tông",
                "9 bộ pháp bảo, 36 đạo hiệu, Kinh Các, Niên kỷ, phong ấn trên màn hình ngủ, và sổ tay hướng dẫn PDF."),
            Era("Omega.v1.1", "Giao diện Home",
                "Chọn kiểu Home: Cổ điển, Thanh icon, Pháp bảo to A2; ngày âm lịch trên dòng trạng thái. Bản cuối trước khi chuyển kiếp."),
        )

        private val GENERATIONS = listOf(
            Era("0.1", "Nhất Quyển Sơ Khai",
                "Bản dựng thử trên iReader Neo 3: Kotlin và Readium mở được EPUB, ký APK để cài không cần máy tính."),
            Era("0.2", "Chuyển Thế Trùng Sinh",
                "Đem trò tu tiên của Exacta.OS sang Android: Home kiểu A2, Thư viện quét thẻ nhớ, tu vi theo chữ đọc, lò luyện pháp bảo."),
            Era("0.3", "Minh Kính Thông Thấu",
                "Hết lỗi mở sách văng app; giao diện theo mật độ thật của màn 300 ppi; có thiên kiếp, bí cảnh và đạo hiệu."),
            Era("0.4", "Lục Diện Thiên Môn",
                "Mọi màn hình chia tab và trang, bỏ cuộn; 6 kiểu Home; bảng chỉnh chữ như bản OS; bộ pháp bảo; Niên kỷ; logo đầu tiên."),
            Era("0.5", "Mặc Bút Sinh Hoa",
                "Cài đặt đọc dời vào trong sách; độ đậm chữ thật; thêm font riêng; chữ mặc định to hơn; làm sạch màn hình nhẹ hơn."),
            Era("0.6", "Chân Ngôn Bất Hư",
                "Chương sách thật sự nhận CSS nên giãn dòng, lề, giãn đoạn chạy được; đếm chữ trung thực theo trang lật; đưa sách vào lò."),
            Era("0.7", "Lục Lô Tề Hỏa",
                "Lò 6 ô, một cuốn luyện 3 chặng; vẽ lại khoáng thạch; cân lại Home và trình đọc; % sách, đồng hồ, giờ đọc còn lại."),
            Era("0.8", "Vạn Bảo Xuất Thế",
                "72 pháp bảo vẽ pixel, 18 bộ; kỳ ngộ mỗi vạn từ; kiếp phá lô; 72 đạo hiệu; đổi tên thành Vạn Quyển Tiên Đồ, logo mới."),
            Era("0.9", "Đan Hương Phù Ảnh",
                "18 loại đan dược và phù chú: tăng tốc lò, giữ chuỗi ngày đọc, khai linh, tẩy tủy, phá cảnh; Túi đồ chia trang."),
            Era("0.10", "Bế Quan Tụ Linh",
                "Linh thạch và Phường thị để mua khoáng thạch, đan phù; bế quan 30 – 120 phút, lò cháy ×1,5 và kỳ ngộ ×2."),
            Era("1.0", "Vạn Pháp Quy Nhất",
                "Bản chính thức. Hợp luyện ba pháp bảo dư thành khoáng thạch phẩm trên; rà soát và tối ưu cách vẽ; thêm Biên niên này."),
            Era("1.0.1", "Khắc Lậu Cổ Pháp",
                "Đồng hồ theo canh giờ và khắc, thời gian còn lại tính bằng canh giờ; Mục lục trọn trang, mười mục một trang, chọn theo khoảng; tùy chọn dạng thẻ."),
            Era("2.0", "Ngũ Khí Triều Nguyên",
                "Người tu có năm thước đo và tâm ma; mỗi cảnh giới bốn tiểu cảnh, bình cảnh, áp chế; đột phá tự bấm, tỉ lệ hiện rõ; Trúc Cơ quan, ngưng đan, lôi kiếp kèm tâm ma kiếp, ngộ đạo."),
            Era("2.1", "Vạn Pháp Quy Nguyên",
                "Linh căn thức tỉnh từ giờ đọc; công pháp chín tầng mở bằng ngộ tính, cửa ải đòi phẩm công pháp; tâm pháp, thuật pháp tự ra tay; Tàng Kinh Các; vẽ lại khoáng thạch, cảnh giới, khung Âm Dương."),
            Era("2.2", "Động Phủ Khai Lô",
                "Động phủ và linh mạch; dược viên trồng linh thảo theo ngày đọc; đan phòng luyện đan bằng hỏa hầu là một buổi đọc liền, đan độc; 36 kỳ ngộ theo lúc đọc, báo bằng khung nổi; Thống kê vào Niên kỷ; chữ đậm hơn."),
            Era("2.2.1", "Kim Khung Ngọc Khuyết",
                "Thẻ sách và thẻ tu vi có khung riêng: đai mực chạy theo % đọc và % cảnh giới, hoa văn góc lớn dần theo cảnh giới; thẻ trong game đẹp dần theo cấp; hết chữ bị cắt trên Home; nút Thư viện vuông; còn bốn kiểu Home."),
            Era("2.3", "Bái Nhập Sơn Môn",
                "Năm tông môn, nhiệm vụ, đối thủ, đại bỉ; bí cảnh thành bản đồ biến cố; 72 kỳ ngộ theo độ hiếm; tiểu đột phá; cảnh giới gọi theo kỳ."),
            Era("2.3.1", "Lục Giới Phân Đồ",
                "Phi Thăng thành cảnh giới, Độ Kiếp là chặng đặc biệt; sáu giới, sáu loại tiên nhân; Home gọn lại, đạo hiệu lên thanh trên, tiết khí kèm lời bình."),
            Era("2.4", "Ngũ Lộ Đồng Quy",
                "Năm tiên lộ; mười hai Kim Đan, Nguyên Anh kế thừa đan; sáu Hóa Thần đè lên Hợp Thể, Độ Kiếp; luyện thể, luyện thần, kiêm tu, Song Anh; Lục Giới do đời tu và nghiệp lực quyết định."),
            Era("2.5", "Phá Toái Hư Không",
                "Phi thăng Linh giới: tiết điểm, trảm trần duyên, phi thăng kiếp; bản mệnh, di bảo; tám pháp tắc, đạo vực; 36 tông môn; độ đậm theo %; cửa chưa tới thì khóa."),
            Era("2.6", "Cửu Cửu Quy Nhất",
                "Độ Kiếp chín tầng, kiếp lực, kiếp ấn; thiên nhân ngũ suy; thọ nguyên, chế độ Chân Tu; tĩnh thất sáu đẳng; 32 đan phương; gieo hạt bằng thẻ."),
            Era("2.7", "Tiên Môn Tiếp Dẫn",
                "Qua Lục Giới Môn: mang theo bản mệnh, công pháp, linh căn, kiếp ấn; tiên hiệu theo giới; màn kết phần một; tiền đình ghi mọi chữ đọc chờ phần hai."),
            Era("2.7.1", "Tế Luyện Bố Trận",
                "Tế luyện 36 tầng cấm chế: pháp khí, pháp bảo, linh bảo, thông thiên linh bảo; bảy trận pháp trong động phủ, trận nhãn theo linh mạch; linh thạch vẽ lại."),
            Era("2.7.2", "Hộ Thân Họa Phù",
                "Ô trang bị từ Kim Đan, chỉ món đeo mới dùng được trong biến cố và kiếp; phù thất: vẽ chín loại phù bằng phù chỉ, chu sa và một buổi đọc liền."),
            Era("2.8", "Tàng Kinh Lưu Ảnh",
                "Sổ đọc theo ngày cho phần hai: giờ đọc, từng buổi, chữ đọc lại, sách quay lại, thể loại và ngôn ngữ sách; Niên kỷ › Lối đọc; tiền đình hiện tài nguyên dự tính."),
            Era("3.0", "Cửu Tiêu Khai Thiên",
                "Phần hai mở: Cửu Tiêu Vân Khuyết, chín bậc tiên vị theo chữ và tiên lực; thiên quy tuần, tiên chức, Tiên phủ ba gian, ba thế lực, ba tiên kiếp; linh thạch vẽ lại."),
            Era("3.0.1", "Sơn Môn Định Phận",
                "36 tông môn mở cửa dần theo cảnh giới; chức vụ cần ở tông đủ lâu; bổng linh thạch mỗi ngày đọc theo chức và cống hiến; phản tông bị phạt."),
            Era("3.1", "Vạn Pháp Trùng Tu",
                "72 công pháp trong 12 mạch; ba đặc hiệu mở ở tầng 1, 5, 9 và khuyết điểm; lối vận công theo cách đọc; xung quan; chuyển tu cùng mạch; phụ tu; khoáng thạch vẽ lại."),
            Era("3.2", "Tâm Đăng Bất Diệt",
                "18 tâm pháp trong bốn phái; năm cảnh từ Nhập môn tới Hóa cảnh; vận chuyển theo lối đọc riêng; Ma đạo xung khắc Phật, Nho; ba ô tâm pháp; khoáng thạch và linh thạch vẽ lại."),
            Era("3.2.1", "Bát Quái Khai Trận",
                "Khoáng thạch vẽ lại thành pixel 32 ô có màu: đá góc cạnh, tinh thiết bám đất, hồng ngọc ẩn trong đá, thiên thạch lửa, Âm Dương có khí tức, Hỗn Độn nửa thật nửa ảo; bế quan tới 90 phút, tiềm tu 120; 18 trận pháp."),
            Era("3.3", "Thần Thông Quảng Đại",
                "36 thuật pháp sáu loại, thêm khống chế; thi triển trong bí cảnh, kiếp, đột phá hỏng; hồi chiêu tính bằng ngày đọc; thuần thục theo lần dùng và buổi đọc; tám hợp kích; mười hai bản mệnh thần thông."),
            Era("3.4", "Tàng Kinh Cửu Lâu",
                "Tàng Kinh chín tầng lầu, kinh các tông môn mở theo cống hiến và chức vụ; án tham ngộ: đọc đủ chữ mới học được ngọc giản; tàn quyển Linh, Tiên phẩm; phản tông thì phế công; đồ phổ; tự sáng công pháp."),
            Era("3.5", "Huyết Nguyệt Đương Không",
                "Huyết Nguyệt Trầm Uyên mở: ma khí từ đọc đêm và tâm ma, ma công đặt cược lời thề, phản phệ, Ma Cung ba gian, ba thế lực, Tâm ma đại kiếp; logo mới tối giản."),
            Era("3.6", "Cổ Vận Thanh Phong",
                "Câu chữ cổ phong; kỳ ngộ lục hai cột, giấu duyên khởi; Đạo lộ thành Tiên lộ; pháp bảo và icon app vẽ pixel; trình đọc tính lề, giãn dòng, giãn đoạn, thụt đầu dòng bằng em; Home hàng nút cân lại."),
            Era("3.7", "Liên Đài Hóa Độ",
                "Bát Nhã Liên Đài mở cửa: công đức thay tu vi, xá lợi giữ chuỗi và đỡ kiếp, độ hóa đồng đạo lạc trong sách bỏ dở; Thiền Viện có Kinh lâu, Xá lợi tháp, Liên trì; Vô niệm kiếp và Đại kiếp Liên Hoa."),
            Era("4.0", "Hỗn Nguyên Nhất Khí",
                "Hồng Hoang, Vong Xuyên, Thư Hải mở cửa: khí huyết và huyết mạch, hồn lực và sổ sinh tử, văn khí và thần quốc; sứ giả năm giới, hỗn nguyên khí, Quy Nhất."),
            Era("4.1", "Lô Hỏa Thuần Thanh",
                "Pháp bảo luyện qua sáu giai đoạn, từ phôi liệu tới thành hình; khai lô theo phẩm: nhiệm vụ đọc, điều kiện hoặc tụ linh, kiếp phá lô; Home cân lại ô pháp bảo."),
            Era("4.2", "Bách Luyện Thành Cương",
                "Mỗi phẩm luyện ra thanh kiếm riêng qua sáu giai đoạn; mọi icon trong app vẽ lại thành pixel đen trắng trên lưới 64."),
            Era("4.2.1", "Linh Quang Nội Uẩn",
                "Từ giai đoạn 4 bảo vật không còn là kiếm mà là bảo phôi chung, càng về sau càng hoàn mỹ; mọi icon vẽ lại theo chuẩn icon pháp bảo: pixel có khối, sáu sắc xám."),
            Era("4.3", "Ngọc Thiêm Ký Lộ",
                "Đánh dấu trang bằng ấn giữ góc phải; lò không còn kẹt (tự nạp vừa sức, điều kiện vừa tầm, phong ấn pháp bảo); kiếp phá lô hỏng chỉ độ lại kiếp; nút popup to hơn; dấu cảnh giới vẽ lại nét hơn."),
            Era("4.4", "Tiên Thư Khai Các",
                "Đổi tên thành Tiên Thư Các; logo pixel gác sách ba tầng trên mây dưới trăng; mười dấu cảnh giới là tranh của chính đạo hữu."),
            Era("4.4.1", "Tiên Thư Ấn Ký",
                "Icon phần mềm là tranh của chính đạo hữu: cuốn sách pixel mang ấn Tiên Nhân trong sương mù."),
            Era("4.5", "Vạn Cổ Thư Đăng",
                "Bản vĩnh cửu: 24 nhân vật và 72 linh thú chia sáu phẩm, khung theo phẩm; mọi hình vẽ lại một phong cách chibi pixel; gặp, thuần phục, nuôi linh thú bằng chữ đọc; chế độ Tĩnh tâm khi đọc."),
            Era("4.5.1", "Hiệp Khách Hành",
                "Bỏ hẳn linh thú, trả lại pháp bảo, đan phù như trước; bốn hiệp khách võ hiệp pixel toàn thân, y phục năm bậc theo cảnh giới và hai mùa theo tiết khí, tay cầm đạo cụ của đạo lộ ba cấp."),
            Era("4.5.2", "Hiệp Khách Hành · Họa lại",
                "Vẽ lại bốn hiệp khách thành chân dung nửa người, mặt nghiêng nhẹ, dáng thon, nét gấp đôi; kiếm, búa đeo sau lưng, vật pháp bay bên vai; ô hình trên Home gọn hơn."),
            Era("5.0", "Hỗn Độn Khai Thiên",
                "Phần ba, tận cùng con đường: Hỗn Độn cửu trọng sau Quy Nhất, mỗi trọng một lần chứng đạo; Khai Thiên đặt tên thế giới, kỷ nguyên không hết. Bỏ hình tướng nhân vật."),
            Era("5.1", "Huyền Mặc Thanh Văn",
                "Đánh số lại phiên bản cho đúng thứ bậc; độ đen sâu nhất, chữ sắc hơn trên e-ink; lật trang không trượt; icon menu đọc nét đơn; popup chữ to; Biên niên thành truyện."),
            Era("5.1.1", "Thanh Văn Vô Xỉ",
                "Bỏ làm dày nét; thêm Nét chữ Sắc: chữ không còn viền xám để màn e-ink rải chấm thành răng cưa, nét giữ nguyên độ dày."),
            Era("5.1.2", "Tứ Phẩm Nhu Phong",
                "Khử răng cưa bốn mức Tắt, Nhẹ, Vừa, Mượt, chọn ngay trong thẻ Chữ khi đọc; mặc định Vừa, cân giữa sắc và mịn."),
            Era("5.2", "Cửu Giai Tranh Phong",
                "Tông môn chín bậc, tranh cử theo ba đường; Bảo khố giảm giá theo chức; trấn tông bí truyền; tán tu có lợi riêng; khử răng cưa Nhẹ, Mạnh."),
            Era("5.2.1", "Nét Mực Vô Xỉ",
                "Độ đậm chữ sách dùng đúng các nét của font, bỏ đường viền dày thêm vốn làm răng cưa dọc nét cong."),
            Era("5.2.2", "Thập Lục Huyền Quang",
                "Học cách KOReader: sau mỗi lần lật trang, gác sách tự xin màn e-ink vẽ lại bằng mười sáu mức xám, để viền chữ mịn không bị máy ép thành đen trắng. Độ đậm sáu mức đánh số; font thêm vào cũng đổi được độ đậm."),
        )
    }
}
