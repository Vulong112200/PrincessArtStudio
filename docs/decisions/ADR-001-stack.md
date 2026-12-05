# ADR-001: Kotlin + Jetpack Compose, tối thiểu dependency

**Trạng thái:** Chấp nhận (2026-12-05)

## Bối cảnh
Brief đề xuất Kotlin + Compose + Room + DataStore + Kotlin Serialization + Navigation; nêu Flutter/Unity làm phương án thay thế. App chỉ phát hành Android, 2D, offline, một người dùng.

## Quyết định
- Kotlin + Compose cho mọi UI, kể cả bề mặt vẽ (Compose `Canvas` + `ImageBitmap` backing). Không cần custom `View`: nét đang vẽ được vẽ trực tiếp mỗi frame, nét đã xong được nướng vào bitmap.
- Dependency app: `compose-bom`, `activity-compose`, `lifecycle-viewmodel-compose`. Không Room, DataStore, Serialization, Navigation, thư viện ảnh.
- Phiên bản: Kotlin 2.2.20, AGP 8.13.1, Gradle 8.14, Compose BOM 2025.10.01, compileSdk 36 — tương thích SDK/Gradle đã có trên máy dev.

## Lý do
- Flutter: không cần đa nền tảng; thêm runtime và lớp quản lý bitmap riêng.
- Unity: nặng hơn nhu cầu, build/bảo trì phức tạp.
- Mỗi dependency bỏ đi được thay bằng stdlib/Android SDK (xem ADR-002). Ít dependency → APK nhỏ, build nhanh, ít rủi ro.

## Hệ quả
Nếu cần nhiều màn hình hơn/deep link → cân nhắc navigation-compose. Nếu cần truy vấn phức tạp trên hàng nghìn tác phẩm → cân nhắc Room.
