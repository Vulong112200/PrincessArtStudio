# ADR-003: Tô màu bằng bản đồ nhãn vùng tính sẵn, không flood fill lúc chạy

**Trạng thái:** Chấp nhận (2026-12-05)

## Bối cảnh
Brief cảnh báo flood fill trên line-art dễ tràn màu, cần tolerance anti-aliasing, chạy nền, hủy khi chạm liên tục. Cần ~150 tranh từ nhiều nguồn (emoji SVG, line-art CC0, tranh Claude vẽ).

## Quyết định
Pipeline offline (`tools/content/make_coloring.py`) tạo cho mỗi tranh: `line.webp` (nét), `labels.png` (mỗi pixel = id vùng), `page.properties` (màu gợi ý, nhãn đối tượng). Pipeline đóng khe hở nét, gộp vùng quá nhỏ cho ngón tay bé, và được duyệt bằng contact sheet.
Trên máy: chạm → đọc nhãn → tô các pixel cùng nhãn trong bbox vùng vào lớp màu `IntArray` → vẽ nét đè lên.

## Lý do
- Không bao giờ tràn màu (vùng đã xác định và duyệt trước).
- Chi phí mỗi lần tô = số pixel trong bbox, không có hàng đợi/BFS; không cần tolerance lúc chạy.
- Một engine cho mọi nguồn tranh.
- Biết vùng thuộc đối tượng nào → đọc tên "Con bạch tuộc · Octopus" trong tranh cảnh; có màu gợi ý → tranh mẫu, tô theo chấm màu.

## Hệ quả
Mỗi tranh tốn thêm `labels.png` (~10–40 KB). Không tô được ảnh do người dùng tự nhập (ngoài phạm vi MVP). Tối đa 255 vùng/tranh.
