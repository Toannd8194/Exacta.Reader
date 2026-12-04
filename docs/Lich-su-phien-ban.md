# Lịch sử phiên bản

*Tiên Thư Các (tên cũ đến bản 4.3: Vạn Quyển Tiên Đồ). Mọi bản trước bản hiện tại, mới nhất trước. Bản cài của chúng nằm trong `luu-tru/apk/<đời>.x/`, cẩm nang trong `luu-tru/cam-nang/`, ảnh màn hình cũ trong `luu-tru/anh/`.*

## Bản 6.1 · Song Thư Hợp Bích

*Hai gác sách một tâm: đọc trên X4 Classic (Exacta.OS) cũng được tính tu vi ở đây, bằng mã gõ tay, không cần mạng
hay cáp. Đặc tả chung: [`docs/Ma-dong-bo.md`](docs/Ma-dong-bo.md).*

- **Mã ngày, mã tuần**: mỗi ngày có đọc, X4C sinh một mã ngày (Tu vi › Đồng bộ); ngày không đọc thì không có mã.
  Sang 0h thứ Hai, X4C gộp tuần qua thành một mã tuần và xóa mọi mã ngày; giữ tối đa ba mã tuần, quá ba tuần là mất.
- **Nhập mã**: Cài đặt › Thông tin › Đồng bộ X4C › Nhập mã. App cộng phút, chữ, tu vi, giờ đọc, lần đọc dài và
  tiến độ sách (khớp theo tên sách). Mã ngày chỉ nhận trong tuần này, mã tuần chỉ nhận ba tuần gần nhất.
- **Không cộng hai lần**: sổ ghi theo từng máy và từng ngày, chỉ cộng phần vượt quá số đã nhận. Nhập sáu mã ngày rồi
  thêm mã tuần, hay nhập một mã hai lần, đều không thêm gì. Mã có dấu kiểm 20 bit: gõ sai một ký tự là bị từ chối.
- **Ấn tín**: thẻ Ấn tín hiện mã 21 ký tự (cảnh giới, tu vi, giới, Hỗn Độn, đạo hiệu, tông môn, chuỗi ngày) để gõ
  vào X4C; X4C hiện đúng cảnh giới và danh hiệu của đạo hữu.
- Mở sách đã có tiến độ mà chưa có vị trí (từ mã X4C) thì mở đúng chỗ theo phần trăm.
- versionCode 1001.

## Bản 6.0 · Phản Phác Quy Chân

*Đời thứ sáu. Từ đây gác sách thôi lớn thêm hệ thống mới: mọi thay đổi chỉ để người đọc quên chiếc máy, quên cả việc
dựng app, chỉ còn trang sách. Trò tu tiên vẫn chạy đủ ba phần, lặng lẽ phía sau.*

- **Tóm tắt buổi đọc**: đóng sách về Home thì hiện một bảng «Buổi đọc «tên sách»»: «Buổi này 38 phút, 9.200 chữ, +0,9
  vạn tu vi», số phút hôm nay so với mục tiêu, và mọi kỳ ngộ gặp trong buổi. Liếc qua dưới 2 phút thì không hiện.
- **Kỳ ngộ không cắt mạch đọc**: đang đọc chỉ ghi một dòng ở chân trang; popup gom hết vào bảng tóm tắt khi đóng sách.
- **Nhắc mục tiêu ngày**: còn 5 phút thì chân trang ghi «Còn 5p là đủ 30p hôm nay», đủ rồi thì «Đủ 30p hôm nay»
  (mỗi ngày một lần, theo Cài đặt › Tu tiên › Mục tiêu đọc mỗi ngày).
- versionCode 1000.

## Bản 5.2.8 · Tịnh Song Tri Thời

- **Giờ khi đọc**: đầu trang ghi giờ canh kèm giờ 24 tiếng trong ngoặc, vd. «Giờ Dần 3 khắc (04:45)»; đổi được ở
  Cài đặt › Giao diện › Đồng hồ khi đọc (canh giờ kèm 24 giờ, chỉ 24 giờ, chỉ canh giờ). Thời gian còn lại ghi theo giờ
  phút: «còn 64h57p · chương 12p» (cả ở Home và thanh tiến độ), thôi tính bằng canh giờ và khắc.
- **Popup**: khung đen dày hơn (4dp), bỏ lớp xám phủ nền và bóng đổ dưới khung, nên màn e-ink không nháy, không nhòe.
- **Cài đặt** năm thẻ: Giao diện (kiểu Home, cỡ giao diện, giữa thanh trên Home là đạo hiệu hay ngày dương và âm lịch,
  câu nói, đồng hồ khi đọc), **E-ink** (khử răng cưa, làm tươi mực, dò màn), Tu tiên, Thư viện, Thông tin. Bỏ dòng
  «Cài đặt đọc sách»: chữ và trang chỉnh ngay trong sách.
- **Font trong Cài đặt › Thư viện**: «Thêm font» chọn tệp .ttf/.otf trong máy (chọn nhiều tệp một lần, vd. thường và
  đậm), «Thư mục font» chỉ rõ chỗ chép (Bộ nhớ máy › ExactaReader › fonts) và nhận ngay khi chạm, «Font đã có» để gỡ.
- **Đếm chữ**: mỗi trang được tính tới 1.200 chữ (trước 450, trang chữ nhỏ lề hẹp bị tính thiếu). Tu tiên › Nhịp đọc
  đo được hiện số chữ một phút và số chữ trung bình một trang theo cỡ chữ, lề đang dùng.
- Tên font đang dùng trong thẻ Chữ to hơn 15%.
- versionCode 928.

## Bản 5.2.7 · Nhất Song Quy Giản

- **Hàng Font gọn lại**: một ô ghi font đang dùng và một nút **Tất cả font ▾**. Chạm vào một trong hai thì các font xổ
  xuống ngay dưới hàng, ba font một dòng (font đang dùng nền đen); chạm một font là đổi, chạm ra ngoài là đóng. Danh
  sách gồm **Font gốc của sách**, Bitter (font của app) và mọi font trong thư mục font; nhiều quá thì ô cuối «Thêm ›»
  lật sang trang sau. Bỏ hai nút font gần nhất, nút ▾ riêng và hai font máy (Có chân, Không chân).
- **Đậm nhạt cho font thêm vào**: font biến thiên (Literata, Alegreya, EB Garamond…) vẫn đậm theo nét thật. Font nét
  cố định giờ đậm rõ hơn gấp đôi (bóng chữ 0 – 0,25 – 0,5 – 0,8 – 1,1 px; trước đây mỏng tới mức Khử răng cưa xóa
  mất). Nếu thư mục có **file đậm** cùng họ (vd. `Bookerly.ttf` và `Bookerly Bold.ttf`), từ mức 4/5 app đọc thẳng bằng
  nét đậm thật của font.
- Giữ nguyên mọi thứ của 5.2.6 (menu hai bước, logo đen trắng, 4 font OFL kèm sẵn, thư mục `ExactaReader/fonts`).
- versionCode 927.

## Bản 5.2.6 · Song Hành Nhất Tuyến

- Thẻ Chữ khi đọc: **Font** một dòng riêng; **Cỡ chữ** và **Độ đậm** chung một dòng, mỗi thứ một giá trị giữa − và +.
  Độ đậm còn một ô hiện mức đang chọn (1/5 … 5/5), bấm − + thì số đổi; chạm vào số để về 3/5.
- **Menu đọc mở hai bước**: chạm giữa trang chỉ hiện thanh thẻ ở đáy (Mục lục, Chữ, Trang, «…», Home); chạm một thẻ mới
  mở bảng của thẻ ấy; chạm lại thẻ đang mở thì thu về thanh.
- **Logo đen trắng** (`tools/logo_bw.py`): cuốn sách bìa đen, gáy ba vạch trắng, ấn tròn với hành tinh có vành, khung
  viền đen trên nền trắng; bỏ sương mù, sao, màu và chuyển sắc để màn e-ink hiện sắc nét. Bản vẽ gốc nhiều màu vẫn giữ
  trong `art/logo/`.
- **Hàng Font**: hai font dùng gần nhất (chạm là đổi, font đang dùng nền đen), nút **Tất cả** mở cả danh sách (dòng cuối
  là «Thêm font từ máy»), nút **▾** xổ một danh sách ngắn các font khác ngay dưới hàng.
- **Font kèm sẵn** (giấy phép SIL OFL, chép vào máy ở lần mở đầu): Literata, Alegreya, EB Garamond (ba font biến thiên,
  chỉnh được độ đậm thật), Aleo (đủ thường, nghiêng, đậm). Giấy phép trong `assets/fonts/licenses/`.
- **Thư mục `ExactaReader/fonts`** trong bộ nhớ máy được tạo sẵn: chép file `.ttf`/`.otf` vào đó (vd. Bookerly của
  bạn), mở một cuốn sách là app tự nhận. Bookerly không kèm trong app vì là font có bản quyền.
- Giữ nguyên mọi thứ của 5.2.5 (xin iReader bật khử răng cưa, bỏ tô đậm, viền chữ cho app).
- versionCode 926.

## Bản 5.2.5 · Thư Các Tự Chủ

- **Gốc răng cưa trên iReader Neo 3**: tệp dò (`docs/do-eink.txt`) cho thấy firmware có API riêng `android.eink.api.EinkAPI`
  giữ thiết lập chữ cho **từng ứng dụng**: khử răng cưa phông (`setPackageFontAntiAlias`), tô đậm (`setPackageFontBold`),
  viền chữ (`setPackageTextStroke`), độ tương phản, chế độ làm tươi. Lớp vẽ của máy (`android.ireader.IreaderCanvas`) áp
  các thiết lập ấy vào mọi app nó không quen, nên cùng một APK mà điện thoại mịn, iReader răng cưa.
- Nay khi mở app và mỗi lần vào sách, gác sách tự xin cho chính mình: **bật khử răng cưa, bỏ tô đậm, bỏ viền chữ** (cả
  bản theo tên gói lẫn bản cho app đang mở). Làm tươi trang dùng `EinkMode.setPostMode` nếu máy có hằng GC16/GL16. Đặt
  Làm tươi mực về Mặc định thì thôi không xin nữa.
- Màn **Dò màn e-ink** thêm mục iReader: thiết lập của app trước và sau khi xin, kết quả từng lệnh, các hằng số chế độ
  làm tươi; bản đầy đủ vẫn ở `ExactaReader/do-eink.txt`.
- Menu đọc sách: tên các tinh chỉnh to hơn giá trị một chút; Độ đậm hiện **1/5 … 5/5**.
- versionCode 925.

## Bản 5.2.4 · Nhất Thể Văn Phong

- **Menu đọc sách một thang chữ**: mọi nhãn (Font, Cỡ chữ, Độ đậm, Giãn dòng…) chữ thường; mọi giá trị, lựa chọn, nút
  chữ đậm cùng một cỡ; chỉ dấu − + ‹ › nhỉnh hơn để đọc ra là dấu. Bỏ ô xám quanh giá trị; ‹ Chương ›, tên font, thẻ «…»
  cùng cỡ ấy. Chữ không vừa ô thì thu nhỏ, không bao giờ bị cắt.
- **Dò màn e-ink** gọn một trang: máy, số lớp, hàm, dịch vụ, thuộc tính tìm thấy và vài tên đáng chú ý nhất. Bản đầy đủ
  ghi vào `ExactaReader/do-eink.txt` để chép ra máy tính. Bỏ chữ «paper» và «flush» khỏi bộ lọc (khớp cả trăm tên
  không liên quan như wallpaper, nên bản trước ra 20 trang).
- versionCode 924.

## Bản 5.2.3 · Chiêu Hiền Thư Lệnh

- **Màn e-ink của iReader Neo 3** (chip MediaTek MT8168) không có cách gọi nào trong số KOReader biết (dòng Màn e-ink ghi
  `none`). Chạm dòng ấy ở Cài đặt › Thông tin để mở **Dò màn e-ink**: máy tự liệt kê các lớp, hàm, dịch vụ và thuộc tính
  hệ thống có dính tới e-ink, chia trang để chụp lại. Từ đó mới biết iReader giấu lệnh làm tươi ở đâu.
- **Độ đậm** còn năm mức 1 – 5 (nét 500 – 900); mức 3 bằng mức 5 cũ (700). Mức đang chọn nền đen chữ trắng và to hơn
  các mức khác 15%.
- **Bảng chỉnh khi đọc gọn hơn một dòng**: Font và Cỡ chữ chung một dòng; thẻ Trang hai mục một dòng (Giãn dòng · Lề,
  Giãn đoạn · Thụt đầu, rồi Căn chữ); thẻ «…» ba cột. Bảng chiếm 47% màn thay vì 56%; Mục lục vẫn cả trang.
- **Thông tin**: logo một bên, tên, phiên bản và lời giới thiệu một bên, gộp trong một khung.
- **Tông môn**: chưa vào tông thì là tán tu, một trang không chia thẻ; nút nhỏ **Bái nhập tông môn** ở góc dưới phải mở
  danh sách tông chịu nhận. Thêm **thư chiêu mộ**: ngày đọc đủ 10 phút, cách lần trước 21 ngày, một tông chịu nhận gửi thư
  (30 tình huống khác nhau), giữ 7 ngày; nhận thư thì vào tông kèm 100 cống hiến. Vào tông rồi thì không còn trang tán
  tu. Nút **?** cạnh tiêu đề mở bảng lợi ích của từng đường, vào tông và tán tu.
- versionCode 923.

## Bản 5.2.2 · Thập Lục Huyền Quang

Chữ mịn trên điện thoại mà răng cưa trên iReader: lỗi nằm ở cách màn e-ink làm tươi, không ở nét chữ.

- Nhiều máy đọc Android cho app ngoài làm tươi bằng sóng nhanh chỉ có đen và trắng (DU, A2). Viền xám làm mịn chữ bị ép
  thành đen hoặc trắng, nên chữ răng cưa; trình đọc mặc định của máy thì được làm tươi 16 mức xám.
- KOReader (android-luajit-launcher, `device/epd`) tự xin màn vẽ lại bằng sóng 16 mức xám qua API ẩn của từng hãng chip.
  Gác sách nay làm y như vậy (`ui/Epd.kt`): dò một lần xem máy có API nào (Allwinner, Rockchip đời 30xx, 33xx, 35xx,
  Qualcomm, Freescale), rồi sau mỗi lần lật trang và khi mở sách thì xin một khung GL16 (không nháy) hoặc GC16 (có nháy).
- **Làm tươi mực e-ink** ở Cài đặt › Giao diện và trong menu Thêm khi đọc: Mặc định (để máy tự làm), **Rõ nét** (mặc
  định, 16 mức xám, không nháy), Rõ nét có nháy.
- Cài đặt › Thông tin có dòng **Màn e-ink**: tên API dò được và chip của máy; nếu ghi `none` là máy không có API nào
  trong số đã biết.
- **Độ đậm** còn sáu mức đánh số **1 – 6**, hiện cả sáu ô giữa hai mũi tên ‹ › ở thẻ Chữ; mức đang chọn nền đen chữ
  trắng. Bitter dùng đúng mặt chữ của mức (300 – 800). Font thêm vào và font máy: font có trục đậm nhạt (variable) đổi
  theo trục của chính nó; font chỉ một mặt chữ thì từ mức 3 được tô dày bằng bóng chữ mềm hai bên (tròn, dưới một
  điểm ảnh), không phải đường viền góc nhọn cũ. Mức 1 và 2 của loại font này như nhau, vì font không có nét mảnh hơn.
