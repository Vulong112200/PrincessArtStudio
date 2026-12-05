# Princess Art Studio

## Product Specification, Technical Architecture & Implementation Brief

> **Mục đích tài liệu:** Đây là bản brief đầu vào để Claude Code phân
> tích, phản biện, đề xuất kiến trúc và triển khai thử một ứng dụng sáng
> tạo dành cho trẻ em trên máy tính bảng Samsung Galaxy Tab A11.
>
> **Trạng thái:** Đề xuất ban đầu, chưa phải thiết kế đã được phê duyệt.
> Claude phải kiểm tra các giả định, chỉ ra rủi ro và đề xuất điều chỉnh
> trước khi triển khai những phần có ảnh hưởng lớn.

------------------------------------------------------------------------

# 1. Vai trò và yêu cầu dành cho Claude Code

Bạn là kỹ sư phần mềm Android cấp cao, đồng thời đảm nhiệm vai trò kiến
trúc sư ứng dụng, chuyên gia UX cho trẻ em và kỹ sư đồ họa 2D.

Hãy đọc toàn bộ tài liệu này trước khi sửa hoặc tạo mã nguồn. Mục tiêu
không phải chỉ dựng một giao diện đẹp, mà là tạo một ứng dụng thực sự sử
dụng được trên thiết bị Android cấu hình phổ thông, đặc biệt là Samsung
Galaxy Tab A11.

## 1.1. Cách làm việc bắt buộc

1.  **Khảo sát trước khi code**
    -   Kiểm tra repository, môi trường, Android SDK, Gradle, Kotlin và
        các công cụ đang có.
    -   Nếu repository đã có mã nguồn, hãy đọc cấu trúc và trạng thái
        hiện tại trước khi thay đổi.
    -   Không ghi đè hoặc xóa mã nguồn, cấu hình, dữ liệu hiện hữu nếu
        chưa hiểu mục đích.
    -   Nếu chưa có dự án, đề xuất cấu trúc mới phù hợp.
2.  **Phản biện yêu cầu**
    -   Phân biệt yêu cầu bắt buộc, đề xuất và giả định chưa xác nhận.
    -   Nêu những điểm chưa rõ, rủi ro kỹ thuật, rủi ro UX và chi phí
        nội dung hình ảnh.
    -   Nếu có lựa chọn kỹ thuật tốt hơn, hãy giải thích bằng tiêu chí
        cụ thể, không chọn công nghệ chỉ vì quen thuộc.
    -   Không tự ý mở rộng phạm vi thành game 3D, mạng xã hội, AI online
        hoặc hệ thống tài khoản.
3.  **Lập kế hoạch trước khi triển khai**
    -   Tạo `docs/PRODUCT_SPECIFICATION.md`, `docs/ARCHITECTURE.md`,
        `docs/ASSET_GUIDELINES.md`, `docs/TESTING.md` và
        `docs/IMPLEMENTATION_PLAN.md` nếu phù hợp.
    -   Ghi rõ các quyết định kiến trúc quan trọng và lý do.
    -   Chia việc thành các milestone nhỏ, mỗi milestone có tiêu chí
        nghiệm thu.
4.  **Triển khai theo từng giai đoạn**
    -   Không xây tất cả tính năng cùng lúc.
    -   Ưu tiên một vertical slice chạy được trên thiết bị: mở app → vào
        một trò chơi → thao tác → lưu → mở lại.
    -   Sau mỗi milestone phải build, chạy test phù hợp và báo cáo kết
        quả.
    -   Không tuyên bố tính năng hoàn thành nếu mới chỉ có UI giả lập.
5.  **Không tự ý thay đổi môi trường**
    -   Không chạy lệnh admin.
    -   Không thay đổi driver, BIOS, Windows settings hoặc cài đặt hệ
        thống ngoài phạm vi dự án.
    -   Không tải asset hoặc thư viện không rõ nguồn gốc.
    -   Không gửi hình ảnh, dữ liệu hoặc thông tin của trẻ lên dịch vụ
        bên ngoài.
    -   Trước khi thêm dependency, nêu mục đích, kích thước/ảnh hưởng và
        phương án thay thế.
6.  **Báo cáo trung thực**
    -   Phân biệt rõ: đã triển khai, mới tạo giao diện, đang giả lập,
        chưa kiểm thử.
    -   Nêu lệnh build/test đã chạy và kết quả thực tế.
    -   Liệt kê vấn đề còn tồn đọng và bước tiếp theo.

## 1.2. Kết quả Claude cần bàn giao

-   Phân tích tính khả thi và phản biện bản brief.
-   Đề xuất kiến trúc và stack cuối cùng.
-   Sơ đồ module và luồng dữ liệu.
-   Cấu trúc thư mục.
-   Kế hoạch triển khai có thứ tự ưu tiên.
-   Prototype/MVP có thể build và cài trên Android.
-   Hướng dẫn chạy, build APK và kiểm thử trên Galaxy Tab A11.
-   Danh sách asset cần chuẩn bị, kèm quy cách kỹ thuật.
-   Báo cáo giới hạn đã biết.

------------------------------------------------------------------------

# 2. Tổng quan sản phẩm

## 2.1. Tên dự án

Tên tạm thời: **Princess Art Studio**

Có thể đổi tên sau khi chốt nhận diện thương hiệu. Không hard-code tên
sản phẩm ở nhiều vị trí.

## 2.2. Ý tưởng

Ứng dụng giải trí và sáng tạo 2D dành cho trẻ em, tập trung vào ba sở
thích:

