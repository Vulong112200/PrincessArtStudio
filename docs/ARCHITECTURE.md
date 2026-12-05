# Architecture — Princess Art Studio

## 1. Stack
| Thành phần | Chọn | Phiên bản |
|---|---|---|
| Ngôn ngữ | Kotlin | 2.2.20 |
| UI | Jetpack Compose (BOM) + Material3 | BOM 2025.10.01 |
| Build | Gradle Kotlin DSL + version catalog | Gradle 8.14, AGP 8.13.1 |
| SDK | minSdk 26, compile/target 36 | |
| Lưu trữ | File trong `filesDir` + `java.util.Properties`; SharedPreferences | stdlib |
| Test | JUnit4 (JVM) | |

Chọn phiên bản tương thích với SDK 36 và Gradle đã có trên máy dev (các bản 2026 mới hơn đòi compileSdk/AGP mới hơn). Dependency app: chỉ `compose-bom`, `activity-compose`, `lifecycle-viewmodel-compose`. Xem [ADR-001](decisions/ADR-001-stack.md).

## 2. Sơ đồ module (một Gradle module `app`, chia theo package)
```
MainActivity ── Screen (sealed) ──┬── home/       Home
                                  ├── drawing/    Vẽ tự do        ─┐
                                  ├── tracing/    Tập tô chữ & số  ├─ dùng drawing/DrawEngine
                                  ├── lessons/    Học vẽ từng bước ─┘
                                  ├── coloring/   Tô màu (label map engine)
                                  ├── fashion/    Thời trang (svg/SvgScene)
                                  ├── gallery/    Bộ sưu tập
                                  └── parent/     Khu phụ huynh
dùng chung:  ui/ (Theme, KidButton, Palette, LearnLabel+Speaker, Celebration, ParentGate)
             content/ (Catalog: chủ đề, tranh, sticker, nhãn — đọc từ assets)
             storage/ (ArtworkStore)   svg/ (SvgScene)
```
Không tách domain/use-case/repository riêng: mỗi tính năng có `XxxScreen.kt` (Compose, chỉ UI) + `XxxState`/ViewModel (logic thuần, test được). Engine (DrawHistory, ColoringEngine, layer sorting) là Kotlin thuần không phụ thuộc Compose khi có thể.

## 3. Luồng dữ liệu
```
assets/ (chỉ đọc) ──Catalog──► Screen state ──► Compose Canvas
                                   │  ▲
                     thao tác bé ──┘  │ mở lại
                                   ▼  │
                       ArtworkStore (filesDir/artworks/<id>/)
```
- Asset load lười theo màn hình, bitmap trang tô/nền được nhả khi rời màn.
- Việc nặng (decode ảnh, tô vùng lớn, lưu PNG) chạy trên `Dispatchers.Default/IO`.

## 4. Lưu trữ
`filesDir/artworks/<id>/`
| File | Nội dung |
|---|---|
| `meta.properties` | `type` (drawing / coloring / fashion), `title`, `createdAt`, `updatedAt`, dữ liệu chỉnh sửa (vd `page=`, `fill.<label>=#RRGGBB`, `slot.hair=`, `color.hair=`) |
| `preview.png` | ảnh hoàn chỉnh (thumbnail = decode với `inSampleSize`) |
| `layer.png` | lớp mực của bản vẽ (drawing/tracing/lesson) để vẽ/tẩy tiếp |

Ghi an toàn: ghi file `*.tmp` → `renameTo`; `meta.properties` ghi **cuối cùng** — thư mục thiếu meta coi như chưa hoàn tất và bị bỏ qua (dọn trong Khu phụ huynh). Không có DB → không thể "DB trỏ file đã xóa". Xem [ADR-002](decisions/ADR-002-storage.md).

SharedPreferences `settings`: `sound`, `voice`, `stars`.

## 5. Engine
- **Vẽ** ([ADR-004](decisions/ADR-004-drawing.md)): canvas logic 1600×1000; bitmap nền (`base`) + danh sách thao tác (`Stroke`/`Stamp`) ≤50; vượt quá → nướng thao tác cũ nhất vào `base`. Undo = vẽ lại `base` + thao tác còn lại vào bitmap hiển thị. Nét đang vẽ vẽ trực tiếp trên Canvas mỗi frame. Tẩy = `BlendMode.Clear` trên lớp mực trong suốt, giấy/nền vẽ bên dưới.
- **Tô màu** ([ADR-003](decisions/ADR-003-coloring-label-map.md)): `labels` (ByteArray, 1 byte/pixel) + bbox mỗi vùng tính lúc load. Chạm → nhãn tại pixel → ghi màu vào `IntArray` lớp màu trong bbox → `setPixels`. Nét viền (`line.webp`) vẽ đè lên. Undo = stack (nhãn, màu cũ).
- **Thời trang** ([ADR-005](decisions/ADR-005-fashion-svg-layers.md)): gom path của body + món đã chọn, sắp theo `data-layer`, vẽ bằng Compose `PathParser`; path `class="tint"` lấy màu người dùng chọn.

## 6. Điều hướng & vòng đời
`Screen` sealed class trong `MainActivity`, `BackHandler` về màn trước. Orientation khóa `sensorLandscape`. Tự lưu ở `ON_STOP` và khi rời màn.

## 7. Quyền & bảo mật
Manifest **không có quyền nào**. Xuất ảnh dùng `FileProvider` (androidx.core, có sẵn qua activity) + `ACTION_SEND` chỉ từ Khu phụ huynh. `allowBackup=false` để tranh không bị đồng bộ lên cloud ngoài ý muốn.
