# Princess Art Studio 👑🎨

App Android offline cho bé gái 4 tuổi (tối ưu cho Samsung Galaxy Tab A11, màn ngang): **Vẽ tranh, Tô màu, Thời trang công chúa**, Bộ sưu tập và Khu phụ huynh. Mọi hình, sticker, màu và món đồ đều có nhãn song ngữ **Tiếng Việt · English** — chạm để nghe đọc.

- Không quyền Internet, không quảng cáo, không theo dõi, không mua hàng.
- Không nhân vật có bản quyền: chủ đề "Ngôi sao ca nhạc" là nhân vật nguyên bản.
- Nội dung xem [docs/CONTENT_CATALOG.md](docs/CONTENT_CATALOG.md); tài liệu dự án trong [docs/](docs/).

## Cài lên máy tính bảng
APK có sẵn sau khi build: `app\build\outputs\apk\debug\app-debug.apk`.

**Cách 1 — cáp USB**
1. Trên Tab A11: Cài đặt → Thông tin máy → Thông tin phần mềm → chạm **Số hiệu bản tạo** 7 lần.
2. Cài đặt → Tùy chọn nhà phát triển → bật **Gỡ lỗi USB**; cắm cáp, chấp nhận trên máy.
3. Trên máy tính: `adb install -r app\build\outputs\apk\debug\app-debug.apk`

**Cách 2 — không cần máy tính khi cài**: chép file APK sang máy tính bảng, mở bằng **My Files**, cho phép "Cài ứng dụng không rõ nguồn" cho My Files.

**Giọng đọc**: app dùng giọng đọc offline có sẵn của máy. Nếu không nghe tiếng Việt, vào Cài đặt → Quản lý chung → Chuyển văn bản thành giọng nói, cài gói giọng Tiếng Việt (Samsung hoặc Google).

**Khu phụ huynh**: giữ ổ khóa góc trên bên phải 3 giây → bật/tắt âm thanh, giọng đọc, xóa và chia sẻ tác phẩm, xem ghi công.

## Build từ mã nguồn (Windows)
Cần JDK 17 và Android SDK (platform 36).
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

### Sinh lại nội dung (tùy chọn, cần Internet lần đầu để tải Noto Emoji)
```powershell
py -m venv tools\.venv
tools\.venv\Scripts\pip install pillow numpy scipy fonttools resvg-py
tools\.venv\Scripts\python tools\content\build_all.py      # tranh tô màu, sticker, icon
tools\.venv\Scripts\python tools\content\build_extras.py   # nền vẽ, thẻ tập tô, bài học vẽ
tools\.venv\Scripts\python tools\content\fashion.py        # đồ thời trang (SVG)
tools\.venv\Scripts\python tools\content\sounds.py         # âm thanh
tools\.venv\Scripts\python tools\content\catalog.py        # docs/CONTENT_CATALOG.md
```
Contact sheet để duyệt bằng mắt: `build/content/sheet_<chủ đề>.png`, `build/content/fashion.png`.

## Giấy phép nội dung
Hình emoji: Google Noto Emoji (Apache 2.0). Font: Baloo 2 (SIL OFL 1.1). Tranh/đồ thời trang/bài vẽ/âm thanh còn lại do dự án tự tạo. Chi tiết từng file: [third_party/SOURCES.csv](third_party/SOURCES.csv), hiển thị trong app tại Khu phụ huynh → Ghi công.
