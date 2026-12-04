# Tiên Thư Các (Exacta Reader)

*Tên cũ đến bản 4.3: Vạn Quyển Tiên Đồ.*

Ứng dụng đọc EPUB cho máy đọc sách e-ink Android (thử trên iReader Neo 3: Android 11, 300 ppi,
cảm ứng, không có phím lật trang), mang lối chơi tu tiên của Exacta.OS: đọc sách là tu luyện.
Lõi đọc là Readium Kotlin Toolkit; giao diện vẽ riêng theo kiểu Exacta.OS, đen trắng, không hiệu ứng.

Tải bản cài: [`dist/Tien-Thu-Cac-5.2.apk`](dist/Tien-Thu-Cac-5.2.apk) (chép vào máy rồi cài; cài đè lên bản cũ được, dữ liệu giữ nguyên). `dist/` chỉ giữ bản hiện tại; bản cài của mọi bản cũ (từ 0.3) nằm trong `luu-tru/apk/<đời>.x/` (đến 4.3 tên `Van-Quyen-Tien-Do-<bản>.apk`).

Cẩm nang tu tiên (PDF, đúng khổ màn iReader Neo 3, theo luật bản 2.8): [`luu-tru/cam-nang/Van-Quyen-Tien-Do-2.8-Cam-nang.pdf`](luu-tru/cam-nang/Van-Quyen-Tien-Do-2.8-Cam-nang.pdf).
Gồm luật chơi, chiến lược cày (xếp lò, phá cảnh, tiêu linh thạch, gom 72 loại), thư viện công pháp, tâm pháp, thuật
pháp, 72 pháp bảo, 18 bộ, 18 đan dược và phù chú, 72 đạo hiệu. Dựng lại bằng `python tools/cam_nang.py` (số liệu đọc thẳng từ mã nguồn, in bằng Edge headless).

Bản thiết kế nâng cấp hệ tu tiên (Nhân giới tới Linh giới, Độ Kiếp, dừng ở Phi Thăng kỳ trước cửa Lục Giới):
[`docs/Chien-luoc-nang-cap-tu-tien.md`](docs/Chien-luoc-nang-cap-tu-tien.md), bản PDF
[`docs/Chien-luoc-nang-cap-tu-tien.pdf`](docs/Chien-luoc-nang-cap-tu-tien.pdf) (`python tools/md_pdf.py <tệp .md>`).
Bản 2.0, 2.1, 2.2 là ba bước đầu của lộ trình; các bước 2.3 – 2.7 còn đó. Từ 2.1, bản thiết kế có thêm chương Độ Kiếp
(giai đoạn đặc biệt chín tầng kiếp) và chương Phi Thăng kỳ: cảnh giới cuối của Linh giới, nơi Lục Giới Môn mở và người
tu được một trong sáu đại thiên thế giới tiếp dẫn, theo cả đời tu và nghiệp lực.

Bản thiết kế phần hai (sáu giới sau Lục Giới Môn, lộ trình 2.8 và 3.0 – 3.6):
[`docs/Thiet-ke-phan-hai-luc-gioi.md`](docs/Thiet-ke-phan-hai-luc-gioi.md), bản PDF
[`docs/Thiet-ke-phan-hai-luc-gioi.pdf`](docs/Thiet-ke-phan-hai-luc-gioi.pdf).

Kế hoạch nâng cấp công pháp, tâm pháp, thuật pháp, Tàng Kinh Các (3.1 – 3.4):
[`docs/Ke-hoach-nang-cap-cong-phap.md`](docs/Ke-hoach-nang-cap-cong-phap.md).

Phần ba (5.0, tận cùng): Hỗn Độn cửu trọng sau Quy Nhất, Khai Thiên, kỷ nguyên vô tận; xem «Bản hiện tại» dưới đây.

## Bản hiện tại · 5.2 · Cửu Giai Tranh Phong

Tông môn làm lại cho vài năm đọc không cần nâng cấp, và khử răng cưa gọn về hai chế độ.

