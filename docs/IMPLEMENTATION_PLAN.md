# Implementation Plan & Status

Trạng thái: ✅ xong (đã build + unit test) · 🟡 đang làm · ⬜ chưa làm · 📱 chờ thử trên máy thật

| # | Milestone | Nghiệm thu | Trạng thái |
|---|---|---|---|
| 0 | Khung trí nhớ & docs: git, CLAUDE.md, docs, ADR | Docs nhất quán | 🟡 |
| 1 | App shell: Gradle, theme, font, Home, điều hướng, ArtworkStore, ParentGate, LearnLabel/TTS | `assembleDebug` ra APK, test ArtworkStore xanh | ⬜ |
| 2 | Pipeline nội dung + đợt 1 (princess, magic, popstar, ocean, pets ~50 tranh + sticker) | Contact sheet; **phụ huynh duyệt phong cách** | ⬜ |
| 3 | Tô màu: engine label map, lưới chủ đề, màn tô đầy đủ, lưu/mở lại | Tô không tràn trên bộ đợt 1; test xanh | ⬜ |
| 4 | Vẽ: tự do + nền + sticker; tập tô 74 thẻ; học vẽ 20 bài; lưu/mở lại | Vẽ/lưu/mở lại; test history & độ phủ | ⬜ |
| 5 | Thời trang: nhân vật + đồ SVG, layer/tint, đũa phép, lưu/mở lại | Layer đúng; test xanh | ⬜ |
| 6 | Nội dung đợt 2–3: 9 chủ đề + Chữ & Số → ~150 tranh, 200 sticker, 12 nền | ContentLintTest xanh; CONTENT_CATALOG.md | ⬜ |
| 7 | Bộ sưu tập + Khu phụ huynh + Phần thưởng | Mở lại/xóa/xuất ảnh | ⬜ |
| 8 | Polish: âm thanh, confetti, accessibility, hiệu năng, README, báo cáo | Checklist TESTING.md | ⬜ |

Mỗi milestone: build + `testDebugUnitTest` + cập nhật bảng này + commit git cục bộ.

## Nhật ký
- 2026-12-05: Lập kế hoạch, chốt quyết định D1–D6 (xem PRODUCT_SPECIFICATION).
