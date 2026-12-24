package com.damminhchien.calculator

import androidx.compose.runtime.Composable

/** Nút / cử chỉ quay lại của hệ thống (iOS dùng nút trên màn hình). */
@Composable
internal expect fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit)