1.  Vẽ tự do bằng ngón tay.
2.  Tô màu tranh có sẵn.
3.  Mặc đồ, làm tóc và phối phụ kiện cho công chúa.

Ứng dụng có thêm thư viện lưu tác phẩm và hệ thống phần thưởng nhẹ
nhàng.

Mô tả ban đầu từ gia đình: bé thích vẽ, tô màu, mặc đồ cho công chúa và
các nhân vật có tóc dài màu tím/hồng; có nhắc đến "Golden" nhưng danh
tính hoặc ý nghĩa cụ thể chưa được xác nhận. Không được tự suy diễn
"Golden" là một nhân vật có bản quyền cụ thể.

## 2.3. Định hướng sản phẩm

-   Một ứng dụng duy nhất, chia thành các khu vực trò chơi độc lập.
-   Ưu tiên Android và Galaxy Tab A11.
-   Ứng dụng 2D, offline-first, không cần tài khoản.
-   Không cần AI runtime.
-   Không quảng cáo, không mua hàng trong ứng dụng.
-   Không có chat, mạng xã hội hoặc chia sẻ công khai.
-   Trẻ có thể sử dụng bằng ngón tay, không yêu cầu bút cảm ứng.
-   Giao diện thân thiện với trẻ nhỏ, ít chữ, nút lớn và trực quan.

## 2.4. Nguyên tắc cốt lõi

1.  **Dễ dùng:** trẻ có thể tự khám phá mà không cần người lớn hướng dẫn
    liên tục.
2.  **Sáng tạo mở:** không ép bé đi theo một trình tự cố định.
3.  **Phản hồi tức thì:** thao tác vẽ, tô màu, thay đồ phải phản hồi
    mượt.
4.  **An toàn:** không có nội dung quảng cáo, liên kết ngoài hoặc thu
    thập dữ liệu không cần thiết.
5.  **Bền vững:** tác phẩm được lưu cục bộ và có thể mở lại.
6.  **Hiệu năng:** hoạt động ổn định trên thiết bị Android phổ thông,
    không chỉ trên máy cấu hình cao.

------------------------------------------------------------------------

# 3. Thiết bị mục tiêu và giả định phần cứng

Thiết bị mục tiêu do người dùng cung cấp: **Samsung Galaxy Tab A11**.

Thông số tham chiếu cần Claude xác minh lại theo đúng biến thể thiết bị
thực tế:

-   Màn hình khoảng 8.7 inch.
-   Độ phân giải tham chiếu 1340 × 800.
-   Tần số quét có thể lên đến 90 Hz tùy phiên bản/thị trường.
-   Nền tảng Android 15 khi xuất xưởng, cần kiểm tra phiên bản thực tế.
-   Có biến thể RAM/bộ nhớ khác nhau; phải ưu tiên thiết kế cho cấu hình
    RAM thấp nhất phổ biến.

**Không được mặc định mọi Tab A11 đều có cùng RAM, bộ nhớ hoặc
chipset.** Hãy yêu cầu người dùng cung cấp mã model/biến thể nếu cần
kiểm thử chính xác. Không yêu cầu thông tin nhạy cảm.

## 3.1. Baseline hiệu năng

Mục tiêu ban đầu:

  -----------------------------------------------------------------------
  Hạng mục                            Mục tiêu
  ----------------------------------- -----------------------------------
  Thiết bị chuẩn thấp                 Biến thể RAM thấp nhất có thể tiếp
                                      cận

  Mục tiêu khung hình                 60 FPS trong các màn hình tương tác
                                      thông thường

  Hướng màn hình                      Landscape ưu tiên; cân nhắc
                                      portrait nếu UX hợp lý

  Mạng                                Không cần kết nối Internet để chơi

  Đầu vào                             Touch, hỗ trợ stylus nếu Android tự
                                      cung cấp

  Lưu trữ                             Local-first

  Đồ họa                              2D

  Khởi động                           Nhanh, không tải toàn bộ asset lúc
                                      mở app

  Bộ nhớ                              Giải phóng asset khi rời module
                                      hoặc không còn cần thiết
  -----------------------------------------------------------------------

Không biến 60 FPS thành cam kết tuyệt đối nếu phần cứng hoặc hệ điều
hành không bảo đảm. Hãy đo trên thiết bị thật và báo cáo số liệu.

## 3.2. Nguyên tắc tối ưu

-   Không tải tất cả hình ảnh/animation cùng lúc.
-   Ưu tiên asset có kích thước hợp lý, tránh bitmap quá lớn.
-   Dùng cache có giới hạn và chính sách giải phóng bộ nhớ.
-   Không decode ảnh lớn trên UI thread.
-   Không chạy flood fill hoặc thao tác bitmap nặng trên UI thread.
-   Tránh tạo object đồ họa mới liên tục trong vòng lặp render.
-   Có giới hạn lịch sử Undo/Redo.
-   Lưu dữ liệu theo cơ chế an toàn, tránh mất tranh khi app bị đóng đột
    ngột.
-   Kiểm tra nhiệt độ, mức tiêu thụ pin và hiện tượng giật khi sử dụng
    kéo dài.

------------------------------------------------------------------------

# 4. Phạm vi tính năng

## 4.1. Sơ đồ module

