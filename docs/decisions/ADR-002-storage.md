# ADR-002: Lưu tác phẩm bằng thư mục file + Properties, không Room

**Trạng thái:** Chấp nhận (2026-12-05)

## Bối cảnh
Brief đề xuất Room cho metadata + file cho ảnh, và lo ngại "database trỏ đến file đã bị xóa".

## Quyết định
Mỗi tác phẩm là một thư mục `filesDir/artworks/<id>/` chứa `meta.properties` (UTF-8), `preview.png`, và `layer.png` nếu là bản vẽ. Ghi `*.tmp` rồi `renameTo`; `meta.properties` ghi cuối. Thư mục thiếu meta bị bỏ qua. Cài đặt nhỏ dùng SharedPreferences.

## Lý do
- Một nguồn sự thật duy nhất (thư mục) → không thể lệch giữa DB và file.
- Dữ liệu phẳng (loại, tiêu đề, thời gian, fill theo nhãn, lựa chọn thời trang) vừa với key=value.
- Liệt kê vài trăm thư mục là tức thời; không cần KSP/annotation processing.
- `java.util.Properties` có trên JVM → test bằng JUnit thuần.

## Hệ quả
Không có truy vấn/sắp xếp phức tạp; sắp xếp theo `updatedAt` trong bộ nhớ. Lưu bản vẽ dạng PNG (không lưu stroke vector): mở lại vẽ/tẩy tiếp được nhưng không undo được các nét của phiên trước.
