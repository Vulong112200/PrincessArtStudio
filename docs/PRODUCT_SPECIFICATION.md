# Product Specification — Princess Art Studio

Nguồn: [brief gốc](../Princess_Art_Studio_Claude_Brief.md) + các quyết định của phụ huynh (2026-12-05).

## 1. Mục tiêu
Studio sáng tạo nhỏ, an toàn, vui cho **bé gái 4 tuổi** trên Samsung Galaxy Tab A11 (8.7", 1340×800, Android 15). Offline hoàn toàn, không tài khoản, không quảng cáo. Vừa chơi vừa học từ vựng Việt + Anh, màu sắc, chữ cái, số, hình khối.

## 2. Quyết định đã chốt
| # | Quyết định |
|---|---|
| D1 | "Golden" = KPop Demon Hunters → chủ đề nguyên bản **Ngôi sao ca nhạc** (tóc tết dài tím, micro vàng, sân khấu). Không dùng nhân vật có bản quyền. |
| D2 | Được tải tài nguyên từ Internet nếu license rõ ràng; ghi nguồn từng file. |
| D3 | Giao diện VI + EN theo ngôn ngữ máy; nhãn học tập luôn song ngữ. |
| D4 | Làm trọn MVP theo milestone. |
| D5 | Nội dung phong phú: 15 chủ đề, ~150 tranh tô, ~200 sticker, 74 thẻ tập tô, 20 bài vẽ từng bước. |
| D6 | Landscape (`sensorLandscape`), một hồ sơ trẻ. |

## 3. Yêu cầu
### Must-have (MVP)
- Home 4 lối vào bằng hình (Vẽ, Tô màu, Thời trang, Bộ sưu tập) + lối vào Khu phụ huynh có cổng giữ 3 giây.
- **Vẽ tự do**: bút, bút cầu vồng, tẩy, 3 cỡ, bảng màu biết nói, undo/redo, xóa hết có xác nhận, nền giấy/cảnh, sticker theo chủ đề.
- **Tập tô chữ & số**: chữ Việt, ABC, số 0–10, hình khối; chấm sao theo độ phủ.
- **Học vẽ từng bước**.
- **Tô màu**: chủ đề → lưới tranh 3 cấp; chạm vùng để tô, không tràn màu; undo; xem tranh mẫu; fun fact; nhãn đối tượng trong tranh cảnh.
- **Thời trang**: 1 công chúa; tóc, màu tóc, váy, giày, phụ kiện, nền; đũa phép ngẫu nhiên; lưu và mở lại để thay tiếp.
- Nhãn song ngữ + TTS (`LearnLabel`) cho tranh, sticker, màu, món đồ.
- Tự lưu khi rời màn/đưa app xuống nền; dữ liệu còn sau khi đóng/mở app.
- Bộ sưu tập: mở lại để làm tiếp.
- Khu phụ huynh: âm thanh/giọng đọc, xóa tác phẩm, xuất ảnh (Sharesheet), dung lượng, giới thiệu/quyền riêng tư/credits.
- Không quyền Internet; không thu thập dữ liệu.

### Should-have
- Chế độ "Tô theo chấm màu"; màu lấp lánh/cầu vồng; hiệu ứng loang khi tô.
- Âm thanh nhẹ (tắt được), confetti khi hoàn thành.
- Phần thưởng: đếm ⭐, mở khóa gói sticker/nền.

### Could-have (sau MVP)
- Nhiều nhân vật thời trang, animation nhân vật phong phú hơn.
- Vẽ bút trên tranh tô màu; nhập ảnh đã lưu làm nền.
- Nhạc nền, đổi tên tác phẩm, nhiều hồ sơ trẻ.

### Không làm
3D, mạng xã hội, chat, tài khoản, AI online, quảng cáo, IAP, streak/đếm ngược, thông báo kéo quay lại.

## 4. Nguyên tắc UX cho bé 4 tuổi
- Không phụ thuộc chữ: icon + hình; chữ chỉ là nhãn học tập (có giọng đọc).
- Nút ≥64dp, khoảng cách rộng; nút nguy hiểm (xóa) cần xác nhận và không đặt cạnh nút chơi.
- Phản hồi ngay mỗi lần chạm (hình + rung nhẹ + âm thanh nếu bật).
- Không gesture khó (không vuốt bắt buộc, không pinch bắt buộc).
- Pastel hồng / lavender / kem; không nhấp nháy mạnh.

## 5. Điểm còn mở
- Mã model/RAM chính xác của Tab A11 (để ghi số đo).
- Phong cách nội dung đợt 1 cần phụ huynh duyệt trước khi sản xuất hàng loạt.
- Máy có sẵn giọng đọc tiếng Việt offline hay không.