``` text
Princess Art Studio
│
├── Home
│
├── Drawing Studio
│   ├── Canvas
│   ├── Brush
│   ├── Eraser
│   ├── Color Palette
│   ├── Undo / Redo
│   ├── Stickers
│   └── Save Artwork
│
├── Coloring World
│   ├── Coloring Gallery
│   ├── Coloring Canvas
│   ├── Region Fill
│   ├── Free Coloring (optional)
│   ├── Color Suggestions
│   └── Save Artwork
│
├── Princess Fashion
│   ├── Character Selection
│   ├── Hairstyle
│   ├── Hair Color
│   ├── Dresses / Outfits
│   ├── Shoes
│   ├── Accessories
│   ├── Background
│   └── Save Character
│
├── My Gallery
│   ├── Drawings
│   ├── Colored Pictures
│   └── Fashion Characters
│
├── Rewards
│   ├── Stars / Badges
│   └── Unlockable Stickers / Backgrounds
│
└── Parent Area
    ├── Sound Settings
    ├── Storage Management
    ├── Export / Share (parent-gated)
    ├── Reset Data
    └── About / Privacy
```

Ba module chính phải độc lập, trẻ có thể vào bất kỳ module nào từ trang
chủ.

## 4.2. Home Screen

Mục tiêu: trẻ nhìn hình là hiểu phải chạm vào đâu.

Các nút chính: - Vẽ tranh. - Tô màu. - Mặc đồ công chúa. - Bộ sưu tập.

Thiết kế: - Ít chữ, dùng biểu tượng và minh họa. - Nút lớn, khoảng cách
đủ rộng. - Màu pastel hồng, tím lavender, trắng kem. - Không đặt nút
quảng cáo, mua hàng hoặc liên kết bên ngoài. - Có thể có một nhân vật
mascot chào bé, nhưng animation phải nhẹ.

## 4.3. Drawing Studio - Vẽ tự do

### Tính năng MVP

-   Canvas vẽ bằng ngón tay.
-   Brush cơ bản.
-   Eraser.
-   Bảng màu.
-   Chọn kích thước nét: nhỏ, vừa, lớn.
-   Undo/Redo.
-   Xóa toàn bộ canvas có xác nhận.
-   Lưu tranh và mở lại.
-   Sticker cơ bản nếu không làm chậm MVP.

### Tính năng mở rộng

-   Bút chì, bút sáp, bút dạ, cọ mềm.
-   Nền giấy khác nhau.
-   Hình học cơ bản: đường thẳng, hình tròn, hình vuông.
-   Stamp/sticker.
-   Tô nền canvas.
-   Nhập tranh đã lưu để vẽ tiếp.

### Yêu cầu kỹ thuật

-   Không lưu một bitmap mới sau mỗi sự kiện touch.
-   Có thể lưu stroke/path dưới dạng dữ liệu vector nội bộ.
-   Mỗi stroke gồm các điểm, màu, độ dày và loại brush.
-   Có thể dùng snapshot bitmap định kỳ để tăng tốc render nếu cần.
-   Undo/Redo theo command/history, không sao chép toàn bộ canvas sau
    từng điểm chạm.
-   Giới hạn lịch sử mặc định khoảng 30--50 thao tác, cấu hình được.
-   Dùng tọa độ canvas độc lập với kích thước màn hình; ánh xạ đúng khi
    resize/rotate.
-   Tránh làm biến dạng tranh khi đổi tỷ lệ hiển thị.

### Tiêu chí nghiệm thu

-   Bé vẽ được bằng ngón tay.
-   Nét vẽ không bị lệch đáng kể so với vị trí chạm.
-   Đổi màu/kích thước nét hoạt động đúng.
-   Undo/Redo chính xác.
-   Thoát app và mở lại vẫn còn tranh đã lưu.
-   Không mất dữ liệu khi chuyển qua module khác.

## 4.4. Coloring World - Tô màu

### Chủ đề nội dung

-   Công chúa tóc dài.
-   Váy dạ hội.
-   Lâu đài.
-   Kỳ lân.
-   Hoa, bướm.
-   Mèo, thỏ và động vật dễ thương.
-   Tiên nữ và thế giới cổ tích.
-   Trang phục và phụ kiện.

### Tính năng MVP

-   Danh sách tranh theo chủ đề.
-   Mở một tranh để tô.
-   Chạm vùng kín để tô màu.
-   Bảng màu.
-   Undo/Redo hoặc ít nhất Undo.
-   Lưu tranh.
-   Mở lại tranh đã tô.

### Tính năng mở rộng

-   Tô màu tự do bằng brush.
-   Gợi ý màu.
-   Tô màu theo số.
-   Tự động hoàn thiện vùng còn sót.
-   Sticker trang trí.
-   Nhiều nền tranh.

### Kỹ thuật Region Fill / Flood Fill

Không xử lý thuật toán nặng trên UI thread.

Claude cần đánh giá và chọn phương án phù hợp: - Bitmap flood fill với
ngưỡng sai khác màu. - Scanline flood fill để giảm chi phí so với queue
pixel đơn giản. - Tạo mask vùng từ ảnh line-art nếu asset pipeline cho
phép. - Dùng vùng màu/segment được định nghĩa sẵn cho những tranh phức
tạp.

Yêu cầu: - Đường viền phải khép kín đủ tốt. - Tránh màu tràn ra ngoài
vùng. - Có tolerance cho anti-aliasing. - Có giới hạn kích thước
bitmap. - Hủy hoặc bỏ kết quả cũ nếu người dùng thao tác liên tục. -
Không khóa giao diện trong lúc xử lý. - Cache kết quả hợp lý.

**Lưu ý:** Flood fill thuần trên line-art không phải lúc nào cũng cho
kết quả đẹp. Claude phải thử nghiệm với asset thật, không chỉ demo bằng
hình đơn giản.