- **Khử răng cưa** (làm mịn chữ) còn hai chế độ: **Nhẹ** và **Mạnh** (mặc định), ở thẻ Chữ khi đọc và Cài đặt › Giao
  diện. Chữ giữ viền xám mịn, nhưng mỗi mức xám được đưa về đúng một mức xám của màn e-ink (Nhẹ 4 mức, Mạnh 16 mức), để
  màn không phải rải chấm giả mức xám ở giữa (rải chấm là thứ làm ra răng cưa). Áp cho cả giao diện lẫn trang sách.
- **Vào tông là vào giao diện của tông**: tên tông làm tiêu đề, chức và cống hiến bên phải; sáu thẻ Đại điện, Tranh cử,
  Nhiệm vụ, Bảo khố, Bí truyền, Đại bỉ.
- **Chín bậc**: Ngoại môn, Nội môn, Hạch tâm, Chân truyền, Thánh tử, Trưởng lão, Đại trưởng lão, Phó tông chủ, Tông chủ.
  Mỗi bậc đòi cống hiến từng có (200 tới 11.000), ngày ở tông (14 tới 730) và cảnh giới (tới Hóa Thần): khoảng hai năm
  đọc đều mới thành Tông chủ.
- **Tranh cử, ba đường**: Công lao (cống hiến lập trong 7 ngày), Tỷ thí (chữ đọc 7 ngày vượt ứng viên đọc theo nhịp của
  mình mà nhỉnh hơn), Nhân vọng (số ngày đọc đủ giờ). Đạt là đắc cử ngay, thưởng hai tuần bổng lộc; hết 7 ngày chưa đạt là
  thua, nghỉ 7 ngày. Rút lui được.
- **Thân phận có lợi**: bổng ngày, bổng tuần tăng theo chức; Bảo khố giảm 5 – 20% từ Chân truyền; Bảo khố thêm đổi linh
  thạch, hai đan phương (từ Chân truyền), khoáng thạch Thánh phẩm (từ Trưởng lão). Tàng Kinh lầu 7, 8, 9 cần Chân truyền,
  Trưởng lão, Đại trưởng lão.
- **Trấn tông bí truyền** theo đường tu của tông (Vạn Quyển Quy Nguyên Kinh, Bất Diệt Kim Thân Quyết, Minh Tâm Kiến Tính
  Lục, Nhất Kiếm Tuyệt Trần Kinh, Bách Nghệ Thông Huyền Thư): ba tầng, từ Nội môn, Chân truyền, Trưởng lão; mỗi tầng chồng
  thêm lên ưu đãi của tông.
- **Phản tông nặng theo chức**: truy thu 30% linh thạch cộng 5% mỗi bậc (tối đa 70%), tâm ma +15 cộng 3 mỗi bậc, cấm
  30 ngày cộng 10 mỗi bậc, mất bí truyền, và bị truy nã 7 ngày mỗi bậc (không có ưu đãi tán tu).
- **Tán tu có đường riêng**: linh thạch tự lực mỗi ngày đọc 10 phút (2 cộng một mỗi đại cảnh giới), Phường thị rẻ 15%,
  kỳ ngộ dễ gặp hơn 20%, tham ngộ ngọc giản +10%; thẻ Tán tu ở màn Tông môn.
- Bản lưu cũ giữ chức theo luật cũ, xếp lên thang mới (Nội môn, Chân truyền, Trưởng lão, Đại trưởng lão).
- Luật tu tiên thêm phần Tông môn và Tán tu.
- versionCode 920.

## Các phiên bản

Mỗi bản một danh hiệu riêng (cũng ở Cài đặt › Thông tin › Biên niên). Chi tiết từng bản: [`docs/Lich-su-phien-ban.md`](docs/Lich-su-phien-ban.md).

