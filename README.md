<div align="center">

**Tiếng Việt** | [English](README.en.md)

# Máy tính khoa học

**Máy tính khoa học cho Android & iOS dành cho học sinh cấp 3 và sinh viên: chạy ngoại tuyến, không quảng cáo.**

[![Tải APK](https://img.shields.io/badge/%E2%AC%87%20T%E1%BA%A2I%20APK-28a745?style=for-the-badge&logo=android&logoColor=white)](https://github.com/DamMinhChien/Calculator/releases/latest)
[![Tải IPA](https://img.shields.io/badge/T%E1%BA%A2I%20IPA%20(iOS)-000000?style=for-the-badge&logo=apple&logoColor=white)](https://github.com/DamMinhChien/Calculator/actions/workflows/ios-ci.yml)

[![CI](https://github.com/DamMinhChien/Calculator/actions/workflows/ci.yml/badge.svg)](https://github.com/DamMinhChien/Calculator/actions/workflows/ci.yml)
[![Bản phát hành](https://img.shields.io/github/v/release/DamMinhChien/Calculator?sort=semver&color=28a745)](https://github.com/DamMinhChien/Calculator/releases/latest)
[![Giấy phép: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)
![iOS 16+](https://img.shields.io/badge/iOS-16%2B-000000?logo=apple&logoColor=white)

[Trang web](https://calculator.devtoools.tech/) · [Tính năng](#tính-năng) · [Cài đặt](#cài-đặt) · [Tự build](#tự-build-từ-mã-nguồn) · [Đóng góp](CONTRIBUTING.md)

<img src="site/img/main.jpg" width="240" alt="Màn hình máy tính"> <img src="site/img/graph.jpg" width="240" alt="Đồ thị"> <img src="site/img/equation.jpg" width="240" alt="Giải phương trình">

</div>

## Tính năng

- **Máy tính:** bàn phím kiểu khoa học có SHIFT/ALPHA, phân số, lượng giác, log, căn, tổ hợp, biến nhớ, lịch sử, CALC, SOLVE, tích phân, đạo hàm, Σ, Π.
- **Phương trình:** bậc 2, 3, 4; hệ 2–4 ẩn; bất phương trình bậc 2, 3.
- **Ma trận** đến 4×4, **thống kê** một biến, hồi quy và phân phối, **bảng giá trị**, **đổi đơn vị**, **đồ thị** hàm số.
- Kiểm tra cập nhật ngay trong ứng dụng (xem [Cập nhật](#cập-nhật)).

Chưa có: số phức, vector, hệ cơ số, tính đại số có biến (CAS).

## Cài đặt

Tải `calculator-<phiên bản>.apk` ở [Releases](https://github.com/DamMinhChien/Calculator/releases/latest), mở tệp và cho phép cài từ nguồn này. Cần Android 9 trở lên.
Kiểm tra tệp: so `Get-FileHash <tệp>.apk -Algorithm SHA256` với tệp `.sha256` đi kèm.

### Cập nhật

Ứng dụng Android tự hỏi GitHub Releases xem có bản mới không khi bạn mở app, hoặc bấm **Cài đặt, Cập nhật, Kiểm tra cập nhật**. Có bản mới thì hộp thoại hiện ghi chú và nút **Tải về**.
Tắt kiểm tra tự động ở cùng mục. Bật thêm **Thông báo khi có bản mới** (mặc định tắt) thì ứng dụng còn kiểm tra ngầm khoảng 12 giờ một lần và báo bằng thông báo. Ứng dụng chỉ gọi `api.github.com`, không gửi dữ liệu cá nhân.

### iOS

Tải `Calculator.ipa` ở mục **Artifacts** (`calculator-ios-ipa`) của [lượt build iOS CI mới nhất](https://github.com/DamMinhChien/Calculator/actions/workflows/ios-ci.yml), rồi sideload bằng AltStore, SideStore hoặc Sideloadly. Cần iOS 16 trở lên. Bản iOS chưa được thử trên iPhone thật.

## Quyền riêng tư

App không thu thập dữ liệu; tính toán chạy ngoại tuyến. Trên Android, quyền mạng chỉ dùng để kiểm tra bản phát hành mới (xem [Cập nhật](#cập-nhật)), quyền thông báo chỉ dùng để báo có bản mới và chỉ khi bạn bật. Ngoài ra app xin quyền rung. [Chính sách đầy đủ](https://calculator.devtoools.tech/privacy.html).

## Tự build từ mã nguồn

Cần JDK 21 và Android SDK.

| Việc | Lệnh |
|---|---|
| Build debug | `./gradlew :androidApp:assembleDebug` |
| Unit test | `./gradlew :core:test :shared:test` |
| iOS (cần macOS) | `cd iosApp && xcodegen`, mở `Calculator.xcodeproj` |
| Phân tích tĩnh | `./gradlew detekt` |
| Build bản ký | `./gradlew :androidApp:assembleRelease` (cần `.env`, xem `.env.example`) |

## Phát hành

Làm trên `dev`; `main` chỉ nhận merge từ `dev`; tag `vX.Y.Z` chỉ đánh từ `main`. Lần đầu chạy `scripts/tao-khoa-ky.ps1` để tạo khóa ký, sau đó `bash scripts/release.sh X.Y.Z`. Workflow `release.yml` test, ký và đăng APK.

## Giấy phép

[MIT](LICENSE), bản quyền 2026 Đàm Minh Chiến.
