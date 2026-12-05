# CLAUDE.md — Princess Art Studio

App Android 2D offline cho bé gái 4 tuổi (Galaxy Tab A11): **Vẽ, Tô màu, Thời trang công chúa**, Bộ sưu tập, Khu phụ huynh. Vừa chơi vừa học: mọi hình/sticker/màu/món đồ có nhãn song ngữ VI · EN, chạm để nghe (TTS).

Người dùng (phụ huynh) viết tiếng Việt → trả lời tiếng Việt. Code, tên biến, comment: tiếng Anh.

## Đọc trước khi làm
| Cần biết | File |
|---|---|
| Phạm vi, Must/Should/Could, quyết định đã chốt | [docs/PRODUCT_SPECIFICATION.md](docs/PRODUCT_SPECIFICATION.md) |
| Kiến trúc, luồng dữ liệu, lưu trữ | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| Quy cách asset, pipeline nội dung, license | [docs/ASSET_GUIDELINES.md](docs/ASSET_GUIDELINES.md) |
| Danh sách tranh/sticker theo chủ đề | [docs/CONTENT_CATALOG.md](docs/CONTENT_CATALOG.md) (sinh tự động) |
| Kiểm thử & checklist trên máy thật | [docs/TESTING.md](docs/TESTING.md) |
| Milestone & **trạng thái hiện tại** | [docs/IMPLEMENTATION_PLAN.md](docs/IMPLEMENTATION_PLAN.md) |
| Lý do các quyết định kiến trúc | [docs/decisions/](docs/decisions/) |
| Brief gốc (không sửa) | [Princess_Art_Studio_Claude_Brief.md](Princess_Art_Studio_Claude_Brief.md) |

Sau mỗi milestone: cập nhật trạng thái trong `IMPLEMENTATION_PLAN.md`; quyết định kiến trúc mới → thêm ADR.

## Quy tắc cứng
- **Không quyền INTERNET**, không analytics, không quảng cáo, không mua hàng, không link ngoài trong khu vực chơi.
- **Không nhân vật/hình có bản quyền** (phim, game). Chủ đề "Ngôi sao ca nhạc" là nhân vật nguyên bản.
- Asset tải về: chỉ license rõ (Noto Emoji Apache-2.0, Kenney CC0, CC0/PD đã kiểm từng file, font OFL); ghi mọi file vào `third_party/SOURCES.csv`.
- Xuất/chia sẻ ảnh chỉ trong Khu phụ huynh.
- Không chạy lệnh admin, không đổi cấu hình hệ thống.
- Báo cáo trung thực: phân biệt "đã build/test" và "chưa thử trên máy thật".

## Lệnh
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug     # build + unit test
adb install -r app\build\outputs\apk\debug\app-debug.apk
tools\.venv\Scripts\python tools\content\build_all.py   # sinh lại nội dung (cần Internet lần đầu)
```

## Bản đồ code
`app/src/main/java/com/kidart/princess/` — `MainActivity` (điều hướng bằng sealed `Screen`), `ui/` (theme, component dùng chung, LearnLabel+TTS), `storage/` (ArtworkStore), `content/` (catalog asset), `svg/` (parser SVG tập con), và mỗi tính năng một thư mục: `home drawing tracing lessons coloring fashion gallery parent`.