| Bản | Tên | Nội dung chính |
|---|---|---|
| 0.1 | Nhất Quyển Sơ Khai | bản dựng thử: Readium mở EPUB |
| 0.2 | Chuyển Thế Trùng Sinh | trò tu tiên của Exacta.OS sang Android |
| 0.3 | Minh Kính Thông Thấu | hết văng app, giao diện 300 ppi, thiên kiếp, bí cảnh, đạo hiệu |
| 0.4 | Lục Diện Thiên Môn | tab thay cuộn, 6 kiểu Home, bộ pháp bảo, Niên kỷ |
| 0.5 | Mặc Bút Sinh Hoa | cài đặt đọc trong sách, độ đậm chữ, font riêng |
| 0.6 | Chân Ngôn Bất Hư | CSS vào chương sách, đếm chữ trung thực, sách vào lò |
| 0.7 | Lục Lô Tề Hỏa | lò 6 ô, ba chặng mỗi cuốn, vẽ lại khoáng thạch |
| 0.8 | Vạn Bảo Xuất Thế | 72 pháp bảo, 18 bộ, kỳ ngộ, kiếp phá lô, tên mới |
| 0.9 | Đan Hương Phù Ảnh | 18 đan dược và phù chú |
| 0.10 | Bế Quan Tụ Linh | linh thạch, Phường thị, bế quan |
| 1.0 | Vạn Pháp Quy Nhất | hợp luyện, tối ưu, Biên niên |
| 1.0.1 | Khắc Lậu Cổ Pháp | giờ canh khắc, mục lục trọn trang, tùy chọn dạng thẻ |
| 2.0 | Ngũ Khí Triều Nguyên | năm thước đo, tâm ma, tiểu cảnh, bình cảnh, đột phá tự bấm |
| 2.1 | Vạn Pháp Quy Nguyên | linh căn, công pháp, tâm pháp, thuật pháp, ngộ tính, Tàng Kinh Các, vẽ lại đồ họa |
| 2.2 | Động Phủ Khai Lô | động phủ, linh mạch, dược viên, đan phòng, đan độc, 36 kỳ ngộ, popup có khung |
| 2.2.1 | Kim Khung Ngọc Khuyết | khung Home theo % và cảnh giới, hết cắt chữ, nút Thư viện vuông, 4 kiểu Home |
| 2.3 | Bái Nhập Sơn Môn | tông môn, bí cảnh bản đồ, 72 kỳ ngộ, tiểu đột phá, cảnh giới theo kỳ |
| 2.3.1 | Lục Giới Phân Đồ | Phi Thăng, Lục Giới Môn, sáu loại tiên nhân, Home gọn lại |
| 2.4 | Ngũ Lộ Đồng Quy | Đạo lộ, mười hai Kim Đan, sáu Hóa Thần, Song Anh, Lục Giới cảm ứng, nghiệp lực |
| 2.5 | Phá Toái Hư Không | Phi thăng Linh giới, pháp tắc, đạo vực, 36 tông môn, độ đậm theo % |
| 2.6 | Cửu Cửu Quy Nhất | Độ Kiếp chín tầng, ngũ suy, thọ nguyên, Chân Tu, tĩnh thất sáu đẳng, 32 đan phương |
| 2.7 | Tiên Môn Tiếp Dẫn | Lục Giới Môn, tiên hiệu theo giới, màn kết phần một, tiền đình |
| 2.7.1 | Tế Luyện Bố Trận | Tế luyện 36 tầng cấm chế, bảy trận pháp |
| 2.7.2 | Hộ Thân Họa Phù | Ô trang bị, phù thất vẽ chín loại phù |
| 2.8 | Tàng Kinh Lưu Ảnh | Sổ đọc theo ngày cho phần hai, Niên kỷ › Lối đọc, tài nguyên dự tính |
| 3.0 | Cửu Tiêu Khai Thiên | Phần hai: Cửu Tiêu, chín bậc tiên vị, tiên lực, Thiên Đình |
| 3.0.1 | Sơn Môn Định Phận | Tông môn mở theo cảnh giới, chức vụ theo thời gian, bổng ngày, phản tông |
| 3.1 | Vạn Pháp Trùng Tu | 72 công pháp, 12 mạch, ba đặc hiệu, lối vận công, xung quan, chuyển tu, phụ tu |
| 3.2 | Tâm Đăng Bất Diệt | 18 tâm pháp, bốn phái, năm cảnh, vận chuyển theo lối đọc, xung khắc, ba ô |
| 3.2.1 | Bát Quái Khai Trận | Khoáng thạch pixel 32 ô có màu, tĩnh thất tới 90 phút và tiềm tu 120, 18 trận pháp |
| 3.3 | Thần Thông Quảng Đại | 36 thuật pháp, khống chế, thi triển, hồi chiêu theo ngày đọc, hợp kích, bản mệnh thần thông |
| 3.4 | Tàng Kinh Cửu Lâu | Chín tầng lầu, kinh các tông môn, án tham ngộ, tàn quyển, phế công, đồ phổ, tự sáng công pháp |
| 3.5 | Huyết Nguyệt Đương Không | Huyết Nguyệt Trầm Uyên: ma khí, ma công đặt cược, phản phệ, Ma Cung, Tâm ma đại kiếp; logo mới |
| 3.6 | Cổ Vận Thanh Phong | Câu chữ cổ phong, kỳ ngộ lục hai cột, Tiên lộ, pháp bảo và icon pixel, trình đọc tính bằng em, Home cân lại |
| 3.7 | Liên Đài Hóa Độ | Bát Nhã Liên Đài: công đức, xá lợi, độ hóa đồng đạo, Thiền Viện, Vô niệm kiếp, Đại kiếp Liên Hoa |
| 4.0 | Hỗn Nguyên Nhất Khí | Hồng Hoang, Vong Xuyên, Thư Hải mở cửa; sứ giả, hỗn nguyên khí, Quy Nhất: phần hai viên mãn |
| 4.1 | Lô Hỏa Thuần Thanh | Sáu giai đoạn luyện bảo, khai lô theo phẩm (nhiệm vụ, điều kiện hoặc tụ linh, kiếp), Home cân lại ô pháp bảo |
| 4.2 | Bách Luyện Thành Cương | Thanh kiếm riêng cho mỗi phẩm qua sáu giai đoạn; mọi icon pixel đen trắng lưới 64 |
| 4.2.1 | Linh Quang Nội Uẩn | Bảo phôi chung từ giai đoạn 4 (Uẩn linh thay Khai phong); icon vẽ lại theo chuẩn icon Pháp bảo |
| 4.3 | Ngọc Thiêm Ký Lộ | Đánh dấu trang; lò không kẹt, phong ấn pháp bảo; nút popup to; dấu cảnh giới lưới 64 |
| 4.4 | Tiên Thư Khai Các | Đổi tên Tiên Thư Các, logo gác sách pixel, dấu cảnh giới là tranh của đạo hữu |
| 4.4.1 | Tiên Thư Ấn Ký | Icon phần mềm là tranh sách Tiên Nhân của đạo hữu |
| 4.5 | Vạn Cổ Thư Đăng | Bản vĩnh cửu: 24 nhân vật, 72 linh thú, sáu phẩm sáu khung, mọi hình chibi pixel, Tĩnh tâm |
| 4.5.1 | Hiệp Khách Hành | Bỏ linh thú, trả lại pháp bảo cũ; bốn hiệp khách võ hiệp, y phục theo cảnh giới và mùa, đạo cụ theo đạo lộ |
| 4.5.2 | Hiệp Khách Hành · Họa lại | Bốn hiệp khách vẽ lại thành chân dung nghiêng nhẹ, nét gấp đôi; đạo cụ sau lưng, bên vai |
| 5.0 | Hỗn Độn Khai Thiên | Phần ba: Hỗn Độn cửu trọng, chứng đạo, Khai Thiên, kỷ nguyên vô tận; bỏ hình tướng nhân vật |
| 5.1 | Huyền Mặc Thanh Văn | Độ đen sâu nhất, chữ sắc; lật trang không trượt; icon đọc nét đơn; popup chữ to; Biên niên thành truyện; Luật tu tiên lật trang |
| 5.1.1 | Thanh Văn Vô Xỉ | Bỏ làm dày nét; Nét chữ Sắc (mặc định) bỏ viền xám để màn e-ink không làm răng cưa; Mượt như cũ |
| 5.1.2 | Tứ Phẩm Nhu Phong | Khử răng cưa bốn mức (Tắt, Nhẹ, Vừa, Mượt), chọn trong thẻ Chữ khi đọc |
| 5.2 | Cửu Giai Tranh Phong | Tông môn chín bậc, tranh cử ba đường, bí truyền, Bảo khố theo chức; tán tu có lợi riêng; khử răng cưa Nhẹ, Mạnh |

