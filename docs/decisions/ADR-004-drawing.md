# ADR-004: Bề mặt vẽ = bitmap nền + lịch sử thao tác có giới hạn

**Trạng thái:** Chấp nhận (2026-12-05)

## Quyết định
- Canvas logic 1600×1000 (tỷ lệ 16:10, gần màn 1340×800), hiển thị fit + letterbox; touch được đổi sang tọa độ logic → không lệch khi đổi kích thước.
- Lớp mực trong suốt `ink` (ARGB 1600×1000 ≈ 6.4 MB) vẽ trên giấy/nền cảnh. Tẩy = `BlendMode.Clear` trên `ink`.
- Lịch sử: `base` bitmap + tối đa 50 thao tác (`Stroke` gồm điểm/màu/cỡ/kiểu bút, `Stamp` sticker). Quá 50 → nướng thao tác cũ nhất vào `base`. Undo/redo = dựng lại `ink` từ `base` + thao tác.
- Nét đang vẽ: Path quadratic-bezier qua trung điểm, dùng cả điểm historical của sự kiện chạm.
- Lưu: `layer.png` = `ink`; `preview.png` = giấy + ink. Mở lại: `layer.png` thành `base`.

## Lý do
Không sao chép bitmap mỗi lần chạm (yêu cầu brief); undo chính xác; bộ nhớ có trần (2 bitmap + ≤50 thao tác).
Tập tô và Học vẽ từng bước dùng chung engine này với một lớp hướng dẫn bên dưới.