- Thêm font gọn hơn: bỏ nút «+ Thêm» cạnh ô font; dòng cuối danh sách font là «Thêm font từ máy».
- Menu Thêm khi đọc: bỏ nút Home trùng (đã có ở thanh dưới) và mục Báo tin tu tiên ở chân trang.
- versionCode 922.

## Bản 5.2.1 · Nét Mực Vô Xỉ

Tìm ra gốc răng cưa của chữ sách: răng cưa đổi chỗ theo độ đậm.

- Từ 2.5, độ đậm nằm giữa hai nét của font được làm bằng một đường viền vẽ quanh chữ (`-webkit-text-stroke`). Chrome vẽ
  viền ấy theo đường bao của chữ với góc nhọn, nên dọc các nét cong mọc gai nhỏ: chính là răng cưa, và nó đổi theo độ đậm.
- Nay bỏ hẳn đường viền. **Độ đậm** đi theo đúng các nét có sẵn của font: Mảnh 300, Thường 400, Vừa 500, Hơi đậm 600, Đậm
  700, Rất đậm 800, Đậm nhất 900; mỗi lần bấm − + là sang một nét. Bitter dùng đúng mặt chữ của nét ấy; font khác dùng độ
  đậm của chính font.
- Độ đậm cũ trên 900 (tới 1300) nay dừng ở 900.
- versionCode 921.

## Bản 5.2 · Cửu Giai Tranh Phong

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

## Bản 5.1.2 · Tứ Phẩm Nhu Phong

5.1.1 hết răng cưa nhưng chữ chưa mịn bằng trình đọc mặc định. Nay khử răng cưa có bốn mức để tự chọn theo mắt.

- **Khử răng cưa** bốn mức: **Tắt** (không viền xám, như Sắc của 5.1.1), **Nhẹ**, **Vừa** (mặc định), **Mượt** (khử răng
  cưa đầy đủ như trình đọc thường). Mức càng cao càng giữ nhiều viền xám quanh nét: mịn hơn, nhưng nếu máy hiển thị app ở
  chế độ nhanh thì viền xám dễ bị rải chấm thành răng cưa.
- Chọn ngay khi đọc: chạm giữa trang › thẻ **Chữ** › dòng **Răng cưa**, đổi là thấy liền. Cũng có ở Cài đặt › Giao diện ›
  Khử răng cưa. Mức Tắt vẽ chữ giao diện không viền xám; các mức khác vẽ có viền.
- versionCode 912.

## Bản 5.1.1 · Thanh Văn Vô Xỉ

Sửa chữ răng cưa của 5.1. Ảnh chụp trên máy cho thấy quanh nét chữ của app có răng cưa đều đặn: viền xám khử răng cưa bị
màn e-ink rải chấm (dither) khi hiển thị app ở chế độ nhanh, còn trình đọc mặc định thì không. Độ đen của 5.1 chỉ kéo viền
ấy về tối, nên nét dày lên mà răng cưa vẫn còn.

- Bỏ **Độ đen** (đường cong kéo xám về đen trên mọi màn): nét chữ về đúng độ dày của font.
- Thêm **Nét chữ** (Cài đặt › Giao diện), mặc định **Sắc**: chữ giao diện vẽ không viền xám; trang sách đi qua ngưỡng cắt
  đúng nửa mực, mỗi điểm mép chữ hoặc là mực hoặc là giấy, không còn xám để màn hình rải chấm; nét không dày lên.
  **Mượt** là khử răng cưa như thường, hợp khi máy hiển thị app ở chế độ rõ nét. Ảnh minh họa trong sách cũng thành
  đen trắng ở chế độ Sắc.
- Chữ sách vẫn đen tuyền như 5.1.
- versionCode 911.

## Bản 5.1 · Huyền Mặc Thanh Văn

Bản tu bổ cho mực và trang: chữ đen sâu, sắc hơn trên e-ink, lật trang không trượt, đọc chữ dài theo trang.

- **Đánh số lại phiên bản** cho đúng thứ bậc, hết đoạn nhảy cóc: các bản sau 4.4.1 nay là 4.5, 4.5.1, 4.5.2 và 5.0
  (bản cài đổi tên theo, trong `luu-tru/apk/`). versionCode vẫn tăng dần nên cài đè được.
