# Mã đồng bộ Tiên Thư Các ↔ Exacta.OS (X4C)

Bản 1 · từ Tiên Thư Các 6.1 và Exacta.OS Omega.v2.

Hai máy không nối mạng với nhau. Người đọc chép mã bằng tay:

- **X4C → app: mã ngày, mã tuần.** X4C ghi việc đọc của nó; app nhận và cộng vào tu vi, ngày đọc, giờ đọc, tiến độ sách.
- **App → X4C: mã ấn tín.** App gói cảnh giới, đạo hiệu, giới, chuỗi ngày; X4C nhập để hiện đúng con người tu tiên.

Mã viết bằng 32 ký tự Crockford `0123456789ABCDEFGHJKMNPQRSTVWXYZ`, chia nhóm 5 ký tự nối bằng `-`.
Khi nhập: không phân biệt hoa thường, bỏ qua `-` và khoảng trắng, `O` đọc là `0`, `I` và `L` đọc là `1`.

Mã hóa và giải mã có hai bản viết theo cùng đặc tả này:
`app/src/main/java/com/exacta/reader/data/SyncCode.kt` (app) và `src/sync/SyncCode.cpp` (X4C).
Mẫu thử chung nằm trong `SyncCodeTest.kt`; X4C tự kiểm mẫu ấy khi mở màn Đồng bộ.

## Luật thời gian (chống cộng hai lần)

| | X4C giữ | App nhận |
|---|---|---|
| Mã ngày | một mã cho mỗi ngày **có đọc** của **tuần này** (thứ Hai – Chủ nhật); ngày không đọc thì không có mã; mã của hôm nay còn đổi khi đọc thêm | chỉ ngày thuộc tuần này của app (từ thứ Hai tới hôm nay) |
| Mã tuần | sang 0 giờ thứ Hai, tuần vừa qua (nếu có đọc) gộp thành một mã tuần và **mọi mã ngày của tuần ấy bị xóa**; giữ **tối đa 3 mã tuần** gần nhất, mã cũ hơn bị xóa | chỉ ba tuần liền trước tuần này |

Bỏ lỡ là mất: quá hạn thì X4C không còn mã, và app cũng không nhận.

App giữ một **sổ đối chiếu** cho mỗi máy X4C và mỗi ngày: số phút, số chữ, buổi dài nhất, số buổi đã cộng. Mỗi lần
nhập, app chỉ cộng **phần lớn hơn** những gì sổ đã ghi. Vì thế:

- nhập lại cùng một mã: không thêm gì;
- nhập mã hôm nay lúc trưa, tối nhập lại mã hôm nay (đã đọc thêm): chỉ cộng phần đọc thêm;
- nhập đủ 6 mã ngày rồi nhập thêm mã tuần của chính tuần ấy: không thêm gì, vì mã tuần mang đúng những ngày ấy.

Tiến độ sách cũng vậy: chỉ tiến lên, không lùi.

Mỗi mã có 20 bit kiểm tra tính từ khóa chung, nên gõ nhầm một ký tự gần như chắc chắn bị báo sai, và không tự bịa
được mã hợp lệ bằng tay.

## Cấu trúc bit

Các trường ghi liền nhau, bit cao trước. Cuối mã thêm bit 0 cho đủ bội số của 5. Ngày tính bằng số ngày từ
2025-01-01 (ngày 0), 14 bit.

**Đầu mã (mọi loại), 15 bit:** phiên bản 3 bit (= 1) · loại 2 bit (0 ngày, 1 tuần, 2 ấn tín) · mã máy 10 bit
(X4C tự sinh một lần, 1 – 1023; ấn tín ghi 0).

**Bản ghi ngày đầy đủ, 51 bit:** phút đọc 11 bit (0 – 1440) · số chữ / 100, 13 bit (làm tròn, tối đa 8191) · buổi
dài nhất, đơn vị 5 phút, 6 bit (tối đa 63) · số buổi từ 30 phút 3 bit (tối đa 7) · sáu khung giờ × 3 bit.

**Sáu khung giờ:** khung `k` gồm các giờ `h` có `((h + 1) mod 24) / 4 = k`: 23–2 giờ, 3–6, 7–10, 11–14, 15–18,
19–22. Mỗi khung ghi `round(7 × giây trong khung / tổng giây)`, 0 – 7. App chia phần đọc thêm theo tỷ lệ ấy, rải
đều bốn giờ của khung.

**Dấu sách, 26 bit:** mã sách 16 bit · phần nghìn đã đọc tới 10 bit (0 – 1000).

Mã sách = FNV-1a 32 bit của tên sách đã chuẩn hóa, lấy 16 bit thấp. Chuẩn hóa: (bản app đưa về NFC trước) giữ
lại chữ cái ASCII đổi thành chữ thường và chữ số, bỏ mọi ký tự khác, kể cả chữ có dấu. Ví dụ «Phàm Nhân Tu Tiên»
→ `phmnhntutin`. App so mã với tên sách trong metadata và với tên tệp.

**Mã ngày:** đầu mã · ngày 14 · bản ghi ngày 51 · số dấu sách 2 bit (0 – 3) · các dấu sách · kiểm tra 20.

**Mã tuần:** đầu mã · thứ Hai của tuần 14 · mặt nạ 7 bit (bit cao là thứ Hai) · với mỗi ngày có bit: phút 11 ·
chữ/100 13 · buổi dài nhất 6 · số buổi 30 phút 3 · sáu khung giờ của **cả tuần** × 3 · số dấu sách 3 bit
(0 – 5) · các dấu sách · kiểm tra 20.

**Ấn tín:** đầu mã · ngày tạo 14 · cảnh giới 6 bit (0 – 35) · tu vi theo vạn 16 · giới 3 (0 chưa qua Lục Giới Môn,
1 – 6) · bậc trong giới 4 (0 – 10) · trọng Hỗn Độn 4 (0 – 9) · đạo hiệu 7 (127 = không) · chuỗi ngày 10 ·
tông môn 6 (63 = tán tu) · kiểm tra 20.

## Bit kiểm tra

Gói các bit dữ liệu (không gồm phần kiểm tra) thành byte, bit cao trước, byte cuối bù 0. Băm FNV-1a 32 bit
(khởi đầu `0x811C9DC5`, nhân `0x01000193`) lần lượt: các byte UTF-8 của khóa `TienThuCac+ExactaOS/1`, các byte dữ
liệu, rồi hai byte số bit dữ liệu (byte thấp trước). Kiểm tra = `(h xor (h >>> 20)) and 0xFFFFF`.

## Độ dài

Mã ngày với một cuốn sách: 26 ký tự. Mã tuần đủ 7 ngày, 3 cuốn: 78 ký tự. Ấn tín: 21 ký tự.
