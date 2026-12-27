package com.damminhchien.calculator.update

/** Bản phát hành mới nhất trên GitHub Releases. */
data class ReleaseInfo(
    val tag: String,
    val pageUrl: String,
    /** Liên kết tải APK, null nếu bản phát hành không đính kèm APK. */
    val apkUrl: String?,
    val notes: String,
)

/** Kết quả một lần kiểm tra cập nhật. */
sealed interface UpdateResult {
    data class Available(val release: ReleaseInfo) : UpdateResult
    data object UpToDate : UpdateResult
    data object Failed : UpdateResult
}

/** Những việc liên quan cập nhật do nền tảng cung cấp cho giao diện dùng chung. */
data class AppActions(
    val openUrl: (String) -> Unit = {},
    /** null khi nền tảng không tự cập nhật được (iOS): ẩn phần cập nhật. */
    val checkUpdate: (suspend () -> UpdateResult)? = null,
    /** Bản mới do lần tự kiểm tra lúc mở app tìm thấy. */
    val availableUpdate: ReleaseInfo? = null,
    val onDismissUpdate: () -> Unit = {},
    /** Phiên bản cần hiện bảng "Có gì mới", null nếu không cần. */
    val whatsNewVersion: String? = null,
    val onDismissWhatsNew: () -> Unit = {},
    /** Người dùng bật hoặc tắt "Thông báo khi có bản mới". */
    val onNotifyUpdateChange: (Boolean) -> Unit = {},
)
