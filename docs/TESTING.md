# Testing

## 1. Tự động (chạy trên máy dev)
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```
| Test | Kiểm tra |
|---|---|
| `ArtworkStoreTest` | ghi/đọc, ghi atomic, bỏ qua thư mục thiếu `meta.properties`, xóa |
| `DrawHistoryTest` | giới hạn 50, undo/redo, nướng thao tác cũ |
| `ColoringEngineTest` | tô theo nhãn, undo, lưu/khôi phục fill |
| `TracingTest` | tính độ phủ, số sao |
| `FashionLayersTest` | mọi SVG thời trang parse được + có nhãn/layer, sắp layer ổn định, tint, lưu/mở outfit |
| `ContentLintTest` | mọi tranh có nhãn VI/EN + level, `labels.png` khớp kích thước, sticker có nhãn, SVG parse được |

Pipeline nội dung: mỗi lần build sinh contact sheet `build/content/sheet_<theme>.png` để duyệt bằng mắt.

## 2. Cài lên Galaxy Tab A11
1. Cài đặt → Thông tin máy → Thông tin phần mềm → chạm **Số hiệu bản tạo** 7 lần.
2. Cài đặt → Tùy chọn nhà phát triển → bật **Gỡ lỗi USB**.
3. Cắm cáp USB, chấp nhận "Cho phép gỡ lỗi USB".
4. `adb devices` (thấy máy) → `adb install -r app\build\outputs\apk\debug\app-debug.apk`.
Không có máy tính: copy file APK vào máy tính bảng, mở bằng My Files, cho phép "Cài ứng dụng không rõ nguồn" cho My Files.

## 3. Checklist trên máy thật
**Chung**: mở app < 2 giây · không nút nào bị cắt/chồng · bật chế độ máy bay vẫn chơi được · chạm nhãn nghe được VI và EN.
**Vẽ**: nét theo đúng ngón tay · đổi màu/cỡ/tẩy · undo/redo 10 lần · dán sticker · đổi nền · vẽ liên tục 3 phút không giật · thoát ra vào lại còn tranh.
**Tập tô**: tô chữ được sao · chuyển thẻ · nghe từ.
**Học vẽ**: đi hết các bước của 3 bài.
**Tô màu**: tô vùng nhỏ / lớn / sát viền không tràn · tô 30 vùng liên tiếp nhanh không treo · undo · xem mẫu · thoát/mở lại đúng màu.
**Thời trang**: đổi tóc/màu/váy/giày/phụ kiện · đũa phép 20 lần · layer đúng (tóc trước trên váy, vương miện trên tóc) · lưu/mở lại.
**Bộ sưu tập**: đủ 3 loại · mở để làm tiếp · xóa trong Khu phụ huynh có xác nhận.
**Phiên dài**: chơi 20 phút chuyển module liên tục; đưa app xuống nền rồi quay lại; không crash/ANR.

## 4. Đo hiệu năng (ghi kết quả vào bảng dưới, chỉ số đã đo thật)
```powershell
adb shell dumpsys gfxinfo com.kidart.princess        # frame time / janky frames
adb shell dumpsys meminfo com.kidart.princess        # RAM
adb shell am start -W com.kidart.princess/.MainActivity   # thời gian khởi động
```
| Ngày | Model | Khởi động | Janky frames | RAM (PSS) | APK | Ghi chú |
|---|---|---|---|---|---|---|
| – | – | chưa đo | chưa đo | chưa đo | – | |