### Tiêu chí nghiệm thu

-   Chạm vào vùng váy chỉ tô vùng váy.
-   Màu không tràn sang khu vực lân cận trong bộ tranh kiểm thử.
-   Tô liên tiếp nhiều vùng không làm app treo.
-   Có thể hoàn tác thao tác.
-   Lưu và mở lại đúng trạng thái.

## 4.5. Princess Fashion - Mặc đồ công chúa

Đây là module có yêu cầu mỹ thuật cao và có tiềm năng giữ chân bé lâu
nhất.

### Trải nghiệm

1.  Bé chọn một nhân vật.
2.  Chọn kiểu tóc.
3.  Chọn màu tóc.
4.  Chọn váy/trang phục.
5.  Chọn giày.
6.  Chọn vương miện, nơ, trang sức và phụ kiện.
7.  Chọn background.
8.  Lưu nhân vật và đặt tên.

### Nhóm asset

  Nhóm                    Số lượng mục tiêu ban đầu
  --------------------- ---------------------------
  Nhân vật cơ bản                                 3
  Kiểu tóc                                       12
  Màu tóc                                        12
  Váy/trang phục                                 15
  Giày                                            8
  Vương miện/phụ kiện                            20
  Background                                      8

Đây là mục tiêu nội dung ban đầu, không phải yêu cầu phải có đầy đủ
trước khi làm prototype.

### Layer composition

Đề xuất cấu trúc nhân vật 2D theo layer:

1.  Body/base.
2.  Back hair.
3.  Outfit/body clothing.
4.  Shoes.
5.  Front hair.
6.  Crown/head accessories.
7.  Jewelry/hand accessories.
8.  Optional effects.

Thứ tự layer phải được định nghĩa rõ và có thể thay đổi theo loại trang
phục. Không được mặc định mọi phụ kiện đều nằm trên cùng.

### Yêu cầu asset

-   Các bộ phận phải có cùng canvas size hoặc cùng hệ tọa độ chuẩn.
-   Anchor/pivot phải được định nghĩa nhất quán.
-   Transparent background.
-   Không có viền trắng hoặc vùng alpha thừa gây lệch khi ghép.
-   Có quy tắc naming.
-   Có metadata mô tả slot, layer order, compatibility và thumbnail.
-   Cần xử lý trường hợp tóc bị che bởi vương miện hoặc váy cần layer
    trước/sau cơ thể.

Ví dụ metadata minh họa:

``` json
{
  "id": "dress_001",
  "name": "Pink Star Dress",
  "slot": "outfit",
  "asset": "fashion/dresses/dress_001.webp",
  "layer": 30,
  "compatibleCharacters": ["princess_01", "princess_02"],
  "thumbnail": "fashion/thumbnails/dress_001.webp"
}
```

Đây chỉ là ví dụ schema. Claude có thể điều chỉnh schema sau khi thiết
kế asset pipeline.

### Tính năng MVP

-   Một nhân vật hoàn chỉnh.
-   Tối thiểu 3 kiểu tóc.
-   Tối thiểu 5 bộ trang phục.
-   Một số màu tóc có sẵn.
-   Một số phụ kiện.
-   Chọn và thay asset tức thời.
-   Lưu outfit.
-   Mở lại outfit.

### Tính năng mở rộng

-   Nhiều nhân vật.
-   Nhiều kiểu tóc và màu tóc.
-   Phối nhiều lớp phụ kiện.
-   Nhiều background.
-   Animation nhẹ.
-   Đặt tên nhân vật.
-   Bộ sưu tập công chúa.

### Tiêu chí nghiệm thu

-   Thay tóc không làm lệch đầu nhân vật.
-   Thay váy không làm sai vị trí cơ thể.
-   Các layer xếp đúng thứ tự.
-   Chuyển lựa chọn liên tục không tạo bộ nhớ tăng vô hạn.
-   Lưu và tải lại nhân vật chính xác.

## 4.6. My Gallery - Bộ sưu tập

Phân loại: - Tranh tự vẽ. - Tranh tô màu. - Nhân vật thời trang.

Mỗi item có: - ID. - Tên. - Loại nội dung. - Đường dẫn file. -
Thumbnail. - Ngày tạo/cập nhật. - Metadata cần thiết để chỉnh sửa lại.

Thao tác: - Mở. - Chỉnh sửa tiếp. - Đổi tên. - Xóa có xác nhận. - Xuất
ảnh qua Android Sharesheet, chỉ từ thao tác chủ động và nên đặt trong
Parent Area.

Không tự động tải hoặc chia sẻ tranh lên Internet.

## 4.7. Rewards - Phần thưởng

Hệ thống phần thưởng nhẹ nhàng, không gây áp lực: - Hoàn thành tranh:
nhận sao. - Hoàn thành bộ phối đồ: nhận huy hiệu. - Hoàn thành một số
hoạt động sáng tạo: mở sticker hoặc background.

Không sử dụng: - Streak gây áp lực. - Countdown ép chơi. - Loot box. -
Cơ chế mua vật phẩm. - Thông báo lôi kéo quay lại. - Điểm thưởng có thể
quy đổi thành tiền.

## 4.8. Parent Area

Khu vực phụ huynh được bảo vệ bằng thao tác phù hợp với người lớn, ví dụ
nhấn giữ hoặc câu hỏi đơn giản. Không coi câu hỏi số học là biện pháp
bảo mật mạnh.

