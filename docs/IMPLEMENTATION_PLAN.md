# Implementation Plan & Status

Trạng thái: ✅ xong (đã build + unit test) · 🟡 đang làm · ⬜ chưa làm · 📱 chờ thử trên máy thật

| # | Milestone | Nghiệm thu | Trạng thái |
|---|---|---|---|
| 0 | Khung trí nhớ & docs: git, CLAUDE.md, docs, ADR | Docs nhất quán | ✅ |
| 1 | App shell: Gradle, theme, font, Home, điều hướng, ArtworkStore, ParentGate, LearnLabel/TTS | `assembleDebug` ra APK, test ArtworkStore xanh | ✅ 📱 |
| 2 | Pipeline nội dung + đợt 1 (princess, magic, popstar, ocean, pets ~50 tranh + sticker) | Contact sheet; **phụ huynh duyệt phong cách** | ✅ (chờ phụ huynh duyệt contact sheet) |
| 3 | Tô màu: engine label map, lưới chủ đề, màn tô đầy đủ, lưu/mở lại | Tô không tràn trên bộ đợt 1; test xanh | ✅ 📱 |
| 4 | Vẽ: tự do + nền + sticker; tập tô 74 thẻ; học vẽ 20 bài; lưu/mở lại | Vẽ/lưu/mở lại; test history & độ phủ | ✅ 📱 |
| 5 | Thời trang: nhân vật + đồ SVG, layer/tint, đũa phép, lưu/mở lại | Layer đúng; test xanh | ✅ 📱 |
| 6 | Nội dung đợt 2–3: 9 chủ đề + Chữ & Số → ~150 tranh, 200 sticker, 12 nền | ContentLintTest xanh; CONTENT_CATALOG.md | ✅ (số liệu thực tế trong CONTENT_CATALOG.md) |
| 7 | Bộ sưu tập + Khu phụ huynh + Phần thưởng | Mở lại/xóa/xuất ảnh | ✅ 📱 (phần thưởng: đếm ⭐ trên Home; mở khóa gói chưa làm) |
| 8 | Polish: âm thanh, confetti, accessibility, hiệu năng, README, báo cáo | Checklist TESTING.md | 🟡 đã có âm thanh/confetti/README; hiệu năng & checklist chờ máy thật |

Mỗi milestone: build + `testDebugUnitTest` + cập nhật bảng này + commit git cục bộ.

## Nhật ký
- 2026-12-05: Lập kế hoạch, chốt quyết định D1–D6 (xem PRODUCT_SPECIFICATION).
- 2026-12-05: M0–M7 xong phần code: build + unit test xanh trên máy dev. **Chưa chạy trên Tab A11 / emulator** (📱).
  Thay đổi so với kế hoạch: âm thanh tự tổng hợp (WAV, `tools/content/sounds.py`) thay cho Kenney; phụ kiện thời trang chọn nhiều món;
  phần thưởng chỉ đếm sao (không khóa nội dung với bé 4 tuổi).
- 2026-12-06: Thử trên Tab A7 (3GB): Vẽ tự do & Học vẽ crash ngay khi mở. Nguyên nhân: `onDispose` của
  `DisposableEffect(surface)` đọc lại state `surface` (đã là surface mới) → recycle bitmap đang hiển thị.
  Sửa: chụp `val sf = surface` đầu effect (DrawScreen, LessonScreen). Đã build + unit test + **thử trên Tab A7 (SM-T500)**: vẽ, sticker, giấy nền,
  undo/redo, tẩy, lưu, Home→quay lại, học vẽ (Con mèo), mở lại từ Bộ sưu tập — không crash, native heap ~67 MB.
- 2026-12-06: Thời trang thêm đồ (`tools/content/fashion.py`): tóc 5→9, trang phục 8→18 (có quần, đồ nghề nghiệp),
  giày 5→9, phụ kiện 8→18, khung cảnh 6→10. Không đổi code app. Đã build + test + thử trên Tab A7.

## Việc tiếp theo
1. Cài lên Tab A11, chạy checklist [TESTING.md](TESTING.md) §3, ghi số đo §4.
2. Phụ huynh duyệt contact sheet `build/content/sheet_*.png`; loại/sửa tranh xấu trong `tools/content/labels.csv`.
3. Có thể thêm: mở khóa gói sticker theo số sao, thêm nhân vật thời trang, bút vẽ trên tranh tô màu.
