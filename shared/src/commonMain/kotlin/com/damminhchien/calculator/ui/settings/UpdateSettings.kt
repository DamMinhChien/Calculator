package com.damminhchien.calculator.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.ui.update.UpdateDialog
import com.damminhchien.calculator.update.ReleaseInfo
import com.damminhchien.calculator.update.UpdateResult
import kotlinx.coroutines.launch

@Composable
internal fun UpdateSection(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    versionName: String,
    checkUpdate: suspend () -> UpdateResult,
    openUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(CheckState.IDLE) }
    var found by remember { mutableStateOf<ReleaseInfo?>(null) }
    val check: () -> Unit = {
        if (state != CheckState.CHECKING) {
            state = CheckState.CHECKING
            scope.launch {
                val result = checkUpdate()
                if (result is UpdateResult.Available) found = result.release
                state = when (result) {
                    is UpdateResult.Available -> CheckState.IDLE
                    UpdateResult.UpToDate -> CheckState.UP_TO_DATE
                    UpdateResult.Failed -> CheckState.FAILED
                }
            }
        }
    }
    val status = when (state) {
        CheckState.IDLE -> "Phiên bản $versionName"
        CheckState.CHECKING -> "Đang kiểm tra…"
        CheckState.UP_TO_DATE -> "Đã mới nhất ($versionName)"
        CheckState.FAILED -> "Lỗi, thử lại"
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
        SectionHeader("Cập nhật")
        LinkRow(Icons.Outlined.SystemUpdate, "Kiểm tra cập nhật", check, status = status)
        SwitchRow("Tự kiểm tra khi mở app", settings.autoCheckUpdate, { onChange(settings.copy(autoCheckUpdate = it)) })
        SwitchRow("Thông báo khi có bản mới", settings.notifyUpdate, { onChange(settings.copy(notifyUpdate = it)) })
    }
    found?.let { UpdateDialog(it, openUrl, { found = null }) }
}

/** Trạng thái dòng "Kiểm tra cập nhật" để hiện chữ bên phải. */
private enum class CheckState { IDLE, CHECKING, UP_TO_DATE, FAILED }