Tính năng: - Bật/tắt âm thanh. - Quản lý dung lượng. - Xem hướng dẫn. -
Xuất tranh. - Xóa tranh. - Reset dữ liệu. - Xem thông tin quyền riêng tư
và phiên bản.

Không yêu cầu đăng nhập tài khoản.

------------------------------------------------------------------------

# 5. UI/UX và thiết kế hình ảnh

## 5.1. Phong cách đề xuất

-   2D cute illustration.
-   Pastel pink, lavender, cream.
-   Nhân vật dễ thương, tóc dài, mắt biểu cảm.
-   Nét viền rõ, vùng tô màu dễ nhận biết.
-   Nút lớn, bo tròn, khoảng cách rộng.
-   Tránh bố cục dày đặc.
-   Hạn chế chữ; ưu tiên icon kèm minh họa.
-   Không sử dụng hiệu ứng nhấp nháy mạnh.

Phong cách hình ảnh phải nhất quán giữa trang chủ, tranh tô màu và game
thời trang.

## 5.2. Quy tắc tương tác cho trẻ

-   Vùng chạm đủ lớn, mục tiêu khoảng 48 dp trở lên; các nút chính có
    thể lớn hơn.
-   Không đặt nút nguy hiểm cạnh nút chơi.
-   Nút xóa cần xác nhận.
-   Không có thao tác vuốt/gesture khó hiểu nếu không có hướng dẫn.
-   Phản hồi trực quan sau mỗi lần chạm.
-   Có thể dùng âm thanh nhẹ nhưng phải tắt được.
-   Không phụ thuộc vào khả năng đọc chữ.

## 5.3. Responsive layout

-   Thiết kế ưu tiên landscape vì canvas và nhân vật cần không gian
    ngang.
-   Không hard-code pixel.
-   Sử dụng dp và hệ thống layout thích ứng.
-   Kiểm tra cả landscape và portrait.
-   Kiểm tra system bars, safe area và các kích thước màn hình khác.
-   Canvas phải giữ đúng tỷ lệ nội dung khi thay đổi kích thước.

## 5.4. Accessibility

-   Tương phản đủ tốt.
-   Không chỉ dùng màu sắc để phân biệt chức năng.
-   Icon dễ nhận biết.
-   Có nhãn accessibility phù hợp.
-   Không dùng animation gây khó chịu.
-   Có điều khiển âm thanh.

------------------------------------------------------------------------

# 6. Công nghệ và kiến trúc đề xuất

## 6.1. Stack ưu tiên

Đề xuất ban đầu:

  Thành phần       Công nghệ
  ---------------- -------------------------------------------------------
  Language         Kotlin
  UI               Jetpack Compose
  Graphics         Android Canvas / Compose Canvas / native drawing APIs
  Async work       Kotlin Coroutines
  Local database   Room
  Preferences      DataStore
  Image assets     PNG / WebP
  Serialization    Kotlin Serialization hoặc giải pháp phù hợp
  Build            Gradle Kotlin DSL
  IDE              Android Studio
  Testing          JUnit, Compose UI Test, Android instrumentation test

Claude phải xác minh phiên bản stable tương thích tại thời điểm triển
khai. Không tự chọn phiên bản preview/alpha/beta nếu không có lý do rõ
ràng.

## 6.2. Đánh giá phương án thay thế

### Flutter

Ưu điểm: - UI tùy biến tốt. - CustomPainter và GestureDetector phù hợp
ứng dụng 2D. - Có thể mở rộng sang iOS.

Nhược điểm: - Cần đánh giá chi phí quản lý bitmap, asset và hiệu năng
trên thiết bị Android mục tiêu. - Không cần lợi thế đa nền tảng nếu chỉ
phát hành Android.

### Unity 2D

Ưu điểm: - Có hệ thống animation, scene và game object. - Phù hợp game
có logic tương tác phức tạp.

Nhược điểm: - Có thể nặng hơn nhu cầu. - Tăng độ phức tạp build và bảo
trì. - Không cần thiết cho MVP hiện tại.

**Quyết định sơ bộ:** ưu tiên Kotlin + Jetpack Compose. Tuy nhiên Claude
cần kiểm tra xem Canvas/Compose có đáp ứng tốt các thao tác vẽ và render
hay nên dùng custom Android View/native Canvas cho drawing surface.
Không ép mọi phần đồ họa phải nằm trong Compose nếu cách đó gây vấn đề
hiệu năng.

## 6.3. Sơ đồ kiến trúc

``` text
Presentation Layer
  ├── Home
  ├── Drawing UI
  ├── Coloring UI
  ├── Fashion UI
  ├── Gallery UI
  └── Parent UI
          |
          v
Domain / Application Layer
  ├── Drawing Use Cases
  ├── Coloring Use Cases
  ├── Fashion Use Cases
  ├── Gallery Use Cases
  └── Reward Use Cases
          |
          v
Engine Layer
  ├── Drawing Engine
  ├── Coloring Engine
  ├── Fashion Composition Engine
  └── Asset / Rendering Engine
          |
          v
Data Layer
  ├── Room Database
  ├── Local File Storage
  ├── Asset Catalog
  └── Preferences
```

## 6.4. Nguyên tắc kiến trúc

-   UI không trực tiếp thao tác file tùy tiện.
-   Business logic không nằm trong Composable.
-   Repository quản lý dữ liệu.
-   Engine có thể kiểm thử độc lập.
-   Asset catalog cung cấp metadata và đường dẫn tài nguyên.
-   Không tạo abstraction quá mức cho một MVP nhỏ.
-   Không đưa dependency chỉ để giải quyết vấn đề có thể xử lý đơn giản
    bằng Android SDK.

