# Tiên Thư Các (Exacta Reader)

*Tên cũ đến bản 4.3: Vạn Quyển Tiên Đồ.*

Ứng dụng đọc EPUB cho máy đọc sách e-ink Android (thử trên iReader Neo 3: Android 11, 300 ppi,
cảm ứng, không có phím lật trang), mang lối chơi tu tiên của Exacta.OS: đọc sách là tu luyện.
Lõi đọc là Readium Kotlin Toolkit; giao diện vẽ riêng theo kiểu Exacta.OS, đen trắng, không hiệu ứng.

Tải bản cài: [`dist/Tien-Thu-Cac-8.8.apk`](dist/Tien-Thu-Cac-8.8.apk) (chép vào máy rồi cài; cài đè lên bản cũ được, dữ liệu giữ nguyên). `dist/` chỉ giữ bản hiện tại; bản cài của mọi bản cũ (từ 0.3) nằm trong `luu-tru/apk/<đời>.x/` (đến 4.3 tên `Van-Quyen-Tien-Do-<bản>.apk`).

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

## Bản hiện tại · 8.8 · Vạn Cổ Thư Đăng (bản vĩnh cửu)

Bản cuối, để đọc mãi không cần nâng cấp: ngọn đèn sách muôn đời. Mọi hình trong app một phong cách chibi pixel theo ảnh mẫu
của đạo hữu (đầu to, mảng màu phẳng ba bốn sắc, viền tối riêng từng phần); trên e-ink hiện bằng các sắc xám của máy.

- **Sáu phẩm, sáu khung** (Hoàng, Huyền, Địa, Thiên, Âm Dương, Hỗn Độn) cho nhân vật, linh thú và pháp bảo: phẩm càng cao
  khung càng nhiều trang trí (viền đôi, góc kim cương, vương miện, cánh, tia sáng, lửa và sao) và càng khó gặp.
- **24 nhân vật**, mỗi phẩm bốn (tiều phu, thư sinh … tông chủ, ma tôn … tiên quân, lão tổ; `tools/nhan_vat.py`):
  - **Hình tướng**: chọn một làm hình của đạo hữu, đứng bên trái câu chào trên Home; phẩm cao mở theo cảnh giới (Huyền từ
    Trúc Cơ, Địa từ Kim Đan, Thiên từ Hóa Thần, Âm Dương từ Hợp Thể, Hỗn Độn khi thành tiên).
  - Cũng là người trong truyện: đối thủ đồng môn ở Tông môn, sứ giả các giới ở Quy Nhất.
- **72 linh thú**, mười hai họ (Hồ, Thố, Lộc, Hạc, Quy, Hổ, Long, Phượng, Lân, Hùng, Ngư, Viên) × sáu phẩm, từ con vật
  thường tới thần thú (Sơn Hồ … Cửu Vĩ Thiên Hồ, Thanh Xà … Tổ Long, Hoàng Kê … Phượng Hoàng; `tools/linh_thu.py`):
  - **Gặp**: mỗi 2 vạn chữ đọc có thể gặp dấu vết một linh thú; phẩm cao hiếm hơn nhiều, Địa trở lên chỉ hiện khi cảnh
    giới đủ cao.
  - **Thuần phục**: đọc đủ ngày theo dấu vết (Hoàng 1 ngày × 10 phút … Hỗn Độn 7 ngày × 30 phút, trong 3 – 14 ngày); lỡ thì
    linh thú bỏ đi. Gặp lại con đã có thì nó lên một cấp.
  - **Nuôi**: linh thú đồng hành lớn lên tới cấp 9 theo chữ đọc; đứng bên phải câu chào trên Home.
  - **Giúp**: mỗi họ một việc: kỳ ngộ, tâm ma lắng thêm, linh thạch, bí cảnh, lò luyện, luyện đan; tăng theo phẩm và cấp.
  - Màn **Đồng hành** (chạm hình tướng hoặc linh thú trên Home): Hình tướng, Linh thú, Sổ linh thú (72 ô, con chưa gặp chỉ
    là khung mờ và dấu hỏi), Dấu vết.
- **Vẽ lại tất cả** theo một phong cách: 72 pháp bảo mỗi món một hình đúng tên (`tools/phap_bao72.py`), 18 đan dược và phù
  chú (`tools/dan_phu.py`), khoáng thạch, linh thạch, 36 hình luyện bảo, mọi icon. Dấu thập đại cảnh giới và icon phần mềm
  vẫn là tranh của đạo hữu. Hình pixel phóng to giữ nguyên ô vuông, không nhòe.
- **Tĩnh tâm khi đọc** (Cài đặt): bật thì lúc đọc không hiện gì của trò tu tiên (chân trang, kỳ ngộ); mọi thứ vẫn tính,
  kỳ ngộ chờ ở Home.
- Bảo khố: tên dài hai dòng không còn đè lên viền ô.
- versionCode 880.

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
| 8.8 | Vạn Cổ Thư Đăng | Bản vĩnh cửu: 24 nhân vật, 72 linh thú, sáu phẩm sáu khung, mọi hình chibi pixel, Tĩnh tâm |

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
- `tools/`: script vẽ (`chibi.py` bộ máy phong cách chung; nhân vật, linh thú, 72 pháp bảo, đan phù, khoáng thạch, luyện bảo,
  icon) và dựng tài liệu (cẩm nang, PDF từ Markdown).
- `luu-tru/`: những gì của bản cũ: `apk/0.x` … `apk/4.x` (bản cài cũ), `cam-nang/` (cẩm nang PDF theo bản), `anh/`
  (ảnh màn hình 0.5 – 1.0.1), `cong-cu/` (script đã thôi dùng).
- `keystore/`, `keystore.properties`: khóa ký, chỉ ở máy này, không đưa lên GitHub.

## Cấu trúc mã nguồn (`app/src/main/java/com/exacta/reader`)

- `game/`: cảnh giới (`Realm`), lịch âm và tiết khí (`Lunar`), pháp bảo (`Treasure`), danh mục công pháp, tâm pháp, thuật pháp (`PhapMon`), linh thảo và đan phương (`DanDao`), 36 kỳ ngộ (`KyNgo`), đạo hiệu (`DaoHieu`), Niên kỷ (`NienKy`), chữ của Home (`Texts`).
- `data/`: dữ liệu lưu trong một tệp JSON (`Store`, kèm thiên kiếp, bí cảnh, đạo hiệu), luật tu luyện 2.0 (`TuLuyen`: năm thước đo, tâm ma, tiểu cảnh, đột phá), linh căn và công pháp 2.1 (`DaoPhap`), động phủ 2.2 (`DongPhu`), quét sách, bìa, đếm chữ (`Library`), CSS chèn vào chương (`BookCss`).
- `ui/`: bộ vẽ kiểu Exacta.OS (`Ink`, kèm khung theo cảnh giới), Home 4 kiểu (`HomeView`), khung màn có tab (`TabScreen`), bảng chỉnh khi đọc (`ReaderSheet`).
- Các màn: `HomeActivity`, `LibraryActivity`, `ReaderActivity`, `TuViActivity`, `CongPhapActivity`, `DongPhuActivity`, `PhapBaoActivity`, `DaoHieuActivity`, `NienKyActivity`, `SettingsActivity`.

## Giấy phép bên thứ ba

- Readium Kotlin Toolkit: BSD-3-Clause.
- Font Bitter: SIL Open Font License 1.1 (`app/src/main/assets/fonts/OFL-Bitter.txt`).
