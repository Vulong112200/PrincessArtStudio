# Asset Guidelines

## 1. License & nguồn gốc
| Nguồn | License | Ghi chú |
|---|---|---|
| Google Noto Emoji (`googlefonts/noto-emoji`, `svg/`) | Apache 2.0 | Nguồn chính cho tranh tô, sticker, icon |
| Kenney.nl | CC0 | Âm thanh, nền, thêm động vật/xe |
| Openclipart / Wikimedia Commons | CC0 / Public Domain | **Kiểm từng file**; file nào không ghi rõ thì bỏ |
| Google Fonts (Baloo 2 / Nunito) | OFL 1.1 | Font chữ + hình chữ cái cho tập tô |
| Claude tự vẽ (SVG) | của dự án | Ngôi sao ca nhạc, áo dài, bánh chưng, thời trang, bài vẽ từng bước |

Cấm: Google Images, Pinterest, Freepik/Vecteezy (license hạn chế), nhân vật phim/game, logo.

Mọi file tải về nằm trong `third_party/` và có một dòng trong `third_party/SOURCES.csv` (`file,url,author,license`). Pipeline sinh `app/src/main/assets/LICENSES.md` từ CSV; Khu phụ huynh hiển thị file này.

## 2. Chủ đề
`id` chủ đề dùng làm tên thư mục: `princess, magic, popstar, ocean, pets, farm, jungle, garden, sweets, fruits, space, vehicles, vietnam, happydays, letters`. Nhãn chủ đề nằm trong `tools/content/themes.csv`.

## 3. Tranh tô màu
Thư mục `assets/coloring/<theme>/<id>/`:
| File | Quy cách |
|---|---|
| `line.webp` | Nét viền màu `#4A3B5C`, nền trong suốt, WebP lossless, cạnh dài ≤1400 px |
| `labels.png` | PNG 8-bit grayscale cùng kích thước; 0 = nét/nền ngoài, 1..255 = vùng tô |
| `thumb.webp` | Bản tô màu mẫu, cạnh dài 320 px |
| `page.properties` | UTF-8: `vi, en, theme, level, fact.vi, fact.en, region.<n>.hint=#RRGGBB, region.<n>.obj=<k>, obj.<k>.vi, obj.<k>.en` |

Quy tắc chất lượng (lint trong unit test + pipeline):
- Vùng nhỏ hơn ngưỡng diện tích (mặc định 0.15% ảnh) bị gộp vào nét → ngón tay bé chạm được.
- ⭐ ≤8 vùng, ⭐⭐ 9–20, ⭐⭐⭐ >20.
- Mỗi tranh phải có `vi`, `en`, `level`; mỗi chủ đề ≥8 tranh, có ≥1 tranh cảnh.
- Duyệt bằng contact sheet trước khi commit.

## 4. Sticker & nền
- `assets/stickers/<theme>/<id>.webp`: 256×256, trong suốt; nhãn trong `assets/stickers/stickers.properties` (`<theme>/<id>.vi`, `.en`).
- `assets/backgrounds/<id>.webp`: 1600×1000, WebP lossy q80; nhãn trong `backgrounds.properties`.

## 5. Tập tô (tracing)
Sinh từ font OFL: `assets/tracing/<set>/<id>.png` (mask chữ, 8-bit) + `tracing.properties` (`glyph`, `word.vi`, `word.en`, `picture` = id sticker). Bộ: `vi` (29 chữ), `en` (26), `num` (0–10), `shape` (8).

## 6. SVG tập con (thời trang, bài vẽ từng bước, tranh Claude vẽ)
- Chỉ `<svg viewBox>` + `<path>` (+ `circle/ellipse/rect`); thuộc tính: `d`, `fill`, `stroke`, `stroke-width`, `class`, `data-*`. Không `transform`, không `<g>` lồng, không gradient. Màu `#RGB`, `#RRGGBB` hoặc `#RRGGBBAA` (có độ trong).
- Tọa độ tuyệt đối trong viewBox.
- Thời trang `assets/fashion/<slot>/<id>.svg`: slot ∈ `body, hair, dress, shoes, accessory, background`; mỗi path có `data-layer` (hoặc root có `data-layer` mặc định); `class="tint"` = đổi màu theo lựa chọn, `class="tint-shade"` = màu đó đậm hơn 20%. Root: `data-vi`, `data-en`, `data-color` (màu mặc định của món đổi màu được). Danh sách và thứ tự món: `fashion/index.properties`. Phụ kiện chọn được nhiều món cùng lúc. Nguồn: `tools/content/fashion.py` (sinh SVG + `build/content/fashion.png` để duyệt). Toàn bộ dùng viewBox `0 0 600 1000` của nhân vật.
- Thứ tự layer chuẩn: 0 nền, 10 tóc sau, 20 cánh/áo choàng sau, 30 thân, 40 giày, 49 quần (áo dài), 50 váy, 55 tay, 58 tay áo, 60 phụ kiện cầm tay/bím tóc vắt vai, 65 vòng cổ, 70 tóc trước, 75 kính, 80 vương miện/nơ, 90 hiệu ứng.
- Bài vẽ `assets/lessons/<id>.svg`: path có `data-step="1..n"`; root `data-vi`, `data-en`.

## 7. Âm thanh
`assets/sounds/*.wav`, mono 22 kHz 16-bit, ≤1 giây, ≤32 KB mỗi file. Do dự án tự tổng hợp bằng `tools/content/sounds.py` (không dùng âm thanh bên thứ ba). WAV để nguyên không nén trong APK nên SoundPool đọc trực tiếp.

## 8. Thêm nội dung mới
1. Thêm nguồn vào `tools/content/sources.csv` hoặc vẽ SVG vào `tools/content/art/`.
2. Thêm dòng nhãn vào `tools/content/labels.csv`.
3. Chạy `tools\.venv\Scripts\python tools\content\build_all.py` → xem contact sheet trong `build/content/`.
4. `gradlew testDebugUnitTest` (lint nội dung) rồi commit.