## 6.5. Lưu trữ

Room: - Metadata artwork. - Metadata character/outfit. - Reward state. -
App settings nếu phù hợp.

File storage: - Ảnh PNG/WebP đã xuất. - Dữ liệu stroke/drawing. -
Metadata JSON nếu phù hợp. - Thumbnail.

DataStore: - Âm lượng. - Cài đặt giao diện. - Trạng thái cấu hình.

Phải có quy tắc backup/recovery nội bộ phù hợp, tránh database trỏ đến
file đã bị xóa.

------------------------------------------------------------------------

# 7. Định dạng dữ liệu gợi ý

Claude có thể thay đổi schema, nhưng phải bảo đảm có thể lưu, tải và
chỉnh sửa lại tác phẩm.

## 7.1. Artwork

``` json
{
  "id": "artwork_uuid",
  "title": "My Princess",
  "type": "drawing",
  "createdAt": 0,
  "updatedAt": 0,
  "thumbnailPath": "thumbnails/artwork_uuid.webp",
  "previewPath": "artworks/artwork_uuid.png",
  "editableDataPath": "documents/artwork_uuid.json"
}
```

## 7.2. Drawing document

``` json
{
  "version": 1,
  "canvas": {
    "width": 1200,
    "height": 800,
    "background": "#FFFFFF"
  },
  "strokes": [
    {
      "tool": "brush",
      "color": "#FF69B4",
      "width": 12.0,
      "points": [
        {"x": 100.0, "y": 120.0},
        {"x": 105.0, "y": 125.0}
      ]
    }
  ]
}
```

## 7.3. Fashion character

``` json
{
  "version": 1,
  "id": "character_uuid",
  "characterId": "princess_01",
  "name": "Pink Princess",
  "selections": {
    "hairstyle": "hair_003",
    "hairColor": "pink_01",
    "outfit": "dress_001",
    "shoes": "shoes_002",
    "crown": "crown_001",
    "accessories": ["necklace_001"]
  },
  "background": "castle_01"
}
```

Không lưu bitmap ghép duy nhất nếu vẫn cần khả năng thay đồ/chỉnh sửa.
Có thể lưu thêm ảnh preview để hiển thị nhanh trong Gallery.

------------------------------------------------------------------------

# 8. Asset pipeline và bản quyền

## 8.1. Nguyên tắc

-   Không sử dụng hình ảnh lấy ngẫu nhiên từ Internet.
-   Không sử dụng nhân vật, logo hoặc hình ảnh có bản quyền nếu chưa có
    quyền sử dụng.
-   Không sao chép nhân vật từ phim/game nổi tiếng.
-   Có thể tạo nhân vật nguyên bản lấy cảm hứng từ các đặc điểm chung
    như tóc dài hồng/tím, váy công chúa và phong cách cổ tích.
-   Lưu nguồn gốc, license và quyền sử dụng của từng asset.
-   Asset AI-generated cũng cần kiểm tra chất lượng, tính nhất quán và
    quyền sử dụng theo điều khoản công cụ tạo ảnh.

## 8.2. Quy cách asset đề xuất

  Loại               Định dạng ưu tiên   Ghi chú
  ------------------ ------------------- ----------------------------
  Line art           PNG/WebP            Đường viền rõ, nền phù hợp
  Character layers   PNG/WebP alpha      Cùng canvas và anchor
  Thumbnail          WebP                Nhỏ, tải nhanh
  Background         WebP/JPEG           Tối ưu dung lượng
  Sticker            PNG/WebP alpha      Transparent
  Sound              OGG/AAC             Ngắn, nhẹ

Kích thước thực tế phải được xác định qua thử nghiệm trên Tab A11. Không
cần mọi asset đều 1024 px; dùng đúng độ phân giải theo kích thước hiển
thị.

## 8.3. Asset naming

Ví dụ:

``` text
assets/
  coloring/
    princess/
      princess_001_line.webp
      princess_002_line.webp
  fashion/
    characters/
      princess_001/
        body.webp
        hair_back/
        hair_front/
    dresses/
    hairstyles/
    shoes/
    accessories/
    backgrounds/
  stickers/
  sounds/
```

Cần có asset manifest/catalog để không hard-code đường dẫn rải rác trong
UI.

------------------------------------------------------------------------

# 9. Offline, privacy và child safety

Đây là ứng dụng dành cho trẻ em, vì vậy quyền riêng tư và an toàn phải
được xem là yêu cầu nền tảng.

Bắt buộc: - Không cần đăng ký tài khoản. - Không cần Internet để sử dụng
các tính năng chính. - Không có quảng cáo. - Không có analytics bên thứ
ba trong MVP. - Không có chat. - Không có social sharing tự động. -
Không thu thập tên thật, ngày sinh, vị trí hoặc thông tin cá nhân của
bé. - Không upload tranh hoặc dữ liệu của bé. - Không chứa tracker không
cần thiết. - Không có external link trong khu vực chơi. - Xuất/chia sẻ
tranh phải là hành động chủ động, có thể đặt trong khu vực phụ huynh.

Claude phải kiểm tra permission manifest và loại bỏ quyền không cần
thiết. Không thêm quyền Internet nếu ứng dụng không cần sử dụng mạng.

Nếu sau này có tính năng online, cần đánh giá riêng nghĩa vụ pháp lý và
yêu cầu bảo vệ trẻ em theo thị trường phát hành. Không tự thêm tính năng
đó vào MVP.

