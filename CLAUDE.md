# Calculator

Ứng dụng Android máy tính khoa học (dùng cá nhân, cho học sinh cấp 3 và sinh viên). Kotlin + Jetpack Compose, Gradle Kotlin DSL. Package `com.damminhchien.calculator`.

- `core/`: lõi tính toán thuần Kotlin Multiplatform. `shared/`: giao diện Compose dùng chung. `androidApp/`, `iosApp/`: vỏ từng nền tảng.
- Yêu cầu giao diện: ảnh tham khảo trong `docs/` (chỉ ở máy, không commit). Không chép tên, icon, quảng cáo của app trong ảnh.
- Phiên bản thư viện khai ở `gradle/libs.versions.toml`.
- Không commit secret, keystore, `local.properties`.
- Làm việc trên `dev`; `main` chỉ nhận merge từ `dev`.
- Commit tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook ở `.githooks`.
- Build: `./gradlew :androidApp:assembleDebug`. Test: `./gradlew :core:test :shared:test`. Lint: `./gradlew detekt`.
- `.apm/` là nguồn của rule/skill/agent; `.claude/`, `.agents/`, `.codex/` là bản sinh.
- Phát hành: skill `phat-hanh-calculator` (`scripts/release.sh`); khóa ký do chủ repo tạo bằng `scripts/tao-khoa-ky.ps1`.
