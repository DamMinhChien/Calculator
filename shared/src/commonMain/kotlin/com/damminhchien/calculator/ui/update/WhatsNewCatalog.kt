package com.damminhchien.calculator.ui.update

internal enum class ChangeKind(val label: String) {
    NEW("Mới"),
    TWEAK("Chỉnh"),
    FIX("Sửa"),
}

internal data class Change(val kind: ChangeKind, val text: String)

/**
 * Ghi chú thay đổi theo từng phiên bản (khóa là `versionName`). Phát hành bản mới thì thêm một mục ở đây.
 * Bản không có mục thì không hiện bảng "Có gì mới".
 */
private val changesByVersion: Map<String, List<Change>> = mapOf(
    "1.0.1" to listOf(
        Change(ChangeKind.NEW, "Logo mới."),
        Change(ChangeKind.NEW, "Kiểm tra cập nhật ngay trong app, ở đầu màn Cài đặt."),
        Change(ChangeKind.NEW, "Thông báo khi có bản mới (bật trong Cài đặt)."),
    ),
)

internal fun whatsNewFor(version: String): List<Change>? = changesByVersion[version]
