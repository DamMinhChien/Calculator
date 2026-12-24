---
name: phat-hanh-calculator
description: Dùng khi Chiến nói "đánh tag", "phát hành", "release", "ra bản mới" cho app máy tính. Chạy scripts/release.sh.
---

# Phát hành Calculator

1. Đang ở `dev`, mọi thay đổi đã commit, build và test xanh.
2. Có secret ký APK chưa (`gh secret list`). Chưa có: nhờ Chiến tự chạy `scripts/tao-khoa-ky.ps1` (Claude không tạo khóa hay gõ mật khẩu).
3. Hỏi Chiến số phiên bản và xác nhận phát hành, rồi `bash scripts/release.sh X.Y.Z --dry-run`, sau đó bỏ `--dry-run`.
4. Theo dõi `gh run watch`, kiểm Release có APK và `.sha256`.