- **Độ đen** (Cài đặt › Giao diện, mặc định Sâu nhất): mọi màn, cả trang sách, đi qua một đường cong tương phản, kéo nét
  xám (mép chữ, chữ phụ) về đen; nền trắng giữ trắng. Bốn mức: Tắt, Nhẹ, Đậm, Sâu nhất. Chữ trong sách đen tuyền
  (Readium mặc định #121212); chữ phụ của giao diện đậm hơn; chữ giao diện vẽ với hinting và vị trí subpixel cho nét sắc.
- **Lật trang không trượt**: vuốt ngang trong trang sách giờ nhảy trang như chạm, không còn hiệu ứng trượt để lại bóng
  mờ. Vuốt trái là trang sau. Nhấn giữ rồi kéo vẫn để chọn chữ.
- **Icon menu đọc sách** thành nét đơn đen (Mục lục, Chữ, Trang, Khác, Home, Thư viện, Bế quan, Làm sạch), không còn pixel.
- **Popup** chữ to hơn: lời 21sp, tiêu đề 24sp.
- **Cài đặt › Thông tin**: bỏ Nhật ký lỗi và dòng lỗi gần nhất (tệp nhật ký vẫn ghi như cũ); thêm đoạn giới thiệu Tiên
  Thư Các dưới logo.
- **Biên niên phát triển** viết lại thành một câu chuyện tám hồi (khoảng 1.400 chữ), đọc từng trang bằng ‹ Trước / Sau ›.
- **Luật tu tiên** thành màn riêng lật trang thay cho popup cuộn, thêm luật Phi thăng và Lục Giới, Cửu Tiêu và các cõi,
  Hỗn Độn và Khai Thiên.
- versionCode 910.

## Bản 5.0 · Hỗn Độn Khai Thiên

Phần ba, cũng là tận cùng con đường tu: sau Quy Nhất, cửa Hỗn Độn mở.

- **Hỗn Độn cửu trọng**: Hồng Mông, Thái Sơ, Thái Thủy, Thái Tố, Thái Cực, Lưỡng Nghi, Tứ Tượng, Bát Quái, Vô Cực. Mỗi trọng
  cần đủ chữ đọc tính từ ngày Quy Nhất (30 vạn tới 640 vạn, cộng dồn) và một lần **chứng đạo**.
- **Chứng đạo** là một lối đọc đã gặp trên đường tu, đếm từ ngày phá trọng trước: 7 ngày liền; 15 ngày từ 20 phút; 5 buổi
  liền từ 60 phút; sách của 4 tác giả; đọc lại 2 vạn chữ; 4 đêm 30 phút sau 22 giờ; chuỗi 14 ngày; 3 buổi từ 90 phút;
  30 ngày từ 30 phút. Không hạn ngày, chậm không mất gì. Đủ cả hai thì tự bấm phá trọng (chạm hai lần).
- **Khai Thiên**: phá đủ chín trọng, đạo hữu mở thế giới của riêng mình và đặt tên (bỏ trống thì là Tiên Thư giới). Đạo
  hiệu «Khai Thiên Đạo Chủ», màn kết của cả trò chơi.
- **Kỷ nguyên vô tận**: sau Khai Thiên mỗi 50 vạn chữ đọc là một kỷ nguyên (Hồng Hoang kỷ, Thượng Cổ kỷ … Quy Chân kỷ, hết
  vòng thì đếm lại «thứ 2», «thứ 3»), không bao giờ hết.
- Màn **Hỗn Độn** ba thẻ: Cửu trọng, Chứng đạo, Khai thiên. Vào từ dòng Hỗn Độn trên Home, hoặc nút cuối trang Quy Nhất ở
  màn giới. Tiến độ lưu cùng dữ liệu Tiên lộ, có trong sao lưu.
- **Bỏ hẳn hình tướng nhân vật**: không còn màn Hình tướng, chân dung trên Home; Home trở lại câu chào như 4.4.1.
- Sửa câu chữ cũ: tiền đình không còn ghi «phần hai chưa mở».
- versionCode 900.

## Bản 4.5.2 · Hiệp Khách Hành · Họa lại

Vẽ lại bốn hiệp khách thành chân dung, thon gọn và nét cao hơn.

- **Chân dung nửa người**, mặt nghiêng nhẹ (ba phần tư): mắt gần to hơn mắt xa, tai và má bên phải, sống mũi đổ bóng.
- **Nét gấp đôi**: mỗi hình 80 × 80 ô (4.5.1 là 40 × 44 ô cả người), xuất 240 × 240 điểm ảnh, không nhòe.
- **Dựng khối, đổ bóng** (`tools/vo_hiep.py`): tóc, giáp vai tròn sáng trên trái; da mịn; áo dải sáng bên trái, tối
  bên phải; bộ phận nằm trên kẻ nét tối lên bộ phận nằm dưới; cả hình có viền ngoài.
- **Bốn hiệp khách**: Thiếu Hiệp búi tóc, đuôi tóc, dải lụa đỏ; Thư Sinh mũ nho, tóc rẽ ngôi; Lãng Khách nón tre, tóc
  dài, râu lún phún, mặt khuất bóng nón; Võ Tăng sáu chấm hương, tràng hạt quanh cổ, cà sa chéo vai.
- **Y phục năm bậc**: vải thô có miếng vá; nhuộm viền; viền vàng, mây thêu trước ngực; giáp vai và cổ áo choàng; tiên
  y trắng, giáp vàng, vầng sáng sau đầu. Thu Đông: áo khoác vai, cổ lông.
- **Đạo cụ hai lớp**: kiếm, búa đeo sau lưng (chuôi nhô qua vai), lá bùa, sách, linh châu, đèn lồng, đỉnh vàng bay
  bên vai; thiên nhãn trên trán; Thể tu giơ nắm tay quấn vải, đeo hộ uyển.
- Ô hình trên Home gọn hơn (chân dung vuông, nhỏ hơn hình cả người của 4.5.1). Mọi luật của 4.5.1 giữ nguyên.
  versionCode 882.

Ở 5.0 hình tướng nhân vật bị bỏ hẳn (màn Hình tướng, chân dung trên Home, `tools/vo_hiep.py` cất vào `luu-tru/cong-cu/4.5/`).

## Bản 4.5.1 · Hiệp Khách Hành

Sửa lại bản 4.5 theo ý đạo hữu: bỏ những hình vẽ lại chưa đẹp, giữ một bộ hình tướng võ hiệp vẽ kỹ.

- **Bỏ hẳn linh thú**: không còn gặp, thuần phục, nuôi; mọi phần thưởng của linh thú cũng bỏ. Luyện bảo, khai lô giữ
  nguyên. Dữ liệu linh thú cũ trong bản lưu được bỏ qua.
- **Pháp bảo, đan phù** trở lại hình của 4.4.1; khoáng thạch, luyện bảo, icon giữ như 4.5.
- **Bốn hiệp khách** pixel toàn thân, kiểu chibi võ hiệp, vẽ tay từng ô (`tools/vo_hiep.py`): Thiếu Hiệp (kiếm khách
  búi tóc, dải lụa đỏ), Thư Sinh (khăn nho, tay áo rộng), Lãng Khách (nón tre, râu lún phún), Võ Tăng (đầu trọc, tràng
  hạt, cà sa). Đứng bên trái câu chào trên Home; chạm vào để đổi.
- **Y phục năm bậc theo cảnh giới**: áo vải thô (Luyện Khí), áo nhuộm viền (Kim Đan), viền vàng và ngọc bội (Hóa
  Thần), giáp vai và áo choàng (Hợp Thể), tiên y và hào quang (Tiên nhân).
- **Hai mùa theo tiết khí**, tự đổi: Xuân Hạ (từ Lập xuân) áo mỏng sáng màu; Thu Đông (từ Lập thu) áo choàng, cổ lông.
- **Đạo cụ theo đạo lộ × ba cấp** (Nhập môn; Tiểu thành từ Hóa Thần; Đại thành từ Đại Thừa): Pháp tu lá bùa → quyển
  sách → linh châu bay; Thể tu vải quấn tay → hộ uyển sắt → hộ uyển vàng; Thần tu đèn lồng → thiên nhãn → thiên nhãn
  sáng; Kiếm tu kiếm vỏ gỗ → ngọc kiếm → phi kiếm vàng; Bách nghệ búa rèn → búa và hồ lô → đỉnh vàng.
- Màn **Hình tướng** ba thẻ: Hiệp khách (chọn một trong bốn), Y phục (năm bậc × hai mùa), Đạo cụ (năm đạo × ba cấp).
- Tông môn, Quy Nhất không còn chân dung đối thủ, sứ giả. Tĩnh tâm khi đọc giữ nguyên.
- versionCode 881.

Ở 4.5.2 bốn hiệp khách được vẽ lại thành chân dung; xem bản 4.5.2.

## Bản 4.5 · Vạn Cổ Thư Đăng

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

Ở 4.5.1 linh thú, 24 nhân vật, sáu khung phẩm và các hình vẽ lại của 4.5 đã bỏ; xem bản 4.5.1.

## Bản 4.4.1 · Tiên Thư Ấn Ký

- **Icon phần mềm** là tranh của chính đạo hữu «Tiên Thư Các · Tiên Nhân»: cuốn sách pixel bìa xanh, ấn Tiên Nhân giữa
  bìa, sương mù và sao quanh. Dùng nguyên tranh (giữ ở `art/logo`), chỉ thu nhỏ cho từng cỡ bằng `tools/logo_user.py`;
  icon thích ứng đặt tranh nền trong suốt vào vùng an toàn, nền cùng màu xanh đêm của tranh. Logo trong app cũng là tranh
  này. Gác sách vẽ ở bản 4.4 cất ở `luu-tru/cong-cu/logo_gac_sach.py`.
- versionCode 441.

## Bản 4.4 · Tiên Thư Khai Các

- **Đổi tên app thành Tiên Thư Các**: tên dưới icon, trong Cài đặt, Thư viện, màn kết phần hai; file cài từ nay là
  `dist/Tien-Thu-Cac-<bản>.apk`. Tên gói giữ nguyên nên cài đè được, dữ liệu không mất. Để khỏi lẫn với tên app, cơ sở của
  giới Thư Hải đổi thành **Văn Các**, thế lực «Thiên Thư Các» đổi thành **Thiên Thư Lâu**.
- **Logo mới** (`luu-tru/cong-cu/logo_gac_sach.py`), pixel trên lưới 64: một tòa gác sách ba tầng mái ngọc, tường son cột vàng, cửa mở trên
  cuốn sách đang sáng, đứng trên thềm đá và mây, trăng tròn phía sau, nền xanh đêm (cả nền của icon thích ứng).
- **Thập đại cảnh giới**: mười dấu cảnh giới là tranh pixel của chính đạo hữu, dùng nguyên bản (Luyện Khí, Trúc Cơ, Kim
  Đan, Nguyên Anh, Hóa Thần, Luyện Hư, Hợp Thể, Đại Thừa, Phi Thăng, Tiên Nhân).
- versionCode 440.

## Bản 4.3 · Ngọc Thiêm Ký Lộ

- **Đánh dấu trang**: ấn giữ góc phải phía trên của trang sách để đánh dấu, một dải dấu đen hiện ở góc; ấn giữ lần nữa để
  bỏ. Chạm thường ở góc ấy vẫn lật trang như cũ. Menu đọc › Mục lục có nút **Dấu trang**: danh sách các trang đã đánh dấu
  (chương, phần trăm), chạm để tới, chạm ✕ hai lần để bỏ.
- **Lò luyện không còn kẹt**:
  - Lò chỉ tự nạp khoáng thạch khai lô được ở cảnh giới hiện tại (Thiên phẩm từ Trúc Cơ, Âm Dương từ Nguyên Anh, Hỗn Độn từ
    Hóa Thần); phẩm cao hơn chờ trong túi, đặt tay vẫn được và có ghi «khó khai lô lúc này».
  - Điều kiện khai lô chỉ gieo những điều đã gần tầm (ví dụ «Luyện Hư» chỉ khi đã Hóa Thần); không có thì là tâm ma.
  - **Phong ấn**: pháp bảo đã thành hình đang chờ khai lô có thể phong ấn cất đi, ô lò trống để luyện món khác; đưa lại vào
    lò từ nút ở trang Lò luyện (điều kiện và tụ linh giữ nguyên, nhiệm vụ khai lô làm lại).
  - Kiếp phá lô hỏng chỉ độ lại kiếp; nhiệm vụ và điều kiện khai lô đã xong được giữ.
- **Menu đọc**: các nút dưới cùng hiện đúng icon; nút đang chọn có khung bao (trước đây nút không chọn bị tô xám thành bóng
  mờ).
- **Popup**: nút và các dòng chọn to hơn (cao 64 – 68 dp, chữ 20 sp) cho dễ bấm.
- **Dấu cảnh giới** vẽ lại trên lưới 64 (nét gấp đôi), chi tiết hơn: hai luồng khí xoáy, đài trúc cơ ba bậc và trụ ngọc,
  kim đan có vành khí, nguyên anh trên sen hai lớp, ba ngọn lửa thần, hư không chứa sao, Thái Cực với bát quái, pháp luân
  có nụ sen, phi thăng qua mây sấm, sao tiên trên mây.
- Kiểm tra: một test lưu rồi đọc lại toàn bộ trạng thái (sách, dấu trang, lò, phong ấn, sáu giới, Quy Nhất) phải ra y như
  cũ; Thư Hải không gom lại tác giả mỗi lần lật trang.
- versionCode 430.

## Bản 4.2.1 · Linh Quang Nội Uẩn

- **Luyện bảo không còn là kiếm**: ba giai đoạn đầu giữ nguyên (khoáng thạch trên lửa, giọt nóng chảy, phôi nóng). Từ
  giai đoạn 4 là một **bảo phôi** chung, khai lô ra hình gì cũng được, càng về sau càng hoàn mỹ:
  - Khắc trận văn: khối thô bằng chất của phẩm, trận văn khắc lên, lơ lửng trên vòng trận.
  - **Uẩn linh** (thay cho «Khai phong», vốn là mài lưỡi kiếm): khối đã cắt thành bảo thạch, đặt trên đài, quanh có linh
    quang mờ.
  - Thành hình: bảo thạch sáng từ bên trong, trên đài hai tầng, hào quang và tia sáng quanh.
  - Mỗi phẩm khác một chút: Hoàng sắt xám đài sắt; Huyền tinh thiết; Địa hồng ngọc đài vàng; Thiên lửa đài vàng cuộn mây;
    Âm Dương bảo thạch Thái Cực; Hỗn Độn ngọc hỗn độn nửa thực nửa hư trên đài sen vàng.
- **Icon theo chuẩn icon Pháp bảo**: bộ pixel đen trắng của 4.2 thay bằng bộ vẽ lại từng cái (`tools/icon_art.py`), mỗi icon
  là một vật có khối, viền tối, đổ sáng từ trên trái, hiện bằng sáu sắc xám như icon Pháp bảo: cửa đá dán phù (bế quan),
  quyển trục (công pháp), đan đỉnh, lò luyện có lửa, núi có đường lên (Tiên lộ), cửa trăng trong núi (động phủ), cổng
  tông môn, cung điện ba tầng, mây sấm, thẻ ngọc (đạo hiệu), lịch có trăng (niên kỷ)… và mười dấu cảnh giới (xoáy khí, đài
  trúc cơ, kim đan, nguyên anh trên sen, ngọn lửa thần, hư không, Thái Cực, pháp luân, phi thăng qua mây sấm, sao tiên).
- versionCode 421.

## Bản 4.2 · Bách Luyện Thành Cương

- **Pháp bảo theo phẩm**: sáu giai đoạn luyện bảo giờ khác nhau theo phẩm (36 hình, `tools/luyen_bao.py`). Giai đoạn 1 là
  chính khoáng thạch của phẩm ấy trên lửa; từ giai đoạn 2 mỗi phẩm luyện ra thanh kiếm của mình:
  - Hoàng phẩm: sắt xám thô, hộ thủ thanh sắt, chuôi gỗ, khắc trận văn chỉ là vết búa.
  - Huyền phẩm: tinh thiết xanh, hộ thủ thép, chuôi quấn, một trận văn.
  - Địa phẩm: hộ thủ vàng đính hồng ngọc, tua đỏ.
  - Thiên phẩm: thiên thiết viền lửa, hộ thủ vàng cuộn mây, tua lửa.
  - Âm Dương phẩm: lưỡi nửa ngày nửa đêm, hộ thủ là Thái Cực, hai luồng khí tức.
  - Hỗn Độn phẩm: lưỡi ngọc hỗn độn, mũi kiếm nửa thực nửa hư, hộ thủ đài sen vàng ôm viên ngọc.
- **Icon pixel đen trắng**: mọi icon trong app (28 icon nút và tab, 10 dấu cảnh giới, icon Pháp bảo) vẽ lại trên lưới 64 ô,
  chỉ đen và trắng: viền đen một ô, thân đen điểm trắng một ô trong bốn, vệt sáng trắng ở mép trên trái, nét mảnh giữ
  nguyên (`tools/icon_pixel.py`; bản vẽ gốc giữ ở `tools/icon_src`). Icon trên nút đen dùng bóng đen của chính hình ấy, tô
  trắng.
- versionCode 420.

## Bản 4.1 · Lô Hỏa Thuần Thanh

- **Sáu giai đoạn luyện bảo**: mỗi 20% chữ của một ô lò lên một giai đoạn: Phôi liệu, Luyện hỏa, Đúc phôi, Khắc trận văn,
  Khai phong (từ 4.2.1: Uẩn linh); đủ chữ là **Thành hình**. Mỗi ô lò (cả ô sách lẫn ô khoáng thạch) hiện chính pháp bảo đang luyện ở giai đoạn
  của nó, vẽ pixel cùng phong cách khoáng thạch (`tools/luyen_bao.py`), thay cho bìa sách.
- **Khai lô theo phẩm**: thành hình chưa phải xuất thế.
  - Hoàng phẩm (phàm binh): thành hình là xuất thế ngay.
  - Huyền phẩm (linh khí): nhiệm vụ khai lô 2 ngày đọc từ 15 phút. Địa phẩm (bảo khí): 3 ngày từ 20 phút.
  - Thiên phẩm (pháp bảo): nhiệm vụ 3 ngày từ 25 phút, rồi một **điều kiện khai lô** (Trúc Cơ, linh căn đã thức tỉnh, đã
    bái nhập tông môn, tâm ma dưới 30), rồi kiếp phá lô.
  - Âm Dương phẩm (tiên khí): nhiệm vụ 4 ngày từ 30 phút; điều kiện (Nguyên Anh, đệ tử nội môn, đã bước lên tiên lộ, công
    pháp tầng 5); kiếp phá lô.
  - Hỗn Độn phẩm (thần khí): nhiệm vụ 5 ngày từ 30 phút; điều kiện (Luyện Hư, chân truyền, công pháp tầng 9, tâm ma dưới
    10); kiếp phá lô.
- **Tụ linh**: chưa đủ điều kiện thì đổi bằng tụ linh: Tụ Linh Đan (1, 2, 3 viên theo phẩm), Tụ Linh trận đặt ở trận nhãn
  động phủ, linh thạch (320, 700, 1.500), tu vi (2, 3, 4 vạn), rồi bế quan tới cùng 60, 75 hoặc 90 phút. Chạm ô lò đang chờ
  điều kiện để xem đủ thiếu từng thứ và bắt đầu tụ linh.
- **Home kiểu bảng**: ô Pháp bảo cao hơn (bằng ô pháp bảo cũ cộng nút Niên kỷ), hiện pháp bảo đang luyện ở giai đoạn của
  nó, tên giai đoạn hoặc việc khai lô đang chờ, và dải sáu giai đoạn. Đạo hiệu và Cài đặt, ít dùng, chung chỗ của một nút
  dưới ô pháp bảo (từ Hóa Thần, nút Đạo hiệu nhường chỗ cho Linh giới, Tiên đồ hay cơ sở của giới; thanh trên vẫn mở Đạo
  hiệu). Hàng nút dưới: Công pháp, Tiên lộ, Động phủ, Tông môn, Niên kỷ. Lò trống ghi «Lò chưa nhóm lửa», không còn dòng
  chữ bị cắt.
- versionCode 410.

## Bản 4.0 · Hỗn Nguyên Nhất Khí

Phần hai viên mãn: ba giới cuối mở cửa, không giới nào còn chờ ở tiền đình, và Quy Nhất khép lại Lục Giới. Mỗi giới có trang
Luật riêng, ba gian cơ sở, ba thế lực, chín bậc ưu đãi và ba tiên kiếp.

**Hồng Hoang Cổ Địa · Chiến Tiên · Tổ Địa** (đọc buổi dài)
- **Khí huyết**: mỗi 10 phút trong một buổi đọc liền từ 45 phút một điểm; buổi từ 90 phút gấp đôi, từ 120 phút gấp ba. Buổi
  ngắn không ra khí huyết.
- **Huyết mạch** thức tỉnh ở bậc 2 theo thói quen đọc từ ngày qua cửa: Long (buổi rất dài, +6%), Phượng (đọc sáng sớm),
  Kỳ Lân (đọc trọn nhiều cuốn), Huyền Vũ (chuỗi dài, tiên kiếp +5%), Bạch Hổ (nhiều chữ một ngày), Côn Bằng (nhiều tác giả).
  Bậc 6 **hóa hình**: ưu đãi nhân đôi.
- **Săn hoang thú**: mỗi tuần một hoang thú (Thao Thiết, Cùng Kỳ, Cửu Anh…), hạ bằng 3 buổi liền từ 45 phút: +15 khí huyết,
  +3 tiên thạch.
- Tổ địa: Tế đàn, Thú lan (bản mệnh thành thú đồng hành), Đấu trường. Thế lực Long tộc, Phượng tộc, Kỳ Lân tộc. Chiến văn
  chín bậc (Đồng Bì Văn … Chiến Tổ Văn).
- Kiếp: Phản tổ kiếp (7 ngày trong 14 ngày, mỗi ngày một buổi liền 90 phút); Đại kiếp Chiến Tổ (20 ngày trong 30 ngày, buổi
  liền 120 phút).

**Vong Xuyên Bỉ Ngạn · Minh Tiên · Minh Phủ** (đọc lại, đọc nốt sách bỏ dở)
- **Hồn lực**: mỗi 2.000 chữ đọc lại một điểm (sách đã trọn đọc lại, sách bỏ dở từ 90 ngày đọc tiếp); sách mới một phần tư.
  Siêu độ một oan hồn +30, mỗi lần chuyển thế +10.
- **Sổ sinh tử** (Cơ sở, trang 2): mỗi cuốn bỏ dở từ một tháng là một oan hồn; đọc tiếp tới hết thì tên được gạch.
- **Vong Xuyên độ**: mỗi tháng một cuốn đã đọc trọn từ nửa năm trước làm thuyền; đọc lại tới hết trong tháng: +80 hồn lực.
- Ở minh giới **đứt chuỗi không sinh tâm ma**.
- Minh phủ: Luân hồi bàn, Vọng hương đài, Bỉ ngạn hoa viên. Thế lực Thập Điện Minh Phủ, Bỉ Ngạn Hoa Cốc, Luân Hồi Ty.
- Kiếp: Luân hồi kiếp (trong 30 ngày đọc lại trọn một cuốn từ 30 vạn chữ); Đại kiếp Minh Đế (trong 120 ngày siêu độ 9 oan
  hồn).

**Thư Hải Vô Nhai · Văn Tiên · Thư Các** (đọc rộng nhiều tác giả)
- **Văn khí**: tác giả mới đọc trọn +40 (cuốn thứ hai +15, thứ ba +8, sau đó +4); ngày đọc sách của tác giả chưa đọc trọn +1;
  thể loại hoặc ngôn ngữ mới +25.
- **Thần quốc**: mỗi tác giả đã đọc trọn là một hòn đảo (Hải đồ ở Cơ sở, trang 2). Từ bậc 2, mỗi tuần **tín niệm** cho văn
  khí bằng nửa số đảo, đảo từ 3 cuốn tính đôi.
- **Văn mạch**: 5 tác giả cùng thể loại thành một quần đảo, mở một văn mạch: +3% văn khí.
- Thư các: Hải đồ, Hàn lâm viện, Mặc trì. Thế lực Hàn Lâm Thư Viện, Thiên Thư Các, Vạn Thư Đảo. Văn bảo chín bậc (Tùng Yên
  Mặc … Hà Đồ, Lạc Thư).
- Kiếp: Văn kiếp (trong 45 ngày đọc trọn sách của 3 tác giả mới); Đại kiếp Thánh Đế (9 tác giả mới trong 120 ngày).

**Quy Nhất** (Tiên vị, trang 3)
- Từ bậc 6, mỗi tháng một **sứ giả** của giới khác ghé qua, giao một việc theo lối đọc của giới họ (đọc 20 ngày, 5 đêm,
  chuỗi 10 ngày, 3 buổi 90 phút, đọc lại 3 vạn chữ, sách của 3 tác giả). Xong: +60 **hỗn nguyên khí**.
- Bậc 9 cùng 600 hỗn nguyên khí mở **Quy Nhất**: sáu giới vốn là một, đạo hiệu «Hỗn Nguyên Đạo Tổ», Home ghi Quy Nhất, cửa
  Hỗn Độn để ngỏ cho phần ba.

Khác: kiếp đếm theo việc (cuốn, oan hồn, tác giả) hiện đúng đơn vị; Kinh lâu của Bát Nhã, Sổ sinh tử và Hải đồ dùng chung
một kiểu trang sổ. versionCode 400.

## Bản 3.7 · Liên Đài Hóa Độ

Giới thứ ba của phần hai mở cửa: **Bát Nhã Liên Đài**, nơi người đọc đều ngày thành Thiền Tiên. Chữ đọc chỉ là duyên; lên
bậc tiên vị nhờ **công đức**.

- **Công đức**: ngày đọc đủ 30 phút, không nhảy chương +2; mỗi 7 ngày chuỗi +1; đọc trọn một cuốn +20 (cuốn bỏ dở được đọc
  tiếp tới hết +35). Nhảy chương −2; ngày tâm ma từ 50 không có công đức. Những ngày ở tiền đình được quy đổi hồi tố.
- **Xá lợi**: mỗi 300 công đức kết một viên. Xá lợi tự giữ chuỗi qua một ngày lỡ (tắt được), hoặc đỡ một lần tiên kiếp hỏng:
  kiếp vẫn phải độ lại nhưng không bị thương thế.
- **Độ hóa đồng đạo**: mỗi tháng một đồng đạo lạc trong một cuốn của thư viện đã bỏ dở từ một tháng trở lên. Đọc tiếp cuốn ấy
  3 ngày, mỗi ngày từ 10 phút: +40 công đức.
- **Thiền Viện**: Kinh lâu (mỗi cuốn đọc trọn từ ngày qua cửa thành một bộ kinh trên giá, mỗi cấp thêm 4 công đức một bộ;
  trang riêng liệt kê các bộ kinh), Xá lợi tháp (xá lợi kết sớm hơn 20 công đức mỗi cấp), Liên trì (mỗi ngày đọc tâm ma lắng
  xuống 1 mỗi cấp).
- **Liên tòa** chín bậc (Bồ Đoàn Tòa … Liên Hoa Thánh Tòa); thế lực Tây Lĩnh Thiền Viện, Liên Trì Tịnh Xá, Bồ Đề Học Đường;
  việc tháng gồm giữ chuỗi 14 ngày và độ hóa một đồng đạo.
- **Kiếp**: Vô niệm kiếp (bậc 3, 6): 21 ngày trong 30 ngày, mỗi ngày một buổi liền từ 45 phút, không nhảy chương. Đại kiếp
  Liên Hoa (bậc 9): 49 ngày liền đọc từ 10 phút trong 70 ngày; ngày lỡ không có xá lợi giữ thì chuỗi tính lại.
- Pháp khí thiền (tiên khí) từ cấp 9: nhảy chương không trừ công đức.
- versionCode 370.

## Bản 3.6 · Cổ Vận Thanh Phong

- **Kỳ ngộ lục** (Niên kỷ › Kỳ ngộ) xếp hai cột: kỳ ngộ đã hữu duyên có khung, chữ đậm, chạm để đọc lại tích truyện; kỳ ngộ
  chưa gặp xám mờ. **Giấu duyên khởi và tỉ lệ**: không còn ghi điều kiện gặp hay phần trăm, kể cả trong lời báo khi gặp.
- **Lối đọc** viết lại theo giọng cổ phong: Đạo tích ba mươi ngày (đèn khuya, đọc sớm, tĩnh tọa, lật vượt trang, ngũ đạo quân
  bình, ôn cố tri tân, cố thư trùng duyên, kinh quyển, môn loại, văn tự), Canh giờ đèn sách.
- **Đạo lộ đổi thành Tiên lộ** ở mọi nơi (nút Home, màn, lời nhắc). Tab chín bậc của phần hai đổi thành **Tiên vị** cho khỏi
  trùng tên.
- **Câu chữ cổ phong**: bỏ các câu ngạn ngữ tiếng Anh, Pháp, La-tinh…; thay bằng 60 châm ngôn Hán Việt có giải nghĩa (Lão Tử,
  Trang Tử, Khổng Tử, Mạnh Tử, Tuân Tử, Kinh Dịch, Gia Cát Lượng, Trần Nhân Tông, Mãn Giác thiền sư…). «Hỏi đạo trường sinh»
  thành «Vấn đạo trường sinh»; câu chào Home theo canh giờ («Giờ Mão, tử khí đông lai»…); gọi người tu là «đạo hữu» thay cho
  «bạn».
- **Pháp bảo vẽ lại** theo pixel của khoáng thạch: một phi kiếm hộ thủ vàng, tua đỏ, cưỡi tường vân, ở ô lò trống, Bảo khố
  trống và Home. Icon «Pháp bảo» là chính hình ấy chuyển đen trắng.
- **Icon app vẽ lại** cùng phong cách pixel: ba cuốn sách đỏ, lam, vàng thành bậc thang lên vầng trăng, mây và sao.
- **Trình đọc**: giãn dòng, giãn đoạn, lề hai bên và thụt đầu dòng đều tính bằng **em** (lề trước đây là phần trăm của lề
  Readium tính bằng px). Thụt đầu dòng chỉnh 0 – 4 em. Mở menu không còn hiện thêm dòng tên truyện dưới thanh trên.
- **Home kiểu bảng**: hàng nút dưới còn 5 (Công pháp, Tiên lộ, Động phủ, Tông môn, Đạo hiệu/giới), to hơn; Niên kỷ và Cài
  đặt lên cột phải dưới ô pháp bảo (ô pháp bảo thấp lại).
- Sửa một test phụ thuộc giờ chạy (chữ đọc đúng giờ hành được nhân 1,5).
- versionCode 360.

## Bản 3.5 · Huyết Nguyệt Đương Không

- **Huyết Nguyệt Trầm Uyên mở phần hai** (giới thứ hai sau Cửu Tiêu). Người tu đang đứng ở tiền đình được đưa vào tiên lộ: chữ
  từ ngày qua cửa tính đủ, những ngày ở tiền đình quy ra ma khí theo sổ đọc, linh thạch đổi tiên thạch 100 : 1. Chín bậc Nghịch
  Tiên → Nghịch Thiên Ma Đế; Home hiện bậc của giới, nút giới là **Ma Cung**.
- **Ma khí**: mỗi 10 phút đọc từ 22 tới 4 giờ một điểm, đêm rằm gấp đôi; tâm ma từ 40 thêm mỗi ngày một điểm mỗi 10 tâm ma;
  đột phá hỏng, kiếp hỏng +20 (ngã là có lời). Tâm ma ở giới này không trừ gì.
- **Ma công**: đặt cược một phần ma khí vào một lời thề đọc (sáu lời thề: 3 đêm liền 40 phút, 7 ngày liền 30 phút, 5 đêm trong
  7 ngày, đọc trọn một cuốn trong 10 ngày, 10 vạn chữ trong 7 ngày, 14 ngày liền 20 phút). Giữ lời nhận gấp đôi, phá mất phần
  cược. Mỗi tuần một lời thề; cược tối đa một phần tư ma khí bảy ngày qua (Ám điện, ma ấn thứ hai nâng lên), nên đường liều
  nhanh hơn tối đa khoảng một phần tư.
- **Phản phệ**: tâm ma vượt 90 thì mất ma khí ba ngày gần nhất, tâm ma về 60.
- **Ma ấn** chín bậc (thay tiên chức), **Ma cung** ba gian (Huyết trì: ma binh +1% ma khí mỗi cấp; Ma binh doanh: tiên kiếp +2%;
  Ám điện: cược thêm, thua được hoàn một phần), ba thế lực **Huyết Hải Ma Cung, U Ảnh Điện, Thiên Ma Lĩnh** với việc tháng theo
  lối đêm.
- **Tâm ma đại kiếp** (bậc 3, 6): 14 ngày trong 30 ngày đọc, tâm ma giữ trong 40 – 80. **Đại kiếp Ma Đế** (bậc 9): 21 đêm trong
  30 ngày, tâm ma không vượt 90.
- Khung tiên lộ tách luật riêng của từng giới (`GioiRules`), để các giới sau gắn vào; Cửu Tiêu giữ nguyên luật cũ.
- **Logo mới, tối giản**: ba cuốn sách xếp thành bậc thang đi lên một vầng trăng tròn: vạn quyển thành tiên đồ. Trắng trên đen,
  cho cả icon launcher.
- versionCode 350.

## Bản 3.4 · Tàng Kinh Cửu Lâu

- **Chín tầng lầu**: mỗi ngọc giản nằm ở một tầng (công pháp theo phẩm: Hoàng ở Nhất lâu, Huyền Nhị lâu, Địa Tam lâu, Thiên
  Ngũ lâu, Linh Thất lâu, Tiên Cửu lâu; tâm pháp và thuật pháp mỗi bộ một tầng).
  - Tầng 1 – 3 mở cho mọi người, mượn bằng linh thạch (40, 60, 90).
  - Tầng 4 – 6 cần ở trong tông và cống hiến từng có 300, 800, 1.500; tầng 7 – 9 cần chức Chân truyền, Trưởng lão, Thái thượng
    trưởng lão. Từ tầng 4 trả bằng **cống hiến**, và đó là kinh các của tông: giữ trước các mạch hợp đường tu của tông.
  - Bộ công pháp đúng phẩm cửa kế tiếp cần luôn có: ở tầng của nó nếu đã mở, không thì ở Tam lâu, giá cao hơn. Không ai bị kẹt
    cửa vì chưa vào tông.
  - Mỗi thứ Hai các tầng đổi sách. Đan phương vẫn học được ngay.
- **Án tham ngộ**: ngọc giản mượn ở Tàng Kinh hay đổi ở Bảo khố tông môn nằm trên giá; quyển đầu nằm trên án và nhận chữ đọc
  ở bất kỳ cuốn nào, đủ chữ thì học được: Hoàng 1 vạn, Huyền 1,5 vạn, Địa 2,5 vạn … Tiên 30 vạn. Chạm quyển trên giá để đặt lên
  án. Tông Vạn Quyển tham ngộ nhanh 25%. Ngọc giản rơi từ kỳ ngộ, bí cảnh vẫn học ngay.
- **Tàn quyển**: công pháp Linh và Tiên phẩm rơi ở kỳ ngộ, bí cảnh thành 3 – 5 mảnh; đủ mảnh thì tự ghép, lên giá tham ngộ.
- **Phản tông thì phế công**: bộ học từ kinh các hay Bảo khố của một tông đã phản mất đặc hiệu tầng 5 và tuyệt học, cho tới khi
  đổi sang bộ khác cùng mạch.
- **Đồ phổ** (tab mới): 126 công pháp, tâm pháp, thuật pháp; bộ đã thấy hiện tên, bộ chưa thấy hiện bóng mờ với mạch, phẩm và
  tầng lầu cất nó.
- **Tự sáng công pháp** (từ Hóa Thần): hai bộ viên mãn và 10 ngộ tính thành một bộ mang tên người tu đặt. Phẩm bằng bộ thấp hơn
  cộng một, giữ mạch của bộ thứ nhất, lấy một đặc hiệu mỗi bên (đặc hiệu của bộ thứ nhất làm tuyệt học), không có khuyết điểm.
  Tối đa ba bộ.
- versionCode 340.

## Bản 3.3 · Thần Thông Quảng Đại

- **36 thuật pháp, sáu loại**: công kích 9, phòng ngự 7, độn thuật 5, phụ trợ 4, thần thông 5, và loại mới **khống chế** 6
  (Khốn Long Tác, Đằng La Triền, Băng Phong Thuật, Định Thân Thuật, Lôi Võng Thuật, Mê Hồn Chú). 15 thuật cũ giữ nguyên.
- **Thi triển**: thuật được dùng khi biến cố tới.
  - Bí cảnh: thi triển công kích (trúng hay trượt theo thuần thục), khống chế trói yêu thú lấy thưởng chắc chắn, trấn áp chủ
    bí cảnh rồi quyết chiến, độn thuật thoát thân.
  - Kiếp: phòng ngự đỡ ngày lỡ, Thiên Nhãn và Thần Thức Hóa Kiếm chặn tâm ma.
  - Đột phá hỏng: độn thuật bớt hậu quả.
  - Thuật mới tự ra tay: Thanh Tâm Chú (tâm ma vượt 60 thì −15), Hồi Xuân Thuật (bị thương trong bí cảnh thì chữa ngay), Lôi
    Phạt Thiên Uy (quyết chiến chắc thắng), Băng Phong Vạn Lý (đột phá hỏng tâm ma không tăng).
- **Hồi chiêu tính bằng ngày đọc**, không phải ngày lịch: mỗi ngày đọc từ 10 phút bớt một ngày. Công kích 1 ngày, phụ trợ và
  khống chế 2, phòng ngự và độn 3, thần thông 5 – 7. Thuật luôn có tác dụng (Liễm Tức, Pháp Tướng) không có hồi chiêu.
- **Thuần thục** năm bậc theo điểm: mỗi lần dùng 3 điểm, mỗi buổi đọc 30 phút lúc đang mang 1 điểm (Tiểu Thành 9, Đại Thành 24,
  Viên Mãn 45, Hóa Cảnh 75; save cũ giữ nguyên bậc). Mỗi bậc thuật trúng dễ hơn 10%, hai bậc hồi chiêu bớt một ngày.
- **Hợp kích**: mang hai thuật cùng hành thì mở một hiệu ứng thứ ba. Kim chắc trúng, Mộc kiếp lỡ thêm một ngày, Thủy chặn thêm
  một lần tâm ma, Hỏa gấp đôi linh thạch, Thổ đột phá hỏng không hụt linh lực, Lôi quyết chiến +15%, Băng khống chế thêm một
  phần thưởng, Phong mọi thuật hồi chiêu nhanh một ngày.
- **Bản mệnh thần thông**: mỗi loại trong 12 Kim Đan mở một thần thông riêng, có tác dụng như đặc hiệu công pháp (ví dụ Canh Kim
  Kiếm Khí: đột phá +10%; Đại Nhật Chiếu Thế: linh thạch từ chữ +40%; Thanh Phong Ngự Không: bí cảnh tuần bớt một ngày).
- **Ô mang thuật**: hai ở Luyện Khí, thêm một mỗi đại cảnh giới, tối đa sáu.
- Tab Thuật pháp: trang đầu là các thuật đang mang (thuần thục, hồi chiêu), hợp kích và bản mệnh; các trang sau là thuật đã có,
  chạm «Xem» để học, mang hay cất.
- Sửa lỗi có từ 2.1: thuật đầu tiên nhận khi linh căn thức tỉnh bị mang hai lần (phòng ngự có thể bị tính đôi); save cũ được
  dọn khi mở.
- versionCode 330.

## Bản 3.2.1 · Bát Quái Khai Trận

- **Khoáng thạch vẽ lại thành pixel thật**: lưới 32 × 32 ô, viền một ô, mỗi chất liệu một dải sáu màu (bóng ngả lạnh, sáng ngả
  ấm), chọn độ sáng để màn e-ink đen trắng vẫn rõ khối. Sáu cấp:
  1. Hoàng: hòn đá góc cạnh, vỡ thành những mặt phẳng.
  2. Huyền: tinh thiết vừa đào lên, sáng như thép, đất còn bám.
  3. Địa: hồng ngọc ẩn trong đá, ló ra từ khe vỡ.
  4. Thiên: khối thiên thạch rực lửa, kéo đuôi lửa.
  5. Âm Dương: viên ngọc Thái Cực, hai luồng khí tức sáng tối quấn quanh rồi bốc lên.
  6. Hỗn Độn: viên ngọc hỗn độn trong đài cánh vàng, nửa thật nửa ảo: một bên đặc, một bên lúc có lúc không, bóng viên ngọc
     trôi đi, cánh vỡ thành bụi sáng.

  Linh thạch cũng vẽ lại ở lưới 32.
- **Tĩnh thất**: bế quan tối đa 90 phút (30, 45, 60, 75, 90); đẳng cao nhất Thiên Cung là **tiềm tu** 120 phút. Bỏ mức 180
  phút. Sáu đẳng xếp hai cột, vừa một trang. Bế quan dở ở mức cũ quá 120 phút được hạ về 120.
- **18 trận pháp** (thêm 11): Tụ Tài (linh thạch từ chữ +15%), Cố Nguyên (căn cơ +5), Minh Ngộ (đọc trọn một cuốn ngộ tính +1),
  Định Thần (tâm cảnh +5), Kim Cương (thể phách +15%), Ngũ Hành (chữ vào tầng công pháp +20%), Chiêu Duyên (kỳ ngộ +15%), Dẫn
  Lôi (đột phá +3%), Luyện Khí (tế luyện +20%), Tụ Hồn (thần thức +5), Cửu Cung Bát Quái (linh lực +6%, tâm ma chậm 10%, cần
  linh mạch Bát giai). Vẫn tối đa ba trận nhãn, nên phải chọn. Tab Trận pháp chia trang, trận đang bày đứng đầu.
- versionCode 321.

## Bản 3.2 · Tâm Đăng Bất Diệt

- **18 tâm pháp trong bốn phái**: Đạo gia (Thanh Tâm Quyết, Tĩnh Tọa Kinh, Băng Tâm Quyết, Vong Ngã Chân Quyết, Dưỡng Khí
  Thiên), Phật môn (Định Hồn Chân Ngôn, Vô Niệm Kinh, Kim Cương Bất Động Tâm, Từ Bi Quán, Bát Nhã Tâm Đăng), Ma đạo (Đạo Tâm
  Chủng Ma, Huyết Tâm Quyết, Thiên Ma Giải Thể, Vạn Niệm Phệ Tâm), Nho môn (Hạo Nhiên Chính Khí, Thư Hương Dưỡng Tâm, Tam Tỉnh
  Ngô Thân, Văn Tâm Quyết). Bảy bộ cũ giữ nguyên đặc chất và số lần vận chuyển.
- **Năm cảnh**: Nhập môn 5, Tiểu thành 15, Đại thành 30, Viên mãn 60, Hóa cảnh 100 lần vận chuyển. Hiệu ứng thứ nhất mở ở
  Nhập môn và mạnh lên ở Tiểu thành, Viên mãn; Đại thành mở hiệu ứng thứ hai (gấp đôi ở Hóa cảnh) và tâm cảnh +5; Hóa cảnh
  nâng tâm cảnh một bậc. Hiệu ứng tâm pháp là các đặc hiệu của công pháp, cộng dồn với công pháp.
- **Vận chuyển theo lối đọc**: mỗi buổi đọc liền 30 phút vẫn là một lần; đọc đúng lối của bộ thì tính hai. Lối gồm: không nhảy
  chương trong ngày, buổi tới 45, 60, 90 phút, chuỗi từ 7 ngày, đọc sớm, đọc đêm, cả ngày một cuốn, buổi thứ ba trong ngày, tác
  giả mới, đọc lại, đọc khi tâm ma từ 30, ngày đã nhảy chương, cuốn đã quá nửa. Hạo Nhiên Chính Khí: mỗi cuốn đọc trọn tính 5 lần.
- **Tương sinh, xung khắc**: Ma đạo không vận cùng Phật môn hay Nho môn, và mỗi bộ Ma đạo đang vận làm tâm ma tăng nhanh 15%.
  Đạo gia đi cùng Phật môn thì cả hai vận chuyển nhanh 20%.
- **Ba ô tâm pháp**: một ở Trúc Cơ, hai ở Nguyên Anh, ba ở Luyện Hư.
- Tab Tâm pháp: trang 1 là các ô đang vận, lối của từng bộ, tương sinh xung khắc và mọi thứ tâm pháp đang cho; các trang sau
  là các bộ đã có (chạm «Xem» để vận hay thôi vận).
- **Khoáng thạch và linh thạch vẽ lại** ở lưới 128 (gấp bốn), 16 tầng xám, mặt cắt nhận ánh sáng. Mỗi phẩm một vẻ, đẹp dần:
  Hoàng chỉ là hòn đá có vân thạch anh; Huyền là đá bổ đôi, vân mã não quanh hốc tinh thể; Địa là cụm bảy tinh thể; Thiên là
  thiên thạch rực lửa; Âm Dương là cả một hành tinh, ngày đêm chia theo Thái Cực, có vành đá bay quanh; Hỗn Độn là cả một vũ
  trụ trong vỏ cầu, hư vô mà thật chất: thiên hà xoay giữa hư không, vỏ cứng sáng, một bên vỡ ra trôi đi. Linh thạch: cụm
  khối tinh thể trong suốt trên ụ đất.
- versionCode 320.

## Bản 3.1 · Vạn Pháp Trùng Tu

- **72 công pháp trong 12 mạch** (Kim, Mộc, Thủy, Hỏa, Thổ, Lôi, Băng, Phong, Kiếm, Thể, Thần, Hỗn Nguyên), mỗi mạch đủ sáu phẩm
  Hoàng → Tiên. 36 bộ cũ giữ nguyên, thêm 36 bộ mới.
- **Ba đặc hiệu mỗi bộ**: mở ở tầng 1, tầng 5, và **tuyệt học** ở tầng 9 (tính gấp đôi). Cùng một loại đặc hiệu thì cộng dồn
  (ví dụ Liệt Hỏa Công viên mãn: lò luyện nhanh 60%). Thêm loại mới: linh lực, tâm cảnh, luyện đan, tế luyện, Độ Kiếp, chữ vào
  tầng công pháp, bí cảnh tuần bớt một ngày.
- **Khuyết điểm** từ Địa phẩm: tâm ma tăng nhanh, linh thạch ít đi, căn cơ hay tâm cảnh −5, lĩnh ngộ tốn thêm, hồi khí lâu hơn,
  thể phách giảm, kỳ ngộ ít đi.
- **Lối vận công**: mỗi mạch một lối đọc (giờ hành của năm hành; sau nửa đêm hay đêm rằm cho Lôi; buổi liền không nhảy chương
  cho Băng; sách mới mở cho Phong; sách đã quá nửa cho Kiếm; buổi từ 45 phút cho Thể; tác giả mới cho Thần; đọc đủ bốn khung
  giờ trong tuần cho Hỗn Nguyên). Đọc đúng lối: chữ tính ×1,5 vào tầng công pháp (không vào tu vi).
- **Xung quan** thay lĩnh ngộ ở tầng 4, 7, 9: đặt ngộ tính, rồi một buổi đọc liền 30, 60, 90 phút. Dừng sớm là khí nghịch: tâm
  ma +5, ngộ tính trả lại để thử lần sau.
- **Chuyển tu**: bộ viên mãn truyền một nửa số chữ cho bộ phẩm cao hơn cùng mạch (tới tầng 3), một lần.
- **Phụ tu** từ Kim Đan: vận thêm một bộ khác mạch, nhận đặc hiệu tầng 1 của nó, nó lên tầng bằng nửa số chữ.
- Màn Công pháp: trang 1 bộ đang vận (tầng, ba đặc hiệu, khuyết điểm, lối vận công, phụ tu), trang 2 tốc độ tu và mọi đặc hiệu
  đang có, các trang sau là các bộ khác (chạm «Xem» để vận hay đặt phụ tu).
- **Khoáng thạch vẽ lại** kiểu pixel như linh thạch: đá thô, tinh thể phá đá, hốc tinh thể, ngọc giác cắt, cầu Âm Dương, tinh thể
  Hỗn Độn.
- versionCode 310.

## Bản 3.0.1 · Sơn Môn Định Phận

- **Tông môn mở dần theo cảnh giới**: 10 tông nhận đệ tử Luyện Khí (năm tông khai sơn, Thanh Vân Môn, Hắc Thạch Bảo, Bách Gia
  Học Cung, Lạc Hà Kiếm Trang, Phù Lục Sơn), thêm 9 ở Trúc Cơ, 9 ở Kim Đan, 4 ở Nguyên Anh (Bá Thể Tông, Long Tượng Môn, Thái
  Thượng Thư Viện, Thiên Kiếm Tông), 4 ở Hóa Thần (Vô Niệm Thiền Viện, Thục Sơn Kiếm Phái, Đan Đỉnh Tông, Thiên Công Các).
  Trong các tông đã mở, vẫn chỉ 6 – 8 tông hợp tư chất chịu nhận.
- **Chức vụ cần ở lâu**: Nội môn 14 ngày, Chân truyền 60, Trưởng lão 150, Thái thượng trưởng lão 300 ngày ở tông, cùng cống
  hiến và cảnh giới như trước.
- **Bổng ngày**: mỗi ngày đọc từ 10 phút nhận linh thạch theo chức (1, 2, 4, 7, 12) cộng 1 mỗi 500 cống hiến (tối đa 10).
  Bổng lộc tuần khi xong ba nhiệm vụ vẫn giữ.
- **Phản tông** thay cho «chuyển tông một lần»: rời tông lúc nào cũng được, nhưng mất toàn bộ cống hiến và chức, tông truy thu
  30% linh thạch, tâm ma +15, 30 ngày không tông nào nhận, tông cũ không bao giờ nhận lại, nghiệp lực −10 mỗi lần.
- versionCode 301.

## Bản 3.0 · Cửu Tiêu Khai Thiên

Phần hai bắt đầu với **Cửu Tiêu Vân Khuyết**. Năm giới kia vẫn đứng ở tiền đình, chữ đọc vẫn được ghi.

- **Mở giới**: người tu Cửu Tiêu vào tiên lộ; những ngày ở tiền đình quy ra tiên lực từ sổ đọc của 2.8 (ngày chưa có sổ tính
  1,5 điểm), linh thạch đổi ra tiên thạch 100 : 1, phẩm Thiên Tiên đã có thành bậc tương ứng. Một màn khai thiên, một lần.
- **Tiên lộ chín bậc** (Thiên Tiên … Cửu Tiêu Tiên Đế): mỗi bậc cần đủ chữ từ ngày qua cửa (60 … 1.040 vạn) và tiên lực
  (200 … 4.400). Mỗi bậc chia sơ, trung, hậu kỳ, đại viên mãn theo chữ.
- **Tiên lực**: mỗi 2.500 chữ một điểm, nhân hệ số cân bằng năm thước đo (60 – 140%); cộng khi ngày đọc xong. Hành trang
  cộng thêm: tiên khí (cấm chế bản mệnh, mỗi cấp +1%), tiên công (+1% mỗi phẩm, hợp giới +5%), tiên căn hợp giới +10%, kiếp ấn,
  đạo vực có Kim hay Lôi pháp tắc +5%.
- **Thiên quy tuần**: mỗi tuần một điều (đọc 5 ngày, không nhảy chương, đọc trọn một cuốn…); giữ được +30 tiên lực.
- **Tiên chức** theo bậc (Thiên Binh … Tiên Đế), ưu đãi cộng dồn.
- **Tiên phủ**: Tiên điền, Tiên lô, Tiên trận, mỗi gian 5 cấp, nâng bằng tiên thạch (mỗi 4 vạn chữ, lên bậc, qua kiếp, việc
  thế lực).
- **Ba thế lực** Thiên Đình, Dao Trì, Tử Phủ: ba việc mỗi tháng, cống hiến lên chức.
- **Ba tiên kiếp**: Thiên Nhân kiếp ở bậc 3, 6 (21 ngày trong 30, năm thước đo không dưới ngưỡng), Đại kiếp Tiên Đế ở bậc 9
  (81 ngày đọc trong 90, ngày cuối cân bằng từ 120%). Hỏng: thương thế 7 ngày, tiên lực giảm nửa, lần sau +10%.
- Bậc 9: màn kết phần hai của Cửu Tiêu, đạo hiệu tối thượng «Cửu Tiêu Tiên Đế».
- Home: nút **Thiên Đình**, thẻ cảnh giới hiện tiên vị và tiên lực. Linh thạch vẽ lại thành cụm tinh thể.
- versionCode 300.

## Bản 2.8 · Tàng Kinh Lưu Ảnh

Bản chuẩn bị cho phần hai: mỗi giới sống bằng một lối đọc, nên từ nay app ghi sổ theo **từng ngày**.

- **Sổ đọc theo ngày**: giây đọc theo từng giờ, từng buổi đọc và độ dài, giây đọc ở mỗi cuốn, tâm ma cao nhất và độ cân bằng năm
  thước đo cuối buổi. Thêm sự kiện: sách bỏ từ 90 ngày được mở lại, đọc lại trọn một cuốn, đột phá hay kiếp hỏng, chuyển thế.
- **Chữ đọc lại**: sách đã đọc trọn, mở ra đọc lại từng trang từ chỗ đang đọc lại; nhảy bằng mục lục hay thanh trượt không tính,
  như lần đọc đầu. Không cộng tu vi. Đọc tới cuối là một lần đọc lại trọn.
- **Chữ ở sách quay lại**: chữ đọc trong cuốn bỏ dở được mở lại sau 90 ngày, tới khi đọc xong.
- **Thể loại, ngôn ngữ**: đọc từ thông tin EPUB (subject, language). Sách cũ được đọc lại thông tin một lần khi mở Thư viện.
- **Niên kỷ › Lối đọc** (2 trang): lối đọc 30 ngày qua (đọc đêm, sáng sớm, các buổi, nhảy chương, chữ đọc lại, sách quay lại,
  tác giả, thể loại, ngôn ngữ), biểu đồ giờ đọc; trang 2 tính thử tài nguyên của cả sáu giới theo luật nháp phần hai.
- **Tiền đình** (Tiên đồ): tài nguyên dự tính của giới mình từ ngày qua cửa; ngày trước khi có sổ tính 1,5 điểm.
- Sổ bắt đầu từ ngày cài bản 2.8; dữ liệu cũ chỉ có tổng (không theo giờ từng ngày) nên không dựng lại được.
- versionCode 280.

## Bản 2.7.2 · Hộ Thân Họa Phù

- **Ô trang bị** (Pháp bảo › Bảo khố, chạm một món để đeo hay tháo): từ Kim Đan đeo được 2 món, thêm một ô mỗi đại cảnh giới
  (9 ở Tiên nhân); bản mệnh luôn đeo, không tốn ô. Từ Kim Đan chỉ món đeo mới dùng được trong biến cố bí cảnh (liều đánh, phá
  bằng pháp bảo, điện chủ) và lôi kiếp Độ Kiếp; mỗi món đeo thêm sau món đầu là hộ thân +1% ở lôi kiếp, thiên kiếp (tối đa 5%).
  Bản cũ: máy đeo sẵn những món mạnh nhất.
- **Phù thất** (Pháp bảo › Túi đồ, trang 3): vẽ chín loại phù (Thiên Hỏa, Hộ Lô, Định Thần, Tầm Bảo, Bí Cảnh, Tụ Bảo, Luyện Hóa,
  Phong Ấn, Dẫn Lôi) bằng phù chỉ, chu sa và một buổi đọc liền 20 – 45 phút; dừng sớm là đứt nét. Tỉ lệ theo thần thức (phù cao
  cần thần thức cao), Bách nghệ và Phù Lục Sơn +10%; vẽ khéo được hai tấm. Phù chỉ mua 10 LT hoặc nhặt ở bí cảnh; chu sa chỉ có
  ở bí cảnh tuần.
- versionCode 272.

## Bản 2.7.1 · Tế Luyện Bố Trận

- **Tế luyện cấm chế** (Pháp bảo › Tế luyện): đặt một pháp bảo lên lửa, chữ đọc luyện cấm chế, tầng n cần 2.000 + 1.000 × n
  chữ. 1 – 9 pháp khí, 10 – 18 pháp bảo, 19 – 27 linh bảo, 28 – 36 thông thiên linh bảo (chỉ ở Linh giới). Qua mốc tầng 9, 18,
  27 cần một khoáng thạch và 50 / 150 / 400 linh thạch. Món luyện sâu nhất: linh lực +1% mỗi 4 tầng, đột phá +1% mỗi phẩm,
  bí cảnh liều đánh +4% mỗi phẩm, lôi kiếp Độ Kiếp +2% mỗi phẩm.
- **Trận pháp** (Động phủ › Trận pháp): Tụ Linh (linh lực +10%), Hộ Sơn (mỗi kỳ kiếp lỡ thêm một ngày, lôi kiếp +8%), Mê Tung
  (bí cảnh +10%), Thanh Tâm (tâm ma chậm 20%), Dưỡng Linh (dược viên +5 năm mỗi ngày), Đan Hỏa (luyện đan +8%), Tụ Bảo (lò luyện
  nhanh 15%). Dựng bằng linh thạch; trận nhãn 1, thêm một ở Tứ giai và Thất giai linh mạch.
- Ảnh linh thạch vẽ lại kiểu pixel. Tab sáu ô thu chữ nhỏ hơn thay vì cắt; Phường thị đổi tên tab thành Chợ.
- versionCode 271.

## Bản 2.7 · Tiên Môn Tiếp Dẫn (hết phần một)

- **Qua Lục Giới Môn** (đột phá vào Tiên nhân): giới cảm ứng mạnh nhất tiếp dẫn; ghi lại những gì mang qua cửa (bản mệnh
  pháp bảo, công pháp đang vận, linh căn, kiếp ấn), phần còn lại ở lại Linh giới làm di sản.
- **Tiên hiệu theo giới**: Tiếp Dẫn Tiên Quân, Huyết Nguyệt Ma Tôn, Bát Nhã Bồ Tát, Hồng Hoang Chiến Hoàng, Vong Xuyên Minh
  Vương, Thư Hải Văn Chủ. Hiện trên thanh trên của Home (trừ khi đang chọn mang một đạo hiệu khác); chạm để mở Tiên đồ.
- **Màn kết phần một** (màn Tiên đồ, tự mở một lần khi vừa qua cửa; nút Tiên đồ thay Linh giới ở Home): Qua cửa (tiên hiệu,
  lời tiễn của giới, một đời tu bằng con số), Đạo đồ (từng cảnh giới, ngày tới, Kim Đan, Nguyên Anh, Hóa Thần, pháp tắc, đạo
  vực, kiếp ấn), Hành trang, Tiền đình.
- **Tiền đình**: năm giới chưa có phần hai; người tu đứng ở tiền đình, tên cảnh giới là «Nghịch Tiên · tiền đình»…, mọi chữ
  đọc từ ngày qua cửa được ghi lại để tính khi giới mở. Cửu Tiêu Vân Khuyết tiếp nối chín phẩm Thiên Tiên.
- Ai đã là Tiên nhân từ bản cũ: được tiếp dẫn theo cảm ứng hiện tại và xem màn kết một lần.
- versionCode 270.

## Bản 2.6 · Cửu Cửu Quy Nhất

- **Độ Kiếp chín tầng** (Linh giới › Độ Kiếp, mở ở Đại Thừa): Thiên Lôi, Địa Hỏa, Cương Phong (5 ngày × 55 phút, đỡ bằng
  pháp bảo, bản mệnh, nhục thân); ba tầng pháp tắc kiếp (đọc trọn một cuốn của tác giả mới trong 30 ngày, đỡ bằng pháp tắc,
  đạo vực, thần thức); hai tầng tâm ma kiếp (7 ngày một cuốn, không nhảy chương, không đổi sách, đỡ bằng tâm cảnh, tâm pháp);
  cửu cửu thiên kiếp (chín đợt 60 phút trong 15 ngày, đợt cuối là tâm lôi). Chữ đọc giữa hai tầng là **kiếp lực**. Hỏng
  một tầng không mất tầng đã qua. Mỗi tầng qua để lại một **kiếp ấn**, nghiêng Lục Giới. Qua tầng chín là vào Phi Thăng.
- **Thiên nhân ngũ suy** ở Phi Thăng: căn cơ, tâm cảnh −15; trong 30 ngày kéo năm thước đo về ngưỡng thì Lục Giới Môn mới mở.
- **Thọ nguyên**: mỗi ngày là một năm, mỗi cảnh giới một hạn (Tu vi › Thân, trang 2); sắp cạn thì đột phá liều mạng +10%.
  **Chế độ Chân Tu** (Cài đặt › Chế độ tu, tùy chọn): cạn thọ nguyên là tọa hóa, chuyển thế tu lại từ Luyện Khí, nhanh gấp
  rưỡi tới cảnh giới kiếp trước; Vong Xuyên Bỉ Ngạn nhớ những lần chuyển thế.
- **Động phủ**: tĩnh thất sáu đẳng (Thạch Thất 30 phút tới Thiên Cung: tiềm tu 120 phút), nâng bằng linh thạch, đẳng cao lò nóng hơn;
  32 đan phương (thêm luyện thần, thọ nguyên, căn cơ, ngộ đạo, đan phá cảnh Hợp Thể, Đại Thừa, Độ Kiếp, Song Anh), mua đan
  phương ngay ở đan phòng; 12 linh thảo; chọn hạt gieo bằng thẻ.
- versionCode 260.

## Bản 2.5 · Phá Toái Hư Không

- **Linh giới** (màn mới; từ Hóa Thần, nút Linh giới thay chỗ Đạo hiệu ở Home, Đạo hiệu vẫn mở từ thanh trên):
  - **Phi thăng** ba bước: không gian tiết điểm (bí cảnh 4 tuần liền), trảm trần duyên (một bản mệnh pháp bảo, hai nếu Song
    Anh, và ba món mang theo), phi thăng kiếp 7 ngày × 55 phút.
  - Ở Linh giới, bộ pháp bảo nào không có món nào được mang lên thì bị linh khí áp chế, mất hiệu quả; mỗi 30 ngày tế luyện
    thêm được một món. Bản mệnh ôn dưỡng, lớn một tầng mỗi 20 giờ đọc (linh lực +1% mỗi tầng).
  - **Tám pháp tắc** (Kim, Mộc, Thủy, Hỏa, Thổ, Lôi, Không gian, Thời gian), mở theo linh căn, công pháp, đạo lộ; mỗi lúc
    tham ngộ một, qua ba thử thách đọc. Hợp Thể cần một pháp tắc và **thân thần hợp nhất** (thể phách 300, thần thức 24;
    tạp linh căn được nửa). Đại Thừa cần ba pháp tắc và một **đạo vực** tự đặt tên: ba pháp tắc trong vực tính gấp đôi.
- **36 tông môn** theo năm dòng; mỗi tông đòi điều riêng (linh căn, dị linh căn, công pháp, đạo lộ, căn cơ, thể phách,
  thần thức, chuỗi ngày, sách đọc trọn, lò đan, pháp bảo, cảnh giới). Mỗi lúc chỉ 6 – 8 tông hợp nhất chịu nhận (8 với
  Thiên linh căn). Thẻ tông hai dòng.
- **Cửa chưa tới thì khóa**: tab nào chưa tới gần (Kim Đan mở ở Trúc Cơ, Hóa Thần ở Nguyên Anh, pháp tắc ở Luyện Hư…) phủ
  xám nhạt, giữa trang hiện khung «Tiên lộ còn xa». Chạm loại Kim Đan để xem điều kiện kết đan và mình đang ở đâu.
- **Độ đậm** khi đọc theo %, bước 5% như cỡ chữ; mức đậm đang dùng thành 100%.
- versionCode 250.

## Bản 2.4 · Ngũ Lộ Đồng Quy

- **Đạo lộ** (màn mới, nút Đạo lộ ở Home): năm đường Pháp tu, Thể tu, Thần tu, Kiếm tu, Bách nghệ, chọn một lần ở Trúc Cơ,
  trước khi ngưng đan. Mỗi đường sống bằng một cách đọc riêng (chữ đọc, buổi liền 60 phút, sách đọc trọn và tác giả mới, đọc
  trọn nhanh và chuỗi ngày, lò đan và pháp bảo), có kỳ ngưng đan riêng, một cái mạnh và một cái yếu thật.
- **Mười hai Kim Đan**: ngũ hành (Canh Kim, Ất Mộc, Nhâm Thủy, Bính Hỏa, Mậu Thổ), biến dị (Tử Lôi, Huyền Băng, Thanh
  Phong), Âm Dương (Thái Dương, Thái Âm), Sinh Tử (Trường Sinh, Tịch Diệt), kết ra theo linh căn, công pháp, giờ đọc ngày
  đêm, căn cơ và những lần ngã. **Nguyên Anh kế thừa đan**: mang tên đan («Tử Lôi Kiếm Anh»), tỉ lệ kết anh riêng, tốc
  độ của đan tăng thêm một nửa.
- **Sáu Hóa Thần** theo đạo lộ (Song Anh thành Song Thần Đồng Tu), mỗi loại một lợi một hại đè lên cửa **Hợp Thể** (tỉ lệ,
  số ngày thiên kiếp) và **Độ Kiếp**.
- **Luyện thể, luyện thần**: bảy bậc thể giúp qua lôi kiếp, thiên kiếp; chín trọng thần giúp phá tiểu cảnh. **Kiêm tu**
  từ Nguyên Anh; **Song Anh** cho người kiêm Thể và Thần.
- **Lục Giới** không còn tự chọn, sáu giới có tên mới: Cửu Tiêu Vân Khuyết, Huyết Nguyệt Trầm Uyên, Bát Nhã Liên Đài, Hồng
  Hoang Cổ Địa, Vong Xuyên Bỉ Ngạn, Thư Hải Vô Nhai. **Lục Giới cảm ứng** chấm điểm cả đời tu: linh căn, công pháp, tâm pháp,
  đạo lộ, Kim Đan, Hóa Thần, đời tu, tông môn, và từ Phi Thăng là **Nghiệp lực** (thiện nghiệp, ác nghiệp của cả đời tu).
  Giới cao điểm nhất tiếp dẫn; cửa Lục Giới Môn đòi cảm ứng rõ.
- Tu vi › Đột phá trang 2 gọn lại: đường tu thành một hàng dấu, chỉ cửa ải trước mắt và cửa kế tiếp.
- Home kiểu Bìa lớn và Kệ sách: dải cảnh giới có lời chào và tiết khí kèm lời bình. Hàng nút có thêm Đạo lộ.
- versionCode 240.

## Bản 2.3.1 · Lục Giới Phân Đồ

- **Phi Thăng** là cảnh giới cuối của Linh giới; **Độ Kiếp** là chặng đặc biệt giữa Đại Thừa và Phi Thăng. Từ Phi Thăng lên
  Tiên nhân qua **Lục Giới Môn**: chọn một trong sáu giới (Tiên, Ma, Phật, Yêu, Minh, Thần), thành một trong sáu loại tiên
  nhân (Thiên Tiên, Ma Tiên, Phật Tiên, Yêu Tiên, Quỷ Tiên, Thần Tiên). Mỗi giới có một lời gọi rút từ cả đời tu: có lời gọi
  thì đột phá +10%, cửa tối −10%. Ai đã là Tiên nhân được chọn một lần.
- **Home**: thanh trên hiện đạo hiệu đang mang, căn giữa (chạm để mở Đạo hiệu); đạo hiệu bỏ khỏi thẻ cảnh giới; hàng nút
  dưới đều nhau (thêm Tông môn, Đạo hiệu thành nút thường). Thẻ cảnh giới sắp lại: lời chào riêng một dòng, cảnh giới lớn
  kèm tu vi, căn cơ, tâm ma, thanh tiến độ, số liệu trong ngày, tiết khí kèm một lời bình về việc tu (24 lời), cửa ải, bí
  cảnh. Kiểu Tu tiên: thẻ thứ ba là Tông môn.
- Các màn khác: thanh trên hiện ngày dương và ngày âm dễ đọc. Tên truyện khi đọc được căn giữa.
- Chữ dài trên mọi màn thu nhỏ một chút trước khi phải cắt; Cẩm nang có chương Tông môn và bí cảnh, bảng 72 kỳ ngộ.
- versionCode 231.

## Bản 2.3 · Bái Nhập Sơn Môn

- **Tông môn** (màn mới): năm tông (Vạn Quyển Tông, Thiết Cốt Môn, Minh Tâm Tự, Kiếm Lư, Bách Thảo Cốc), mỗi tông một ưu
  đãi; bái nhập khi linh căn thức tỉnh, chuyển tông một lần. Thân phận Ngoại môn tới Thái thượng trưởng lão theo cống hiến
  và cảnh giới. Ba nhiệm vụ đọc mỗi tuần, bổng lộc tuần, Bảo khố đổi cống hiến, sư huynh/sư tỷ đối thủ tu theo nhịp đọc
  30 ngày của bạn nhân 1,1, tông môn đại bỉ mỗi quý.
- **Bí cảnh** (màn mới): bản đồ tuần, mỗi ngày đọc 30 phút mở một nút, rẽ trái hay phải, biến cố (yêu thú, cấm chế, dược
  viên hoang, động phủ cổ, tàn hồn, đồng đạo gặp nạn, điện chủ) với các cách giải mở bằng thuật pháp, pháp bảo, căn cơ;
  hai lần bị thương là trọng thương, tuần sau tu luyện 85%. Thượng cổ di tích: 20 ngày đọc trong tháng.
- **72 kỳ ngộ** theo độ hiếm: 36 thường gặp, 18 ít gặp, 9 hiếm gặp, 6 cực kỳ hiếm, 3 thiên cổ kỳ ngộ; càng hiếm thưởng
  càng quý; lời kể tiên hiệp; Niên kỷ › Kỳ ngộ xếp từ dễ tới khó gặp.
- **Cảnh giới gọi theo kỳ**: sơ kỳ, trung kỳ, hậu kỳ, đại viên mãn (tầng chỉ trên thanh tiến độ); linh căn thức tỉnh ở
  Luyện Khí trung kỳ. Từ Kim Đan, vào kỳ mới phải **phá tiểu cảnh** (nhẹ: hỏng chỉ tâm ma +3, mai thử lại).
- Hộp về Home khi đang đọc có **12 giọng tiên hiệp**; khung Home bỏ nhãn %; vẽ lại icon Công pháp, Động phủ, Pháp bảo,
  Đạo hiệu, Niên kỷ, thêm Tông môn. versionCode 230.

## Bản 2.2.1 · Kim Khung Ngọc Khuyết

Bản sửa giao diện Home sau 2.2.

- **Khung riêng** cho thẻ sách đang đọc và thẻ tu vi: một đai mực chạy quanh khung theo % đọc (thẻ sách) hay % đường
  qua cảnh giới (thẻ tu vi), chấm mốc mỗi 10%, nhãn ở giữa cạnh trên («Tứ tầng · 37%», «Kim Đan · 64%»), và hoa văn góc
  lớn dần theo cảnh giới: chấm, vòng, vòng có tâm, hình thoi, mây cuộn, nút thắt, sao tỏa tia; từ Kim Đan có dấu giữa cạnh.
- **Thẻ trong game đẹp dần theo cảnh giới**: chấm góc từ Trúc Cơ, viền trong mảnh từ Nguyên Anh, hình thoi góc từ Luyện Hư.
- **Hết chữ bị cắt trên Home**: lời chào bớt dần từng phần thay vì «…», tên đạo hiệu và tên sách trên kệ xuống hai dòng,
  khí linh và phẩm pháp bảo tách hai dòng, tên cảnh giới nhỏ lại khi chật. Test màn hình ghi lại mọi chữ bị cắt.
- **Nút Thư viện** trên thẻ sách thành ô vuông lớn (icon trên chữ), vùng chạm rộng hơn.
- **Bốn kiểu Home**: Bảng tu hành, Bìa lớn, Kệ sách, Tu tiên. Ai đang dùng Cổ điển chuyển sang Bảng tu hành, Tối giản sang
  Bìa lớn.
- versionCode 221.

## Bản 2.2 · Động Phủ Khai Lô

Bước ba của bản thiết kế: người tu có động phủ, trồng linh thảo và luyện đan bằng chính những buổi đọc liền. Màn mới
**Động phủ** (5 tab: Linh mạch, Dược viên, Đan phòng, Đan dược, Tĩnh thất), mở từ Tu vi › Cảnh giới và từ Home.

- **Linh mạch** Nhất tới Cửu giai, nâng bằng linh thạch: mỗi giai linh lực +2%, đột phá +1%, dược linh thêm 1 năm mỗi ngày;
  luống dược viên mở dần từ 2 tới 6.
- **Dược viên**: 8 loại linh thảo. Mỗi ngày đọc từ 30 phút, thảo thêm 10 năm dược linh; thu hoạch được thêm hạt.
- **Đan phòng**: 15 đan phương (tu luyện, phá cảnh, chữa thương, tâm cảnh, luyện thể, giải độc, Tẩy Linh Đan). **Hỏa hầu** là
  buổi đọc tới: phải liền đủ phút (15 – 60), thoát giữa chừng là nổ lò. Đan đạo cấp Nhất tới Cửu phẩm theo số lò thành,
  quyết định tỉ lệ, số viên; đan có bốn phẩm.
- **Đan độc**: mỗi viên đan để lại độc (đan phẩm cao ít độc hơn, đan Phường thị 4). Trên 60 thì đan giảm nửa công hiệu,
  căn cơ −10; tỉ lệ đột phá luôn trừ đan độc / 4. Tan 5 mỗi ngày đọc 30 phút, Giải Độc Đan tan 25.
- **Tĩnh thất**: bế quan bật ngay trong động phủ.
- **36 kỳ ngộ** thay cho lần gieo mỗi vạn chữ: mốc chữ ngẫu nhiên 10 – 50 vạn, buổi đọc liền 30 – 120 phút, ngày đọc 60 –
  180 phút, giờ Mão, Ngọ, Dậu, Tý, Sửu, mồng một, rằm, các lễ Tết âm lịch, tiết khí, mở sách mới, nửa cuốn, đọc xong (trong
  ba ngày, tác giả mới, cuốn 100 vạn), chuỗi ngày 7/30/100, đột phá, bí cảnh. Mỗi loại một tỉ lệ và một phẩm cơ duyên
  (thường, khá, quý, hiếm, tuyệt thế). Gặp kỳ ngộ thì hiện **khung nổi**, cả khi đang đọc (tắt được ở Cài đặt › Tu tiên).
- **Niên kỷ** có thêm tab **Thống kê** (chuyển từ Tu vi sang) và **Kỳ ngộ** (kỳ ngộ lục: 36 loại, đã gặp bao nhiêu lần).
- Mọi popup của app có khung đen; chữ giao diện đậm hơn một bậc (Bitter 700/800/900), Bitter là font mặc định cả ở popup.
- Sửa: tab Thông tin trong Cài đặt đếm trang sai (trang đầu có logo); Biên niên ghi đúng số phiên bản; Công pháp không còn
  trang thừa khi chỉ có một bộ. Test màn hình giờ lật qua mọi trang của mọi tab và báo nếu có trang trống. Bỏ mục «Mã nguồn
  mở» trong Cài đặt.
- **Menu khi đọc**: chạm giữa trang mở thẳng mục Khác; thanh dưới chỉ còn biểu tượng (Mục lục, Chữ, Trang, Khác) và
  thêm Home; về Home hỏi xác nhận, nhắc bế quan sẽ dừng (mất thưởng nếu chưa đủ) và lò đan đang đỏ sẽ nổ. Thanh trên chỉ
  còn tên sách; Home, Thư viện nằm trong Khác, và Khác vừa một trang.
- versionCode 220.

## Bản 2.1 · Vạn Pháp Quy Nguyên

Bước hai của bản thiết kế: người tu có linh căn bẩm sinh, có công pháp để luyện, tâm pháp để giữ lòng, thuật pháp để
ra tay. Màn mới **Công pháp** (5 tab: Linh căn, Công pháp, Tâm pháp, Thuật pháp, Tàng Kinh), mở từ Tu vi › Cảnh giới,
từ dock các kiểu Home.

- **Linh căn** thức tỉnh ở Luyện Khí tầng 3 theo khung giờ hay đọc: Kim 5 – 9 giờ, Mộc 9 – 13, Hỏa 13 – 18, Thổ 18 –
  23, Thủy 23 – 5; hành nào từ 15% giờ đọc là một linh căn. Một hành +30% linh lực, năm hành −20% nhưng không bị
  khắc. Dị linh căn Lôi, Băng, Phong cho thói quen hiếm (+10%). Tẩy linh một lần, 300 linh thạch.
- **Công pháp**: 36 bộ, sáu phẩm (Hoàng tới Tiên), mỗi bộ một thuộc tính và một đặc hiệu. Vận một bộ; chữ đọc luyện
  chín tầng, tầng 4, 7, 9 mở bằng **ngộ tính**. Hợp linh căn +20%, khắc −20%. Từ Kim Đan, cửa ải đòi phẩm công pháp
  (Huyền cho Kim Đan, Địa cho Nguyên Anh, Thiên cho Hóa Thần…), và phẩm, tầng công pháp cộng vào tỉ lệ đột phá.
- **Ngộ tính** thay tầng công pháp của từng cuốn: đọc tới tầng 4, 7 của cuốn, đọc trọn, cuốn dài đều cho ngộ tính.
- **Tâm pháp**: 7 bộ, một ô từ Trúc Cơ, hai ô từ Nguyên Anh; mỗi buổi đọc liền 30 phút là một lần vận chuyển,
  nhập môn ở 5 lần, đại thành ở 30.
- **Thuật pháp**: 15 thuật (công kích, phòng ngự, độn thuật, phụ trợ, thần thông) tự ra tay ở bí cảnh tuần, ngày lỡ
  của kiếp, đột phá hỏng, tâm ma tấn công; mỗi lần dùng thêm thuần thục, từ Sơ Học tới Hóa Cảnh.
- **Ngọc giản** từ kỳ ngộ (tàn hồn truyền thừa), bí cảnh tuần (35%) và **Tàng Kinh Các** (mỗi tuần một kho, đổi bằng
  linh thạch, luôn có công pháp đúng phẩm cửa kế tiếp cần).
- **Đồ họa vẽ lại**: sáu khoáng thạch (đá thô, tinh thể, cụm tinh thể, bảo thạch, thái cực cầu, tinh cầu hỗn độn),
  mười biểu tượng cảnh giới, và khung **Âm Dương phẩm** của pháp bảo (hào quang, vành nửa trắng nửa đen, đỉnh nhật
  nguyệt) để khác hẳn khung Hoàng phẩm. Vẽ bằng `python tools/ve_do_hoa.py`.
- Dữ liệu cũ chuyển sang: tầng sách cũ thành ngộ tính, giờ đọc cũ thức tỉnh linh căn ngay, người đã ở Kim Đan trở lên
  được một công pháp đủ phẩm cho cảnh giới đã mở, người đã Trúc Cơ được Thanh Tâm Quyết.
- versionCode 210.

## Bản 2.0 · Ngũ Khí Triều Nguyên

Bước đầu của bản thiết kế nâng cấp: người tu có thân, có tâm, và tự quyết lúc phá cảnh.

- **Năm thước đo** (Tu vi › tab Thân), tính từ nhật ký đọc: linh lực (tu vi), căn cơ (ngày đọc từ 30 phút, sách đọc
  trọn), tâm cảnh (chuỗi ngày, buổi đọc dài, đọc theo thứ tự), thần thức (tác giả và sách đọc trọn), thể phách (giờ
  đọc, buổi liền một tiếng). Thêm **tâm ma**: đứt chuỗi, nhảy chương, thất bại làm tăng; buổi đọc dài, đọc xong sách
  làm giảm.
- **Tiểu cảnh**: Luyện Khí 9 tầng; từ Trúc Cơ mỗi cảnh giới có sơ, trung, hậu kỳ, viên mãn. Vào trung, hậu kỳ, viên
  mãn cần căn cơ 30, 45, 60; thiếu thì kẹt, chữ đọc chỉ 50% thành tu vi.
- **Bình cảnh**: tới đỉnh cảnh giới, chữ đọc chỉ 20% thành tu vi, phần còn lại thành áp chế (tối đa +20% đột phá).
- **Đột phá tự bấm** (tab Đột phá): điều kiện có ô đánh dấu, tỉ lệ hiện từng phần, bấm hai lần mới gieo. Hỏng thì
  hụt khí, kinh mạch tổn thương hay tẩu hỏa nhập ma, không bao giờ rớt cảnh giới; lần sau thêm 10%.
- **Bốn cửa Nhân giới**: Trúc Cơ Quan (căn cơ, quyết định phẩm Trúc Cơ), Ngưng Đan (3 buổi đọc liền 45 phút, ra phẩm
  Kim Đan), Phá Đan Thành Anh (lôi kiếp kèm tâm ma kiếp: không nhảy chương, không đổi sách, không bỏ buổi dưới 10
  phút), Cảm Ngộ Thiên Địa (thần thức Lục trọng, ba cuốn từ 20 vạn chữ đọc trọn trong 30 ngày). Linh giới giữ thiên
  kiếp cũ trước khi đột phá.
- Phá Cảnh Đan còn cộng 15% cho lần đột phá; Thọ Nguyên Đan chữa kinh mạch; Định Thần Phù hạ tâm ma 10.
- Dữ liệu cũ chuyển sang nguyên vẹn: cảnh giới đã mở giữ nguyên, phần tu vi vượt đỉnh thành áp chế.

## Bản 1.0.1 · Khắc Lậu Cổ Pháp

- **Giờ kiểu xưa** khi đọc: góc trên phải là canh giờ và khắc (vd. "Giờ Thân 4 khắc"; mỗi canh giờ 2 tiếng, mỗi khắc
  15 phút). Thời gian còn lại ghi gọn "còn 8 canh giờ (còn nửa khắc)": cả quyển, rồi chương trong ngoặc. Phần đã đọc
  vẫn ghi bằng %.
- **Mục lục trọn trang**: mở ra chiếm cả màn hình, mỗi trang đúng 10 mục, không còn hàng chuyển chương. Chạm nút giữa
  ("Mục 311 – 320 · trang 32/40") để chọn nhanh khoảng mục: 1 – 10, 11 – 20… Xem [`luu-tru/anh/muc-luc.png`](../luu-tru/anh/muc-luc.png).
- **Khác**: các tùy chọn thành thẻ, hai thẻ một hàng, chạm để đổi.
- Khi mở menu đọc, thanh chân trang (chương, giờ còn lại) ẩn dưới menu.

## Bản 1.0 · Vạn Pháp Quy Nhất (bản chính thức)

- **Hợp luyện** (Pháp bảo › Bảo khố, thanh trên cùng): ba pháp bảo dư cùng phẩm luyện thành một khoáng thạch phẩm
  trên, kèm 10 × phẩm linh thạch. Mỗi loại luôn giữ lại một món (món có khí linh, hoặc món lâu nhất), nên bộ sưu tập
  không mất loại nào. Hỗn Độn phẩm không hợp luyện. Đạo hiệu Lò Hỏa Thuần Thanh: có 30 pháp bảo hoặc hợp luyện 10 lần.
  Xem [`luu-tru/anh/hop-luyen.png`](../luu-tru/anh/hop-luyen.png).
- **Biên niên** (Cài đặt › Thông tin › Biên niên phát triển): tab Tiền kiếp kể Exacta.OS trên Xteink X4 (từ CrossPoint
  2.0.0, Linh Thú, Beta 9, Beta 11 Trúc Cơ Vấn Đạo, Omega.v1 Vạn Pháp Quy Tông, Omega.v1.1); tab Thế hệ kể 11 thế hệ
  của app, mỗi thế hệ một danh hiệu riêng. Xem [`luu-tru/anh/bien-nien.png`](../luu-tru/anh/bien-nien.png).

  (Bảng các phiên bản: xem README.)

- **Tối ưu**: các nét chữ và nét viền của giao diện được tạo một lần thay vì mỗi lần vẽ; mã hình vẽ được tra một lần
  rồi nhớ; bỏ hình lò cũ không còn dùng. Luật tu tiên (Cài đặt › Tu tiên) viết lại theo luật hiện tại.
- versionCode 100.

## Bản 0.10

- **Linh thạch**: đọc mỗi vạn từ +5 (Tết ×3, mồng một và rằm ×2), bế quan viên mãn (15/35/60/90), qua bí cảnh +20,
  vượt thiên kiếp +50 × cảnh giới, vượt kiếp phá lô, gom đủ bộ +50, và kỳ ngộ (nhặt được 20–80 viên).
- **Phường thị** (Pháp bảo › Phường thị): mua khoáng thạch 6 phẩm (30 → 1.500) và 18 loại đan phù bằng linh thạch.
  Xem [`luu-tru/anh/phuong-thi.png`](../luu-tru/anh/phuong-thi.png).
- **Bế quan**: trong màn đọc, tab Khác › Bế quan, chọn 30/60/90/120 phút. Trong lúc bế quan lò luyện ×1,5, kỳ ngộ ×2,
  dòng trên trang hiện tiến độ; đọc đủ giờ là viên mãn, nhận linh thạch. Đạo hiệu Bế Quan Khổ Tu: bế quan viên mãn 20 lần.

## Bản 0.9

- **18 loại đan dược và phù chú** (9 đan, 9 phù), nhặt được qua kỳ ngộ theo độ hiếm; chạm một món ở Pháp bảo › Túi đồ
  để xem và dùng. Xem [`luu-tru/anh/tui-do.png`](../luu-tru/anh/tui-do.png).
  - Đan: Tụ Linh Đan, Phá Cảnh Đan, Bồi Nguyên Đan (+10% lò bất kỳ), Ngưng Thần Đan (+1 vạn tu vi), Hộ Mạch Đan (thiên kiếp
    tha thêm một ngày), Tẩy Tủy Đan (khoáng thạch lên một phẩm), Cửu Chuyển Kim Đan (luyện xong ngay một lò dưới Thiên
    phẩm), Khai Linh Đan (đánh thức khí linh tự chọn), Thọ Nguyên Đan (lấy lại nửa tu vi mất vì độ kiếp).
  - Phù: Thiên Hỏa Phù, Hộ Lô Phù, Tầm Bảo Phù (kỳ ngộ ×3 trong 3 vạn từ), Bí Cảnh Phù (thêm một ngày bí cảnh), Định Thần
    Phù (hôm nay tính thêm 15 phút), Dẫn Lôi Phù (kiếp phá lô bớt một ngày), Phong Ấn Phù (vá một ngày lỡ của chuỗi),
    Tụ Bảo Phù (quà 10 vạn từ gieo ba lần), Luyện Hóa Phù (nung pháp bảo trùng loại thành khoáng thạch).
- Túi đồ trang 2: các đan phù đang có hiệu lực và nhật ký kỳ ngộ.

## Bản 0.8

- **Tên mới: Vạn Quyển Tiên Đồ** (đọc vạn quyển, tu thành tiên đồ); logo mới: cuốn sách mở, một viên tinh thạch
  lơ lửng bay lên.
- **72 loại pháp bảo** (12 mỗi phẩm), 36 loại mới vẽ cùng phong cách lệnh bài; cả 72 huy hiệu vẽ lại pixel art ở lưới
  128×128 (gấp đôi chi tiết), có viền sáng và bóng chấm. Xem [`luu-tru/anh/phap-bao-72.png`](../luu-tru/anh/phap-bao-72.png).
  Pháp bảo cũ giữ nguyên loại.
- **18 bộ pháp bảo**: 9 bộ mới (Thiết Huyết Quân Trận, Cầm Tiêu Hợp Tấu, Linh Đăng Chiếu Lộ, Võ Lâm Ám Khí,
  Thất Tinh Bắc Đẩu, Phật Quang Phổ Chiếu, Thái Cực Lưỡng Nghi, Thất Bảo Tiên Quang, Tam Hoàng Thánh Khí).
- **Kỳ ngộ**: mỗi vạn từ một lần cơ duyên (khoảng 12%): khoáng thạch, đan dược, phù chú, hay khí linh của một pháp bảo
  thức tỉnh (danh hiệu riêng cho pháp bảo). Nhật ký kỳ ngộ ở Pháp bảo › Túi đồ.
- **Đan dược và phù**: Tụ Linh Đan (+15% cho lò Thiên phẩm trở lên), Thiên Hỏa Phù (lò ×2 trong 2 vạn từ),
  Phá Cảnh Đan (thêm một ngày khi độ kiếp từ Phá Đan Thành Anh trở lên), Hộ Lô Phù (tự cháy khi kiếp phá lô lỡ ngày).
- **Kiếp phá lô**: pháp bảo Thiên, Âm Dương, Hỗn Độn phẩm luyện xong còn phải qua 2, 3, 4 ngày đọc đủ 20, 30, 40 phút;
  vượt kiếp thì pháp bảo mang dấu «Kiếp Luyện», lỡ ngày thì lò nứt, lửa lui về bảy phần.
- **Cửa ải thiên kiếp có tên**: Trúc Cơ, Kết Đan, Phá Đan Thành Anh, Anh Biến Hóa Thần, Luyện Thần Phản Hư,
  Hợp Thể Quy Nguyên, Đại Thừa Viên Mãn, Độ Kiếp, Phi Thăng.
- **72 đạo hiệu** (12 mỗi nhóm): thêm các đạo hiệu cảnh giới, chuỗi dài, giờ đọc, sách dày, 72 loại pháp bảo,
  kiếp phá lô, khí linh, kỳ ngộ, đan phù.
- Ô lò trống hiện viên tinh thạch: «Linh tinh chờ luyện · Thiên tài địa bảo, đợi ngày khai lô».

## Bản 0.7

- **Lò luyện 6 ô, sách luyện theo chặng**: một cuốn chiếm tối đa 3 ô, mỗi ô một phẩm. Chặng: cứ đọc đủ số chữ của phẩm
  đó trong cuốn này (Hoàng 2,7 vạn · Huyền 6,75 vạn · Địa 13,5 vạn · Thiên 27 vạn · Âm Dương 67,5 vạn · Hỗn Độn 135 vạn
  từ) là ra một pháp bảo rồi luyện tiếp; hoặc luyện cả cuốn (đọc xong thành pháp bảo theo độ dày). Khoáng thạch tự vào
  lò tối đa 3 ô, các ô còn lại để dành cho sách.
- **Hình mới**: lò luyện đan (ba chân, nắp vòm, quẻ bát quái, lửa); 6 khoáng thạch mỗi phẩm một dáng (đá thô, tinh thể,
  cụm tinh thể, đá quý, ngọc âm dương, sao hỗn độn), vẽ xám, có thanh tiến độ.
- **Home Bảng tu hành**: bỏ hàng ba ô; ô tu hành chứa luôn Thiên kiếp và Bí cảnh (chạm vào dòng nào mở đúng tab đó);
  hàng dưới cùng Đạo hiệu (1/2) · Niên kỷ · Cài đặt; ô pháp bảo hiện 6 ô lò.
- **Màn đọc**: dòng trên có % đã đọc (trái), tên sách, đồng hồ (phải); dòng dưới có tên chương và thời gian dự kiến
  đọc xong sách và xong chương. Bảng chỉnh nhỏ gọn hơn.
- Cỡ giao diện chung còn +10% (bản 0.6 là +20%).

## Bản 0.6

- **Sửa gốc lỗi giãn dòng**: Readium 3.0 bỏ qua hàm biến đổi truyền lúc tạo `PublicationOpener`, nên CSS của app chưa
  từng vào được chương (giãn dòng và nét đậm cho font khác Bitter không ăn). Giờ CSS được gắn ngay khi mở sách
  (`Library.open`), có test kiểm tra; quy tắc giãn dòng mạnh hơn cả CSS gắn id hay `!important` của sách.
  Mỗi lần mở sách và mỗi lần chỉnh, app ghi khoảng cách dòng thực tế vào `exacta-log.txt`.
- **Đếm chữ đúng hơn**: chỉ lật trang mới được cộng chữ, tối đa 450 chữ một trang; nhảy chương, mục lục, thanh tua chỉ
  dời mốc (trước đây với sách rất dài, nhảy một chương cũng bị tính là đã đọc).
- **Lò luyện nhận sách**: chạm ô trống trong Pháp bảo › Lò luyện để đặt sách đang đọc (hoặc khoáng thạch). Sách trong lò
  đọc xong luyện thành pháp bảo theo độ dày; đọc xong ngoài lò nhận một khoáng thạch cùng phẩm.
- **Bảng chỉnh khi đọc**: nút chương to "‹ Chương / Chương ›"; font là ô tên font xổ danh sách, nút "+ Thêm" bên cạnh;
  tab Khác gồm 4 nút có icon (Home, Thư viện, Tu vi, Làm sạch) và danh sách tuỳ chọn.
- **Mặc định**: cỡ chữ 100% lớn bằng 120% bản 0.5; độ đậm mặc định Đậm vừa; giãn dòng 1,7; giao diện lớn thêm 20%.
- **Home**: ô sách cao hơn, nút Thư viện ở góc phải ô sách, thanh dưới chỉ còn các màn chưa có lối vào (mỗi nút một
  khung); tên cảnh giới to hơn; icon lò luyện khí mới (cửa lò có lửa) khi chưa có pháp bảo.
- Tu vi tách tab Thiên kiếp (kèm bảng 9 cửa ải) và Bí cảnh (kèm luật).

## Bản 0.5

- **Mọi chỉnh khi đọc nằm trong màn đọc** (chạm giữa trang); Cài đặt chung bỏ phần đọc sách.
- **Chỉnh bằng − / +**: font (lần lượt qua các font, cả font thêm vào), cỡ chữ (bước 5%), độ đậm (6 mức), giãn dòng
  (bước 0,1), lề hai bên (bước 10%), giãn đoạn (bước 0,1; "Theo sách" là giữ của sách). Chạm vào giữa ô số để về mặc định.
- **Cỡ chữ gốc lớn hơn**: 100% bây giờ bằng 130% cũ; cỡ đã chọn trước giữ nguyên độ lớn.
- **Độ đậm làm lại**: Readium 3.0 không có quy tắc cho độ đậm. Font Bitter đổi sang đúng tệp Light → ExtraBold
  theo từng mức; font khác được làm dày nét bằng viền chữ. Cả hai đổi ngay, không phải tải lại trang.
- **Thêm font**: chép tệp TTF/OTF vào `ExactaReader/fonts` trên máy, hoặc tab Chữ › Thêm font để chọn tệp.
  Tên họ font lấy theo tên tệp ("Tên Bold Italic.ttf"). Gỡ font ở Cài đặt › Thư viện.
- **Bớt bóng mờ (lưu ảnh)**: cứ 8 trang màn hình được làm sạch một lần (nháy đen); chỉnh 4/8/12/20 trang hoặc tắt,
  và có nút "Làm sạch màn hình ngay", ở tab Khác.
- Home kiểu Bảng tu hành: ô tu hành 2/3, ô pháp bảo 1/3; icon lò luyện mới cho lúc chưa có pháp bảo; logo mới
  (trăng, núi, sách mở). Ảnh 6 kiểu Home: [`luu-tru/anh/home-styles.png`](../luu-tru/anh/home-styles.png).

## Bản 0.4

- **Mọi màn dạng tab, không cuộn**: Thư viện (Đang đọc · Chưa đọc · Đã xong · Tất cả, lưới bìa theo trang), Tu vi (Cảnh giới ·
  Độ kiếp · Thống kê · Kinh Các), Pháp bảo (Lò luyện · Bảo khố · Bộ pháp bảo), Đạo hiệu (6 nhóm), Niên kỷ, Cài đặt.
  Nội dung dài lật trang bằng nút ‹ › hoặc vuốt ngang.
- **6 kiểu Home** chọn trong Cài đặt › Giao diện: Bảng tu hành, Cổ điển (A2), Bìa lớn, Kệ sách, Tối giản, Tu tiên.
- **Màn đọc**: dòng tên sách trên đầu trang giữ chữ khỏi mép trên; bảng chỉnh như Exacta.OS: thanh tua có nút chương,
  tab Mục lục (theo trang), Chữ (font, cỡ, độ đậm 5 mức), Trang (giãn dòng, lề, căn chữ, chân trang), Khác.
- **Sửa giãn dòng không ăn**: CSS của sách đè quy tắc của Readium; app chèn CSS riêng vào từng chương lúc mở sách.
  **Độ đậm chữ** mới: font Bitter biến thiên (100–900) kèm nét viền mảnh cho font gốc của sách.
- **Bộ pháp bảo**: 9 bộ × 4 loại, gom đủ bộ có hiệu quả mãi mãi (hiệu quả điều chỉnh cho app: quà gieo hai lần, lò
  nhanh 10%, bí cảnh 4 ngày, hộ pháp phù giữ chuỗi, thiên kiếp tha 1 ngày, bí cảnh thêm khoáng thạch, ngày lễ lò ×2,
  đọc xong thêm khoáng thạch, tu vi +5%); đủ bộ lần đầu thưởng khoáng thạch Địa phẩm.
- **Niên kỷ**: tổng kết mỗi năm âm lịch (giờ đọc, chữ, ngày đọc, chuỗi, ngày và tháng đọc nhiều nhất, sách xong,
  pháp bảo, đạo hiệu, cảnh giới đầu và cuối năm); dịp Tết có chấm báo trên Home.
- **Cài đặt** 5 tab: Giao diện, Đọc sách (font, cỡ, độ đậm, giãn dòng, lề, ngắt từ, thụt đầu dòng, tên sách, chân trang,
  báo tin tu tiên), Tu tiên (mục tiêu đọc mỗi ngày, thời gian chờ tính giờ, sinh nhật, luật chơi), Thư viện (quét lại,
  cách xếp, làm mới bìa, đếm lại chữ), Thông tin (sao lưu và khôi phục dữ liệu vào `ExactaReader/backup`).
- **Logo** app và bộ icon vẽ lại nét mịn cho màn 300 ppi.
- `app/src/test/.../ScreensTest.kt` vẽ mọi màn ở cỡ Neo 3 (1072×1448, 300 ppi) bằng Robolectric:
  `.\gradlew.bat testReleaseUnitTest`, ảnh ra ở `app/build/screens`.

## Bản 0.3

- **Sửa lỗi mở sách là thoát app** (bản 0.2): dòng chân trang ghép `%` vào chuỗi định dạng nên trang đầu
  tiên đã văng lỗi. Màn đọc giờ bắt mọi lỗi khi mở sách và báo ngay trên trang thay vì thoát; lỗi gần nhất
  hiện trong Cài đặt.
- **Giao diện theo mật độ điểm ảnh thật** của màn hình (300 ppi trên Neo 3) thay vì kéo giãn bố cục 480 px
  của X4, nên chữ và khung nhỏ lại, màn hình chứa nhiều thông tin hơn. Cài đặt › Cỡ giao diện: Nhỏ, Vừa,
  Lớn, Rất lớn.
- **Home** thêm: dải sách đọc gần đây (chạm để đọc tiếp), dòng thời gian đã đọc và còn lại của cuốn đang
  đọc, tốc độ đọc, và ba thẻ Thiên kiếp, Bí cảnh tuần, Đạo hiệu.
- **Thiên kiếp**: mỗi đại cảnh giới chỉ mở sau một kỳ độ kiếp: đọc liền 3 đến 7 ngày, mỗi ngày 30 đến 60
  phút (càng lên cao càng khó). Lỡ một ngày ở giữa là độ kiếp thất bại, tu vi lui về gần cửa ải và phải
  đọc lại tới cửa ải.
- **Bí cảnh tuần**: từ thứ Hai đến Chủ nhật, đủ 5 ngày đọc từ 30 phút thì nhận một khoáng thạch Huyền phẩm
  trở lên vào lò luyện.
- **Đạo hiệu**: 36 đạo hiệu trong 6 nhóm (Tu hành, Đạo tâm, Thời khắc, Kinh các, Pháp bảo, Kỳ duyên);
  chạm một đạo hiệu đã đắc để mang. Ngày sinh nhật đặt trong Cài đặt.
- **Hình ảnh độ phân giải cao**: 36 pháp bảo 256 px (phóng từ bản 64 px của Exacta.OS bằng Scale2x hai lần),
  10 biểu tượng cảnh giới 160 px vẽ lại từ bản gốc, vẽ có làm mịn.
- Tu vi thêm thiên kiếp và bí cảnh; thống kê hai cột (ngày đọc nhiều nhất, lần đọc dài nhất, tầng công pháp,
  số lần độ kiếp...); biểu đồ 14 ngày ghi số phút.

## Có gì từ bản 0.2

- **Home** (bố cục A2 của Exacta.OS): sách đang đọc (bìa, tên, tầng công pháp, câu tu luyện),
  ô Pháp bảo, các nút Thư viện, Tu vi, Cài đặt, và thẻ tu hành (lời chào, tiết khí, cảnh giới,
  số vạn từ, thanh 9 ô, hôm nay · 7 ngày · chuỗi ngày, một câu nói). Thanh trạng thái hiện giờ,
  ngày âm lịch kiểu cổ ("Mạnh Đông · Vọng nhật") và pin.
- **Thư viện**: mọi tệp EPUB trên thẻ nhớ, có bìa, tác giả, tầng và % đã đọc; cuốn đọc gần nhất lên đầu.
- **Màn đọc**: chạm bên phải lật tới, bên trái lật lui, giữa trang mở bảng chỉnh: cỡ chữ, font
  (Bitter, gốc, có chân, không chân), giãn dòng, lề, căn chữ, thanh kéo tới vị trí bất kỳ, mục lục,
  chương trước/sau, thời gian còn lại theo tốc độ đọc của bạn. Chân trang: chương, %, giờ.
- **Tu tiên**: số chữ đã đọc (đọc tuần tự mới tính; nhảy qua mục lục chỉ dời mốc) quy ra 36 cấp
  cảnh giới từ Luyện Khí tới Tiên nhân nhất phẩm; tầng công pháp theo % mỗi cuốn.
- **Pháp bảo**: lò luyện 3 ô, mỗi 10 vạn từ được tặng một khoáng thạch; khoáng thạch luyện bằng
  chữ đọc ở bất kỳ cuốn nào; đọc hết một cuốn luyện thành một pháp bảo theo độ dày sách.
  36 loại pháp bảo, 6 phẩm; Bảo khố xem từng món.
- **Tu vi**: cảnh giới và bậc thang 10 cảnh giới, thống kê, 14 ngày qua, Kinh Các (sách đã đọc xong).
- Nhật ký lỗi: `ExactaReader/exacta-log.txt` trên bộ nhớ máy (máy không có gỡ lỗi USB).


## Hướng tiếp

Đồng bộ với Exacta.OS; kỳ ngộ, bế quan, hợp luyện, linh thạch (chưa có trên app).

Đạo hiệu khác Exacta.OS ở bốn chỗ, vì app chưa có kỳ ngộ, bế quan, hợp luyện, linh thạch: Phúc Duyên Thâm
Hậu (20 khoáng thạch quà), Bế Quan Khổ Tu (tổng 100 giờ đọc), Lò Hỏa Thuần Thanh (30 pháp bảo), Nguyệt Hạ Độc
Thư (đọc đêm Trung Thu).
