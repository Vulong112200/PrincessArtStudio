# ADR-005: Thời trang dùng SVG vector với layer theo từng path

**Trạng thái:** Chấp nhận (2026-12-05)

## Quyết định
Mọi bộ phận/món đồ là SVG tập con (xem ASSET_GUIDELINES §6) trong cùng viewBox `0 0 600 1000`. Mỗi path có `data-layer`; một món có thể trải nhiều layer (tóc sau 10 + tóc trước 70). Path `class="tint"` nhận màu người dùng chọn. Render: gom path của body + các món đã chọn → sắp theo layer → vẽ.
Lưu: `slot.<slot>=<id>`, `color.<slot>=#RRGGBB` trong `meta.properties` + `preview.png`.

## Lý do
- Cùng hệ tọa độ → không có lỗi lệch anchor/pivot.
- Đổi màu tóc/váy không cần thêm asset.
- APK nhỏ; dễ thêm món mới; họa sĩ chỉnh được bằng Inkscape.
- Layer per-path giải quyết "tóc bị che bởi vương miện", "váy trước/sau thân" mà không hard-code thứ tự theo slot.

## Hệ quả
Phong cách phẳng (không gradient). Món đồ dạng ảnh raster sẽ cần mở rộng renderer nếu sau này có họa sĩ vẽ bitmap.