## Build (Windows, dòng lệnh)

Công cụ đặt ở `D:\Android` (JDK 17, Android SDK 34, Gradle), không đụng thư mục người dùng.

```powershell
$env:JAVA_HOME = 'D:\Android\jdk-17'
$env:ANDROID_HOME = 'D:\Android\sdk'
$env:GRADLE_USER_HOME = 'D:\Android\gradle-home'
.\gradlew.bat assembleRelease
```

Cần tệp `local.properties` với `sdk.dir=D\:/Android/sdk` (dùng dấu `/`).
APK ra ở `app\build\outputs\apk\release\app-release.apk`; bản phát hành chép vào `dist\` (bản trước đó chuyển vào `luu-tru\apk\`).

**Khóa ký:** bản phát hành ký bằng khóa riêng `keystore\exacta-reader.jks` (mật khẩu trong
`keystore.properties`). Hai tệp này **không** đưa lên GitHub; hãy giữ bản sao lưu. APK ký bằng khóa
khác không cài đè lên được, phải gỡ app và mất dữ liệu đọc. Khi không có khóa, bản build tự ký bằng
khóa debug.

## Thư mục

- `app/`: mã nguồn của app (Kotlin) và tài nguyên (hình, font).
- `dist/`: bản cài hiện tại.
- `docs/`: thiết kế, kế hoạch nâng cấp, [lịch sử phiên bản](docs/Lich-su-phien-ban.md).
- `art/logo/`: tranh gốc của icon phần mềm (của đạo hữu), `tools/logo_user.py` thu nhỏ cho từng cỡ.
- `tools/`: script vẽ (khoáng thạch, pháp bảo, luyện bảo, icon) và dựng tài liệu (cẩm nang,
  PDF từ Markdown).
- `luu-tru/`: những gì của bản cũ: `apk/0.x` … `apk/5.x` (bản cài cũ), `cam-nang/` (cẩm nang PDF theo bản), `anh/`
  (ảnh màn hình 0.5 – 1.0.1), `cong-cu/` (script đã thôi dùng; `cong-cu/4.5/` bộ vẽ chibi, linh thú, nhân vật của 4.5).
- `keystore/`, `keystore.properties`: khóa ký, chỉ ở máy này, không đưa lên GitHub.

## Cấu trúc mã nguồn (`app/src/main/java/com/exacta/reader`)

- `game/`: cảnh giới (`Realm`), lịch âm và tiết khí (`Lunar`), pháp bảo (`Treasure`), danh mục công pháp, tâm pháp, thuật pháp (`PhapMon`), linh thảo và đan phương (`DanDao`), 36 kỳ ngộ (`KyNgo`), đạo hiệu (`DaoHieu`), Niên kỷ (`NienKy`), chữ của Home (`Texts`).
- `data/`: dữ liệu lưu trong một tệp JSON (`Store`, kèm thiên kiếp, bí cảnh, đạo hiệu), luật tu luyện 2.0 (`TuLuyen`: năm thước đo, tâm ma, tiểu cảnh, đột phá), linh căn và công pháp 2.1 (`DaoPhap`), động phủ 2.2 (`DongPhu`), quét sách, bìa, đếm chữ (`Library`), CSS chèn vào chương (`BookCss`).
- `ui/`: bộ vẽ kiểu Exacta.OS (`Ink`, kèm khung theo cảnh giới), Home 4 kiểu (`HomeView`), khung màn có tab (`TabScreen`), bảng chỉnh khi đọc (`ReaderSheet`).
- Các màn: `HomeActivity`, `LibraryActivity`, `ReaderActivity`, `TuViActivity`, `CongPhapActivity`, `DongPhuActivity`, `PhapBaoActivity`, `DaoHieuActivity`, `NienKyActivity`, `SettingsActivity`.

## Giấy phép bên thứ ba

- Readium Kotlin Toolkit: BSD-3-Clause.
- Font Bitter: SIL Open Font License 1.1 (`app/src/main/assets/fonts/OFL-Bitter.txt`).
