package com.damminhchien.calculator.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.ui.CalcColors

private const val WEBSITE_URL = "https://calculator.devtoools.tech/"
private const val GITHUB_URL = "https://github.com/DamMinhChien/Calculator"
private const val ISSUES_URL = "$GITHUB_URL/issues"
private const val CONTACT_URL = "$WEBSITE_URL#lien-he"

private val rowMinHeight = 48.dp
private val rowSpacing = 12.dp

@Composable
internal fun AboutSection(versionName: String, openUrl: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(bottom = sectionSpacing), horizontalAlignment = Alignment.CenterHorizontally) {
        SectionHeader("Thông tin")
        Text("Máy tính khoa học", style = MaterialTheme.typography.titleMedium)
        Text("Phiên bản $versionName", style = MaterialTheme.typography.bodySmall)
        LinkRow(Icons.Outlined.Language, "Trang web", { openUrl(WEBSITE_URL) })
        LinkRow(Icons.Outlined.Code, "Mã nguồn trên GitHub", { openUrl(GITHUB_URL) })
        LinkRow(Icons.Outlined.BugReport, "Báo lỗi", { openUrl(ISSUES_URL) })
        LinkRow(Icons.Outlined.Email, "Liên hệ tác giả", { openUrl(CONTACT_URL) })
    }
}

/** Dòng bấm được có biểu tượng bên trái; [status] hiện ở bên phải. */
@Composable
internal fun LinkRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    status: String = "",
) {
    Row(
        modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = rowMinHeight),
        horizontalArrangement = Arrangement.spacedBy(rowSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = CalcColors.accent)
        Text(title, Modifier.weight(1f))
        if (status.isNotEmpty()) Text(status, color = CalcColors.accent, style = MaterialTheme.typography.bodySmall)
    }
}