------------------------------------------------------------------------

# 10. Kiểm thử và tiêu chí chất lượng

## 10.1. Functional tests

### Drawing

-   Vẽ nhiều nét.
-   Đổi màu.
-   Đổi kích thước.
-   Tẩy.
-   Undo/Redo.
-   Lưu.
-   Đóng app/mở lại.
-   Chỉnh sửa tác phẩm đã lưu.

### Coloring

-   Tô vùng nhỏ.
-   Tô vùng lớn.
-   Tô vùng sát đường viền.
-   Tô liên tục.
-   Undo.
-   Lưu và mở lại.
-   Thử tranh có anti-aliasing và vùng hở.

### Fashion

-   Đổi tóc.
-   Đổi màu tóc.
-   Đổi váy.
-   Đổi giày.
-   Đổi phụ kiện.
-   Kiểm tra layer order.
-   Lưu outfit.
-   Mở lại outfit.
-   Chuyển nhân vật.

### Gallery

-   Danh sách đúng loại.
-   Thumbnail hiển thị.
-   Mở/chỉnh sửa.
-   Đổi tên.
-   Xóa có xác nhận.
-   Xử lý file bị thiếu.

## 10.2. Performance tests

-   Mở app và chuyển module liên tục.
-   Vẽ liên tục trong vài phút.
-   Tô nhiều vùng liên tiếp.
-   Thay đổi trang phục liên tục.
-   Mở Gallery có nhiều tác phẩm.
-   Chạy app trong phiên dài.
-   Đưa app xuống background và quay lại.
-   Xoay màn hình nếu hỗ trợ.
-   Kiểm tra memory leak và bitmap allocation.
-   Kiểm tra crash/ANR.

Ghi nhận: - Thời gian khởi động. - FPS hoặc frame time. - RAM sử dụng. -
Dung lượng APK. - Dung lượng asset. - Thời gian lưu/mở tác phẩm. - Tỷ lệ
crash trong test.

Không đưa ra số liệu nếu chưa đo.

## 10.3. Device acceptance

MVP chỉ được coi là đạt khi: - Build thành công. - Cài được APK trên Tab
A11 thực tế. - Màn hình không bị cắt hoặc chồng nút. - Touch chính
xác. - Các module cốt lõi hoạt động thật. - Dữ liệu tồn tại sau khi
đóng/mở app. - Không có crash/ANR đã biết trong kịch bản kiểm thử cơ
bản. - Có báo cáo các giới hạn chưa giải quyết.

------------------------------------------------------------------------

# 11. Lộ trình triển khai

## Milestone 0 - Discovery & Technical Validation

-   Kiểm tra repository và môi trường.
-   Xác minh biến thể Tab A11.
-   Xác minh Android SDK và phiên bản thư viện.
-   So sánh Compose Canvas và native custom View cho drawing.
-   Tạo prototype nhỏ để kiểm tra touch và render.
-   Chốt kiến trúc.
-   Viết ADR cho các quyết định quan trọng.

**Không triển khai toàn bộ app ở milestone này.**

## Milestone 1 - App Shell

-   Tạo Android project.
-   Theme.
-   Home screen.
-   Navigation.
-   Local storage foundation.
-   Asset catalog.
-   Build APK đầu tiên.

Acceptance: - App cài và mở được. - Điều hướng hoạt động. - UI thích ứng
kích thước màn hình.

## Milestone 2 - Drawing MVP

-   Canvas.
-   Touch drawing.
-   Brush.
-   Eraser.
-   Palette.
-   Undo/Redo.
-   Save/load.

Acceptance: - Vẽ, lưu và mở lại được trên thiết bị.

## Milestone 3 - Coloring MVP

-   Coloring gallery.
-   Line-art assets.
-   Region fill.
-   Undo.
-   Save/load.

Acceptance: - Tô được các vùng trong bộ tranh thử nghiệm mà không tràn
màu đáng kể.

## Milestone 4 - Fashion MVP

-   Một nhân vật.
-   Layer system.
-   Hair/outfit/shoes/accessories.
-   Save/load outfit.

Acceptance: - Phối đồ ổn định, layer đúng và lưu được.

## Milestone 5 - Gallery & Parent Area

-   Gallery.
-   Rename/delete.
-   Parent settings.
-   Export.
-   Storage management.

## Milestone 6 - Polish & Device Optimization

-   Animation nhẹ.
-   Sound.
-   Rewards.
-   Kiểm thử RAM thấp.
-   Kiểm thử phiên dài.
-   Tối ưu asset.
-   Accessibility.
-   Build release candidate.

## Nguyên tắc ưu tiên

Một tính năng ít nhưng hoàn thiện tốt có giá trị hơn nhiều tính năng chỉ
có giao diện.

Thứ tự ưu tiên: 1. App ổn định. 2. Drawing hoạt động tốt. 3. Coloring
hoạt động tốt. 4. Fashion hoạt động tốt. 5. Gallery và persistence. 6.
Mỹ thuật và polish. 7. Rewards và tính năng mở rộng.

------------------------------------------------------------------------

# 12. Cấu trúc repository đề xuất

