package com.damminhchien.calculator.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.ui.CalcColors
import com.damminhchien.calculator.update.AppActions
import com.damminhchien.calculator.update.ReleaseInfo

private val notesMaxHeight = 280.dp
private val notesSpacing = 8.dp

/** Hộp thoại có bản mới hoặc bảng "Có gì mới" do nền tảng yêu cầu lúc mở app; mỗi lúc chỉ hiện một cái. */
@Composable
internal fun UpdateOverlay(actions: AppActions) {
    val release = actions.availableUpdate
    val version = actions.whatsNewVersion
    if (version != null) {
        WhatsNew(version, actions.onDismissWhatsNew)
    } else if (release != null) {
        UpdateDialog(release, actions.openUrl, actions.onDismissUpdate)
    }
}

/** Báo có bản mới: "Tải về" mở APK (hoặc trang phát hành nếu không có APK), "Để sau" đóng hộp. */
@Composable
internal fun UpdateDialog(
    release: ReleaseInfo,
    openUrl: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text("Có phiên bản mới ${release.tag}") },
        text = {
            Column(
                Modifier.heightIn(max = notesMaxHeight).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(notesSpacing),
            ) {
                Text("Có gì mới", color = CalcColors.accent, style = MaterialTheme.typography.titleSmall)
                Text(release.notes.ifBlank { "Bản cập nhật mới đã sẵn sàng trên GitHub." })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    openUrl(release.apkUrl ?: release.pageUrl)
                    onDismiss()
                },
            ) { Text("Tải về") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Để sau") } },
        containerColor = CalcColors.panel,
    )
}
