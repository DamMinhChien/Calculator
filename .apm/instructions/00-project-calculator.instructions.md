---
description: Thông tin riêng dự án Calculator - stack, cấu trúc, CodeGraph, verify
---

# Dự án Calculator

- Ứng dụng Android máy tính khoa học. Package `com.damminhchien.calculator`. Module `core` (lõi tính toán Kotlin/JVM) và `androidApp` (giao diện).
- Quy ước chi tiết: `CLAUDE.md` ở gốc repo.
- CodeGraphContext: `repo_path` = `D:\Project\Calculator`.

## Verify
- Build: `./gradlew :androidApp:assembleDebug`
- Test: `./gradlew :core:test`
- Lint: `./gradlew detekt`
- Máy ảo chạy thử: AVD `Keyboard_Pixel` (tên cũ, dùng chung); `adb` ở `%LOCALAPPDATA%\Android\Sdk\platform-tools`.