``` text
PrincessArtStudio/
├── app/
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/princessart/
│       │   │   ├── app/
│       │   │   ├── core/
│       │   │   │   ├── assets/
│       │   │   │   ├── design/
│       │   │   │   ├── storage/
│       │   │   │   └── common/
│       │   │   ├── data/
│       │   │   │   ├── database/
│       │   │   │   ├── repository/
│       │   │   │   └── filesystem/
│       │   │   ├── domain/
│       │   │   ├── engine/
│       │   │   │   ├── drawing/
│       │   │   │   ├── coloring/
│       │   │   │   ├── fashion/
│       │   │   │   └── rendering/
│       │   │   └── feature/
│       │   │       ├── home/
│       │   │       ├── drawing/
│       │   │       ├── coloring/
│       │   │       ├── fashion/
│       │   │       ├── gallery/
│       │   │       └── parent/
│       │   └── assets/
│       └── test/
├── docs/
│   ├── PRODUCT_SPECIFICATION.md
│   ├── ARCHITECTURE.md
│   ├── ASSET_GUIDELINES.md
│   ├── TESTING.md
│   ├── IMPLEMENTATION_PLAN.md
│   └── decisions/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
└── CLAUDE.md
```

Đây là cấu trúc tham khảo, không bắt buộc phải tạo package rỗng hoặc
chia module Gradle quá sớm. Claude cần chọn mức độ modularization vừa đủ
cho quy mô MVP.

------------------------------------------------------------------------

# 13. Những thông tin còn chưa xác nhận

Không được coi các mục sau là yêu cầu đã chốt:

1.  Độ tuổi chính xác của bé.
2.  "Golden" là tên nhân vật, tên game/phim hay chỉ là cách mô tả phong
    cách.
3.  Bé thích phong cách 2D, 3D, anime hay búp bê thời trang.
4.  Phiên bản RAM và mã model chính xác của Galaxy Tab A11.
5.  Có cần portrait mode hay chỉ landscape.
6.  Có cần xuất/chia sẻ tranh ra ngoài thiết bị hay không.
7.  Có cần hỗ trợ nhiều hồ sơ trẻ em hay chỉ một người dùng.

Trong lúc chưa có câu trả lời: - Dùng phong cách minh họa 2D pastel làm
placeholder. - Không sử dụng nhân vật có bản quyền. - Thiết kế
responsive, landscape ưu tiên. - Tập trung một profile local. - Đặt các
lựa chọn có thể thay đổi trong cấu hình thay vì hard-code.

------------------------------------------------------------------------

# 14. Nhiệm vụ đầu tiên dành cho Claude Code

Trước khi viết tính năng, hãy thực hiện theo thứ tự:

### Task A - Analyze

1.  Đọc toàn bộ brief.
2.  Tóm tắt mục tiêu sản phẩm.
3.  Phân loại yêu cầu Must-have / Should-have / Could-have.
4.  Chỉ ra các yêu cầu mơ hồ.
5.  Phân tích rủi ro kỹ thuật lớn nhất, đặc biệt là flood fill, drawing
    performance và layer composition.
6.  Đánh giá Kotlin + Compose có phù hợp không.
7.  Đề xuất cách kiểm thử trên Tab A11.

### Task B - Architecture proposal

Tạo: - `docs/PRODUCT_SPECIFICATION.md` - `docs/ARCHITECTURE.md` -
`docs/ASSET_GUIDELINES.md` - `docs/TESTING.md` -
`docs/IMPLEMENTATION_PLAN.md`

Các tài liệu phải nhất quán, tránh lặp lại hoặc mâu thuẫn.

### Task C - Build a small vertical slice

Sau khi trình bày phân tích và kế hoạch, triển khai prototype đầu tiên
có: - Home screen với ba lối vào: Drawing, Coloring, Fashion. - Drawing
screen có canvas vẽ bằng touch, palette, eraser và undo. - Lưu một bản
vẽ local và mở lại. - Các màn hình Coloring/Fashion có thể ở trạng thái
prototype có ghi rõ phần nào chưa hoạt động; không được giả vờ rằng tính
năng đã hoàn thiện.

Nếu việc triển khai cần quyết định có ảnh hưởng lớn hoặc cần asset chưa
có, hãy dừng và hỏi người dùng thay vì tự ý chọn.

### Task D - Report

Báo cáo: - File đã tạo/sửa. - Kiến trúc đã chọn. - Dependency đã thêm và
lý do. - Lệnh build/test đã chạy. - Kết quả thực tế. - Cách cài APK lên
Tab A11. - Các vấn đề còn tồn tại. - Bước tiếp theo đề xuất.

**Không triển khai toàn bộ roadmap trong một lần.** Hãy hoàn thành
Discovery, Architecture và vertical slice đầu tiên trước, sau đó chờ
đánh giá.

------------------------------------------------------------------------

# 15. Định nghĩa thành công của MVP

MVP thành công không được đo bằng số lượng màn hình, mà bằng trải nghiệm
thật:

-   Bé mở app và hiểu cách chọn trò chơi.
-   Bé vẽ được một bức tranh bằng ngón tay.
-   Bé tô được một tranh có sẵn.
-   Bé thay được tóc và váy cho ít nhất một công chúa.
-   Bé lưu được tác phẩm.
-   Bé quay lại vẫn thấy tác phẩm của mình.
-   App chạy ổn định trên Galaxy Tab A11.
-   App không cần Internet.
-   Không có quảng cáo hoặc nội dung bên ngoài gây xao nhãng.

**Định hướng cuối cùng:** xây một studio sáng tạo nhỏ, an toàn và vui vẻ
cho bé. Ưu tiên trải nghiệm chạm, chất lượng hình ảnh, cảm giác sáng tạo
và độ ổn định hơn việc nhồi nhét tính năng.
