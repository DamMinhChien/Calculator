package com.damminhchien.calculator.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.ui.CalcColors

private val sheetPadding = 24.dp
private val sheetSpacing = 16.dp
private val rowSpacing = 12.dp
private val cardCorner = 20.dp
private val tagCorner = 6.dp
private val tagWidth = 56.dp
private val tagPadding = 4.dp

/** Hiện ghi chú của [version]; bản không có ghi chú thì tự đóng, không làm phiền người dùng. */
@Composable
internal fun WhatsNew(version: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val changes = whatsNewFor(version)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    if (changes == null) {
        LaunchedEffect(version) { currentOnDismiss() }
    } else {
        WhatsNewBottomSheet(version, changes, onDismiss, modifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION") // rememberModalBottomSheetState cũ ở Material3 1.13, giống Keyboard.
@Composable
private fun WhatsNewBottomSheet(
    version: String,
    changes: List<Change>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CalcColors.background,
        contentColor = CalcColors.text,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = sheetPadding).padding(bottom = sheetPadding),
            verticalArrangement = Arrangement.spacedBy(sheetSpacing),
        ) {
            Text("Có gì mới", style = MaterialTheme.typography.headlineMedium)
            VersionCard(version)
            changes.forEach { ChangeRow(it) }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Đã hiểu") }
        }
    }
}

@Composable
private fun VersionCard(version: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cardCorner),
        color = CalcColors.panel,
        contentColor = CalcColors.accent,
    ) {
        Text(
            text = "v$version",
            modifier = Modifier.padding(sheetSpacing),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ChangeRow(change: Change, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(rowSpacing)) {
        KindTag(change.kind)
        Text(change.text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun KindTag(kind: ChangeKind, modifier: Modifier = Modifier) {
    val tagColor = when (kind) {
        ChangeKind.NEW -> CalcColors.accent
        ChangeKind.TWEAK -> CalcColors.shift
        ChangeKind.FIX -> CalcColors.clear
    }
    Surface(
        modifier = modifier.width(tagWidth),
        shape = RoundedCornerShape(tagCorner),
        color = tagColor,
        contentColor = CalcColors.displayText,
    ) {
        Text(
            text = kind.label,
            modifier = Modifier.padding(vertical = tagPadding),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
    }
}
